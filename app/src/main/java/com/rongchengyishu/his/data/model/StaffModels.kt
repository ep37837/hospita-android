package com.rongchengyishu.his.data.model

import com.google.gson.annotations.SerializedName

/* ---------------- 员工端（药房 / 管理员）DTO ---------------- */

/** 药房工作台指标：GET /api/v1/stats/pharmacy。 */
data class PharmacyStatsDto(
    @SerializedName("pendingDispense") val pendingDispense: Long = 0,
    @SerializedName("dispensedToday") val dispensedToday: Long = 0,
    @SerializedName("dispensedThisMonth") val dispensedThisMonth: Long = 0,
    @SerializedName("lowStockCount") val lowStockCount: Long = 0,
    @SerializedName("lowStock") val lowStock: List<LowStockItemDto>? = null,
    @SerializedName("prescriptionItemCount") val prescriptionItemCount: Long = 0,
    @SerializedName("drugRevenue") val drugRevenue: Double = 0.0,
)

data class LowStockItemDto(
    @SerializedName("inventoryId") val inventoryId: Int = 0,
    @SerializedName("medicationName") val medicationName: String = "",
    @SerializedName("specification") val specification: String? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("stockQuantity") val stockQuantity: Int = 0,
    @SerializedName("safeStock") val safeStock: Int = 0,
)

/** 药品库存条目：GET /api/v1/medications/inventory。 */
data class InventoryItemDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("medicationCode") val medicationCode: String? = null,
    @SerializedName("medicationName") val medicationName: String = "",
    @SerializedName("specification") val specification: String? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("unitPrice") val unitPrice: Double? = null,
    @SerializedName("stockQuantity") val stockQuantity: Int = 0,
    @SerializedName("safeStock") val safeStock: Int = 0,
    @SerializedName("lowStock") val lowStock: Boolean = false,
    @SerializedName("usageNotes") val usageNotes: String? = null,
)

data class InventoryAdjustRequestDto(
    @SerializedName("medicationInventoryId") val medicationInventoryId: Long,
    @SerializedName("deltaQuantity") val deltaQuantity: Int,
    /** INBOUND 入库 / ADJUST 盘点 / RETURN 退库。 */
    @SerializedName("adjustType") val adjustType: String,
    @SerializedName("reason") val reason: String? = null,
)

data class InventoryAdjustResultDto(
    @SerializedName("inventory") val inventory: InventoryItemDto? = null,
    @SerializedName("delta") val delta: Int = 0,
    @SerializedName("adjustType") val adjustType: String? = null,
    @SerializedName("operator") val operator: String? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("adjustedAt") val adjustedAt: String? = null,
)

/** 药品字典维护入参：PUT /api/v1/medications/inventory/{id}。 */
data class MedicationCatalogUpdateDto(
    @SerializedName("medicationName") val medicationName: String,
    @SerializedName("specification") val specification: String? = null,
    @SerializedName("unitPrice") val unitPrice: Double,
    @SerializedName("safeStock") val safeStock: Int,
)

/** 用药冲突字典：GET /api/v1/medications/conflicts。 */
data class MedicationConflictDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("leftMedicationName") val leftMedicationName: String? = null,
    @SerializedName("rightMedicationName") val rightMedicationName: String? = null,
    @SerializedName("severity") val severity: String? = null,
    @SerializedName("guidance") val guidance: String? = null,
)

