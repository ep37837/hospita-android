package com.rongchengyishu.his.data.demo

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 就诊流转记录：挂号（已挂号）→ 医生开方（待配药）→ 药房配药（已配药）。
 * 患者端用药计划只读取「已配药」的记录，保证药房出药前不显示用药信息。
 */
data class RxRecord(
    val id: String,
    val patientUserId: Int? = null,
    val patientName: String,
    val gender: String = "",
    val age: Int = 0,
    val symptom: String = "",
    val department: String = "",
    val doctorName: String,
    val drugs: List<String> = emptyList(),
    val status: String, // 已挂号 / 待配药 / 已配药
    val diagnosis: String = "",
    val createdAt: String,
    val dispensedAt: String? = null,
)

/** 今日已完成出诊的记录（不含挂号记录）。 */
data class TodayVisit(
    val patientName: String,
    val gender: String,
    val age: Int,
    val symptom: String,
    val doctorName: String,
    val finishedAt: String,
    val diagnosis: String,
)

/**
 * 单进程内的就诊流转演示仓库：三端共享同一份状态。
 * 医生开方后写入，药房端据此配药；配药完成患者的用药计划才会出现。
 */
object DemoRxStore {
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    private val dateTimeFmt = DateTimeFormatter.ofPattern("MM-dd HH:mm")

    private fun nowTime(): String = LocalTime.now(ZoneId.of("Asia/Shanghai")).format(timeFmt)
    private fun nowDateTime(): String = LocalDate.now().format(DateTimeFormatter.ofPattern("MM-dd")) + " " + nowTime()

    private val _completedVisits = mutableStateListOf(
        TodayVisit("李建国", "男", 61, "头晕、血压偏高", "张三", "11:20", "高血压随访"),
        TodayVisit("孙丽", "女", 45, "反复胃痛、反酸", "张三", "10:48", "慢性胃炎"),
        TodayVisit("周涛", "男", 33, "咽痛、低热两天", "张三", "10:12", "急性咽炎"),
        TodayVisit("吴芳", "女", 27, "咳嗽、鼻塞一周", "张三", "09:40", "上呼吸道感染"),
        TodayVisit("郑浩", "男", 54, "血糖控制不佳复诊", "张三", "09:05", "2 型糖尿病随访"),
        TodayVisit("冯雪", "女", 38, "失眠、心慌两周", "张三", "08:26", "睡眠障碍"),
    )

    private val _records = mutableStateListOf(
        // 已配药：患者端能看到用药计划
        RxRecord(
            id = "RX-0998",
            patientUserId = 12,
            patientName = "刘小明",
            gender = "男",
            age = 28,
            symptom = "发热咳嗽、皮疹瘙痒（历史处方）",
            department = "内科",
            doctorName = "张三",
            drugs = listOf(
                "阿莫西林胶囊 0.5g × 18 粒",
                "布洛芬缓释胶囊 0.3g × 12 粒",
                "氯雷他定片 10mg × 6 片",
            ),
            status = "已配药",
            diagnosis = "上呼吸道感染 · 药房已配药",
            createdAt = "12-05 09:02",
            dispensedAt = "12-05 09:12",
        ),
        // 医生已开方、药房待配药：患者端不显示用药，提示去药房取药
        RxRecord(
            id = "RX-1001",
            patientName = "刘敏",
            gender = "女",
            age = 34,
            symptom = "持续发热 3 天，伴咳嗽",
            department = "内科",
            doctorName = "张三",
            drugs = listOf("布洛芬缓释胶囊 0.3g × 12 粒", "阿莫西林胶囊 0.5g × 18 粒"),
            status = "待配药",
            diagnosis = "急性上呼吸道感染",
            createdAt = "12-06 08:42",
        ),
        // 已配药（演示患者）
        RxRecord(
            id = "RX-1002",
            patientName = "陈雨",
            gender = "女",
            age = 7,
            symptom = "手臂红疹、瘙痒",
            department = "皮肤科",
            doctorName = "张三",
            drugs = listOf("氯雷他定片 10mg × 6 片"),
            status = "已配药",
            diagnosis = "过敏性皮炎",
            createdAt = "12-06 08:15",
            dispensedAt = "12-06 08:38",
        ),
        // 待接诊：挂号后进入医生候诊队列
        RxRecord(
            id = "RX-1003",
            patientName = "王强",
            gender = "男",
            age = 52,
            symptom = "胸闷 2 小时，既往高血压",
            department = "内科",
            doctorName = "张三",
            status = "已挂号",
            createdAt = "12-06 08:55",
        ),
        RxRecord(
            id = "RX-1004",
            patientName = "赵磊",
            gender = "男",
            age = 28,
            symptom = "右膝扭伤，肿胀",
            department = "内科",
            doctorName = "张三",
            status = "已挂号",
            createdAt = "12-06 08:58",
        ),
    )

