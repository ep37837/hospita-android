package com.rongchengyishu.his.data.demo

import com.rongchengyishu.his.data.model.ConsultMessage
import com.rongchengyishu.his.data.model.Department
import com.rongchengyishu.his.data.model.Doctor
import com.rongchengyishu.his.data.model.MedicationPlan
import com.rongchengyishu.his.data.model.DaySlots
import com.rongchengyishu.his.data.model.SlotCell
import com.rongchengyishu.his.data.model.SlotState
import com.rongchengyishu.his.data.model.StatsOverview
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs

/**
 * 离线演示数据：与后端 demo-data.sql 的科室 / 医生口径保持一致，
 * 用于未启动 Spring Boot 后端时也能完整走通「挂号 → 候诊 → 用药 → 咨询」主线。
 */
object DemoData {

    val departments = listOf(
        Department("internal_medicine", "内科", "感冒发热、咳嗽、消化不适等常见内科问题", "🫁"),
        Department("surgery", "外科", "外伤处理、术后随访、普外科常见问题", "🩹"),
        Department("pediatrics", "儿科", "0-14 岁儿童发热、咳嗽、腹泻等", "🧸"),
        Department("dermatology", "皮肤科", "皮疹、瘙痒、痤疮、湿疹等皮肤问题", "🧴"),
        Department("ent", "耳鼻喉科", "咽痛、耳鸣、鼻塞、中耳炎等", "👂"),
        Department("gynecology", "妇科", "月经不调、妇科炎症、孕期咨询", "🌸"),
        Department("orthopedics", "骨科", "关节疼痛、腰腿痛、骨折复查", "🦴"),
        Department("andrology", "男科", "男性泌尿与生殖健康咨询", "💠"),
        Department("psychology", "精神心理科", "焦虑、失眠、情绪低落等心理支持", "🧠"),
        Department("general", "全科门诊", "症状不典型、暂不确定科室时的首诊入口", "🩺"),
    )

    val doctors = listOf(
        Doctor("K001", "张三", "主任医师", "internal_medicine", "从事内科临床工作 20 年，擅长呼吸与消化系统疾病。", 4.9f, 30),
        Doctor("K002", "李四", "副主任医师", "internal_medicine", "专注高血压、糖尿病等慢病管理。", 4.7f, 20),
        Doctor("K003", "王五", "主治医师", "surgery", "普外科常见病与急诊创伤处理。", 4.6f, 20),
        Doctor("K004", "赵六", "主任医师", "pediatrics", "儿科呼吸道感染与儿童保健。", 4.9f, 25),
        Doctor("K005", "刘七", "主治医师", "pediatrics", "新生儿黄疸、婴幼儿腹泻诊疗。", 4.8f, 25),
        Doctor("K006", "陈静", "副主任医师", "dermatology", "湿疹、荨麻疹、痤疮规范化治疗。", 4.8f, 20),
        Doctor("K007", "周敏", "主治医师", "ent", "慢性咽炎、过敏性鼻炎、分泌性中耳炎。", 4.6f, 20),
        Doctor("K008", "吴岚", "副主任医师", "gynecology", "妇科炎症、月经失调与孕期保健。", 4.8f, 25),
        Doctor("K009", "郑康", "主治医师", "orthopedics", "颈肩腰腿痛与运动损伤康复。", 4.5f, 20),
        Doctor("K010", "孙浩", "主治医师", "andrology", "男性泌尿系统常见疾病。", 4.4f, 20),
        Doctor("K011", "何欣", "心理治疗师", "psychology", "认知行为治疗，擅长焦虑与睡眠障碍。", 4.9f, 40),
        Doctor("K012", "罗平", "全科医师", "general", "常见病首诊、健康咨询与转诊建议。", 4.6f, 15),
    )

    val medicationPlans = listOf(
        MedicationPlan("M001", "阿莫西林胶囊", "0.5g / 次，每日 3 次", 3, "饭后服用，疗程 5 天，勿自行停药"),
        MedicationPlan("M002", "布洛芬缓释胶囊", "0.3g / 次，每日 2 次", 2, "体温 ≥ 38.5℃ 时加服，两次间隔 ≥ 6 小时"),
        MedicationPlan("M003", "氯雷他定片", "10mg / 次，每日 1 次", 1, "睡前服用，服药期间避免驾驶"),
    )

    val consultSeed = listOf(
        ConsultMessage("C1", false, "医生您好，我这两天咳嗽有点加重，需要调整用药吗？", "09:12"),
        ConsultMessage("C2", true, "先按原方案继续服用阿莫西林，多饮温水；若出现气促或持续高热请及时到院复诊。", "09:26"),
        ConsultMessage("C3", false, "好的，谢谢医生！", "09:28"),
    )

    val stats = StatsOverview(
        todayRegistrations = 128,
        todayVisits = 96,
        pendingConsults = 7,
        checkInRate = 82,
        weeklyTrend = listOf(92, 108, 101, 128, 117, 134, 128),
    )

    /** 演示登录口令：仅在用户显式开启演示模式时校验，不得写入网络请求日志。 */
    const val DEMO_PASSWORD = "123456"

    /** 演示账号（与 demo-data.sql 一致，口令统一为 [DEMO_PASSWORD]）。 */
    val demoAccounts = listOf(
        Triple("A001", "admin", "ADMIN") to "系统管理员",
        Triple("K001", "doctor_zhang", "DOCTOR") to "张三",
        Triple("Y001", "pharmacy_zhou", "PHARMACIST") to "周建华",
        Triple("H001", "patient_liu", "PATIENT") to "刘洋",
    )

    /**
     * 号源格规则与后端 SlotWindows 一致：08:00–17:30 每 30 分钟一格，跳过 12:00–13:30 午休，
     * 共 16 格（上午 8 格、下午 8 格）。
     */
    private val slotTimes: List<String> = run {
        val times = mutableListOf<String>()
        var minutes = 8 * 60
        while (minutes < 17 * 60 + 30) {
            if (minutes < 12 * 60 || minutes >= 13 * 60 + 30) {
                times += String.format("%02d:%02d", minutes / 60, minutes % 60)
            }
            minutes += 30
        }
        times.toList()
    }

    /** 离线兜底：为医生某天生成 16 个 30 分钟号源格（稳定可复现）。 */
    fun daySlots(doctorId: String, date: String): DaySlots {
        val day = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now())
        val today = LocalDate.now()
        val now = LocalTime.now()
        val slots = slotTimes.mapIndexed { index, time ->
            val seed = abs(doctorId.hashCode() * 31 + day.dayOfYear * 7 + index * 13) % 5
            val remaining = if (seed >= 3) 2 else seed
            val past = day.isBefore(today) ||
                (day == today && !LocalTime.parse(time).isAfter(now))
            SlotCell(
                scheduleId = 10_000 + day.dayOfYear * 100 + index,
                time = time,
                label = "$time-" + LocalTime.parse(time).plusMinutes(30),
                remaining = remaining,
                available = remaining > 0 && !past,
                state = when {
                    past -> SlotState.PAST
                    remaining > 0 -> SlotState.AVAILABLE
                    else -> SlotState.FULL
                },
            )
        }
        return DaySlots(date = day.toString(), slots = slots)
    }
}