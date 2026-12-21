package com.rongchengyishu.his.data.model

import com.google.gson.annotations.SerializedName

/**
 * 后端统一响应信封：`{ code, message, data, timestamp }`，成功码为 `0000`。
 */
data class ApiEnvelope<T>(
    @SerializedName("code") val code: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null,
    @SerializedName("timestamp") val timestamp: Long = 0L,
) {
    val isSuccess: Boolean get() = code == "0000"
}

/* ---------------- 扫码确认登录网页端 ---------------- */

/** POST /api/v1/auth/qr/scan 请求体：ticket 为二维码原文（rcqr://login?t=...），App 不拆分不校验内部字段。 */
data class QrScanRequestDto(
    @SerializedName("ticket") val ticket: String,
    @SerializedName("device") val device: String? = null,
)

/** POST /api/v1/auth/qr/confirm 请求体：approve=true 确认登录，false 取消。 */
data class QrConfirmRequestDto(
    @SerializedName("ticket") val ticket: String,
    @SerializedName("approve") val approve: Boolean,
)

/** 扫码 / 确认接口返回的票据状态：status（SCANNED / CONFIRMED / CANCELLED）、portal（patient / staff）、剩余有效期。 */
data class QrStatusDto(
    @SerializedName("status") val status: String? = null,
    @SerializedName("portal") val portal: String? = null,
    @SerializedName("expiresInSeconds") val expiresInSeconds: Int? = null,
)

/* ---------------- 登录 ---------------- */

data class LoginRequestDto(
    @SerializedName("loginId") val loginId: String,
    @SerializedName("password") val password: String = "",
    /** 登录入口：staff 员工（医生/药房/管理员），patient 患者（手机号）。 */
    @SerializedName("portal") val portal: String? = null,
    @SerializedName("method") val method: String = "PASSWORD",
    @SerializedName("deviceId") val deviceId: String? = null,
    @SerializedName("captchaId") val captchaId: String? = null,
    @SerializedName("captchaCode") val captchaCode: String? = null,
    /** 手机短信验证码登录（method = SMS_CODE 时必填）。 */
    @SerializedName("smsCode") val smsCode: String? = null,
    /** 邮箱验证码登录（method = EMAIL_CODE 时必填）。 */
    @SerializedName("emailCode") val emailCode: String? = null,
)

/**
 * 图形验证码（服务端在连续失败达阈值后强制校验）。
 * `imageBase64` 为 PNG 的 Base64 文本，不含答案。
 */
data class CaptchaDto(
    @SerializedName("captchaId") val captchaId: String? = null,
    @SerializedName("imageBase64") val imageBase64: String? = null,
    @SerializedName("imageType") val imageType: String? = null,
    @SerializedName("expiresInSeconds") val expiresInSeconds: Int? = null,
)

data class UserSummaryDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("username") val username: String? = null,
    @SerializedName("loginCode") val loginCode: String? = null,
    @SerializedName("realName") val realName: String? = null,
    @SerializedName("roleCode") val roleCode: String? = null,
    @SerializedName("enabled") val enabled: Boolean? = null,
    @SerializedName("phoneNumber") val phoneNumber: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("doctorId") val doctorId: String? = null,
)

/** 本人资料更新（姓名 / 手机号 / 邮箱）。 */
data class ProfileUpdateDto(
    @SerializedName("realName") val realName: String,
    @SerializedName("phoneNumber") val phoneNumber: String? = null,
    @SerializedName("email") val email: String? = null,
)

data class LoginResponseDto(
    @SerializedName("token") val token: String? = null,
    @SerializedName("refreshToken") val refreshToken: String? = null,
    @SerializedName("expiresInSeconds") val expiresInSeconds: Long? = null,
    @SerializedName("user") val user: UserSummaryDto? = null,
)