/** 挂号 / 就诊记录摘要（药房发药列表、医生的处方列表都复用）：GET /api/v1/registrations。 */
data class RegistrationRecordDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("patientUserId") val patientUserId: Int? = null,
    @SerializedName("realname") val realname: String? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("cardNumber") val cardNumber: String? = null,
    @SerializedName("birthdate") val birthdate: String? = null,
    @SerializedName("age") val age: Int? = null,
    @SerializedName("homeAddress") val homeAddress: String? = null,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("doctorName") val doctorName: String? = null,
    @SerializedName("doctorId") val doctorId: String? = null,
    @SerializedName("registLevel") val registLevel: String? = null,
    @SerializedName("registfee") val registfee: Double? = null,
    @SerializedName("registDate") val registDate: String? = null,
    @SerializedName("diagnosis") val diagnosis: String? = null,
    @SerializedName("prescription") val prescription: String? = null,
    @SerializedName("drugPrice") val drugPrice: Double? = null,
    @SerializedName("visitState") val visitState: Int? = null,
    @SerializedName("visitStateLabel") val visitStateLabel: String? = null,
    @SerializedName("dispensedByCode") val dispensedByCode: String? = null,
    @SerializedName("dispensedByName") val dispensedByName: String? = null,
    @SerializedName("dispensedAt") val dispensedAt: String? = null,
    @SerializedName("slotTime") val slotTime: String? = null,
    @SerializedName("visitTime") val visitTime: String? = null,
    @SerializedName("queueNo") val queueNo: Int? = null,
    @SerializedName("queueLabel") val queueLabel: String? = null,
    @SerializedName("doctorTitle") val doctorTitle: String? = null,
    @SerializedName("hasPrescription") val hasPrescription: Boolean = false,
    @SerializedName("prescriptionItemCount") val prescriptionItemCount: Int = 0,
    @SerializedName("prescriptionTotal") val prescriptionTotal: Double = 0.0,
)

/** 处方明细：GET /api/v1/registrations/{id}/prescription。 */
data class PrescriptionDetailDto(
    @SerializedName("registId") val registId: Int = 0,
    @SerializedName("itemCount") val itemCount: Int = 0,
    @SerializedName("totalAmount") val totalAmount: Double = 0.0,
    @SerializedName("items") val items: List<PrescriptionLineDto>? = null,
)

data class PrescriptionLineDto(
    @SerializedName("inventoryId") val inventoryId: Int? = null,
    @SerializedName("medicationCode") val medicationCode: String? = null,
    @SerializedName("medicationName") val medicationName: String? = null,
    @SerializedName("specification") val specification: String? = null,
    @SerializedName("dosage") val dosage: String? = null,
    @SerializedName("frequency") val frequency: String? = null,
    @SerializedName("route") val route: String? = null,
    @SerializedName("quantity") val quantity: Int? = null,
    @SerializedName("unit") val unit: String? = null,
    @SerializedName("unitPrice") val unitPrice: Double? = null,
    @SerializedName("amount") val amount: Double? = null,
    @SerializedName("instructions") val instructions: String? = null,
    @SerializedName("manualEntry") val manualEntry: Boolean = false,
)

/** 账户统计：GET /api/v1/users/summary。 */
data class AccountStatsDto(
    @SerializedName("total") val total: Long = 0,
    @SerializedName("enabled") val enabled: Long = 0,
    @SerializedName("disabled") val disabled: Long = 0,
    @SerializedName("enabledRatePercent") val enabledRatePercent: Double = 0.0,
    @SerializedName("byRole") val byRole: List<RoleCountDto>? = null,
    @SerializedName("newThisMonth") val newThisMonth: Long = 0,
    @SerializedName("pendingReview") val pendingReview: Long = 0,
    @SerializedName("recentLogins") val recentLogins: List<RecentLoginDto>? = null,
)

data class RoleCountDto(
    @SerializedName("roleCode") val roleCode: String? = null,
    @SerializedName("roleName") val roleName: String? = null,
    @SerializedName("count") val count: Long = 0,
    @SerializedName("percent") val percent: Double = 0.0,
)

data class RecentLoginDto(
    @SerializedName("userId") val userId: Int? = null,
    @SerializedName("realName") val realName: String? = null,
    @SerializedName("loginCode") val loginCode: String? = null,
    @SerializedName("roleCode") val roleCode: String? = null,
    @SerializedName("lastLoginAt") val lastLoginAt: String? = null,
)

/** 用户启停与角色修改：PUT /api/v1/users/{id}。 */
data class UserUpdateRequestDto(
    @SerializedName("roleCode") val roleCode: String,
    @SerializedName("enabled") val enabled: Boolean,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("registLevel") val registLevel: String? = null,
)

/** 审核状态变更：PUT /api/v1/users/{id}/status，status 取 PENDING / ACTIVE / REJECTED。 */
data class UserStatusRequestDto(
    @SerializedName("status") val status: String,
)