    val records: SnapshotStateList<RxRecord> get() = _records
    val completedVisits: SnapshotStateList<TodayVisit> get() = _completedVisits

    /** 患者挂号后写入一条「已挂号」记录，医生端的候诊队列据此生成。 */
    fun book(userId: Int, patientName: String, department: String, doctorName: String, symptom: String) {
        _records.removeAll { it.patientUserId == userId && it.status == "已挂号" }
        _records.add(
            0,
            RxRecord(
                id = "RG-" + System.currentTimeMillis().toString().takeLast(6),
                patientUserId = userId,
                patientName = patientName,
                symptom = symptom,
                department = department,
                doctorName = doctorName,
                status = "已挂号",
                createdAt = nowDateTime(),
            ),
        )
    }

    /** 患者取消挂号时清掉对应待接诊记录。 */
    fun cancelBooking(userId: Int) {
        _records.removeAll { it.patientUserId == userId && it.status == "已挂号" }
    }

    /** 医生开方：记录转入「待配药」，进入药房队列。 */
    fun prescribe(recordId: String, drugs: List<String>, diagnosis: String) {
        val index = _records.indexOfFirst { it.id == recordId }
        if (index >= 0 && _records[index].status == "已挂号") {
            _records[index] = _records[index].copy(
                drugs = drugs,
                diagnosis = diagnosis,
                status = "待配药",
            )
        }
    }

    /** 药房配药：记录转入「已配药」，患者端随即出现用药计划。 */
    fun dispense(id: String) {
        val index = _records.indexOfFirst { it.id == id }
        if (index >= 0 && _records[index].status == "待配药") {
            _records[index] = _records[index].copy(status = "已配药", dispensedAt = nowDateTime())
        }
    }

    fun completeVisit(patientName: String, gender: String, age: Int, symptom: String, doctorName: String, diagnosis: String = "门诊接诊") {
        _completedVisits.add(0, TodayVisit(patientName, gender, age, symptom, doctorName, nowTime(), diagnosis))
    }

    /** 某医生待接诊的患者（医生账号未绑定时返回全部）。 */
    fun waitingFor(doctorName: String?): List<RxRecord> =
        _records.filter {
            it.status == "已挂号" && (doctorName.isNullOrBlank() || it.doctorName == doctorName)
        }

    /** 当前患者最新一条就诊记录。 */
    fun recordForPatient(userId: Int): RxRecord? =
        _records.firstOrNull { it.patientUserId == userId }

    fun hasDispensedPrescription(patientName: String): Boolean =
        _records.any { it.patientName == patientName && it.status == "已配药" }

    /** 该患者「药房已配药」处方里的药品（去掉剂量后缀，供用药计划展示）。 */
    fun dispensedDrugsFor(patientName: String): List<String> =
        _records
            .filter { it.patientName == patientName && it.status == "已配药" }
            .flatMap { it.drugs }
            .map { it.substringBefore(" ").trim() }
            .distinct()

    fun dispensedDrugsForUser(userId: Int): List<String> =
        _records
            .filter { it.patientUserId == userId && it.status == "已配药" }
            .flatMap { it.drugs }
            .map { it.substringBefore(" ").trim() }
            .distinct()
}