/** 修改密码：新密码需 8~64 位且同时包含字母与数字（与后端校验一致）。 */
data class ChangePasswordDto(
    @SerializedName("oldPassword") val oldPassword: String,
    @SerializedName("newPassword") val newPassword: String,
)

/* ---------------- 短信验证码 ---------------- */

data class SmsCodeSendRequestDto(
    @SerializedName("phoneNumber") val phoneNumber: String,
    /** 场景：LOGIN / REGISTER。 */
    @SerializedName("scene") val scene: String = "REGISTER",
)

data class EmailCodeSendRequestDto(
    @SerializedName("email") val email: String,
    /** 场景：LOGIN / REGISTER / RESET。 */
    @SerializedName("scene") val scene: String = "REGISTER",
)

data class ResetPasswordRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("emailCode") val emailCode: String,
    @SerializedName("newPassword") val newPassword: String,
)

data class EmailCodeSendResponseDto(
    @SerializedName("expiresInSeconds") val expiresInSeconds: Int = 0,
    @SerializedName("mock") val mock: Boolean = false,
    @SerializedName("hint") val hint: String? = null,
    /** 仅本机演示环境回显；公网请求为空。 */
    @SerializedName("devCode") val devCode: String? = null,
)

data class SmsCodeSendResponseDto(
    @SerializedName("expiresInSeconds") val expiresInSeconds: Int = 0,
    @SerializedName("mock") val mock: Boolean = false,
    @SerializedName("hint") val hint: String? = null,
    /** 仅本机演示环境回显；公网请求为空。 */
    @SerializedName("devCode") val devCode: String? = null,
)

/* ---------------- 患者注册 ---------------- */

data class PatientRegisterDto(
    @SerializedName("phoneNumber") val phoneNumber: String,
    @SerializedName("password") val password: String,
    @SerializedName("realName") val realName: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("birthdate") val birthdate: String,
    @SerializedName("age") val age: Int,
    @SerializedName("cardNumber") val cardNumber: String? = null,
    @SerializedName("homeAddress") val homeAddress: String,
    @SerializedName("smsCode") val smsCode: String? = null,
    @SerializedName("email") val email: String,
    @SerializedName("emailCode") val emailCode: String,
    @SerializedName("captchaId") val captchaId: String? = null,
    @SerializedName("captchaCode") val captchaCode: String? = null,
)

data class PatientRegisterResponseDto(
    @SerializedName("token") val token: String? = null,
    @SerializedName("user") val user: UserSummaryDto? = null,
    @SerializedName("cardNumber") val cardNumber: String? = null,
)

/* ---------------- 管理员开通职工账号 ---------------- */

data class StaffCreateDto(
    @SerializedName("realName") val realName: String,
    @SerializedName("phoneNumber") val phoneNumber: String,
    @SerializedName("password") val password: String,
    @SerializedName("roleCode") val roleCode: String,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("registLevel") val registLevel: String? = null,
)

data class PageResultDto<T>(
    @SerializedName("list") val list: List<T>? = null,
    @SerializedName("total") val total: Long = 0,
    @SerializedName("page") val page: Int = 1,
    @SerializedName("size") val size: Int = 20,
)

/* ---------------- 智能分诊 ---------------- */

data class AdviceRequestDto(
    @SerializedName("patientName") val patientName: String? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("age") val age: String? = null,
    @SerializedName("symptomSummary") val symptomSummary: String,
)

data class AiResponseDto(
    @SerializedName("rawContent") val rawContent: String? = null,
    @SerializedName("primary") val primary: String? = null,
    @SerializedName("secondary") val secondary: String? = null,
    @SerializedName("tertiary") val tertiary: String? = null,
    @SerializedName("risk") val risk: String? = null,
    @SerializedName("source") val source: String? = null,
    @SerializedName("code") val code: String? = null,
    @SerializedName("confidence") val confidence: Double? = null,
    @SerializedName("top3") val top3: List<Map<String, Any?>>? = null,
)

/* ---------------- 小蓉助手（后端 DeepSeek 对话） ---------------- */

