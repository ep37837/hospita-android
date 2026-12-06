package com.rongchengyishu.his.data.demo

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.rongchengyishu.his.data.local.AppStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 一条咨询消息。from 为 patient 或 doctor。 */
data class ConsultMessage(
    val from: String,
    val text: String,
    val time: String,
)

/** 患者与某位医生之间的咨询会话。 */
data class ConsultThread(
    val id: String,
    val patientUserId: Int,
    val patientName: String,
    val doctorId: String,
    val doctorName: String,
    val department: String,
    val messages: List<ConsultMessage> = emptyList(),
    val updatedAt: String = "",
)

/**
 * 在线咨询仓库：患者选择科室与医生发起会话，医生端看到同一份会话并回复。
 * 会话持久化到 DataStore，重启后仍保留。
 */
object ConsultStore {
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    private val io = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var appStore: AppStore? = null
    private var attached = false
    private val writes = Channel<String>(Channel.UNLIMITED)

    private val _threads = mutableStateListOf<ConsultThread>()

    init {
        seed()
        io.launch {
            for (json in writes) {
                val s = appStore ?: continue
                runCatching { s.saveConsultState(json) }
            }
        }
    }

    val threads: SnapshotStateList<ConsultThread> get() = _threads

    private fun nowTime(): String = LocalTime.now(ZoneId.of("Asia/Shanghai")).format(timeFmt)

    private fun seed() {
        _threads.clear()
        _threads.addAll(
            listOf(
                ConsultThread(
                    id = "CS-1001",
                    patientUserId = 12,
                    patientName = "刘小明",
                    doctorId = "K001",
                    doctorName = "张三",
                    department = "内科",
                    messages = listOf(
                        ConsultMessage("patient", "医生您好，我这两天咳嗽有点加重，需要调整用药吗？", "09:12"),
                        ConsultMessage("doctor", "先按原方案继续服用阿莫西林，多饮温水；若出现气促或持续高热请及时到院复诊。", "09:26"),
                        ConsultMessage("patient", "好的，谢谢医生！", "09:28"),
                        ConsultMessage("patient", "抽血需要空腹吗？", "09:31"),
                    ),
                    updatedAt = "09:31",
                ),
                ConsultThread(
                    id = "CS-1002",
                    patientUserId = 12,
                    patientName = "王强",
                    doctorId = "K001",
                    doctorName = "张三",
                    department = "内科",
                    messages = listOf(
                        ConsultMessage("patient", "胸口有点闷，需要现在去急诊吗？", "09:40"),
                    ),
                    updatedAt = "09:40",
                ),
            ),
        )
    }

    fun attach(store: AppStore) {
        if (attached) return
        attached = true
        appStore = store
        io.launch {
            val json = runCatching { store.consultState() }.getOrNull()
            if (!json.isNullOrBlank()) {
                withContext(Dispatchers.Main) { restore(json) }
            }
        }
    }

    fun reset() {
        seed()
        persist()
    }

    fun threadsForPatient(userId: Int): List<ConsultThread> =
        _threads.filter { it.patientUserId == userId }.sortedByDescending { it.updatedAt }

    fun threadsForDoctor(doctorName: String?): List<ConsultThread> =
        _threads
            .filter { doctorName.isNullOrBlank() || it.doctorName == doctorName }
            .sortedByDescending { it.updatedAt }

    /** 患者选定科室与医生：已有会话直接返回，否则新建。 */
    fun ensureThread(
        userId: Int,
        patientName: String,
        doctorId: String,
        doctorName: String,
        department: String,
    ): ConsultThread {
        _threads.firstOrNull { it.patientUserId == userId && it.doctorId == doctorId }?.let { return it }
        val thread = ConsultThread(
            id = "CS-" + System.currentTimeMillis().toString().takeLast(6),
            patientUserId = userId,
            patientName = patientName,
            doctorId = doctorId,
            doctorName = doctorName,
            department = department,
            messages = emptyList(),
            updatedAt = nowTime(),
        )
        _threads.add(0, thread)
        persist()
        return thread
    }

    fun send(threadId: String, from: String, text: String) {
        val index = _threads.indexOfFirst { it.id == threadId }
        if (index < 0 || text.isBlank()) return
        val time = nowTime()
        val old = _threads[index]
        _threads[index] = old.copy(
            messages = old.messages + ConsultMessage(from, text.trim(), time),
            updatedAt = time,
        )
        // 会话顺序按最新消息排前
        val updated = _threads.removeAt(index)
        _threads.add(0, updated)
        persist()
    }

    private fun persist() {
        val store = appStore ?: return
        writes.trySend(encode())
    }

    private fun encode(): String {
        val arr = JSONArray()
        for (t in _threads) {
            val msgs = JSONArray()
            for (m in t.messages) {
                msgs.put(JSONObject().put("from", m.from).put("text", m.text).put("time", m.time))
            }
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("patientUserId", t.patientUserId)
                    .put("patientName", t.patientName)
                    .put("doctorId", t.doctorId)
                    .put("doctorName", t.doctorName)
                    .put("department", t.department)
                    .put("updatedAt", t.updatedAt)
                    .put("messages", msgs),
            )
        }
        return JSONObject().put("v", 1).put("threads", arr).toString()
    }

    private fun restore(json: String) {
        runCatching {
            val root = JSONObject(json)
            val arr = root.optJSONArray("threads") ?: return
            val restored = mutableListOf<ConsultThread>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val msgs = o.optJSONArray("messages") ?: JSONArray()
                val list = (0 until msgs.length()).map { j ->
                    val m = msgs.getJSONObject(j)
                    ConsultMessage(m.optString("from"), m.optString("text"), m.optString("time"))
                }
                restored.add(
                    ConsultThread(
                        id = o.optString("id"),
                        patientUserId = o.optInt("patientUserId"),
                        patientName = o.optString("patientName"),
                        doctorId = o.optString("doctorId"),
                        doctorName = o.optString("doctorName"),
                        department = o.optString("department"),
                        messages = list,
                        updatedAt = o.optString("updatedAt"),
                    ),
                )
            }
            _threads.clear()
            _threads.addAll(restored)
        }
    }
}