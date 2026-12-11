package com.rongchengyishu.his.data.chat

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.rongchengyishu.his.data.model.ApiEnvelope
import com.rongchengyishu.his.data.model.ConsultCreateDto
import com.rongchengyishu.his.data.model.ConsultItemDto
import com.rongchengyishu.his.data.model.ConsultItemSendDto
import com.rongchengyishu.his.data.model.ConsultSessionDto
import com.rongchengyishu.his.data.model.DoctorOptionDto
import com.rongchengyishu.his.data.model.User
import com.rongchengyishu.his.data.notify.ConsultNotifier
import com.rongchengyishu.his.data.remote.ConsultApi
import com.rongchengyishu.his.data.remote.ConsultApiFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

/**
 * 在线咨询的远程仓库 + WebSocket 实时通道。
 *
 * - 会话/消息全部走后端 `/api/v1/consult-messages`；
 * - 登录后 [bind] 一次，凭 ticket 建立 `/ws/consult`，医生回复、患者追问都会即时到达；
 * - 断线自动重连（指数退避），重连后重新拉取会话列表补齐数据。
 */
object RealtimeChat {

    private val gson = Gson()
    private val wsClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .pingInterval(25, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var api: ConsultApi? = null
    private var bearer: String = ""
    private var wsUrl: String = ""
    private var retryJob: Job? = null
    private var webSocket: WebSocket? = null
    private var appContext: Context? = null

    /** 当前登录身份，未绑定时为 0 / 空。 */
    var userId: Int = 0
        private set
    var roleCode: String = ""
        private set
    var realName: String = ""
        private set
    var patientId: String = ""
        private set

    val sessions = mutableStateListOf<ConsultSessionDto>()
    val items = mutableStateMapOf<Int, List<ConsultItemDto>>()

    /** 当前正在查看的会话；用来判断新消息要不要弹通知、要不要计未读。 */
    var activeSessionId: Int = 0
        private set

    /** 未读会话数（后端返回值 + 本地即时累加），给消息中心与角标用。 */
    var unreadTotal by mutableStateOf(0)
        private set

    var connected by mutableStateOf(false)
        private set
    var connecting by mutableStateOf(false)
        private set
    var loadingSessions by mutableStateOf(false)
        private set
    var lastError by mutableStateOf<String?>(null)

    val isBound: Boolean get() = userId > 0 && api != null

    /** 登录后调用；换账号或换地址会重建连接。 */
    fun bind(baseUrl: String, token: String, user: User, context: Context? = null) {
        Log.d("RealtimeChat", "bind baseUrl=$baseUrl userId=${user.id}")
        if (context != null) appContext = context.applicationContext
        val auth = if (token.startsWith("Bearer ")) token else "Bearer $token"
        if (userId == user.id && bearer == auth && api != null) {
            if (!connected) connect()
            if (sessions.isEmpty()) refresh()
            return
        }
        unbind()
        api = ConsultApiFactory.api(baseUrl)
        bearer = if (token.startsWith("Bearer ")) token else "Bearer $token"
        userId = user.id
        roleCode = user.roleCode
        realName = user.realName
        patientId = user.doctorId.orEmpty()
        val root = baseUrl.trim().removeSuffix("/")
        wsUrl = when {
            root.startsWith("https://") -> "wss://${root.removePrefix("https://")}/ws/consult"
            root.startsWith("http://") -> "ws://${root.removePrefix("http://")}/ws/consult"
            else -> "ws://$root/ws/consult"
        }
        connect()
        refresh()
    }

    fun unbind() {
        retryJob?.cancel()
        retryJob = null
        webSocket?.close(1000, "logout")
        webSocket = null
        connected = false
        connecting = false
        api = null
        bearer = ""
        wsUrl = ""
        userId = 0
        roleCode = ""
        sessions.clear()
        items.clear()
        activeSessionId = 0
        unreadTotal = 0
        lastError = null
    }

    /** 进入某个会话页：该会话的新消息改为在页内展示，不再弹通知。 */
    fun enterSession(sessionId: Int) {
        activeSessionId = sessionId
        appContext?.let { ConsultNotifier.cancel(it, sessionId) }
    }

    /** 离开会话页（返回列表等）。 */
    fun leaveSession(sessionId: Int) {
        if (activeSessionId == sessionId) activeSessionId = 0
    }

    /* ---------------- 会话列表 ---------------- */

    fun refresh() {
        val client = api ?: run {
            Log.d("RealtimeChat", "refresh skipped: api=null")
            return
        }
        val auth = bearer
        scope.launch {
            withContext(Dispatchers.Main) { loadingSessions = true }
            runCatching {
                client.sessions(auth, null, 1, 50).require()
            }.onSuccess { page ->
                Log.d("RealtimeChat", "refresh ok total=${page.page?.total}")
                val list = page.page?.list.orEmpty()
                val unread = page.unreadCount.toInt()
                withContext(Dispatchers.Main) {
                    sessions.clear()
                    sessions.addAll(list)
                    unreadTotal = unread
                    loadingSessions = false
                }
                // 后端的会话摘要不带明细里的回复内容，这些会话补拉一次明细用于预览与状态判断
                list.asSequence()
                    .filter { it.status == "REPLIED" && it.doctorReply.isNullOrBlank() }
                    .take(10)
                    .forEach { loadItems(it.id) }
            }.onFailure { error ->
                Log.d("RealtimeChat", "refresh failed: ${error.message}")
                withContext(Dispatchers.Main) {
                    loadingSessions = false
                    lastError = error.message
                }
            }
        }
    }

    /* ---------------- 消息明细 ---------------- */

    fun ensureItems(sessionId: Int) {
        if (sessionId <= 0 || items.containsKey(sessionId)) return
        loadItems(sessionId)
    }

    fun loadItems(sessionId: Int) {
        val client = api ?: return
        val auth = bearer
        scope.launch {
            runCatching { client.items(auth, sessionId).require() }
                .onSuccess { list ->
                    withContext(Dispatchers.Main) { items[sessionId] = list }
                }
                .onFailure { error ->
                    withContext(Dispatchers.Main) { lastError = error.message }
                }
        }
    }

    /** 已加载明细时，取最后一条消息，用于列表预览兜底。 */
    fun lastItem(sessionId: Int): ConsultItemDto? = items[sessionId]?.lastOrNull()

    /** 已加载明细时，取医生最后一条回复；摘要里的 doctorReply 可能为空。 */
    fun lastDoctorReply(sessionId: Int): String? = items[sessionId]
        ?.lastOrNull { it.senderRole.equals("doctor", true) }
        ?.content
        ?.takeIf { it.isNotBlank() }

    /* ---------------- 发送 / 已读 / 新建 ---------------- */

    fun sendMessage(sessionId: Int, content: String, onDone: (String?) -> Unit = {}) {
        val text = content.trim()
        if (text.isEmpty() || sessionId <= 0) return
        val client = api ?: return
        val auth = bearer
        scope.launch {
            runCatching { client.addItem(auth, sessionId, ConsultItemSendDto(text)).require() }
                .onSuccess { item ->
                    withContext(Dispatchers.Main) { appendItem(sessionId, item) }
                }
                .onFailure { error ->
                    withContext(Dispatchers.Main) { lastError = error.message }
                }
            withContext(Dispatchers.Main) { onDone(null) }
        }
    }

    fun markRead(sessionId: Int) {
        val client = api ?: return
        val auth = bearer
        scope.launch {
            runCatching { client.markRead(auth, sessionId) }
                .onSuccess { refresh() }
        }
    }

    fun createSession(doctor: DoctorOptionDto, message: String, onDone: (Int?, String?) -> Unit) {
        val client = api ?: return
        val auth = bearer
        val text = message.trim()
        if (text.isEmpty()) return
        scope.launch {
            runCatching {
                client.create(
                    auth,
                    ConsultCreateDto(
                        patientUserId = userId,
                        doctorUserId = doctor.userId,
                        symptomSummary = text.take(500),
                        patientMessage = text.take(2000),
                    ),
                ).require()
            }.onSuccess { session ->
                withContext(Dispatchers.Main) {
                    sessions.removeAll { it.id == session.id }
                    sessions.add(0, session)
                }
                loadItems(session.id)
                onDone(session.id, null)
            }.onFailure { error ->
                onDone(null, friendly(error))
            }
        }
    }

    fun loadDoctors(onLoaded: (List<DoctorOptionDto>) -> Unit, onError: (String) -> Unit) {
        val client = api ?: return
        val auth = bearer
        scope.launch {
            runCatching { client.doctors(auth).require() }
                .onSuccess { page -> onLoaded(page.list.orEmpty()) }
                .onFailure { error -> onError(friendly(error)) }
        }
    }

    /* ---------------- WebSocket ---------------- */

    fun connect() {
        val client = api ?: return
        if (connected || connecting) return
        val auth = bearer
        retryJob?.cancel()
        retryJob = scope.launch {
            var attempt = 0
            while (userId > 0) {
                withContext(Dispatchers.Main) { connecting = true }
                val ticket = runCatching { client.ticket(auth).require().ticket }.getOrNull()
                Log.d("RealtimeChat", "ticket -> ${ticket?.take(8)}")
                if (ticket.isNullOrBlank()) {
                    withContext(Dispatchers.Main) { connecting = false }
                    attempt++
                    delay(backoff(attempt))
                    continue
                }
                val url = "$wsUrl?ticket=${java.net.URLEncoder.encode(ticket, "UTF-8")}"
                val request = Request.Builder().url(url).build()
                webSocket = wsClient.newWebSocket(request, listener)
                attempt = 0
                // 连接建立回调里会把 connecting 置 false；这里等一小段时间避免重复建连
                delay(1000)
                withContext(Dispatchers.Main) { connecting = false }
                if (connected) {
                    // 已连上，监听协程结束；断开由 listener 负责重连
                    return@launch
                }
                attempt++
                delay(backoff(attempt))
            }
        }
    }

    private fun backoff(attempt: Int): Long = (1000L shl attempt.coerceAtMost(4)).coerceAtMost(15_000L)

    private val listener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            scope.launch { withContext(Dispatchers.Main) { connected = true } }
            // 连上后补拉一次列表，防止断线期间漏消息
            refresh()
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            runCatching { onFrame(text) }
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            scope.launch { withContext(Dispatchers.Main) { connected = false } }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            scope.launch {
                withContext(Dispatchers.Main) {
                    connected = false
                    connecting = false
                }
                delay(1500)
                if (userId > 0) connect()
            }
        }
    }

    private fun onFrame(text: String) {
        val node = runCatching { gson.fromJson(text, JsonObject::class.java) }.getOrNull() ?: return
        val type = node.get("type")?.asString.orEmpty()
        Log.d("RealtimeChat", "frame type=$type")
        when (type) {
            "connected" -> scope.launch { withContext(Dispatchers.Main) { connected = true } }
            "consult.message" -> {
                val sessionId = node.get("sessionId")?.asInt ?: return
                val messageNode = node.getAsJsonObject("message") ?: return
                val item = gson.fromJson(messageNode, ConsultItemDto::class.java)
                val fromMe = item.senderRole.equals(roleCode, true)
                scope.launch {
                    withContext(Dispatchers.Main) {
                        appendItem(sessionId, item)
                        if (!fromMe && sessionId != activeSessionId) {
                            unreadTotal += 1
                            notifyIncoming(sessionId, item)
                        }
                    }
                }
            }
            "consult.session", "consult.read", "consult.closed" -> refresh()
            "error" -> {
                val message = node.get("message")?.asString ?: "实时通道错误"
                scope.launch { withContext(Dispatchers.Main) { lastError = message } }
            }
        }
    }

    private fun appendItem(sessionId: Int, item: ConsultItemDto) {
        val current = items[sessionId].orEmpty()
        if (current.any { it.id == item.id && it.id > 0 }) return
        items[sessionId] = current + item
        // 同步更新会话摘要：预览永远显示最新一条，列表按活跃度置顶
        val index = sessions.indexOfFirst { it.id == sessionId }
        if (index >= 0) {
            val old = sessions[index]
            val isDoctor = item.senderRole.equals("doctor", true)
            val updated = old.copy(
                doctorReply = if (isDoctor) item.content else old.doctorReply,
                patientMessage = if (isDoctor) old.patientMessage else item.content,
                status = if (isDoctor) "REPLIED" else "PENDING",
            )
            sessions.removeAt(index)
            sessions.add(0, updated)
        } else {
            refresh()
        }
    }

    /** 收到对方消息且不在该会话页时，走系统通知栏提醒。 */
    private fun notifyIncoming(sessionId: Int, item: ConsultItemDto) {
        val context = appContext ?: return
        val session = sessions.firstOrNull { it.id == sessionId }
        val iAmPatient = roleCode.equals("PATIENT", true)
        val title = if (iAmPatient) {
            "医生回复 · ${session?.doctorName?.ifBlank { "在线咨询" } ?: "在线咨询"}"
        } else {
            "${session?.patientName?.ifBlank { "患者" } ?: "患者"} 发来咨询"
        }
        val body = item.content.trim().ifBlank { "你有一条未读消息" }
        ConsultNotifier.show(context, sessionId, title, body, unreadTotal)
    }

    private fun <T> ApiEnvelope<T>.require(): T {
        if (!isSuccess || data == null) throw IllegalStateException(message ?: "服务暂不可用")
        return data
    }

    private fun friendly(error: Throwable): String = when {
        error.message?.contains("timeout", true) == true -> "连接超时，请检查网络"
        error.message?.contains("Unable to resolve host", true) == true -> "连不上服务器，请检查服务地址"
        else -> error.message ?: "操作失败"
    }
}