data class XiaorongChatRequestDto(
    @SerializedName("message") val message: String,
)

data class XiaorongChatResponseDto(
    @SerializedName("reply") val reply: String? = null,
)

/* ---------------- 领域模型（App 内部使用） ---------------- */

data class User(
    val id: Int = 0,
    val username: String = "",
    val loginCode: String = "",
    val realName: String = "",
    val roleCode: String = "PATIENT",
    val phoneNumber: String? = null,
    val email: String? = null,
    val doctorId: String? = null,
    val enabled: Boolean = true,
) {
    val roleLabel: String
        get() = when (roleCode.uppercase()) {
            "ADMIN" -> "管理员"
            "DOCTOR" -> "医生"
            "PHARMACIST" -> "药房"
            "PATIENT" -> "患者"
            else -> roleCode
        }

    fun toDto() = UserSummaryDto(id, username, loginCode, realName, roleCode, enabled, phoneNumber, email, doctorId)

    companion object {
        fun from(dto: UserSummaryDto) = User(
            id = dto.id ?: 0,
            username = dto.username.orEmpty(),
            loginCode = dto.loginCode.orEmpty(),
            realName = dto.realName.orEmpty(),
            roleCode = dto.roleCode ?: "PATIENT",
            phoneNumber = dto.phoneNumber,
            email = dto.email,
            doctorId = dto.doctorId,
            enabled = dto.enabled ?: true,
        )
    }
}

data class Session(
    val token: String,
    val user: User,
    val demo: Boolean = false,
)

data class Department(
    val code: String,
    val name: String,
    val description: String,
    val emoji: String,
)

data class Doctor(
    val id: String,
    val name: String,
    val title: String,
    val departmentCode: String,
    val intro: String,
    val rating: Float = 4.8f,
    val fee: Int = 20,
)

/**
 * 单个 30 分钟号源格，与后端 SlotWindows 规则对齐：
 * 08:00–11:30 为上午、13:30–17:00 为下午，共 16 格，12:00–13:30 午休不开放。
 */
data class SlotCell(
    val scheduleId: Int?,
    /** 号源格起始时刻，HH:mm */
    val time: String,
    /** 展示区间，如 08:00-08:30 */
    val label: String,
    val remaining: Int,
    val available: Boolean,
    /** 格子的具体处境：可约 / 已约满 / 已过时间 / 当天没排班。 */
    val state: SlotState = if (available) SlotState.AVAILABLE else SlotState.FULL,
) {
    val period: String get() = if (time < "12:00") "上午" else "下午"
}

/** 号源格状态，供挂号页区分「没排班」「已过时间」和「号被约满」三种置灰原因。 */
enum class SlotState {
    /** 可预约 */
    AVAILABLE,

    /** 有排班但余号为 0 */
    FULL,

    /** 当天该时段已经过去，不允许再挂 */
    PAST,

    /** 当天该格没有排班记录 */
    NOT_SCHEDULED,
}

/** 某医生某天的完整号源日历，包含暂未开放的置灰格。 */
data class DaySlots(
    /** 就诊日期，yyyy-MM-dd */
    val date: String,
    val slots: List<SlotCell>,
) {
    val morning: List<SlotCell> get() = slots.filter { it.time < "12:00" }
    val afternoon: List<SlotCell> get() = slots.filter { it.time >= "12:00" }
}