/** 权限点：GET /api/v1/permissions。 */
data class PermissionDto(
    @SerializedName("code") val code: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("module") val module: String = "",
)

/** 角色与当前权限：GET /api/v1/roles。 */
data class RolePermissionsDto(
    @SerializedName("roleCode") val roleCode: String = "",
    @SerializedName("roleName") val roleName: String = "",
    @SerializedName("builtin") val builtin: Boolean = true,
    @SerializedName("permissions") val permissions: List<String>? = null,
)

data class RolePermissionUpdateDto(
    @SerializedName("permissions") val permissions: List<String>,
)

/** 统计概览：GET /api/v1/stats/overview。 */
data class StatsOverviewRespDto(
    @SerializedName("rangeLabel") val rangeLabel: String? = null,
    @SerializedName("from") val from: String? = null,
    @SerializedName("to") val to: String? = null,
    @SerializedName("outpatientCount") val outpatientCount: Long = 0,
    @SerializedName("dailyAverage") val dailyAverage: Double = 0.0,
    @SerializedName("momDeltaPercent") val momDeltaPercent: Double = 0.0,
    @SerializedName("slotCapacity") val slotCapacity: Long = 0,
    @SerializedName("slotBooked") val slotBooked: Long = 0,
    @SerializedName("slotUtilizationPercent") val slotUtilizationPercent: Double = 0.0,
    @SerializedName("cancelCount") val cancelCount: Long = 0,
    @SerializedName("cancelRatePercent") val cancelRatePercent: Double = 0.0,
    @SerializedName("avgWaitMinutes") val avgWaitMinutes: Long = 0,
    @SerializedName("maxWaitMinutes") val maxWaitMinutes: Long = 0,
    @SerializedName("maxWaitDept") val maxWaitDept: String? = null,
)

/** 统计分析：GET /api/v1/stats/analytics。 */
data class AnalyticsRespDto(
    @SerializedName("trend") val trend: List<TrendPointDto>? = null,
    @SerializedName("peak") val peak: TrendPointDto? = null,
    @SerializedName("weeklyAverage") val weeklyAverage: Double = 0.0,
    @SerializedName("monthFrom") val monthFrom: String? = null,
    @SerializedName("monthTo") val monthTo: String? = null,
    @SerializedName("departments") val departments: List<DeptCountDto>? = null,
    @SerializedName("doctors") val doctors: List<DoctorCountDto>? = null,
    @SerializedName("channels") val channels: List<ChannelCountDto>? = null,
    @SerializedName("channelTotal") val channelTotal: Long = 0,
    @SerializedName("noShowRatePercent") val noShowRatePercent: Double = 0.0,
)

data class TrendPointDto(
    @SerializedName("date") val date: String? = null,
    @SerializedName("count") val count: Long = 0,
)

data class DeptCountDto(
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("count") val count: Long = 0,
    @SerializedName("percent") val percent: Double = 0.0,
)

data class DoctorCountDto(
    @SerializedName("doctorName") val doctorName: String? = null,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("count") val count: Long = 0,
    @SerializedName("percent") val percent: Double = 0.0,
)

data class ChannelCountDto(
    @SerializedName("channel") val channel: String? = null,
    @SerializedName("label") val label: String? = null,
    @SerializedName("count") val count: Long = 0,
    @SerializedName("percent") val percent: Double = 0.0,
)

/** 运行总览工作台：GET /api/v1/stats/workbench。 */
data class WorkbenchStatsDto(
    @SerializedName("date") val date: String? = null,
    @SerializedName("registrations") val registrations: Long = 0,
    @SerializedName("checkInCount") val checkInCount: Long = 0,
    @SerializedName("checkInRatePercent") val checkInRatePercent: Double = 0.0,
    @SerializedName("medicationCheckIns") val medicationCheckIns: Long = 0,
    @SerializedName("medicationCheckInPatients") val medicationCheckInPatients: Long = 0,
    @SerializedName("waiting") val waiting: Long = 0,
    @SerializedName("diagnosed") val diagnosed: Long = 0,
    @SerializedName("dispensed") val dispensed: Long = 0,
    @SerializedName("pendingVisits") val pendingVisits: Long = 0,
    @SerializedName("pendingDispense") val pendingDispense: Long = 0,
    @SerializedName("pendingMessages") val pendingMessages: Long = 0,
    @SerializedName("pendingTasks") val pendingTasks: Long = 0,
    @SerializedName("registFeeRevenue") val registFeeRevenue: Double = 0.0,
    @SerializedName("drugRevenue") val drugRevenue: Double = 0.0,
    @SerializedName("otherRevenue") val otherRevenue: Double = 0.0,
    @SerializedName("totalRevenue") val totalRevenue: Double = 0.0,
)

