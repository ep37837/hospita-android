package com.rongchengyishu.his.data.model

/**
 * 在线咨询（后端真实接口，API-305）相关 DTO。
 * 字段名与后端 record 保持一致，由 Gson 直接映射。
 */
data class ConsultSessionDto(
    val id: Int = 0,
    val patientUserId: Int = 0,
    val patientName: String = "",
    val doctorUserId: Int = 0,
    val doctorName: String = "",
    val symptomSummary: String = "",
    val patientMessage: String = "",
    val doctorReply: String? = null,
    val status: String = "",
    val sessionState: String = "",
    val createdAt: String = "",
    val repliedAt: String? = null,
    val patientReadAt: String? = null,
    val doctorReadAt: String? = null,
) {
    val isOpen: Boolean get() = sessionState != "CLOSED" && status != "CLOSED"
}

data class ConsultSessionPageDto(
    val page: PageResultDto<ConsultSessionDto>? = null,
    val unreadCount: Long = 0,
)

data class ConsultItemDto(
    val id: Int = 0,
    val messageId: Int = 0,
    val senderRole: String = "",
    val content: String = "",
    val sentAt: String = "",
)

data class ConsultCreateDto(
    val patientUserId: Int,
    val doctorUserId: Int,
    val symptomSummary: String,
    val patientMessage: String,
)

data class ConsultItemSendDto(val content: String)

data class TicketDto(
    val ticket: String = "",
    val expiresInSeconds: Long = 0,
    val expiresAt: String = "",
)

/** 医生目录 /api/v1/doctors 的条目（DoctorSummary）。 */
data class DoctorOptionDto(
    val doctorId: String = "",
    val userId: Int = 0,
    val username: String = "",
    val realName: String = "",
    val deptName: String = "",
    val registLevel: String = "",
    val title: String = "",
    val registFee: Double = 0.0,
    val enabled: Boolean = true,
    val registrable: Boolean = true,
)