data class Appointment(
    val id: String,
    /** 本地演示/离线缓存；真实模式下不展示写死预约。 */
    val demo: Boolean = false,
    val doctorName: String,
    val doctorTitle: String,
    val departmentName: String,
    val date: String,
    val period: String,
    /** 待就诊 / 已完成 / 已取消 / 已过期；本地旧数据可能仍是「已预约」。 */
    val status: String = "待就诊",
    val fee: Int = 20,
    val queueNumber: String = "--",
    // ---- 以下字段来自后端「我的预约」接口；本地演示/离线数据保持默认 ----
    /** 诊室，如「门诊二层 A 区 1 号诊室」。 */
    val room: String = "",
    val patientName: String = "",
    val self: Boolean = true,
    /** 就诊时刻 HH:mm（排班 30 分钟格的起点），旧数据为空。 */
    val slotTime: String = "",
    /** 取消费用退回金额（已取消时有效）。 */
    val refund: Int = 0,
    /** 取消时间 MM-dd HH:mm（已取消时有效）。 */
    val cancelTime: String = "",
    val reportCount: Int = 0,
    val prescriptionCount: Int = 0,
    /** 当天是否已自助签到（后端 check_in_at 非空）。 */
    val checkedIn: Boolean = false,
)

/** 是否为待就诊（兼容旧本地数据里的「已预约」文案）。 */
val Appointment.isWaiting: Boolean get() = status == "待就诊" || status == "已预约"

/** GET /api/v1/registrations/mine/appointments 的单条返回。 */
data class MyAppointmentDto(
    @SerializedName("registId") val registId: Int? = null,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("doctorName") val doctorName: String? = null,
    @SerializedName("doctorTitle") val doctorTitle: String? = null,
    @SerializedName("doctorId") val doctorId: String? = null,
    @SerializedName("registDate") val registDate: String? = null,
    @SerializedName("periodLabel") val periodLabel: String? = null,
    @SerializedName("slotTime") val slotTime: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("statusLabel") val statusLabel: String? = null,
    @SerializedName("queueLabel") val queueLabel: String? = null,
    @SerializedName("room") val room: String? = null,
    @SerializedName("patientName") val patientName: String? = null,
    @SerializedName("self") val self: Boolean? = null,
    @SerializedName("fee") val fee: Double? = null,
    @SerializedName("cancelTime") val cancelTime: String? = null,
    @SerializedName("refundAmount") val refundAmount: Double? = null,
    @SerializedName("reportCount") val reportCount: Int? = null,
    @SerializedName("prescriptionCount") val prescriptionCount: Int? = null,
    @SerializedName("checkedIn") val checkedIn: Boolean? = null,
)

fun MyAppointmentDto.toAppointment(): Appointment = Appointment(
    id = (registId ?: 0).toString(),
    doctorName = doctorName.orEmpty(),
    doctorTitle = doctorTitle.orEmpty(),
    departmentName = deptName.orEmpty(),
    date = registDate.orEmpty(),
    period = listOf(periodLabel.orEmpty(), slotTime.orEmpty())
        .filter { it.isNotBlank() }
        .joinToString(" "),
    status = statusLabel?.takeIf { it.isNotBlank() } ?: "待就诊",
    fee = (fee ?: 0.0).toInt(),
    queueNumber = queueLabel?.takeIf { it.isNotBlank() } ?: "--",
    room = room.orEmpty(),
    patientName = patientName.orEmpty(),
    self = self ?: true,
    slotTime = slotTime.orEmpty(),
    refund = (refundAmount ?: 0.0).toInt(),
    cancelTime = cancelTime.orEmpty(),
    reportCount = reportCount ?: 0,
    prescriptionCount = prescriptionCount ?: 0,
    checkedIn = checkedIn ?: false,
)

/** POST /api/v1/registrations 请求体（在线挂号）。 */
data class RegistrationCreateDto(
    @SerializedName("realname") val realname: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("birthdate") val birthdate: String,
    @SerializedName("age") val age: Int,
    @SerializedName("cardNumber") val cardNumber: String,
    @SerializedName("homeAddress") val homeAddress: String,
    @SerializedName("deptName") val deptName: String,
    @SerializedName("doctorId") val doctorId: String,
    @SerializedName("registLevel") val registLevel: String,
    @SerializedName("isBook") val isBook: String,
    @SerializedName("registDate") val registDate: String,
    @SerializedName("scheduleId") val scheduleId: Int?,
)

