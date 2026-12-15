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
    @SerializedName("phoneNumber") val phoneNumber: String = "",
    @SerializedName("email") val email: String,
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
) {
    val roleLabel: String
        get() = when (roleCode.uppercase()) {
            "ADMIN" -> "管理员"
            "DOCTOR" -> "医生"
            "PHARMACIST" -> "药房"
            "PATIENT" -> "患者"
            else -> roleCode
        }

    fun toDto() = UserSummaryDto(id, username, loginCode, realName, roleCode, true, phoneNumber, email, doctorId)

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

data class ScheduleSlot(
    val id: String,
    val doctorId: String,
    val date: String,
    val period: String,
    val remaining: Int,
)

data class Appointment(
    val id: String,
    val doctorName: String,
    val doctorTitle: String,
    val departmentName: String,
    val date: String,
    val period: String,
    val status: String = "已预约",
    val fee: Int = 20,
    val queueNumber: String = "--",
)

data class QueueTicket(
    val number: String,
    val departmentName: String,
    val doctorName: String,
    val ahead: Int,
    val estimateMinutes: Int,
    val status: String,
)

data class MedicationPlan(
    val id: String,
    val name: String,
    val dosage: String,
    val timesPerDay: Int,
    val remark: String,
)

data class CheckInRecord(
    val planId: String,
    val date: String,
    val slot: Int,
    /** 打卡时刻 HH:mm；旧数据可能为空。 */
    val at: String? = null,
)

data class ConsultMessage(
    val id: String,
    val fromDoctor: Boolean,
    val text: String,
    val time: String,
)

data class StatsOverview(
    val todayRegistrations: Int,
    val todayVisits: Int,
    val pendingConsults: Int,
    val checkInRate: Int,
    val weeklyTrend: List<Int>,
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