/** 分时段门诊量：GET /api/v1/stats/hourly。 */
data class HourlyStatsDto(
    @SerializedName("date") val date: String? = null,
    @SerializedName("total") val total: Long = 0,
    @SerializedName("peakCount") val peakCount: Long = 0,
    @SerializedName("peakHour") val peakHour: Int = 0,
    @SerializedName("averagePerHour") val averagePerHour: Double = 0.0,
    @SerializedName("points") val points: List<HourPointDto>? = null,
)

data class HourPointDto(
    @SerializedName("hour") val hour: Int = 0,
    @SerializedName("label") val label: String? = null,
    @SerializedName("count") val count: Long = 0,
)

/** 排班 / 号源日历条目：GET /api/v1/schedules。 */
data class ScheduleSummaryDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("doctorId") val doctorId: String? = null,
    @SerializedName("doctorName") val doctorName: String? = null,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("workDate") val workDate: String? = null,
    @SerializedName("period") val period: String? = null,
    @SerializedName("periodLabel") val periodLabel: String? = null,
    @SerializedName("slotTime") val slotTime: String? = null,
    @SerializedName("slotLabel") val slotLabel: String? = null,
    @SerializedName("capacity") val capacity: Int = 0,
    @SerializedName("bookedCount") val bookedCount: Int = 0,
    @SerializedName("remaining") val remaining: Int = 0,
    @SerializedName("enabled") val enabled: Boolean = true,
)

/** 按天批量生成号源：POST /api/v1/schedules/batch。 */
data class DaySlotBatchRequestDto(
    @SerializedName("doctorId") val doctorId: String,
    @SerializedName("workDate") val workDate: String,
    @SerializedName("capacity") val capacity: Int,
    @SerializedName("slotTimes") val slotTimes: List<String>? = null,
    @SerializedName("enabled") val enabled: Boolean = true,
)

/** 单条排班新增 / 修改：POST/PUT /api/v1/schedules。 */
data class ScheduleUpsertRequestDto(
    @SerializedName("doctorId") val doctorId: String,
    @SerializedName("workDate") val workDate: String,
    @SerializedName("period") val period: String? = null,
    @SerializedName("capacity") val capacity: Int,
    @SerializedName("enabled") val enabled: Boolean = true,
    @SerializedName("slotTime") val slotTime: String? = null,
)

/** 医生目录条目：GET /api/v1/doctors（排班选医生用）。 */
data class DoctorDirItemDto(
    @SerializedName("doctorId") val doctorId: String = "",
    @SerializedName("userId") val userId: Int? = null,
    @SerializedName("username") val username: String? = null,
    @SerializedName("realName") val realName: String = "",
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("registLevel") val registLevel: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("registFee") val registFee: Double? = null,
    @SerializedName("enabled") val enabled: Boolean? = null,
    @SerializedName("registrable") val registrable: Boolean? = null,
)

/* ---------------- 医生端：候诊队列 / 接诊诊断处方 / AI 用药建议 ---------------- */

/** 医生端待诊队列看板：GET /api/v1/visits/queue。 */
data class QueueBoardDto(
    @SerializedName("doctorId") val doctorId: String? = null,
    @SerializedName("doctorName") val doctorName: String? = null,
    @SerializedName("workDate") val workDate: String? = null,
    @SerializedName("waitingCount") val waitingCount: Int = 0,
    @SerializedName("calledCount") val calledCount: Int = 0,
    @SerializedName("servedCount") val servedCount: Int = 0,
    @SerializedName("passedCount") val passedCount: Int = 0,
    @SerializedName("items") val items: List<QueueItemDto>? = null,
)