/** POST /api/v1/registrations 返回的挂号摘要（只取移动端需要的字段）。 */
data class RegistrationCreatedDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("doctorName") val doctorName: String? = null,
    @SerializedName("doctorTitle") val doctorTitle: String? = null,
    @SerializedName("registDate") val registDate: String? = null,
    @SerializedName("registfee") val registfee: Double? = null,
    @SerializedName("queueLabel") val queueLabel: String? = null,
)

/** 候诊叫号「排队进度」节点：已过号 / 叫号中 / 我的号码。 */
data class QueueNode(
    val label: String,
    /** 后端 QueueStatus 原始状态码：PASSED / CALLED / WAITING / SERVED。 */
    val status: String,
    /** 节点下方短说明：已过号 / 叫号中 / 还有 5 位。 */
    val caption: String,
    val mine: Boolean = false,
)

data class QueueTicket(
    val number: String,
    val departmentName: String,
    val doctorName: String,
    val ahead: Int,
    val estimateMinutes: Int,
    val status: String,
    /** 是否为当前进行中的候诊号；已就诊 / 已过号 / 已取消为 false。 */
    val active: Boolean = true,
    /** 本地演示候诊数据；真实模式下即使请求失败也不允许展示写死号码。 */
    val demo: Boolean = false,
    /** 当前叫号（如 A-0186），无人叫号时为空。 */
    val currentCalled: String? = null,
    /** 预计进入诊室时刻 HH:mm。 */
    val estimatedAt: String = "--:--",
    val doctorTitle: String = "",
    val room: String = "",
    /** 就诊时段，如 09:30-10:00。 */
    val period: String = "",
    val patientName: String = "",
    val cardNumber: String = "",
    /** 排队进度节点：最近已过号 → 叫号中 → 我的号码。 */
    val nodes: List<QueueNode> = emptyList(),
)

/** GET /api/v1/visits/mine/detail 的排队节点。 */
data class QueueNodeDto(
    @SerializedName("queueLabel") val queueLabel: String? = null,
    @SerializedName("queueNo") val queueNo: Int? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("statusLabel") val statusLabel: String? = null,
    @SerializedName("mine") val mine: Boolean? = null,
    @SerializedName("caption") val caption: String? = null,
)

/** GET /api/v1/visits/mine/detail 的响应体（候诊叫号详情）。 */
data class QueueDetailDto(
    @SerializedName("registId") val registId: Int? = null,
    @SerializedName("doctorId") val doctorId: String? = null,
    @SerializedName("doctorName") val doctorName: String? = null,
    @SerializedName("doctorTitle") val doctorTitle: String? = null,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("myNumber") val myNumber: String? = null,
    @SerializedName("myStatus") val myStatus: String? = null,
    @SerializedName("myStatusLabel") val myStatusLabel: String? = null,
    @SerializedName("aheadCount") val aheadCount: Int? = null,
    @SerializedName("estimatedAt") val estimatedAt: String? = null,
    @SerializedName("estimatedMinutes") val estimatedMinutes: Int? = null,
    @SerializedName("currentCalledLabel") val currentCalledLabel: String? = null,
    @SerializedName("room") val room: String? = null,
    @SerializedName("periodLabel") val periodLabel: String? = null,
    @SerializedName("patientName") val patientName: String? = null,
    @SerializedName("cardNumber") val cardNumber: String? = null,
    @SerializedName("nodes") val nodes: List<QueueNodeDto>? = null,
)

data class MedicationPlan(
    val id: String,
    val name: String,
    val dosage: String,
    val timesPerDay: Int,
    val remark: String,
    /**
     * 今日应服次数：当天新开出的处方只算开方时刻之后的剂次（与服务端依从性口径一致），
     * 次日恢复为 [timesPerDay]。
     */
    val todaySlots: Int = timesPerDay,
)

