package com.rongchengyishu.his.data.remote

import com.rongchengyishu.his.data.model.AdviceRequestDto
import com.rongchengyishu.his.data.model.AnnouncementCreateDto
import com.rongchengyishu.his.data.model.AnnouncementDto
import com.rongchengyishu.his.data.model.DoctorUpdateRequestDto
import com.rongchengyishu.his.data.model.AiResponseDto
import com.rongchengyishu.his.data.model.ApiEnvelope
import com.rongchengyishu.his.data.model.CaptchaDto
import com.rongchengyishu.his.data.model.ChangePasswordDto
import com.rongchengyishu.his.data.model.DaySlotsDto
import com.rongchengyishu.his.data.model.DiagnosisSaveDto
import com.rongchengyishu.his.data.model.DiagnosisSaveResultDto
import com.rongchengyishu.his.data.model.DoctorAiRequestDto
import com.rongchengyishu.his.data.model.DoctorAiResponseDto
import com.rongchengyishu.his.data.model.DoctorRegDto
import com.rongchengyishu.his.data.model.InventoryDrugDto
import com.rongchengyishu.his.data.model.MedicalRecordDto
import com.rongchengyishu.his.data.model.PrescriptionSaveDto
import com.rongchengyishu.his.data.model.ScheduleRowDto
import com.rongchengyishu.his.data.model.LoginRequestDto
import com.rongchengyishu.his.data.model.LoginResponseDto
import com.rongchengyishu.his.data.model.MedicationAdherenceDto
import com.rongchengyishu.his.data.model.MedicationCheckInDto
import com.rongchengyishu.his.data.model.MedicationPlanDto
import com.rongchengyishu.his.data.model.MyAppointmentDto
import com.rongchengyishu.his.data.model.PageResultDto
import com.rongchengyishu.his.data.model.PatientRegisterDto
import com.rongchengyishu.his.data.model.XiaorongChatRequestDto
import com.rongchengyishu.his.data.model.XiaorongChatResponseDto
import com.rongchengyishu.his.data.model.PatientRegisterResponseDto
import com.rongchengyishu.his.data.model.QueueDetailDto
import com.rongchengyishu.his.data.model.QrConfirmRequestDto
import com.rongchengyishu.his.data.model.QrScanRequestDto
import com.rongchengyishu.his.data.model.QrStatusDto
import com.rongchengyishu.his.data.model.RegistrationCreateDto
import com.rongchengyishu.his.data.model.RegistrationCreatedDto
import com.rongchengyishu.his.data.model.ResetPasswordRequestDto
import com.rongchengyishu.his.data.model.EmailCodeSendRequestDto
import com.rongchengyishu.his.data.model.EmailCodeSendResponseDto
import com.rongchengyishu.his.data.model.SmsCodeSendRequestDto
import com.rongchengyishu.his.data.model.SmsCodeSendResponseDto
import com.rongchengyishu.his.data.model.AccountStatsDto
import com.rongchengyishu.his.data.model.AnalyticsRespDto
import com.rongchengyishu.his.data.model.DaySlotBatchRequestDto
import com.rongchengyishu.his.data.model.DiagnosisItemDto
import com.rongchengyishu.his.data.model.DiagnosisSaveRequestDto

