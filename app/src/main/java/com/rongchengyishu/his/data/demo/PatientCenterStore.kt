package com.rongchengyishu.his.data.demo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.rongchengyishu.his.data.local.AppStore
import com.rongchengyishu.his.data.model.BillRecord
import com.rongchengyishu.his.data.model.FamilyMember
import com.rongchengyishu.his.data.model.FeedbackItem
import com.rongchengyishu.his.data.model.MedicalReport
import com.rongchengyishu.his.data.model.NotificationSettings
import com.rongchengyishu.his.data.model.PatientProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * 患者中心本地数据：可编辑档案、家庭成员（就诊人）、通知开关、意见反馈。
 * 与诊断/处方流转无关，单独持久化，重启后保留。
 */
object PatientCenterStore {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val saveChannel = Channel<Unit>(Channel.CONFLATED)
    private var appStore: AppStore? = null

    var profile by mutableStateOf(PatientProfile())
        private set
    var settings by mutableStateOf(NotificationSettings())
        private set
    /** 当前挂号选择的就诊人；null 表示本人。 */
    var selectedMemberId by mutableStateOf<String?>(null)
        private set

    val family: SnapshotStateList<FamilyMember> = mutableStateListOf()
    val feedback: SnapshotStateList<FeedbackItem> = mutableStateListOf()

    private val reportsInternal: SnapshotStateList<MedicalReport> = mutableStateListOf()
    private val billsInternal: SnapshotStateList<BillRecord> = mutableStateListOf()

    val reports: List<MedicalReport> get() = reportsInternal
    val bills: List<BillRecord> get() = billsInternal

    fun attach(store: AppStore) {
        appStore = store
        scope.launch {
            val json = runCatching { store.patientCenterState() }.getOrNull()
            if (!json.isNullOrBlank()) runCatching { restore(json) }
            if (reportsInternal.isEmpty()) seedReports()
            if (billsInternal.isEmpty()) seedBills()
        }
        scope.launch {
            for (ignored in saveChannel) persist()
        }
    }

    fun reset() {
        profile = PatientProfile()
        settings = NotificationSettings()
        selectedMemberId = null
        family.clear()
        feedback.clear()
        reportsInternal.clear()
        billsInternal.clear()
        seedReports()
        seedBills()
        persistNow()
    }

    /* ---------------- 档案 ---------------- */

    fun updateProfile(next: PatientProfile) {
        profile = next
        scheduleSave()
    }

    fun clearBusinessCache() {
        // 清除本地业务缓存（预约、打卡、消息、流转状态），保留账号与档案。
        val store = appStore ?: return
        scope.launch {
            runCatching { store.clearBusinessData() }
            DemoRxStore.reset()
            NotificationStore.reset()
        }
    }

    /* ---------------- 家庭成员 ---------------- */

    fun members(): List<FamilyMember> = family

    val selectedMember: FamilyMember?
        get() = family.firstOrNull { it.id == selectedMemberId }

    fun selectMember(id: String?) {
        selectedMemberId = id
    }

    fun saveMember(member: FamilyMember) {
        val fixed = if (member.id.isBlank()) member.copy(id = "FM" + UUID.randomUUID().toString().take(8)) else member
        val index = family.indexOfFirst { it.id == fixed.id }
        if (index >= 0) family[index] = fixed else family.add(fixed)
        scheduleSave()
    }

    fun removeMember(id: String) {
        family.removeAll { it.id == id }
        if (selectedMemberId == id) selectedMemberId = null
        scheduleSave()
    }

    /* ---------------- 通知开关 ---------------- */

    fun updateSettings(next: NotificationSettings) {
        settings = next
        scheduleSave()
    }

    /* ---------------- 意见反馈 ---------------- */

    fun addFeedback(content: String, contact: String) {
        val now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        feedback.add(
            0,
            FeedbackItem(
                id = "FB" + System.currentTimeMillis().toString().takeLast(6),
                content = content,
                contact = contact,
                time = now,
            ),
        )
        scheduleSave()
    }

    /* ---------------- 报告 / 费用（演示数据） ---------------- */

    private fun seedReports() {
        val today = LocalDate.now()
        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        reportsInternal.addAll(
            listOf(
                MedicalReport(
                    id = "RP001",
                    title = "血常规（五分类）",
                    category = "检验",
                    department = "检验科",
                    doctorName = "李检验",
                    date = today.minusDays(2).format(fmt),
                    summary = "白细胞 6.2×10⁹/L，红细胞 4.6×10¹²/L，血红蛋白 138 g/L，均在参考范围内。",
                    items = listOf(
                        "白细胞计数 WBC　6.2×10⁹/L　参考 3.5–9.5",
                        "红细胞计数 RBC　4.6×10¹²/L　参考 4.3–5.8",
                        "血红蛋白 HGB　138 g/L　参考 130–175",
                        "血小板计数 PLT　221×10⁹/L　参考 125–350",
                    ),
                ),
                MedicalReport(
                    id = "RP002",
                    title = "肝功能 + 肾功能",
                    category = "检验",
                    department = "检验科",
                    doctorName = "李检验",
                    date = today.minusDays(9).format(fmt),
                    summary = "ALT、AST 轻度升高（ALT 52 U/L），建议复查并注意休息、避免饮酒。",
                    items = listOf(
                        "丙氨酸氨基转移酶 ALT　52 U/L　参考 9–50 ↑",
                        "天门冬氨酸氨基转移酶 AST　38 U/L　参考 15–40",
                        "肌酐 CREA　78 μmol/L　参考 57–97",
                        "尿酸 UA　356 μmol/L　参考 208–428",
                    ),
                ),
            )
        )
    }