data class CheckInRecord(
    val planId: String,
    val date: String,
    val slot: Int,
    /** 打卡时刻 HH:mm；旧数据可能为空。 */
    val at: String? = null,
)

/** GET /api/v1/medication-plans/mine 的用药计划摘要。 */
data class MedicationPlanDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("medicationName") val medicationName: String? = null,
    @SerializedName("dosage") val dosage: String? = null,
    @SerializedName("quantity") val quantity: Int? = null,
    @SerializedName("frequencyCode") val frequencyCode: String? = null,
    @SerializedName("frequencyLabel") val frequencyLabel: String? = null,
    @SerializedName("frequencyPerDay") val frequencyPerDay: Int? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("instructions") val instructions: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("statusLabel") val statusLabel: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("nextReminderAt") val nextReminderAt: String? = null,
    @SerializedName("lastCheckedInAt") val lastCheckedInAt: String? = null,
)

/** 今日某一剂次的状态：TAKEN 已服 / MISSED 漏服 / PENDING 待服。 */
data class MedicationDoseDto(
    @SerializedName("planId") val planId: Int? = null,
    @SerializedName("medicationName") val medicationName: String? = null,
    @SerializedName("dosage") val dosage: String? = null,
    @SerializedName("instructions") val instructions: String? = null,
    @SerializedName("time") val time: String? = null,
    @SerializedName("status") val status: String? = null,
)

data class MedicationTodayDto(
    @SerializedName("date") val date: String? = null,
    @SerializedName("expected") val expected: Int? = null,
    @SerializedName("taken") val taken: Int? = null,
    @SerializedName("nextTime") val nextTime: String? = null,
    @SerializedName("nextPlanId") val nextPlanId: Int? = null,
    @SerializedName("nextMedicationName") val nextMedicationName: String? = null,
    @SerializedName("nextDosage") val nextDosage: String? = null,
)

/** GET /api/v1/medication-plans/mine/adherence 的返回（这里只取今日剂量格）。 */
data class MedicationAdherenceDto(
    @SerializedName("today") val today: MedicationTodayDto? = null,
    @SerializedName("doses") val doses: List<MedicationDoseDto>? = null,
)

/** PUT /api/v1/medication-plans/{id}/check-in 返回的打卡流水。 */
data class MedicationCheckInDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("planId") val planId: Int? = null,
    @SerializedName("status") val status: String? = null,
)

data class ConsultMessage(
    val id: String,
    val fromDoctor: Boolean,
    val text: String,
    val time: String,
    /** 本地演示问诊种子；真实模式下不展示内置聊天记录。 */
    val demo: Boolean = false,
)

data class StatsOverview(
    val todayRegistrations: Int,
    val todayVisits: Int,
    val pendingConsults: Int,
    val checkInRate: Int,
    val weeklyTrend: List<Int>,
    /** 本地演示概览；真实模式下不展示写死统计。 */
    val demo: Boolean = false,
)

data class TriageResult(
    val departmentCode: String,
    val departmentName: String,
    val confidence: Double,
    val source: String,
    val advice: String,
    val alternatives: List<Pair<String, Double>> = emptyList(),
)

data class AppConfig(
    val baseUrl: String,
    val demoMode: Boolean,
)

/** 号源格（后端 SlotSummary）。字段全部可空，便于后端演进时前端不崩。 */
data class SlotCellDto(
    val scheduleId: Int? = null,
    val slotTime: String? = null,
    val slotLabel: String? = null,
    val capacity: Int? = null,
    val bookedCount: Int? = null,
    val remaining: Int? = null,
    val enabled: Boolean? = null,
    val available: Boolean? = null,
)

/** 某医生某天号源日历（后端 DaySlotsResponse）。 */
data class DaySlotsDto(
    val doctorId: String? = null,
    val doctorName: String? = null,
    val deptName: String? = null,
    val workDate: String? = null,
    val slotCount: Int? = null,
    val totalCapacity: Int? = null,
    val totalBooked: Int? = null,
    val totalRemaining: Int? = null,
    val slots: List<SlotCellDto>? = null,
)