import com.rongchengyishu.his.data.model.DoctorDirItemDto
import com.rongchengyishu.his.data.model.DoctorMedicationAiRequestDto
import com.rongchengyishu.his.data.model.PrescriptionSaveRequestDto
import com.rongchengyishu.his.data.model.QueueBoardDto
import com.rongchengyishu.his.data.model.HourlyStatsDto
import com.rongchengyishu.his.data.model.InventoryAdjustRequestDto
import com.rongchengyishu.his.data.model.InventoryAdjustResultDto
import com.rongchengyishu.his.data.model.MedicationCatalogUpdateDto
import com.rongchengyishu.his.data.model.InventoryItemDto
import com.rongchengyishu.his.data.model.MedicationConflictDto
import com.rongchengyishu.his.data.model.PermissionDto
import com.rongchengyishu.his.data.model.PharmacyStatsDto
import com.rongchengyishu.his.data.model.PrescriptionDetailDto
import com.rongchengyishu.his.data.model.RegistrationRecordDto
import com.rongchengyishu.his.data.model.RolePermissionUpdateDto
import com.rongchengyishu.his.data.model.RolePermissionsDto
import com.rongchengyishu.his.data.model.ScheduleSummaryDto
import com.rongchengyishu.his.data.model.ScheduleUpsertRequestDto
import com.rongchengyishu.his.data.model.StatsOverviewRespDto
import com.rongchengyishu.his.data.model.UserStatusRequestDto
import com.rongchengyishu.his.data.model.UserUpdateRequestDto
import com.rongchengyishu.his.data.model.WorkbenchStatsDto
import com.rongchengyishu.his.data.model.StaffCreateDto
import com.rongchengyishu.his.data.model.UserSummaryDto
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * 与 Spring Boot 后端（backend 模块）对接的 Retrofit 接口。
 * 只挑选移动端主线所需、且契约稳定的接口；其余模块见 docs/BACKEND_API.md。
 */
interface HisApi {

    @GET("/api/health")
    suspend fun health(): ApiEnvelope<Map<String, Any?>>

    @POST("/api/v1/auth/login")
    suspend fun login(@Body body: LoginRequestDto): ApiEnvelope<LoginResponseDto>

    @GET("/api/v1/auth/captcha")
    suspend fun captcha(): ApiEnvelope<CaptchaDto>

    @GET("/api/v1/auth/me")
    suspend fun me(@Header("Authorization") bearer: String): ApiEnvelope<UserSummaryDto>

    // ---- 扫码确认登录电脑网页端：App 只用已登录令牌调 scan / confirm，轮询与兑换由网页端完成 ----

    /** App 扫码：上报已扫描，后端记录 SCANNED；账号角色须匹配二维码入口。 */
    @POST("/api/v1/auth/qr/scan")
    suspend fun qrScan(
        @Header("Authorization") bearer: String,
        @Body body: QrScanRequestDto,
    ): ApiEnvelope<QrStatusDto>

    /** App 确认 / 取消：approve=true 确认电脑端登录，false 取消；须与扫码为同一账号。 */
    @POST("/api/v1/auth/qr/confirm")
    suspend fun qrConfirm(
        @Header("Authorization") bearer: String,
        @Body body: QrConfirmRequestDto,
    ): ApiEnvelope<QrStatusDto>

    /** 某医生某天的号源日历：固定 16 个 30 分钟格，available 决定能否点选。 */
    @GET("/api/v1/schedules/slots")
    suspend fun daySlots(
        @Header("Authorization") bearer: String,
        @Query("doctorId") doctorId: String,
        @Query("date") date: String,
    ): ApiEnvelope<DaySlotsDto>

    /** 患者当天候诊叫号详情：当前叫号、我的号码、预计时间、诊室时段与排队进度节点。 */
    @GET("/api/v1/visits/mine/detail")
    suspend fun queueDetail(@Header("Authorization") bearer: String): ApiEnvelope<QueueDetailDto>

    /** 我的预约：近 12 个月本人预约（含已取消），带诊室、取号码、退款与报告/处方数量。 */
    @GET("/api/v1/registrations/mine/appointments")
    suspend fun myAppointments(@Header("Authorization") bearer: String): ApiEnvelope<List<MyAppointmentDto>>

    /** 在线挂号：成功返回 201 + 挂号摘要；同患者同医生同日重复或号源已满返回 409。 */
    @POST("/api/v1/registrations")
    suspend fun createRegistration(
        @Header("Authorization") bearer: String,
        @Body body: RegistrationCreateDto,
    ): ApiEnvelope<RegistrationCreatedDto>

    /** 退号：仅待就诊可退，成功返回 204 No Content（后端按全退档位计算退款）。 */
    @DELETE("/api/v1/registrations/{id}")
    suspend fun cancelRegistration(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): Response<Unit>

    /** 我的用药计划：分页返回当前登录患者本人的用药计划。 */
    @GET("/api/v1/medication-plans/mine")
    suspend fun myMedicationPlans(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50,
    ): ApiEnvelope<PageResultDto<MedicationPlanDto>>