    private fun seedBills() {
        val today = LocalDate.now()
        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        billsInternal.addAll(
            listOf(
                BillRecord(
                    id = "BL001",
                    title = "心血管内科 · 专家号挂号费",
                    category = "挂号费",
                    amount = 30.0,
                    status = "已缴费",
                    date = today.minusDays(3).format(fmt),
                    invoiceNo = "FP2026" + today.minusDays(3).format(DateTimeFormatter.ofPattern("MMdd")) + "0012",
                ),
                BillRecord(
                    id = "BL002",
                    title = "阿莫西林胶囊等 2 项药费",
                    category = "药费",
                    amount = 57.0,
                    status = "已缴费",
                    date = today.minusDays(2).format(fmt),
                    invoiceNo = "FP2026" + today.minusDays(2).format(DateTimeFormatter.ofPattern("MMdd")) + "0031",
                ),
                BillRecord(
                    id = "BL003",
                    title = "血常规 + 肝功能检验费",
                    category = "检查检验费",
                    amount = 86.0,
                    status = "待缴费",
                    date = today.format(fmt),
                ),
            )
        )
    }

    /* ---------------- 持久化 ---------------- */

    private fun scheduleSave() {
        saveChannel.trySend(Unit)
    }

    private fun persistNow() {
        scope.launch { persist() }
    }

    private suspend fun persist() {
        val store = appStore ?: return
        val root = JSONObject()
        root.put("profile", profileToJson(profile))
        root.put("settings", settingsToJson(settings))
        root.put("selectedMemberId", selectedMemberId ?: "")
        root.put("family", JSONArray().apply { family.forEach { put(memberToJson(it)) } })
        root.put("feedback", JSONArray().apply { feedback.forEach { put(feedbackToJson(it)) } })
        runCatching { store.savePatientCenterState(root.toString()) }
    }

    private fun restore(json: String) {
        val root = JSONObject(json)
        root.optJSONObject("profile")?.let { profile = profileFromJson(it) }
        root.optJSONObject("settings")?.let { settings = settingsFromJson(it) }
        root.optString("selectedMemberId").takeIf { it.isNotBlank() }?.let { selectedMemberId = it }
        root.optJSONArray("family")?.let { arr ->
            for (i in 0 until arr.length()) family.add(memberFromJson(arr.getJSONObject(i)))
        }
        root.optJSONArray("feedback")?.let { arr ->
            for (i in 0 until arr.length()) feedback.add(feedbackFromJson(arr.getJSONObject(i)))
        }
    }

    private fun profileToJson(p: PatientProfile) = JSONObject().apply {
        put("nickname", p.nickname); put("phone", p.phone); put("email", p.email)
        put("realName", p.realName); put("cardNo", p.cardNo); put("insurance", p.insurance)
        put("avatarKey", p.avatarKey)
    }

    private fun profileFromJson(o: JSONObject) = PatientProfile(
        nickname = o.optString("nickname"),
        phone = o.optString("phone"),
        email = o.optString("email"),
        realName = o.optString("realName"),
        cardNo = o.optString("cardNo"),
        insurance = o.optString("insurance", "城镇职工医保"),
        avatarKey = o.optString("avatarKey", "default"),
    )

    private fun settingsToJson(s: NotificationSettings) = JSONObject().apply {
        put("medication", s.medication); put("consult", s.consult); put("system", s.system)
    }

    private fun settingsFromJson(o: JSONObject) = NotificationSettings(
        medication = o.optBoolean("medication", true),
        consult = o.optBoolean("consult", true),
        system = o.optBoolean("system", true),
    )

    private fun memberToJson(m: FamilyMember) = JSONObject().apply {
        put("id", m.id); put("name", m.name); put("relation", m.relation)
        put("gender", m.gender); put("age", m.age); put("idCard", m.idCard)
        put("phone", m.phone); put("insurance", m.insurance)
    }

    private fun memberFromJson(o: JSONObject) = FamilyMember(
        id = o.optString("id"),
        name = o.optString("name"),
        relation = o.optString("relation", "本人"),
        gender = o.optString("gender", "男"),
        age = o.optInt("age"),
        idCard = o.optString("idCard"),
        phone = o.optString("phone"),
        insurance = o.optString("insurance", "城镇职工医保"),
    )

    private fun feedbackToJson(f: FeedbackItem) = JSONObject().apply {
        put("id", f.id); put("content", f.content); put("contact", f.contact)
        put("time", f.time); put("status", f.status)
    }

    private fun feedbackFromJson(o: JSONObject) = FeedbackItem(
        id = o.optString("id"),
        content = o.optString("content"),
        contact = o.optString("contact"),
        time = o.optString("time"),
        status = o.optString("status", "已收到"),
    )
}