/* ---------------- 患者中心：就诊人 / 档案 / 报告 / 费用 ---------------- */

/** 家庭成员（就诊人）档案：挂号时可选择为家人代挂号。 */
data class FamilyMember(
    val id: String = "",
    val name: String = "",
    val relation: String = "本人",
    val gender: String = "男",
    val age: Int = 0,
    val idCard: String = "",
    val phone: String = "",
    val insurance: String = "城镇职工医保",
)

/** 检查检验报告：列表 + 明细。 */
data class MedicalReport(
    val id: String = "",
    val title: String = "",
    val category: String = "检验",
    val department: String = "",
    val doctorName: String = "",
    val date: String = "",
    val status: String = "已出报告",
    val summary: String = "",
    val items: List<String> = emptyList(),
)

/** 费用与发票记录。 */
data class BillRecord(
    val id: String = "",
    val title: String = "",
    val category: String = "挂号费",
    val amount: Double = 0.0,
    val status: String = "已缴费",
    val date: String = "",
    val invoiceNo: String = "",
)

/** 患者可编辑的档案字段（本地持久化覆盖后端只读字段）。 */
data class PatientProfile(
    val nickname: String = "",
    val phone: String = "",
    val email: String = "",
    val realName: String = "",
    val cardNo: String = "",
    val insurance: String = "城镇职工医保",
    val avatarKey: String = "default",
)

/** 意见反馈。 */
data class FeedbackItem(
    val id: String = "",
    val content: String = "",
    val contact: String = "",
    val time: String = "",
    val status: String = "已收到",
)

/** 消息通知开关。 */
data class NotificationSettings(
    val medication: Boolean = true,
    val consult: Boolean = true,
    val system: Boolean = true,
)
/* ---------------- 医生工作台（真实接口） ---------------- */

/** GET /api/v1/registrations 的挂号摘要（医生端列表）。 */
data class DoctorRegDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("patientUserId") val patientUserId: Int? = null,
    @SerializedName("realname") val realname: String = "",
    @SerializedName("gender") val gender: String = "",
    @SerializedName("age") val age: Int? = null,
    @SerializedName("cardNumber") val cardNumber: String = "",
    @SerializedName("deptName") val deptName: String = "",
    @SerializedName("doctorName") val doctorName: String = "",
    @SerializedName("doctorId") val doctorId: String = "",
    @SerializedName("registDate") val registDate: String = "",
    @SerializedName("slotTime") val slotTime: String? = null,
    @SerializedName("visitState") val visitState: Int = 1,
    @SerializedName("visitStateLabel") val visitStateLabel: String = "",
    @SerializedName("diagnosis") val diagnosis: String? = null,
    @SerializedName("registfee") val registfee: Double? = null,
    @SerializedName("checkInAt") val checkInAt: String? = null,
    @SerializedName("queueNo") val queueNo: Int? = null,
    @SerializedName("queueLabel") val queueLabel: String? = null,
)

/** 药品库存（GET /api/v1/medications/inventory）。 */
data class InventoryDrugDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("medicationName") val medicationName: String = "",
    @SerializedName("specification") val specification: String = "",
    @SerializedName("unit") val unit: String = "",
    @SerializedName("unitPrice") val unitPrice: Double = 0.0,
    @SerializedName("stockQuantity") val stockQuantity: Int = 0,
    @SerializedName("lowStock") val lowStock: Boolean = false,
    @SerializedName("usageNotes") val usageNotes: String = "",
)

/** 处方明细（写入 diagnosis / prescription）。 */
data class MedicationItemDto(
    @SerializedName("medicationInventoryId") val medicationInventoryId: Int? = null,
    @SerializedName("medicationName") val medicationName: String,
    @SerializedName("dosage") val dosage: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("frequencyCode") val frequencyCode: String,
    @SerializedName("frequencyLabel") val frequencyLabel: String,
    @SerializedName("frequencyPerDay") val frequencyPerDay: Int,
    @SerializedName("instructions") val instructions: String? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("unitPrice") val unitPrice: Double? = null,
)