    /** 我的用药依从性：这里取 today 与今日各剂次（time + status）。 */
    @GET("/api/v1/medication-plans/mine/adherence")
    suspend fun medicationAdherence(
        @Header("Authorization") bearer: String,
        @Query("days") days: Int = 30,
    ): ApiEnvelope<MedicationAdherenceDto>

    /** 服药打卡：成功返回本次打卡流水；未到时间 / 重复打卡返回 400 / 409。 */
    @PUT("/api/v1/medication-plans/{id}/check-in")
    suspend fun medicationCheckIn(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<MedicationCheckInDto>

    @POST("/api/ai/patient-advice")
    suspend fun patientAdvice(
        @Header("Authorization") bearer: String,
        @Body body: AdviceRequestDto,
    ): ApiEnvelope<AiResponseDto>

    /** 小蓉助手对话：后端用 DeepSeek 生成回复，需要登录态。 */
    @POST("/api/ai/xiaorong/chat")
    suspend fun xiaorongChat(
        @Header("Authorization") bearer: String,
        @Body body: XiaorongChatRequestDto,
    ): ApiEnvelope<XiaorongChatResponseDto>

    @POST("/api/v1/patients/register")
    suspend fun registerPatient(@Body body: PatientRegisterDto): ApiEnvelope<PatientRegisterResponseDto>

    @GET("/api/v1/users")
    suspend fun users(
        @Header("Authorization") bearer: String,
        @Query("roleCode") roleCode: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 200,
    ): ApiEnvelope<PageResultDto<UserSummaryDto>>

    @POST("/api/v1/users")
    suspend fun createStaff(
        @Header("Authorization") bearer: String,
        @Body body: StaffCreateDto,
    ): ApiEnvelope<UserSummaryDto>

    /* ---------------- 员工端：药房 / 管理员 ---------------- */

    @GET("/api/v1/users/summary")
    suspend fun userSummary(@Header("Authorization") bearer: String): ApiEnvelope<AccountStatsDto>

    @PUT("/api/v1/users/{id}")
    suspend fun updateUser(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: UserUpdateRequestDto,
    ): ApiEnvelope<UserSummaryDto>

    @PUT("/api/v1/users/{id}/status")
    suspend fun updateUserStatus(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: UserStatusRequestDto,
    ): ApiEnvelope<UserSummaryDto>

    @GET("/api/v1/permissions")
    suspend fun permissions(@Header("Authorization") bearer: String): ApiEnvelope<List<PermissionDto>>

    @GET("/api/v1/roles")
    suspend fun roles(@Header("Authorization") bearer: String): ApiEnvelope<List<RolePermissionsDto>>

    @PUT("/api/v1/roles/{code}/permissions")
    suspend fun updateRolePermissions(
        @Header("Authorization") bearer: String,
        @Path("code") code: String,
        @Body body: RolePermissionUpdateDto,
    ): ApiEnvelope<List<String>>

    @GET("/api/v1/stats/pharmacy")
    suspend fun pharmacyStats(@Header("Authorization") bearer: String): ApiEnvelope<PharmacyStatsDto>

    @GET("/api/v1/stats/overview")
    suspend fun statsOverview(
        @Header("Authorization") bearer: String,
        @Query("range") range: String = "month",
    ): ApiEnvelope<StatsOverviewRespDto>

    @GET("/api/v1/stats/analytics")
    suspend fun statsAnalytics(
        @Header("Authorization") bearer: String,
        @Query("days") days: Int = 14,
    ): ApiEnvelope<AnalyticsRespDto>

    @GET("/api/v1/stats/workbench")
    suspend fun statsWorkbench(
        @Header("Authorization") bearer: String,
        @Query("date") date: String? = null,
    ): ApiEnvelope<WorkbenchStatsDto>

    @GET("/api/v1/stats/hourly")
    suspend fun statsHourly(
        @Header("Authorization") bearer: String,
        @Query("date") date: String? = null,
    ): ApiEnvelope<HourlyStatsDto>

    @GET("/api/v1/medications/inventory")
    suspend fun inventory(
        @Header("Authorization") bearer: String,
        @Query("lowStock") lowStock: Boolean? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 200,
    ): ApiEnvelope<PageResultDto<InventoryItemDto>>

    @POST("/api/v1/medications/inventory/adjust")
    suspend fun adjustInventory(
        @Header("Authorization") bearer: String,
        @Body body: InventoryAdjustRequestDto,
    ): ApiEnvelope<InventoryAdjustResultDto>

    @PUT("/api/v1/medications/inventory/{id}")
    suspend fun updateMedicationCatalog(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: MedicationCatalogUpdateDto,
    ): ApiEnvelope<Map<String, Any>?>

    @GET("/api/v1/medications/conflicts")
    suspend fun medicationConflicts(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 200,
    ): ApiEnvelope<PageResultDto<MedicationConflictDto>>

    @GET("/api/v1/registrations")
    suspend fun staffRegistrations(
        @Header("Authorization") bearer: String,
        @Query("status") status: Int? = null,
        @Query("date") date: String? = null,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("keyword") keyword: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50,
    ): ApiEnvelope<PageResultDto<RegistrationRecordDto>>

    @GET("/api/v1/registrations/{id}/prescription")
    suspend fun prescription(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<PrescriptionDetailDto>

    @PUT("/api/v1/registrations/{id}/dispense")
    suspend fun dispenseRegistration(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<RegistrationRecordDto>

    @POST("/api/v1/registrations/{id}/dispense-return")
    suspend fun returnDispense(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<RegistrationRecordDto>

    /* ---------------- 员工端：医生候诊叫号 / 接诊诊断处方 ---------------- */

    @GET("/api/v1/visits/queue")
    suspend fun queueBoard(
        @Header("Authorization") bearer: String,
        @Query("doctorId") doctorId: String,
        @Query("date") date: String? = null,
    ): ApiEnvelope<QueueBoardDto>

    @POST("/api/v1/visits/{registId}/call")
    suspend fun queueCall(
        @Header("Authorization") bearer: String,
        @Path("registId") registId: Int,
    ): ApiEnvelope<QueueBoardDto>

    @POST("/api/v1/visits/{registId}/pass")
    suspend fun queuePass(
        @Header("Authorization") bearer: String,
        @Path("registId") registId: Int,
    ): ApiEnvelope<QueueBoardDto>

    @POST("/api/v1/visits/{registId}/hold")
    suspend fun queueHold(
        @Header("Authorization") bearer: String,
        @Path("registId") registId: Int,
    ): ApiEnvelope<QueueBoardDto>

    @PUT("/api/v1/registrations/{id}/diagnosis")
    suspend fun saveDiagnosis(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: DiagnosisSaveRequestDto,
    ): ApiEnvelope<DiagnosisSaveResultDto>

    @GET("/api/v1/registrations/{id}/diagnoses")
    suspend fun diagnoses(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<List<DiagnosisItemDto>>

    @POST("/api/v1/registrations/{id}/prescription")
    suspend fun savePrescription(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: PrescriptionSaveRequestDto,
    ): ApiEnvelope<PrescriptionDetailDto>

    @POST("/api/ai/doctor-medication-advice")
    suspend fun doctorMedicationAdvice(
        @Header("Authorization") bearer: String,
        @Body body: DoctorMedicationAiRequestDto,
    ): ApiEnvelope<AiResponseDto>

    @GET("/api/v1/schedules")
    suspend fun schedules(
        @Header("Authorization") bearer: String,
        @Query("doctorId") doctorId: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("enabled") enabled: Boolean? = null,
    ): ApiEnvelope<List<ScheduleSummaryDto>>

    @POST("/api/v1/schedules/batch")
    suspend fun generateSchedules(
        @Header("Authorization") bearer: String,
        @Body body: DaySlotBatchRequestDto,
    ): ApiEnvelope<Any>

    @PUT("/api/v1/schedules/{id}")
    suspend fun updateSchedule(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: ScheduleUpsertRequestDto,
    ): ApiEnvelope<ScheduleSummaryDto>

    @DELETE("/api/v1/schedules/{id}")
    suspend fun deleteSchedule(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): Response<Unit>

    @GET("/api/v1/doctors")
    suspend fun directoryDoctors(
        @Header("Authorization") bearer: String,
        @Query("dept") dept: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 200,
    ): ApiEnvelope<PageResultDto<DoctorDirItemDto>>

    @POST("/api/v1/demo/reset")
    suspend fun resetDemo(@Header("Authorization") bearer: String): ApiEnvelope<Any>

    @PUT("/api/v1/users/me/password")
    suspend fun changePassword(
        @Header("Authorization") bearer: String,
        @Body body: ChangePasswordDto,
    ): ApiEnvelope<Any>

    @POST("/api/v1/auth/sms-code")
    suspend fun sendSmsCode(
        @Body body: SmsCodeSendRequestDto,
    ): ApiEnvelope<SmsCodeSendResponseDto>

    @POST("/api/v1/auth/email-code")
    suspend fun sendEmailCode(
        @Body body: EmailCodeSendRequestDto,
    ): ApiEnvelope<EmailCodeSendResponseDto>

    /** 忘记密码：校验邮箱验证码后重置密码（scene=RESET）。 */
    @POST("/api/v1/auth/reset-password")
    suspend fun resetPassword(
        @Body body: ResetPasswordRequestDto,
    ): ApiEnvelope<Unit>

    /* ---------------- 医生工作台 ---------------- */

    /** 医生接诊列表：status 1 待就诊 / 2 已看诊 / 3 已取药。 */
    @GET("/api/v1/registrations")
    suspend fun doctorRegistrations(
        @Header("Authorization") bearer: String,
        @Query("status") status: Int? = null,
        @Query("date") date: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 30,
    ): ApiEnvelope<PageResultDto<DoctorRegDto>>

    /** 到诊签到：仅待就诊记录可签到，重复签到返回 BUS-105。 */
    @POST("/api/v1/registrations/{id}/check-in")
    suspend fun checkInRegistration(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<DoctorRegDto>

    /** 保存接诊诊断与用药明细（返回结构化用药冲突提醒）。 */
    @PUT("/api/v1/registrations/{id}/diagnosis")
    suspend fun saveDiagnosis(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: DiagnosisSaveDto,
    ): ApiEnvelope<DiagnosisSaveResultDto>

    /** 保存处方明细。 */
    @POST("/api/v1/registrations/{id}/prescription")
    suspend fun savePrescription(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
        @Body body: PrescriptionSaveDto,
    ): ApiEnvelope<Any>

    /** 药品库存字典（按名称模糊搜索）。 */
    @GET("/api/v1/medications/inventory")
    suspend fun medicationInventory(
        @Header("Authorization") bearer: String,
        @Query("keyword") keyword: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20,
    ): ApiEnvelope<PageResultDto<InventoryDrugDto>>

    /** 患者病历聚合：基本信息 + 历史就诊。 */
    @GET("/api/v1/patients/{patientUserId}/medical-record")
    suspend fun medicalRecord(
        @Header("Authorization") bearer: String,
        @Path("patientUserId") patientUserId: Int,
    ): ApiEnvelope<MedicalRecordDto>

    /** 我的排班：doctorId 传医生工号。 */
    @GET("/api/v1/schedules")
    suspend fun doctorSchedules(
        @Header("Authorization") bearer: String,
        @Query("doctorId") doctorId: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("enabled") enabled: Boolean? = true,
    ): ApiEnvelope<List<ScheduleRowDto>>

    /** AI 用药辅助建议（需登录，医生/药房/管理员）。 */
    @POST("/api/ai/doctor-medication-advice")
    suspend fun doctorMedicationAdvice(
        @Header("Authorization") bearer: String,
        @Body body: DoctorAiRequestDto,
    ): ApiEnvelope<DoctorAiResponseDto>

    /** 关闭咨询会话。 */
    @PUT("/api/v1/consult-messages/{id}/close")
    suspend fun closeConsultSession(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<Any>

    /** 管理员重置员工密码为默认口令（123456），并撤销该用户全部会话。 */
    @PUT("/api/v1/users/{id}/reset-password")
    suspend fun resetUserPassword(
        @Header("Authorization") bearer: String,
        @Path("id") id: Int,
    ): ApiEnvelope<String>

    /** 管理员维护医生科室 / 职称 / 号别 / 挂号费。 */
    @PUT("/api/v1/doctors/{id}")
    suspend fun updateDoctor(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: DoctorUpdateRequestDto,
    ): ApiEnvelope<DoctorDirItemDto>

    /** 公告列表（按当前用户角色过滤，含 ALL）。 */
    @GET("/api/v1/announcements")
    suspend fun announcements(
        @Header("Authorization") bearer: String,
        @Query("targetRole") targetRole: String? = null,
        @Query("limit") limit: Int = 20,
    ): ApiEnvelope<List<AnnouncementDto>>

    /** 管理员发布公告。 */
    @POST("/api/v1/announcements")
    suspend fun createAnnouncement(
        @Header("Authorization") bearer: String,
        @Body body: AnnouncementCreateDto,
    ): ApiEnvelope<String>
}

/** 按用户配置的 baseUrl 动态构建 Retrofit 实例（切换服务器地址后立即生效）。 */
object ApiFactory {

    /**
     * 允许明文 HTTP 的主机白名单，必须与 res/xml/network_security_config.xml 保持一致。
     * 其余主机只能走 HTTPS，否则系统会直接拦截请求。
     */
    private val cleartextHosts = setOf("10.0.2.2", "127.0.0.1", "localhost")

    /** 会话失效（HTTP 401）回调；由 UI 层注册，用于清会话并提示重新登录。 */
    @Volatile
    var onUnauthorized: (() -> Unit)? = null

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val request = chain.request()
                val response = chain.proceed(request)
                // 登录接口的 401 表示账号密码错误，不是会话过期；其余接口 401 视为令牌失效。
                if (response.code == 401 && !request.url.encodedPath.endsWith("/api/v1/auth/login")) {
                    onUnauthorized?.invoke()
                }
                response
            }
            .build()
    }

    @Volatile
    private var cachedUrl: String? = null

    @Volatile
    private var cachedApi: HisApi? = null

    fun api(baseUrl: String): HisApi {
        val normalized = normalize(baseUrl)
        val current = cachedApi
        if (current != null && cachedUrl == normalized) return current
        synchronized(this) {
            val again = cachedApi
            if (again != null && cachedUrl == normalized) return again
            val created = Retrofit.Builder()
                .baseUrl(normalized)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(HisApi::class.java)
            cachedUrl = normalized
            cachedApi = created
            return created
        }
    }

    /**
     * 规范化服务地址：缺省协议时，白名单主机补 http，其余主机补 https，
     * 避免给非白名单地址补 http 后被网络安全策略静默拦截。
     */
    fun normalize(baseUrl: String): String {
        val trimmed = baseUrl.trim()
        if (trimmed.isEmpty()) return "http://10.0.2.2:8080/"
        val withScheme = when {
            SCHEME_REGEX.containsMatchIn(trimmed) -> trimmed
            isCleartextHost(hostOf(trimmed)) -> "http://$trimmed"
            else -> "https://$trimmed"
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }

    /**
     * 返回服务地址的明文流量提示；地址合法时返回 null。
     * 设置页据此给出明确提示，避免保存后才在请求阶段静默失败。
     */
    fun cleartextWarning(baseUrl: String): String? {
        val trimmed = baseUrl.trim()
        if (trimmed.isEmpty()) return null
        val uri = runCatching { URI(normalize(trimmed)) }.getOrNull()
            ?: return "服务地址格式不正确，请检查后重试"
        if (!uri.scheme.equals("http", true)) return null
        if (isCleartextHost(uri.host)) return null
        return "该地址使用明文 HTTP，但 ${uri.host ?: "该域名"} 不在白名单（10.0.2.2 / 127.0.0.1 / localhost）内，" +
            "Android 会拦截请求。请改用 HTTPS，或执行 adb reverse tcp:8080 tcp:8080 后使用 http://127.0.0.1:8080。"
    }

    private fun isCleartextHost(host: String?): Boolean =
        host != null && cleartextHosts.contains(host.lowercase())

    private fun hostOf(raw: String): String? = runCatching {
        URI(if (SCHEME_REGEX.containsMatchIn(raw)) raw else "http://$raw").host
    }.getOrNull()

    private val SCHEME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://")
}
