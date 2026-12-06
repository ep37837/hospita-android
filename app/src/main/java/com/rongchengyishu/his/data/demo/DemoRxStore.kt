package com.rongchengyishu.his.data.demo

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** 演示用的处方流转记录：医生开方 → 药房配药 → 患者用药计划。 */
data class RxRecord(
    val id: String,
    val patientName: String,
    val gender: String,
    val age: Int,
    val symptom: String,
    val doctorName: String,
    val drugs: List<String>,
    val status: String, // 待配药 / 已配药
    val createdAt: String,
    val dispensedAt: String? = null,
)

/** 今日已完成出诊的记录。 */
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
 * 单进程内的处方流转演示仓库。
 * 医生端开方后写入，药房端据此配药；配药完成才会生成患者的用药计划（演示数据）。
 */
object DemoRxStore {
    private val _completedVisits = mutableStateListOf(
        TodayVisit("李建国", "男", 61, "头晕、血压偏高", "张三", "11:20", "高血压随访"),
        TodayVisit("孙丽", "女", 45, "反复胃痛、反酸", "张三", "10:48", "慢性胃炎"),
        TodayVisit("周涛", "男", 33, "咽痛、低热两天", "张三", "10:12", "急性咽炎"),
        TodayVisit("吴芳", "女", 27, "咳嗽、鼻塞一周", "张三", "09:40", "上呼吸道感染"),
        TodayVisit("郑浩", "男", 54, "血糖控制不佳复诊", "张三", "09:05", "2 型糖尿病随访"),
        TodayVisit("冯雪", "女", 38, "失眠、心慌两周", "张三", "08:26", "睡眠障碍"),
    )

    private val _records = mutableStateListOf(
        RxRecord(
            id = "RX-0998",
            patientName = "刘小明",
            gender = "男",
            age = 28,
            symptom = "发热咳嗽、皮疹瘙痒（历史处方）",
            doctorName = "张三",
            drugs = listOf(
                "阿莫西林胶囊 0.5g × 18 粒",
                "布洛芬缓释胶囊 0.3g × 12 粒",
                "氯雷他定片 10mg × 6 片",
            ),
            status = "已配药",
            createdAt = "2026-12-05 09:02",
            dispensedAt = "2026-12-05 09:12",
        ),
        RxRecord(
            id = "RX-1001",
            patientName = "刘敏",
            gender = "女",
            age = 34,
            symptom = "持续发热 3 天，伴咳嗽",
            doctorName = "张三",
            drugs = listOf("布洛芬缓释胶囊 0.3g × 12 粒", "阿莫西林胶囊 0.5g × 18 粒"),
            status = "待配药",
            createdAt = "2026-12-06 08:42",
        ),
        RxRecord(
            id = "RX-1002",
            patientName = "陈雨",
            gender = "女",
            age = 7,
            symptom = "手臂红疹、瘙痒",
            doctorName = "张三",
            drugs = listOf("氯雷他定片 10mg × 6 片"),
            status = "已配药",
            createdAt = "2026-12-06 08:15",
            dispensedAt = "2026-12-06 08:38",
        ),
    )

    val records: SnapshotStateList<RxRecord> get() = _records
    val completedVisits: SnapshotStateList<TodayVisit> get() = _completedVisits

    fun completeVisit(patientName: String, gender: String, age: Int, symptom: String, doctorName: String, diagnosis: String = "门诊接诊") {
        val now = LocalTime.now(ZoneId.of("Asia/Shanghai")).format(DateTimeFormatter.ofPattern("HH:mm"))
        _completedVisits.add(
            0,
            TodayVisit(patientName, gender, age, symptom, doctorName, now, diagnosis),
        )
    }

    fun prescribe(patientName: String, gender: String, age: Int, symptom: String, doctorName: String, drugs: List<String>) {
        val now = LocalDate.now().toString().takeLast(5) + " " + LocalTime.now(ZoneId.of("Asia/Shanghai")).format(DateTimeFormatter.ofPattern("HH:mm"))
        _records.add(
            0,
            RxRecord(
                id = "RX-" + (1003 + _records.size),
                patientName = patientName,
                gender = gender,
                age = age,
                symptom = symptom,
                doctorName = doctorName,
                drugs = drugs,
                status = "待配药",
                createdAt = now,
            ),
        )
    }

    fun dispense(id: String) {
        val index = _records.indexOfFirst { it.id == id }
        if (index >= 0 && _records[index].status == "待配药") {
            val now = LocalDate.now().toString().takeLast(5) + " " + LocalTime.now(ZoneId.of("Asia/Shanghai")).format(DateTimeFormatter.ofPattern("HH:mm"))
            _records[index] = _records[index].copy(status = "已配药", dispensedAt = now)
        }
    }

    fun hasDispensedPrescription(patientName: String): Boolean =
        _records.any { it.patientName == patientName && it.status == "已配药" }

    /** 该患者「药房已配药」处方里的药品（去掉剂量后缀，供用药计划展示）。 */
    fun dispensedDrugsFor(patientName: String): List<String> =
        _records
            .filter { it.patientName == patientName && it.status == "已配药" }
            .flatMap { it.drugs }
            .map { it.substringBefore(" ").trim() }
            .distinct()
}