data class DiagnosisSaveDto(
    @SerializedName("diagnosis") val diagnosis: String,
    @SerializedName("chiefComplaint") val chiefComplaint: String? = null,
    @SerializedName("medicationItems") val medicationItems: List<MedicationItemDto> = emptyList(),
    @SerializedName("drugPrice") val drugPrice: Double = 0.0,
    @SerializedName("purchaseType") val purchaseType: Int = 0,
)

data class PrescriptionSaveDto(
    @SerializedName("medicationItems") val medicationItems: List<MedicationItemDto>,
)

data class ConflictWarningDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("leftMedicationName") val leftMedicationName: String = "",
    @SerializedName("rightMedicationName") val rightMedicationName: String = "",
    @SerializedName("severity") val severity: String = "",
    @SerializedName("guidance") val guidance: String = "",
)

/** 患者病历聚合（GET /api/v1/patients/{id}/medical-record）。 */
data class MedicalRecordDto(
    @SerializedName("patient") val patient: MedPatientBriefDto? = null,
    @SerializedName("visits") val visits: List<MedVisitDto>? = null,
    @SerializedName("total") val total: Long = 0,
)

data class MedPatientBriefDto(
    @SerializedName("userId") val userId: Int? = null,
    @SerializedName("name") val name: String = "",
    @SerializedName("gender") val gender: String = "",
    @SerializedName("age") val age: Int? = null,
    @SerializedName("allergyHistory") val allergyHistory: String = "",
)

data class MedVisitDto(
    @SerializedName("registId") val registId: Int? = null,
    @SerializedName("visitDate") val visitDate: String = "",
    @SerializedName("deptName") val deptName: String = "",
    @SerializedName("doctorName") val doctorName: String = "",
    @SerializedName("doctorTitle") val doctorTitle: String? = null,
    @SerializedName("visitStateLabel") val visitStateLabel: String = "",
    @SerializedName("chiefComplaint") val chiefComplaint: String = "",
    @SerializedName("diagnoses") val diagnoses: List<DiagnosisLineDto>? = null,
    @SerializedName("diagnosis") val diagnosis: String = "",
    @SerializedName("prescription") val prescription: String = "",
)

data class DiagnosisLineDto(
    @SerializedName("icdCode") val icdCode: String? = null,
    @SerializedName("diagnosisName") val diagnosisName: String = "",
    @SerializedName("primary") val primary: Boolean = false,
)

/** 医生排班（GET /api/v1/schedules）。 */
data class ScheduleRowDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("doctorId") val doctorId: String = "",
    @SerializedName("workDate") val workDate: String = "",
    @SerializedName("periodLabel") val periodLabel: String = "",
    @SerializedName("slotLabel") val slotLabel: String = "",
    @SerializedName("capacity") val capacity: Int = 0,
    @SerializedName("bookedCount") val bookedCount: Int = 0,
    @SerializedName("remaining") val remaining: Int = 0,
    @SerializedName("enabled") val enabled: Boolean = true,
)

/** AI 用药建议（POST /api/v1/ai/doctor-medication-advice）。 */
data class DoctorAiRequestDto(
    @SerializedName("patientName") val patientName: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("age") val age: String,
    @SerializedName("currentDiagnosis") val currentDiagnosis: String,
    @SerializedName("symptomSummary") val symptomSummary: String,
)

data class DoctorAiResponseDto(
    @SerializedName("primary") val primary: String? = null,
    @SerializedName("secondary") val secondary: String? = null,
    @SerializedName("tertiary") val tertiary: String? = null,
    @SerializedName("rawContent") val rawContent: String? = null,
    @SerializedName("source") val source: String? = null,
)