data class QueueItemDto(
    @SerializedName("queueId") val queueId: Int? = null,
    @SerializedName("registId") val registId: Int = 0,
    @SerializedName("patientName") val patientName: String? = null,
    @SerializedName("queueNo") val queueNo: Int? = null,
    @SerializedName("queueLabel") val queueLabel: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("statusLabel") val statusLabel: String? = null,
    @SerializedName("calledAt") val calledAt: String? = null,
    @SerializedName("waitedMinutes") val waitedMinutes: Long? = null,
)

/** 处方药品项请求：PUT /registrations/{id}/diagnosis 与 POST /prescription。 */
data class MedicationItemRequestDto(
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
    @SerializedName("route") val route: String? = "口服",
)

data class DiagnosisItemRequestDto(
    @SerializedName("icdCode") val icdCode: String? = null,
    @SerializedName("diagnosisName") val diagnosisName: String,
    @SerializedName("primary") val primary: Boolean = false,
)

/** 保存接诊诊断与处方：PUT /api/v1/registrations/{id}/diagnosis。 */
data class DiagnosisSaveRequestDto(
    @SerializedName("diagnosis") val diagnosis: String,
    @SerializedName("prescription") val prescription: String? = null,
    @SerializedName("drugPrice") val drugPrice: Double = 0.0,
    @SerializedName("purchaseType") val purchaseType: Int = 0,
    @SerializedName("medicationItems") val medicationItems: List<MedicationItemRequestDto> = emptyList(),
    @SerializedName("diagnoses") val diagnoses: List<DiagnosisItemRequestDto> = emptyList(),
    @SerializedName("chiefComplaint") val chiefComplaint: String? = null,
    @SerializedName("presentIllness") val presentIllness: String? = null,
    @SerializedName("pastHistory") val pastHistory: String? = null,
    @SerializedName("allergyHistory") val allergyHistory: String? = null,
    @SerializedName("physicalExam") val physicalExam: String? = null,
    @SerializedName("visitTime") val visitTime: String? = null,
)

data class MedicationConflictWarningDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("leftMedicationName") val leftMedicationName: String? = null,
    @SerializedName("rightMedicationName") val rightMedicationName: String? = null,
    @SerializedName("severity") val severity: String? = null,
    @SerializedName("guidance") val guidance: String? = null,
)

data class DiagnosisSaveResultDto(
    @SerializedName("registration") val registration: RegistrationRecordDto? = null,
    @SerializedName("warnings") val warnings: List<MedicationConflictWarningDto>? = null,
)

data class DiagnosisItemDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("icdCode") val icdCode: String? = null,
    @SerializedName("diagnosisName") val diagnosisName: String? = null,
    @SerializedName("primary") val primary: Boolean = false,
    @SerializedName("sortNo") val sortNo: Int = 0,
)

/** 保存处方明细：POST /api/v1/registrations/{id}/prescription。 */
data class PrescriptionSaveRequestDto(
    @SerializedName("medicationItems") val medicationItems: List<MedicationItemRequestDto> = emptyList(),
)

/** 医生用药建议：POST /api/ai/doctor-medication-advice。 */
data class DoctorMedicationAiRequestDto(
    @SerializedName("patientName") val patientName: String? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("age") val age: String? = null,
    @SerializedName("currentDiagnosis") val currentDiagnosis: String? = null,
    @SerializedName("symptomSummary") val symptomSummary: String,
)

/* ---------------- 管理员端：医生维护 / 公告 ---------------- */

/** 管理员维护医生资料：PUT /api/v1/doctors/{id}。 */
data class DoctorUpdateRequestDto(
    @SerializedName("title") val title: String? = null,
    @SerializedName("deptName") val deptName: String? = null,
    @SerializedName("registLevel") val registLevel: String? = null,
    @SerializedName("registFee") val registFee: Double? = null,
)

/** 公告：GET/POST /api/v1/announcements。 */
data class AnnouncementDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String? = null,
    @SerializedName("content") val content: String? = null,
    @SerializedName("targetRole") val targetRole: String? = null,
    @SerializedName("createdByName") val createdByName: String? = null,
    @SerializedName("publishedAt") val publishedAt: Long? = null,
)

data class AnnouncementCreateDto(
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("targetRole") val targetRole: String = "ALL",
)