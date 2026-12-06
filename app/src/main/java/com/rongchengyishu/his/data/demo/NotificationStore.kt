package com.rongchengyishu.his.data.demo

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.rongchengyishu.his.data.local.AppStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 患者端消息中心的一条通知。type：CONSULT 医生回复 / DISPENSE 配药完成。 */
data class AppNotification(
    val id: String,
    val patientName: String,
    val type: String,
    val title: String,
    val body: String,
    val threadId: String? = null,
    val time: String,
    val read: Boolean = false,
)

/**
 * 消息中心仓库：医生回复咨询、药房配药完成后给患者生成通知。
 * 与咨询、处方流转一致，通知同样持久化到 DataStore，重启后保留。
 */
object NotificationStore {

    private val timeFmt = DateTimeFormatter.ofPattern("MM-dd HH:mm")
    private val io = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var appStore: AppStore? = null
    private var attached = false
    private val writes = Channel<String>(Channel.UNLIMITED)

    private val _items = mutableStateListOf<AppNotification>()

    init {
        seed()
        io.launch {
            for (json in writes) {
                val s = appStore ?: continue
                runCatching { s.saveNotifications(json) }
            }
        }
    }

    val items: SnapshotStateList<AppNotification> get() = _items

    private fun now(): String = LocalDateTime.now(ZoneId.of("Asia/Shanghai")).format(timeFmt)

    private fun nextId(): String = "MSG-" + System.currentTimeMillis().toString().takeLast(6)

    private fun seed() {
        _items.clear()
        _items.add(
            AppNotification(
                id = "MSG-1001",
                patientName = "刘小明",
                type = "DISPENSE",
                title = "药品已配好",
                body = "你的处方已由药房配好：阿莫西林胶囊、布洛芬缓释胶囊、氯雷他定片，请及时到药房取药。",
                time = "12-05 09:12",
                read = true,
            ),
        )
    }

    fun attach(store: AppStore) {
        if (attached) return
        attached = true
        appStore = store
        io.launch {
            val json = runCatching { store.notificationsState() }.getOrNull()
            if (!json.isNullOrBlank()) {
                withContext(Dispatchers.Main) { restore(json) }
            }
        }
    }

    fun reset() {
        seed()
        persist()
    }

    fun forPatient(patientName: String): List<AppNotification> =
        _items.filter { it.patientName == patientName }.sortedByDescending { it.time }

    fun unreadCount(patientName: String): Int =
        _items.count { it.patientName == patientName && !it.read }

    /** 医生回复咨询后，通知患者。 */
    fun notifyConsultReply(thread: ConsultThread, text: String) {
        _items.add(
            0,
            AppNotification(
                id = nextId(),
                patientName = thread.patientName,
                type = "CONSULT",
                title = "${thread.doctorName}医生回复了你的咨询",
                body = "【${thread.department}】" + text.trim().take(60),
                threadId = thread.id,
                time = now(),
            ),
        )
        persist()
    }

    /** 药房配药完成后，通知患者取药。 */
    fun notifyDispensed(record: RxRecord) {
        val drugs = record.drugs.joinToString("、") { it.substringBefore(" ").trim() }
        _items.add(
            0,
            AppNotification(
                id = nextId(),
                patientName = record.patientName,
                type = "DISPENSE",
                title = "药品已配好",
                body = "你的处方已配好：${drugs.ifBlank { "处方用药" }}，请到药房取药并按医嘱服用。",
                time = now(),
            ),
        )
        persist()
    }

    fun markRead(id: String) {
        val index = _items.indexOfFirst { it.id == id }
        if (index >= 0 && !_items[index].read) {
            _items[index] = _items[index].copy(read = true)
            persist()
        }
    }

    fun markThreadRead(threadId: String, patientName: String) {
        var changed = false
        for (i in _items.indices) {
            val n = _items[i]
            if (n.threadId == threadId && n.patientName == patientName && !n.read) {
                _items[i] = n.copy(read = true)
                changed = true
            }
        }
        if (changed) persist()
    }

    fun markAllRead(patientName: String) {
        var changed = false
        for (i in _items.indices) {
            val n = _items[i]
            if (n.patientName == patientName && !n.read) {
                _items[i] = n.copy(read = true)
                changed = true
            }
        }
        if (changed) persist()
    }

    // ---------- 持久化 ----------

    private fun persist() {
        val store = appStore ?: return
        writes.trySend(encode())
    }

    private fun encode(): String {
        val arr = JSONArray()
        for (n in _items) {
            arr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("patientName", n.patientName)
                    .put("type", n.type)
                    .put("title", n.title)
                    .put("body", n.body)
                    .put("threadId", n.threadId ?: JSONObject.NULL)
                    .put("time", n.time)
                    .put("read", n.read),
            )
        }
        return JSONObject().put("v", 1).put("items", arr).toString()
    }

    private fun restore(json: String) {
        runCatching {
            val root = JSONObject(json)
            val arr = root.optJSONArray("items") ?: return
            val restored = mutableListOf<AppNotification>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                restored.add(
                    AppNotification(
                        id = o.optString("id"),
                        patientName = o.optString("patientName"),
                        type = o.optString("type"),
                        title = o.optString("title"),
                        body = o.optString("body"),
                        threadId = if (o.isNull("threadId")) null else o.optString("threadId"),
                        time = o.optString("time"),
                        read = o.optBoolean("read"),
                    ),
                )
            }
            _items.clear()
            _items.addAll(restored)
        }
    }
}