package com.rongchengyishu.his.ui

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rongchengyishu.his.data.CaptchaRequiredException
import com.rongchengyishu.his.data.HisRepository
import com.rongchengyishu.his.data.model.AccountStatsDto
import com.rongchengyishu.his.data.model.AnnouncementCreateDto
import com.rongchengyishu.his.data.model.AnnouncementDto
import com.rongchengyishu.his.data.model.AiResponseDto
import com.rongchengyishu.his.data.model.AnalyticsRespDto
import com.rongchengyishu.his.data.model.AppConfig
import com.rongchengyishu.his.data.model.Appointment
import com.rongchengyishu.his.data.model.DiagnosisItemDto
import com.rongchengyishu.his.data.model.DiagnosisSaveRequestDto
import com.rongchengyishu.his.data.model.MedicationConflictWarningDto
import com.rongchengyishu.his.data.model.MedicationItemRequestDto
import com.rongchengyishu.his.data.model.QueueBoardDto
import com.rongchengyishu.his.data.model.DoctorMedicationAiRequestDto
import com.rongchengyishu.his.data.model.CheckInRecord
import com.rongchengyishu.his.data.model.ConsultMessage
import com.rongchengyishu.his.data.model.DaySlots
import com.rongchengyishu.his.data.model.Department
import com.rongchengyishu.his.data.model.Doctor
import com.rongchengyishu.his.data.model.DoctorDirItemDto
import com.rongchengyishu.his.data.model.DoctorUpdateRequestDto
import com.rongchengyishu.his.data.model.HourlyStatsDto
import com.rongchengyishu.his.data.model.InventoryItemDto
import com.rongchengyishu.his.data.model.MedicationConflictDto
import com.rongchengyishu.his.data.model.MedicationPlan
import com.rongchengyishu.his.data.model.MedicalRecordDto
import com.rongchengyishu.his.data.model.ScheduleRowDto
import com.rongchengyishu.his.data.model.PatientRegisterDto
import com.rongchengyishu.his.data.model.PermissionDto
import com.rongchengyishu.his.data.model.PharmacyStatsDto
import com.rongchengyishu.his.data.model.PrescriptionDetailDto
import com.rongchengyishu.his.data.model.ProfileUpdateDto
import com.rongchengyishu.his.data.model.QueueTicket
import com.rongchengyishu.his.data.model.RegistrationRecordDto
import com.rongchengyishu.his.data.model.RolePermissionsDto
import com.rongchengyishu.his.data.model.ScheduleSummaryDto
import com.rongchengyishu.his.data.model.Session
import com.rongchengyishu.his.data.model.SlotCell
import com.rongchengyishu.his.data.model.StaffCreateDto
import com.rongchengyishu.his.data.model.StatsOverview
import com.rongchengyishu.his.data.model.StatsOverviewRespDto
import com.rongchengyishu.his.data.model.TriageResult
import com.rongchengyishu.his.data.model.User
import com.rongchengyishu.his.data.model.UserSummaryDto
import com.rongchengyishu.his.data.model.WorkbenchStatsDto
import com.rongchengyishu.his.data.remote.ApiFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 扫码确认登录电脑网页端的状态机：
 * 空闲 → 扫码请求中 → 已扫码待确认（弹确认框）→ 确认中 → 已确认成功 / 失败（可重新扫描）。
 */
sealed interface QrLoginState {
    /** 空闲：等待扫码。 */
    data object Idle : QrLoginState

    /** 已识别到电脑端二维码，正在调用后端 scan 上报。 */
    data object Scanning : QrLoginState

    /** 已扫码待确认：保存 ticket、登录入口、有效期与当前 App 登录人信息。 */
    data class Scanned(
        val ticket: String,
        val portal: String,
        val expiresInSeconds: Int,
        val userName: String,
        val userAccount: String,
        val roleLabel: String,
    ) : QrLoginState

    /** 正在提交 confirm（确认或取消）；保留已扫码信息供弹窗展示。 */
    data class Confirming(val scanned: Scanned) : QrLoginState

    /** 已确认成功：电脑端将自动登录；App 自身保持原登录账号不变。 */
    data class Confirmed(val portal: String) : QrLoginState

    /** 失败原因（中文文案）；needLogin=true 表示未登录，需要引导去登录。 */
    data class Failed(val message: String, val needLogin: Boolean = false) : QrLoginState
}

/** 员工端（药房 / 管理员）页面状态：全部来自后端真实接口。 */
data class StaffUiState(
    val loading: Boolean = false,
    /* 医生 */
    val queueBoard: QueueBoardDto? = null,
    val queueLoading: Boolean = false,
    val visitRecord: RegistrationRecordDto? = null,
    val visitDiagnoses: List<DiagnosisItemDto> = emptyList(),
    val visitPrescription: PrescriptionDetailDto? = null,
    val visitLoading: Boolean = false,
    val aiAdvice: AiResponseDto? = null,
    val aiAdviceLoading: Boolean = false,
    val actionBusy: Boolean = false,
    /* 药房 */
    val pharmacyStats: PharmacyStatsDto? = null,
    val inventory: List<InventoryItemDto> = emptyList(),
    val inventoryTotal: Long = 0,
    val inventoryLowOnly: Boolean = false,
    val conflicts: List<MedicationConflictDto> = emptyList(),
    val conflictsTotal: Long = 0,
    val regs: List<RegistrationRecordDto> = emptyList(),
    val regsTotal: Long = 0,
    val regStatus: Int? = 2,
    val regKeyword: String = "",
    val regRangeDays: Int = 0,
    val regPage: Int = 1,
    val regsLoading: Boolean = false,
    val prescription: PrescriptionDetailDto? = null,
    val prescriptionRecord: RegistrationRecordDto? = null,
    val prescriptionLoading: Boolean = false,
    /* 管理员 */
    val accountStats: AccountStatsDto? = null,
    val users: List<UserSummaryDto> = emptyList(),
    val usersTotal: Long = 0,
    val usersRole: String? = null,
    val usersPage: Int = 1,
    val usersLoading: Boolean = false,
    val permissions: List<PermissionDto> = emptyList(),
    val roles: List<RolePermissionsDto> = emptyList(),
    val permissionsLoading: Boolean = false,
    val workbench: WorkbenchStatsDto? = null,
    val overview: StatsOverviewRespDto? = null,
    val analytics: AnalyticsRespDto? = null,
    val hourly: HourlyStatsDto? = null,
    val statsRange: String = "month",
    val statsDays: Int = 14,
    val statsLoading: Boolean = false,
    val doctorsDir: List<DoctorDirItemDto> = emptyList(),
    val schedules: List<ScheduleSummaryDto> = emptyList(),
    val schedulesDoctorId: String? = null,
    val schedulesDate: String? = null,
    val schedulesLoading: Boolean = false,
)

data class AppUiState(
    val loading: Boolean = true,
    val busy: Boolean = false,
    val session: Session? = null,
    /** 游客浏览模式：可以看页面，但使用具体功能会被要求登录。 */
    val guest: Boolean = false,
    val config: AppConfig = AppConfig("http://10.0.2.2:8080", true),
    val online: Boolean = false,
    val departments: List<Department> = emptyList(),
    val doctors: List<Doctor> = emptyList(),
    /** 挂号可选日期（yyyy-MM-dd，今天起 7 天）。 */
    val slotDates: List<String> = emptyList(),
    val selectedDate: String? = null,
    val daySlots: DaySlots? = null,
    val selectedSlot: SlotCell? = null,
    val slotsLoading: Boolean = false,
    val selectedDeptCode: String? = null,
    val selectedDoctorId: String? = null,
    val appointments: List<Appointment> = emptyList(),
    val queue: QueueTicket? = null,
    val queueRefreshing: Boolean = false,
    val plans: List<MedicationPlan> = emptyList(),
    val checkIns: List<CheckInRecord> = emptyList(),
    /** 用药页数据来自后端真实计划（true）还是本地演示流转（false）。 */
    val medicationFromServer: Boolean = false,
    val messages: List<ConsultMessage> = emptyList(),
    /** 公告（患者 / 医生 / 药房在通知中心展示）。 */
    val announcements: List<AnnouncementDto> = emptyList(),
    val stats: StatsOverview? = null,
    val triage: TriageResult? = null,
    val message: String? = null,
    /** 连续登录失败后服务端要求图形验证码。 */
    val captchaRequired: Boolean = false,
    val captchaId: String? = null,
    val captchaImageBase64: String? = null,
    /** 管理员端：可管理的职工账号。 */
    val staffAccounts: List<User> = emptyList(),
    /** 扫一扫确认登录电脑网页端的状态。 */
    val qrLogin: QrLoginState = QrLoginState.Idle,
    /** 员工端（药房 / 管理员）页面状态。 */
    val staff: StaffUiState = StaffUiState(),
    /** 医生查看的患者病历（医生端接诊用）。 */
    val doctorRecord: MedicalRecordDto? = null,
    val doctorRecordLoading: Boolean = false,
    /** 医生本人排班。 */
    val mySchedules: List<ScheduleRowDto> = emptyList(),
    val mySchedulesLoading: Boolean = false,
)

class AppViewModel(private val repo: HisRepository) : ViewModel() {

    private val _ui = MutableStateFlow(AppUiState())
    val ui: StateFlow<AppUiState> = _ui.asStateFlow()

    init {
        // 401：清会话与业务缓存，回到登录页提示重新登录（不做无感刷新）。
        ApiFactory.onUnauthorized = {
            viewModelScope.launch {
                if (_ui.value.session != null) {
                    repo.clearSession()
                    _ui.update {
                        AppUiState(
                            loading = false,
                            config = it.config,
                            online = it.online,
                            departments = repo.departments(),
                            doctors = repo.doctors(null),
                            message = "登录状态已过期，请重新登录",
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            val config = repo.config()
            val session = repo.currentSession()
            val online = repo.serverReachable(config.baseUrl)
            _ui.update {
                it.copy(
                    config = config,
                    session = session,
                    online = online,
                    loading = false,
                    departments = repo.departments(),
                    doctors = repo.doctors(null),
                )
            }
            if (session != null) {
                repo.ensureBusinessSeed()
                refreshBusiness()
            }
        }
    }

    /** 患者下拉刷新候诊叫号：重新请求 /api/v1/visits/mine/detail。 */
    fun refreshQueue() {
        val state = _ui.value
        if (state.session == null) return
        viewModelScope.launch {
            _ui.update { it.copy(queueRefreshing = true) }
            val online = state.online && !state.config.demoMode && state.session?.demo != true
            runCatching { repo.queue(state.config.baseUrl, online) }
                .onSuccess { q -> _ui.update { it.copy(queue = q, queueRefreshing = false) } }
                .onFailure { _ui.update { it.copy(queueRefreshing = false) } }
        }
    }

    private suspend fun refreshBusiness() {
        val state = _ui.value
        val online = state.online && !state.config.demoMode && state.session?.demo != true
        val queue = repo.queue(state.config.baseUrl, online)
        val appointments = repo.appointments(state.config.baseUrl, online)
        val medication = repo.medicationOverview(state.config.baseUrl, online)
        _ui.update {
            it.copy(
                appointments = appointments,
                queue = queue,
                plans = medication.plans,
                checkIns = medication.checkIns,
                medicationFromServer = medication.fromServer,
                messages = repo.messages(),
                stats = repo.stats(),
            )
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            val online = repo.serverReachable(_ui.value.config.baseUrl)
            _ui.update { it.copy(online = online) }
            refreshBusiness()
            _ui.update { it.copy(busy = false) }
        }
    }

    fun login(
        loginId: String,
        password: String,
        demoMode: Boolean,
        captchaCode: String? = null,
        method: String = "PASSWORD",
        emailCode: String? = null,
        smsCode: String? = null,
        portal: String? = null,
    ) {
        val label = if (method == "EMAIL_CODE") "邮箱" else "账号"
        if (loginId.isBlank()) {
            toast("请输入$label")
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            val state = _ui.value
            val result = runCatching {
                repo.login(
                    baseUrl = state.config.baseUrl,
                    loginId = loginId,
                    password = password,
                    demoMode = demoMode,
                    captchaId = state.captchaId,
                    captchaCode = captchaCode,
                    method = method,
                    emailCode = emailCode,
                    smsCode = smsCode,
                    portal = portal,
                )
            }
            result.onSuccess { (session, usedDemo) ->
                val config = _ui.value.config.copy(demoMode = usedDemo)
                repo.saveConfig(config)
                repo.saveSession(session)
                repo.ensureBusinessSeed()
                val online = if (usedDemo) false else repo.serverReachable(config.baseUrl)
                _ui.update {
                    it.copy(
                        session = session,
                        config = config,
                        online = online,
                        busy = false,
                        captchaRequired = false,
                        captchaId = null,
                        captchaImageBase64 = null,
                        message = if (usedDemo) "已进入演示模式（本地演示数据）" else "登录成功",
                    )
                }
                refreshBusiness()
            }.onFailure { error ->
                if (error is CaptchaRequiredException) {
                    _ui.update { it.copy(busy = false, message = error.message ?: "请输入图形验证码") }
                    loadCaptcha()
                } else {
                    _ui.update { state2 ->
                        state2.copy(busy = false, message = "登录失败：${error.message ?: "请检查网络"}")
                    }
                }
            }
        }
    }

    /** 登录页发送邮箱验证码（scene=LOGIN）。回调：是否成功、提示文案。 */
    fun sendLoginEmailCode(email: String, onResult: (Boolean, String) -> Unit) {
        val target = email.trim()
        if (!target.matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            onResult(false, "请输入正确的邮箱地址")
            return
        }
        viewModelScope.launch {
            runCatching { repo.sendEmailCode(_ui.value.config.baseUrl, target, scene = "LOGIN") }
                .onSuccess { dto -> onResult(true, dto.hint ?: "验证码已发送") }
                .onFailure { onResult(false, it.message ?: "验证码发送失败") }
        }
    }

    /** 患者自助注册：成功后直接进入患者首页。 */
    /** 发送注册邮箱验证码；本机演示环境返回 devCode，供注册页自动填入。 */
    fun sendRegisterEmailCode(email: String, onResult: (Boolean, String, String?) -> Unit) {
        if (!email.trim().matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            onResult(false, "请输入正确的邮箱地址", null)
            return
        }
        viewModelScope.launch {
            runCatching { repo.sendEmailCode(_ui.value.config.baseUrl, email.trim()) }
                .onSuccess { dto -> onResult(true, dto.hint ?: "验证码已发送", dto.devCode) }
                .onFailure { onResult(false, it.message ?: "验证码发送失败", null) }
        }
    }

    fun sendResetEmailCode(email: String, onResult: (Boolean, String, String?) -> Unit) {
        if (!email.trim().matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            onResult(false, "请输入正确的邮箱地址", null)
            return
        }
        viewModelScope.launch {
            runCatching { repo.sendEmailCode(_ui.value.config.baseUrl, email.trim(), scene = "RESET") }
                .onSuccess { dto -> onResult(true, dto.hint ?: "验证码已发送", dto.devCode) }
                .onFailure { onResult(false, it.message ?: "验证码发送失败", null) }
        }
    }

    fun resetPassword(
        email: String,
        emailCode: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (Boolean, String) -> Unit,
    ) {
        if (!email.trim().matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            return onResult(false, "请输入正确的邮箱地址")
        }
        if (emailCode.isBlank()) return onResult(false, "请先获取并填写邮箱验证码")
        if (!newPassword.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$"))) {
            return onResult(false, "新密码需 8~64 位且同时包含字母与数字")
        }
        if (newPassword != confirmPassword) return onResult(false, "两次输入的新密码不一致")
        viewModelScope.launch {
            runCatching {
                repo.resetPassword(
                    _ui.value.config.baseUrl,
                    email.trim(),
                    emailCode.trim(),
                    newPassword,
                )
            }.onSuccess {
                toast("密码已重置，请用新密码登录")
                onResult(true, "密码已重置，请用新密码登录")
            }.onFailure {
                val message = it.message ?: "重置密码失败"
                toast(message)
                onResult(false, message)
            }
        }
    }

    fun registerPatient(
        realName: String,
        phone: String,
        gender: String,
        birthdate: String,
        age: Int,
        cardNumber: String,
        homeAddress: String,
        password: String,
        confirmPassword: String,
        email: String,
        emailCode: String,
    ) {
        if (realName.isBlank()) return toast("请输入姓名")
        if (phone.isNotBlank() && !phone.trim().matches(Regex("^1\\d{10}$"))) return toast("请输入 11 位手机号")
        if (!email.trim().matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) return toast("请输入正确的邮箱地址")
        if (emailCode.isBlank()) return toast("请先获取并填写邮箱验证码")
        if (!birthdate.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) return toast("出生日期格式应为 yyyy-MM-dd")
        if (age <= 0 || age > 150) return toast("请输入正确的年龄")
        if (homeAddress.isBlank()) return toast("请输入居住地址")
        if (!password.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$"))) {
            return toast("密码需 8~64 位且同时包含字母与数字")
        }
        if (password != confirmPassword) return toast("两次输入的密码不一致")
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            val state = _ui.value
            val result = runCatching {
                repo.registerPatient(
                    baseUrl = state.config.baseUrl,
                    body = PatientRegisterDto(
                        phoneNumber = phone.trim(),
                        password = password,
                        realName = realName.trim(),
                        gender = gender,
                        birthdate = birthdate.trim(),
                        age = age,
                        cardNumber = cardNumber.trim().takeIf { it.isNotEmpty() },
                        homeAddress = homeAddress.trim(),
                        email = email.trim(),
                        emailCode = emailCode.trim(),
                        captchaId = state.captchaId,
                        captchaCode = null,
                    ),
                )
            }
            result.onSuccess { (session, card) ->
                val config = _ui.value.config.copy(demoMode = false)
                repo.saveConfig(config)
                repo.saveSession(session)
                repo.ensureBusinessSeed()
                _ui.update {
                    it.copy(
                        session = session,
                        config = config,
                        online = repo.serverReachable(config.baseUrl),
                        busy = false,
                        message = if (card.isNullOrBlank()) "注册成功，欢迎" else "注册成功，就诊卡号 $card",
                    )
                }
                refreshBusiness()
            }.onFailure { error ->
                _ui.update { it.copy(busy = false, message = "注册失败：${error.message ?: "请检查网络"}") }
            }
        }
    }

    /** 管理员端：加载职工账号。 */
    fun loadStaffAccounts() {
        val token = _ui.value.session?.token ?: return
        viewModelScope.launch {
            runCatching { repo.staffList(_ui.value.config.baseUrl, token) }
                .onSuccess { list -> _ui.update { it.copy(staffAccounts = list) } }
                .onFailure { error -> toast("账号列表加载失败：${error.message}") }
        }
    }

    /** 管理员端：开通医生 / 药房 / 管理员账号（后端要求手机号）。 */
    fun createStaffAccount(
        realName: String,
        phoneNumber: String,
        roleCode: String,
        deptName: String,
        registLevel: String,
        password: String,
        onDone: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        val token = _ui.value.session?.token ?: run { onDone(false, "请先登录管理员账号"); return }
        if (realName.isBlank()) return onDone(false, "请输入姓名")
        if (!phoneNumber.trim().matches(Regex("^1\\d{10}$"))) return onDone(false, "请输入 11 位手机号")
        if (!password.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$"))) {
            return onDone(false, "初始密码需 8~64 位且同时包含字母与数字")
        }
        if (roleCode == "DOCTOR" && (deptName.isBlank() || registLevel.isBlank())) {
            return onDone(false, "医生账号需填写科室与号别")
        }
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            runCatching {
                repo.createStaff(
                    baseUrl = _ui.value.config.baseUrl,
                    token = token,
                    body = StaffCreateDto(
                        realName = realName.trim(),
                        phoneNumber = phoneNumber.trim(),
                        password = password,
                        roleCode = roleCode,
                        deptName = deptName.trim().takeIf { it.isNotEmpty() },
                        registLevel = registLevel.trim().takeIf { it.isNotEmpty() },
                    ),
                )
            }.onSuccess { created ->
                _ui.update { it.copy(busy = false) }
                onDone(true, "")
                toast("已开通：${created.loginCode}（${created.roleLabel}）")
                loadUsersSummary()
                loadAdminUsers(_ui.value.staff.usersRole)
            }.onFailure { error ->
                _ui.update { it.copy(busy = false) }
                onDone(false, error.message ?: "开通失败")
            }
        }
    }

    /* ==================== 员工端（药房 / 管理员） ==================== */

    private fun updateStaff(transform: (StaffUiState) -> StaffUiState) {
        _ui.update { it.copy(staff = transform(it.staff)) }
    }

    /** 员工端接口统一前置校验：必须后端在线且非演示会话。 */
    private fun staffSession(): Pair<String, String>? {
        val state = _ui.value
        val session = state.session
        if (session == null) {
            toast("请先登录员工账号")
            return null
        }
        if (session.demo || state.config.demoMode) {
            toast("演示模式仅支持患者端，请切换到后端服务器登录员工账号")
            return null
        }
        return state.config.baseUrl to session.token
    }

    /* ---------- 医生：候诊叫号 / 接诊诊断处方 / AI 用药建议 ---------- */

    fun loadDoctorHome(doctorId: String) {
        loadQueue(doctorId)
        loadStaffRegistrations(null, "")
    }

    fun loadQueue(doctorId: String, date: String? = null) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(queueLoading = true) }
            runCatching { repo.queueBoard(base, token, doctorId, date) }
                .onSuccess { board -> updateStaff { it.copy(queueBoard = board, queueLoading = false) } }
                .onFailure { error ->
                    updateStaff { it.copy(queueLoading = false) }
                    toast("候诊队列加载失败：${error.message}")
                }
        }
    }

    private fun queueAction(verb: String, registId: Int, call: suspend (String, String, Int) -> QueueBoardDto) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(actionBusy = true) }
            runCatching { call(base, token, registId) }
                .onSuccess { board ->
                    updateStaff { it.copy(queueBoard = board, actionBusy = false) }
                    toast(verb)
                }
                .onFailure { error ->
                    updateStaff { it.copy(actionBusy = false) }
                    toast("${verb}失败：${error.message}")
                }
        }
    }

    fun queueCall(registId: Int) = queueAction("已叫号", registId) { b, t, id -> repo.queueCall(b, t, id) }

    fun queuePass(registId: Int) = queueAction("已过号", registId) { b, t, id -> repo.queuePass(b, t, id) }

    fun queueHold(registId: Int) = queueAction("已恢复候诊", registId) { b, t, id -> repo.queueHold(b, t, id) }

    fun openVisit(record: RegistrationRecordDto) {
        val (base, token) = staffSession() ?: return
        updateStaff {
            it.copy(
                visitRecord = record,
                visitDiagnoses = emptyList(),
                visitPrescription = null,
                visitLoading = true,
                aiAdvice = null,
            )
        }
        viewModelScope.launch {
            val diag = runCatching { repo.diagnoses(base, token, record.id) }.getOrElse { emptyList() }
            val rx = runCatching { repo.prescription(base, token, record.id) }.getOrNull()
            updateStaff {
                if (it.visitRecord?.id == record.id) {
                    it.copy(visitDiagnoses = diag, visitPrescription = rx, visitLoading = false)
                } else {
                    it.copy(visitLoading = false)
                }
            }
        }
    }

    fun closeVisit() = updateStaff {
        it.copy(visitRecord = null, visitDiagnoses = emptyList(), visitPrescription = null, aiAdvice = null)
    }

    fun closeConsultSession(id: Int) {
        val base = ui.value.config.baseUrl
        val token = ui.value.session?.token ?: return
        viewModelScope.launch { runCatching { repo.closeConsultSession(base, token, id) } }
    }

    /* ---------- 患者：到诊签到 ---------- */

    fun checkInAppointment(id: String) {
        val state = _ui.value
        val session = state.session
        if (!state.online || state.config.demoMode || session == null) {
            toast("签到需要连接后端并登录患者账号")
            return
        }
        if (id.any { !it.isDigit() }) {
            toast("该预约是本地演示数据，无法签到")
            return
        }
        viewModelScope.launch {
            runCatching { repo.patientCheckIn(state.config.baseUrl, session.token, id.toInt()) }
                .onSuccess {
                    toast("签到成功，请在候诊区等待叫号")
                    refreshBusiness()
                }
                .onFailure { error -> toast("签到失败：${error.message}") }
        }
    }

    /* ---------- 医生：查看病历 / 我的排班 ---------- */

    fun loadPatientRecord(patientUserId: Int) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            _ui.update { it.copy(doctorRecordLoading = true) }
            runCatching { repo.patientMedicalRecord(base, token, patientUserId) }
                .onSuccess { record ->
                    _ui.update { it.copy(doctorRecord = record, doctorRecordLoading = false) }
                }
                .onFailure { error ->
                    _ui.update { it.copy(doctorRecordLoading = false) }
                    toast("病历加载失败：${error.message}")
                }
        }
    }

    fun clearPatientRecord() = _ui.update { it.copy(doctorRecord = null) }

    fun loadMySchedules() {
        val (base, token) = staffSession() ?: return
        val user = _ui.value.session?.user
        val doctorId = user?.doctorId ?: user?.loginCode.orEmpty()
        if (doctorId.isBlank()) {
            toast("当前账号没有医生工号")
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(mySchedulesLoading = true) }
            val from = java.time.LocalDate.now().minusDays(7).toString()
            val to = java.time.LocalDate.now().plusDays(14).toString()
            runCatching { repo.doctorScheduleRows(base, token, doctorId, from, to) }
                .onSuccess { rows ->
                    _ui.update { it.copy(mySchedules = rows, mySchedulesLoading = false) }
                    if (rows.isEmpty()) toast("近 3 周暂无排班")
                }
                .onFailure { error ->
                    _ui.update { it.copy(mySchedulesLoading = false) }
                    toast("排班加载失败：${error.message}")
                }
        }
    }

    fun saveDiagnosis(
        recordId: Int,
        body: DiagnosisSaveRequestDto,
        onDone: (Boolean, String, List<MedicationConflictWarningDto>) -> Unit = { _, _, _ -> },
    ) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端", emptyList())
        viewModelScope.launch {
            updateStaff { it.copy(actionBusy = true) }
            runCatching { repo.saveDiagnosis(base, token, recordId, body) }
                .onSuccess { result ->
                    val updated = result.registration
                    val warnings = result.warnings.orEmpty()
                    updateStaff { s ->
                        s.copy(
                            actionBusy = false,
                            visitRecord = updated ?: s.visitRecord,
                            regs = if (updated == null) s.regs else s.regs.map { if (it.id == updated.id) updated else it },
                        )
                    }
                    onDone(true, "", warnings)
                    toast(
                        if (warnings.isEmpty()) "接诊已保存，处方已进入药房待发药"
                        else "接诊已保存，命中 ${warnings.size} 条用药冲突提示",
                    )
                    refreshCurrentRegs()
                    updated?.doctorId?.takeIf { it.isNotBlank() }?.let { docId -> loadQueue(docId) }
                }
                .onFailure { error ->
                    updateStaff { it.copy(actionBusy = false) }
                    onDone(false, error.message ?: "接诊保存失败", emptyList())
                }
        }
    }

    fun savePrescription(recordId: Int, items: List<MedicationItemRequestDto>, onDone: (Boolean, String) -> Unit = { _, _ -> }) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        viewModelScope.launch {
            updateStaff { it.copy(actionBusy = true) }
            runCatching { repo.savePrescription(base, token, recordId, items) }
                .onSuccess { detail ->
                    updateStaff { it.copy(actionBusy = false, visitPrescription = detail) }
                    onDone(true, "")
                    toast("处方明细已保存")
                }
                .onFailure { error ->
                    updateStaff { it.copy(actionBusy = false) }
                    onDone(false, error.message ?: "处方保存失败")
                }
        }
    }

    fun requestDoctorAiAdvice(record: RegistrationRecordDto, diagnosis: String, symptomSummary: String) {
        val (base, token) = staffSession() ?: return
        if (symptomSummary.isBlank()) {
            toast("请先填写主诉或症状摘要")
            return
        }
        viewModelScope.launch {
            updateStaff { it.copy(aiAdviceLoading = true, aiAdvice = null) }
            runCatching {
                repo.doctorMedicationAdvice(
                    base, token,
                    DoctorMedicationAiRequestDto(
                        patientName = record.realname,
                        gender = record.gender,
                        age = record.age?.toString(),
                        currentDiagnosis = diagnosis.takeIf { it.isNotBlank() },
                        symptomSummary = symptomSummary.trim().take(500),
                    ),
                )
            }.onSuccess { advice ->
                updateStaff { it.copy(aiAdvice = advice, aiAdviceLoading = false) }
            }.onFailure { error ->
                updateStaff { it.copy(aiAdviceLoading = false) }
                toast("AI 用药建议获取失败：${error.message}")
            }
        }
    }

    private fun refreshCurrentRegs() {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch { refreshStaffRegs(base, token, 1) }
    }

    /* ---------- 药房：工作台 / 配药 ---------- */

    fun loadPharmacyHome() {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(loading = true) }
            runCatching { repo.pharmacyStats(base, token) }
                .onSuccess { stats -> updateStaff { it.copy(pharmacyStats = stats, loading = false) } }
                .onFailure { error ->
                    updateStaff { it.copy(loading = false) }
                    toast("药房数据加载失败：${error.message}")
                }
            refreshStaffRegs(base, token, 1)
        }
    }

    fun loadStaffRegistrations(status: Int?, keyword: String, rangeDays: Int = _ui.value.staff.regRangeDays) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(regStatus = status, regKeyword = keyword, regRangeDays = rangeDays, regPage = 1, regsLoading = true) }
            refreshStaffRegs(base, token, 1)
        }
    }

    /** 发药列表翻页（下一页追加）。 */
    fun loadMoreStaffRegistrations() {
        val (base, token) = staffSession() ?: return
        val s = _ui.value.staff
        if (s.regs.size.toLong() >= s.regsTotal) return
        viewModelScope.launch { refreshStaffRegs(base, token, s.regPage + 1) }
    }

    private suspend fun refreshStaffRegs(base: String, token: String, page: Int) {
        val s = _ui.value.staff
        updateStaff { it.copy(regsLoading = true) }
        val end = java.time.LocalDate.now()
        val start = if (s.regRangeDays <= 0) null else end.minusDays((s.regRangeDays - 1).toLong()).toString()
        val endStr = if (s.regRangeDays <= 0) null else end.toString()
        runCatching { repo.staffRegistrations(base, token, s.regStatus, s.regKeyword, page, 50, start, endStr) }
            .onSuccess { result ->
                updateStaff {
                    it.copy(
                        regs = if (page <= 1) result.list.orEmpty() else it.regs + result.list.orEmpty(),
                        regsTotal = result.total,
                        regPage = page,
                        regsLoading = false,
                    )
                }
            }
            .onFailure { error ->
                updateStaff { it.copy(regsLoading = false) }
                toast("处方列表加载失败：${error.message}")
            }
    }

    fun openPrescription(record: RegistrationRecordDto) {
        updateStaff { it.copy(prescriptionRecord = record, prescription = null, prescriptionLoading = true) }
        val (base, token) = staffSession() ?: run {
            updateStaff { it.copy(prescriptionLoading = false) }
            return
        }
        viewModelScope.launch {
            runCatching { repo.prescription(base, token, record.id) }
                .onSuccess { detail ->
                    updateStaff { if (it.prescriptionRecord?.id == record.id) it.copy(prescription = detail, prescriptionLoading = false) else it.copy(prescriptionLoading = false) }
                }
                .onFailure { error ->
                    updateStaff { it.copy(prescriptionLoading = false) }
                    toast("处方明细加载失败：${error.message}")
                }
        }
    }

    fun closePrescription() = updateStaff { it.copy(prescriptionRecord = null, prescription = null) }

    fun dispenseRegistration(record: RegistrationRecordDto) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            runCatching { repo.dispenseRegistration(base, token, record.id) }
                .onSuccess { updated ->
                    _ui.update { it.copy(busy = false) }
                    updateStaff { it.copy(prescriptionRecord = null, prescription = null) }
                    toast("已发药：${updated.realname ?: "患者"}（${updated.prescriptionItemCount} 项处方）")
                    runCatching { repo.pharmacyStats(base, token) }
                        .onSuccess { stats -> updateStaff { it.copy(pharmacyStats = stats) } }
                    loadInventory()
                    refreshStaffRegs(base, token, 1)
                }
                .onFailure { error ->
                    _ui.update { it.copy(busy = false) }
                    toast("发药失败：${error.message}")
                }
        }
    }

    /* ---------- 药房：库存 / 冲突 ---------- */

    fun loadInventory(lowOnly: Boolean = _ui.value.staff.inventoryLowOnly) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(inventoryLowOnly = lowOnly, loading = true) }
            runCatching { repo.inventory(base, token, lowOnly.takeIf { it }, 1, 200) }
                .onSuccess { result ->
                    updateStaff { it.copy(inventory = result.list.orEmpty(), inventoryTotal = result.total, loading = false) }
                }
                .onFailure { error ->
                    updateStaff { it.copy(loading = false) }
                    toast("库存加载失败：${error.message}")
                }
        }
    }

    fun updateMedicationCatalog(
        inv: InventoryItemDto,
        name: String,
        specification: String,
        unitPrice: Double,
        safeStock: Int,
        onDone: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        viewModelScope.launch {
            runCatching {
                repo.updateMedicationCatalog(
                    base, token, inv.id,
                    com.rongchengyishu.his.data.model.MedicationCatalogUpdateDto(
                        medicationName = name.trim(),
                        specification = specification.trim().ifBlank { null },
                        unitPrice = unitPrice,
                        safeStock = safeStock,
                    ),
                )
            }.onSuccess {
                toast("已保存：${name.trim()}")
                onDone(true, "")
                loadInventory()
            }.onFailure { error ->
                toast("保存失败：${error.message}")
                onDone(false, error.message.orEmpty())
            }
        }
    }

    /** 退药：撤销发药并回补库存。 */
    fun returnDispense(record: RegistrationRecordDto) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            runCatching { repo.returnDispense(base, token, record.id) }
                .onSuccess { updated ->
                    _ui.update { it.copy(busy = false) }
                    toast("已退药：${updated.realname ?: "患者"}")
                    runCatching { repo.pharmacyStats(base, token) }
                        .onSuccess { stats -> updateStaff { it.copy(pharmacyStats = stats) } }
                    loadInventory()
                    refreshStaffRegs(base, token, 1)
                }
                .onFailure { error ->
                    _ui.update { it.copy(busy = false) }
                    toast("退药失败：${error.message}")
                }
        }
    }

    fun loadConflicts() {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            runCatching { repo.medicationConflicts(base, token, 1, 200) }
                .onSuccess { result -> updateStaff { it.copy(conflicts = result.list.orEmpty(), conflictsTotal = result.total) } }
                .onFailure { error -> toast("冲突字典加载失败：${error.message}") }
        }
    }

    fun adjustInventory(
        inventoryId: Int,
        delta: Int,
        adjustType: String,
        reason: String,
        onDone: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        if (delta == 0) return onDone(false, "调整数量不能为 0")
        viewModelScope.launch {
            runCatching { repo.adjustInventory(base, token, inventoryId, delta, adjustType, reason) }
                .onSuccess { res ->
                    val name = res.inventory?.medicationName ?: "药品"
                    toast("$name 库存已更新为 ${res.inventory?.stockQuantity ?: 0}")
                    onDone(true, "")
                    loadInventory()
                    runCatching { repo.pharmacyStats(base, token) }
                        .onSuccess { stats -> updateStaff { it.copy(pharmacyStats = stats) } }
                }
                .onFailure { error -> onDone(false, error.message ?: "库存调整失败") }
        }
    }

    /* ---------- 管理员：工作台 / 用户与角色 ---------- */

    fun loadAdminHome() {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(loading = true) }
            runCatching { repo.statsWorkbench(base, token, null) }
                .onSuccess { wb -> updateStaff { it.copy(workbench = wb, loading = false) } }
                .onFailure { error ->
                    updateStaff { it.copy(loading = false) }
                    toast("工作台加载失败：${error.message}")
                }
        }
    }

    fun loadUsersSummary() {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            runCatching { repo.userSummary(base, token) }
                .onSuccess { stats -> updateStaff { it.copy(accountStats = stats) } }
                .onFailure { error -> toast("账户统计加载失败：${error.message}") }
        }
    }

    fun loadAdminUsers(roleCode: String? = _ui.value.staff.usersRole, more: Boolean = false) {
        val (base, token) = staffSession() ?: return
        val page = if (more) _ui.value.staff.usersPage + 1 else 1
        viewModelScope.launch {
            updateStaff {
                it.copy(usersLoading = true, usersRole = if (more) it.usersRole else roleCode, usersPage = if (more) it.usersPage else 1)
            }
            runCatching { repo.usersPage(base, token, roleCode, page, 50) }
                .onSuccess { result ->
                    updateStaff {
                        it.copy(
                            users = if (more) it.users + result.list.orEmpty() else result.list.orEmpty(),
                            usersTotal = result.total,
                            usersPage = page,
                            usersLoading = false,
                        )
                    }
                }
                .onFailure { error ->
                    updateStaff { it.copy(usersLoading = false) }
                    toast("用户列表加载失败：${error.message}")
                }
        }
    }

    fun updateUserRole(
        id: Int,
        roleCode: String,
        enabled: Boolean,
        deptName: String?,
        registLevel: String?,
        onDone: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        if (roleCode == "DOCTOR" && (deptName.isNullOrBlank() || registLevel.isNullOrBlank())) {
            return onDone(false, "医生角色需填写科室与号别")
        }
        viewModelScope.launch {
            runCatching { repo.updateUser(base, token, id, roleCode, enabled, deptName, registLevel) }
                .onSuccess {
                    toast("已保存：${it.realName ?: "用户"}（${roleLabel(it.roleCode)}）")
                    onDone(true, "")
                    loadUsersSummary()
                    loadAdminUsers(_ui.value.staff.usersRole)
                }
                .onFailure { error -> onDone(false, error.message ?: "保存失败") }
        }
    }

    fun updateUserStatus(id: Int, status: String, onDone: (Boolean, String) -> Unit = { _, _ -> }) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        viewModelScope.launch {
            runCatching { repo.updateUserStatus(base, token, id, status) }
                .onSuccess {
                    val label = when (status) { "ACTIVE" -> "已通过审核"; "REJECTED" -> "已驳回"; else -> "已置为待审核" }
                    toast("${it.realName ?: "用户"}$label")
                    onDone(true, "")
                    loadUsersSummary()
                    loadAdminUsers(_ui.value.staff.usersRole)
                }
                .onFailure { error -> onDone(false, error.message ?: "状态更新失败") }
        }
    }

    /* ---------- 管理员：用户管理（重置密码 / 医生维护 / 公告） ---------- */

    fun adminResetPassword(id: Int, onDone: (Boolean, String) -> Unit = { _, _ -> }) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        viewModelScope.launch {
            runCatching { repo.resetUserPassword(base, token, id) }
                .onSuccess {
                    toast("密码已重置为默认口令 123456")
                    onDone(true, "密码已重置为默认口令 123456")
                }
                .onFailure { error -> onDone(false, error.message ?: "重置失败") }
        }
    }

    fun loadAdminDoctors() {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            runCatching { repo.directoryDoctors(base, token) }
                .onSuccess { list -> updateStaff { it.copy(doctorsDir = list) } }
                .onFailure { toast(it.message ?: "医生目录加载失败") }
        }
    }

    fun updateDoctorProfile(
        doctorId: String,
        title: String,
        deptName: String,
        registLevel: String,
        registFee: Double,
        onDone: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        viewModelScope.launch {
            runCatching {
                repo.updateDoctor(
                    base, token, doctorId,
                    DoctorUpdateRequestDto(
                        title = title.trim().ifBlank { null },
                        deptName = deptName.trim().ifBlank { null },
                        registLevel = registLevel.trim().ifBlank { null },
                        registFee = registFee,
                    ),
                )
            }.onSuccess {
                loadAdminDoctors()
                toast("已保存 $doctorId 的资料")
                onDone(true, "")
            }.onFailure { error -> onDone(false, error.message ?: "保存失败") }
        }
    }

    fun loadAnnouncements(targetRole: String? = null) {
        val state = _ui.value
        val session = state.session ?: return
        val base = state.config.baseUrl
        viewModelScope.launch {
            runCatching { repo.announcements(base, session.token, targetRole) }
                .onSuccess { list -> _ui.update { it.copy(announcements = list) } }
                .onFailure { /* 公告非关键路径，静默失败 */ }
        }
    }

    fun publishAnnouncement(
        title: String,
        content: String,
        targetRole: String,
        onDone: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        if (title.isBlank()) return onDone(false, "请填写公告标题")
        if (content.isBlank()) return onDone(false, "请填写公告内容")
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        viewModelScope.launch {
            runCatching { repo.publishAnnouncement(base, token, AnnouncementCreateDto(title.trim(), content.trim(), targetRole)) }
                .onSuccess {
                    toast("公告已发布")
                    loadAnnouncements()
                    onDone(true, "公告已发布")
                }
                .onFailure { error -> onDone(false, error.message ?: "发布失败") }
        }
    }

    fun roleLabel(code: String?): String = when (code?.uppercase()) {
        "ADMIN" -> "管理员"
        "DOCTOR" -> "医生"
        "PHARMACIST" -> "药房"
        "PATIENT" -> "患者"
        else -> code.orEmpty()
    }

    /* ---------- 管理员：角色权限 ---------- */

    fun loadRolesPermissions() {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(permissionsLoading = true) }
            val current = _ui.value.staff
            val perms = runCatching { repo.permissions(base, token) }
            val roles = runCatching { repo.roles(base, token) }
            updateStaff {
                it.copy(
                    permissions = perms.getOrElse { current.permissions },
                    roles = roles.getOrElse { current.roles },
                    permissionsLoading = false,
                )
            }
            if (perms.isFailure && roles.isFailure) {
                toast("角色权限加载失败：${perms.exceptionOrNull()?.message ?: "请检查后端"}")
            }
        }
    }

    fun saveRolePermissions(code: String, perms: List<String>, onDone: (Boolean, String) -> Unit = { _, _ -> }) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        viewModelScope.launch {
            runCatching { repo.updateRolePermissions(base, token, code, perms) }
                .onSuccess { after ->
                    updateStaff { s ->
                        s.copy(roles = s.roles.map { if (it.roleCode == code) it.copy(permissions = after) else it })
                    }
                    onDone(true, "")
                    toast("已保存「${roleLabel(code)}」权限，该角色用户需重新登录")
                }
                .onFailure { error -> onDone(false, error.message ?: "保存失败") }
        }
    }

    /* ---------- 管理员：运营统计 ---------- */

    fun loadAdminStats(range: String = _ui.value.staff.statsRange, days: Int = _ui.value.staff.statsDays) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(statsLoading = true, statsRange = range, statsDays = days) }
            val overview = runCatching { repo.statsOverview(base, token, range) }
            val analytics = runCatching { repo.statsAnalytics(base, token, days) }
            val hourly = runCatching { repo.statsHourly(base, token, null) }
            val pharmacy = runCatching { repo.pharmacyStats(base, token) }
            updateStaff {
                it.copy(
                    overview = overview.getOrNull() ?: it.overview,
                    analytics = analytics.getOrNull() ?: it.analytics,
                    hourly = hourly.getOrNull() ?: it.hourly,
                    pharmacyStats = pharmacy.getOrNull() ?: it.pharmacyStats,
                    statsLoading = false,
                )
            }
            if (overview.isFailure && analytics.isFailure) {
                toast("统计数据加载失败：${overview.exceptionOrNull()?.message ?: "请检查后端"}")
            }
        }
    }

    /* ---------- 管理员：排班管理 ---------- */

    fun loadDirectoryDoctors() {
        if (_ui.value.staff.doctorsDir.isNotEmpty()) return
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            runCatching { repo.directoryDoctors(base, token) }
                .onSuccess { list -> updateStaff { it.copy(doctorsDir = list) } }
                .onFailure { error -> toast("医生目录加载失败：${error.message}") }
        }
    }

    fun loadSchedules(doctorId: String?, date: String) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            updateStaff { it.copy(schedulesDoctorId = doctorId, schedulesDate = date, schedulesLoading = true) }
            runCatching { repo.schedules(base, token, doctorId, date, date) }
                .onSuccess { list ->
                    updateStaff {
                        if (it.schedulesDoctorId == doctorId && it.schedulesDate == date) {
                            it.copy(schedules = list.sortedWith(compareBy({ s -> s.slotTime ?: "" })), schedulesLoading = false)
                        } else it.copy(schedulesLoading = false)
                    }
                }
                .onFailure { error ->
                    updateStaff { it.copy(schedulesLoading = false) }
                    toast("排班加载失败：${error.message}")
                }
        }
    }

    fun generateSchedules(
        doctorId: String,
        workDate: String,
        capacity: Int,
        enabled: Boolean = true,
        onDone: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        val (base, token) = staffSession() ?: return onDone(false, "未连接后端")
        if (doctorId.isBlank()) return onDone(false, "请先选择医生")
        if (capacity !in 1..200) return onDone(false, "每格号源容量需在 1~200 之间")
        viewModelScope.launch {
            runCatching { repo.generateSchedules(base, token, doctorId, workDate, capacity, enabled) }
                .onSuccess {
                    onDone(true, "")
                    toast("已生成 $workDate 的 16 个号源格（每格 $capacity 个）")
                    loadSchedules(doctorId, workDate)
                }
                .onFailure { error ->
                    onDone(false, error.message ?: "号源生成失败")
                }
        }
    }

    fun setScheduleEnabled(item: ScheduleSummaryDto, enabled: Boolean) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            runCatching {
                repo.updateSchedule(
                    base, token, item.id, item.doctorId.orEmpty(), item.workDate.orEmpty(),
                    item.period, item.capacity, enabled, item.slotTime,
                )
            }.onSuccess {
                toast("${item.slotLabel ?: item.slotTime.orEmpty()} 已${if (enabled) "启用" else "停用"}")
                loadSchedules(_ui.value.staff.schedulesDoctorId, _ui.value.staff.schedulesDate ?: java.time.LocalDate.now().toString())
            }.onFailure { toast("更新失败：${it.message}") }
        }
    }

    fun deleteSchedule(item: ScheduleSummaryDto) {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            runCatching { repo.deleteSchedule(base, token, item.id) }
                .onSuccess {
                    updateStaff { s -> s.copy(schedules = s.schedules.filterNot { it.id == item.id }) }
                    toast("已删除 ${item.slotLabel ?: item.slotTime.orEmpty()} 号源格")
                }
                .onFailure { toast("删除失败：${it.message}") }
        }
    }

    fun resetBackendDemo() {
        val (base, token) = staffSession() ?: return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            runCatching { repo.resetBackendDemo(base, token) }
                .onSuccess {
                    _ui.update { it.copy(busy = false) }
                    toast("后端演示数据已重置")
                    loadAdminHome()
                    loadUsersSummary()
                    loadAdminUsers(_ui.value.staff.usersRole)
                }
                .onFailure {
                    _ui.update { it.copy(busy = false) }
                    toast("重置失败：${it.message}")
                }
        }
    }

    /** 获取（或刷新）图形验证码；服务端连续失败达阈值后会要求。 */
    fun refreshCaptcha() {
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            loadCaptcha()
            _ui.update { it.copy(busy = false) }
        }
    }

    private suspend fun loadCaptcha() {
        val captcha = runCatching { repo.captcha(_ui.value.config.baseUrl) }.getOrNull()
        val captchaId = captcha?.captchaId
        val image = captcha?.imageBase64
        if (captchaId.isNullOrBlank() || image.isNullOrBlank()) {
            _ui.update { it.copy(message = "验证码获取失败，请检查后端地址") }
            return
        }
        _ui.update {
            it.copy(
                captchaRequired = true,
                captchaId = captchaId,
                captchaImageBase64 = image,
            )
        }
    }

    /**
     * 本人资料同步：姓名 / 手机号 / 邮箱写回后端账号，并刷新本地会话，
     * 让「我的」页顶部姓名、首页问候语立刻变成新值（以前只写本地缓存，界面纹丝不动）。
     */
    fun syncProfileToServer(
        realName: String,
        phone: String,
        email: String,
        onDone: (Boolean, String) -> Unit = { _, _ -> },
    ) {
        val state = _ui.value
        val session = state.session ?: run { onDone(false, "请先登录"); return }
        val name = realName.trim().ifBlank { session.user.realName }
        val nextPhone = phone.trim().ifBlank { null }
        val nextEmail = email.trim().ifBlank { null }
        val localUser = session.user.copy(realName = name, phoneNumber = nextPhone, email = nextEmail)
        val localSession = session.copy(user = localUser)
        if (localUser == session.user) {
            onDone(true, "")
            return
        }

        // 先本地生效：断网或后端拒绝时，界面至少显示用户刚填的内容，同时提示未同步。
        _ui.update { it.copy(session = localSession) }

        if (state.config.demoMode) {
            viewModelScope.launch { repo.saveSession(localSession) }
            onDone(true, "")
            return
        }

        viewModelScope.launch {
            repo.saveSession(localSession)
            runCatching {
                repo.updateMyProfile(
                    state.config.baseUrl,
                    session.token,
                    ProfileUpdateDto(name, nextPhone, nextEmail),
                )
            }.onSuccess { updated ->
                val fresh = session.copy(user = updated)
                repo.saveSession(fresh)
                _ui.update { it.copy(session = fresh, message = "资料已保存") }
                onDone(true, "")
            }.onFailure { error ->
                toast("资料已保存在本机，同步服务器失败：${error.message ?: "网络异常"}")
                onDone(false, error.message ?: "资料同步失败")
            }
        }
    }

    /** 修改当前账号密码；成功后其它设备的会话会被后端撤销，当前设备保持登录。 */
    fun changePassword(
        oldPassword: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (Boolean, String) -> Unit,
    ) {
        if (oldPassword.isBlank()) {
            onResult(false, "请输入原密码")
            return
        }
        if (newPassword.length < 8 || !newPassword.any { it.isLetter() } || !newPassword.any { it.isDigit() }) {
            onResult(false, "新密码需 8~64 位，且同时包含字母和数字")
            return
        }
        if (newPassword != confirmPassword) {
            onResult(false, "两次输入的新密码不一致")
            return
        }
        viewModelScope.launch {
            val session = repo.currentSession()
            if (session == null) {
                onResult(false, "登录状态已失效，请重新登录")
                return@launch
            }
            runCatching {
                repo.changePassword(_ui.value.config.baseUrl, session.token, oldPassword, newPassword)
            }.onSuccess {
                onResult(true, "密码已修改")
            }.onFailure {
                onResult(false, it.message ?: "密码修改失败")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.clearSession()
            _ui.update { AppUiState(loading = false, guest = false, config = it.config, online = it.online, departments = repo.departments(), doctors = repo.doctors(null)) }
        }
    }

    /** 游客浏览：不建会话，只放开页面浏览；具体功能入口会跳回登录。 */
    fun enterGuest() {
        _ui.update {
            it.copy(
                guest = true,
                session = null,
                message = null,
                appointments = emptyList(),
                queue = null,
                plans = emptyList(),
                checkIns = emptyList(),
                messages = emptyList(),
            )
        }
    }

    /** 游客点了需要登录的功能。 */
    fun requireLoginTip() {
        toast("请先登录后再使用该功能")
    }

    /** 页面设计稿阶段的占位入口提示（功能尚未接后端）。 */
    fun comingSoon(name: String) {
        toast("「$name」正在建设中，敬请期待")
    }

    fun saveConnection(baseUrl: String, demoMode: Boolean) {
        viewModelScope.launch {
            val normalized = ApiFactory.normalize(baseUrl.trim().ifBlank { _ui.value.config.baseUrl })
            // 服务地址不再限制主机，只在格式不合法时提示。
            if (!demoMode) {
                ApiFactory.cleartextWarning(normalized)?.let { warning ->
                    toast(warning)
                    return@launch
                }
            }
            val config = AppConfig(normalized, demoMode)
            repo.saveConfig(config)
            val online = if (demoMode) false else repo.serverReachable(normalized)
            _ui.update { it.copy(config = config, online = online, message = if (demoMode) "已切换到演示模式" else "已保存地址，后端${if (online) "在线" else "离线"}") }
        }
    }

    /* ---------------- 挂号 ---------------- */

    fun selectDepartment(code: String) {
        _ui.update {
            it.copy(
                selectedDeptCode = code,
                selectedDoctorId = null,
                selectedDate = null,
                selectedSlot = null,
                daySlots = null,
                doctors = repo.doctors(code),
            )
        }
    }

    fun selectDoctor(id: String) {
        val dates = bookingDates()
        _ui.update {
            it.copy(
                selectedDoctorId = id,
                selectedDate = null,
                selectedSlot = null,
                daySlots = null,
                slotDates = dates,
            )
        }
        loadDaySlots(dates.first())
    }

    fun selectDate(date: String) = loadDaySlots(date)

    fun selectSlot(cell: SlotCell) = _ui.update { it.copy(selectedSlot = cell) }

    /** 挂号可选日期：今天起 7 天，与后端排班覆盖范围一致。 */
    private fun bookingDates(): List<String> =
        (0..6).map { java.time.LocalDate.now().plusDays(it.toLong()).toString() }

    /** 拉取某天的 30 分钟号源：在线读后端真实排班，离线走本地兜底。 */
    private fun loadDaySlots(date: String) {
        val doctorId = _ui.value.selectedDoctorId ?: return
        _ui.update { it.copy(selectedDate = date, selectedSlot = null, slotsLoading = true) }
        viewModelScope.launch {
            val state = _ui.value
            val online = state.online && !state.config.demoMode
            val data = repo.daySlots(state.config.baseUrl, online, doctorId, date)
            _ui.update {
                if (it.selectedDate == date) it.copy(daySlots = data, slotsLoading = false)
                else it.copy(slotsLoading = false)
            }
        }
    }

    /** 换医生：回到当前科室的医生列表 */
    fun backToDoctors() = _ui.update {
        it.copy(selectedDoctorId = null, selectedDate = null, selectedSlot = null, daySlots = null)
    }

    /** 重选科室：回到科室列表 */
    fun backToDepartments() = _ui.update {
        it.copy(
            selectedDeptCode = null,
            selectedDoctorId = null,
            selectedDate = null,
            selectedSlot = null,
            daySlots = null,
            doctors = emptyList(),
        )
    }

    fun book() {
        val state = _ui.value
        val doctor = repo.doctorById(state.selectedDoctorId)
        val slot = state.selectedSlot
        val date = state.selectedDate
        if (doctor == null || slot == null || date == null) {
            toast("请选择医生与就诊时段")
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            val dept = repo.departmentByCode(doctor.departmentCode)
            val online = state.online && !state.config.demoMode
            repo.book(state.config.baseUrl, online, date, slot, doctor, dept)
                .onSuccess { appointment ->
                    refreshBusiness()
                    val queueTip = appointment.queueNumber.takeIf { it.isNotBlank() && it != "--" }
                        ?.let { "，排队号 $it" }.orEmpty()
                    _ui.update {
                        it.copy(
                            busy = false,
                            selectedSlot = null,
                            message = "预约成功：${appointment.departmentName} ${appointment.date} ${appointment.period}$queueTip",
                        )
                    }
                    // 重新拉号源，让刚占掉的格立刻反映最新余量。
                    loadDaySlots(date)
                }
                .onFailure { error ->
                    _ui.update {
                        it.copy(
                            busy = false,
                            message = error.message ?: "挂号失败，请稍后重试",
                        )
                    }
                }
        }
    }

    fun cancelAppointment(id: String) {
        viewModelScope.launch {
            val state = _ui.value
            val online = state.online && !state.config.demoMode
            val ok = repo.cancel(state.config.baseUrl, online, id)
            refreshBusiness()
            toast(if (ok) "已取消该预约，挂号费将原路退回" else "取消失败，请稍后重试")
        }
    }

    /* ---------------- 用药打卡 ---------------- */

    fun toggleCheckIn(planId: String, slot: Int) {
        viewModelScope.launch {
            if (planId.startsWith(HisRepository.HIS_PLAN_PREFIX)) {
                // 后端真实计划：打卡走 PUT /medication-plans/{id}/check-in，不支持撤销
                val today = java.time.LocalDate.now().toString()
                val done = _ui.value.checkIns
                    .filter { it.planId == planId && it.date == today }
                    .map { it.slot }
                    .toSet()
                if (slot in done) {
                    toast("服务端打卡记录不支持撤销")
                    return@launch
                }
                val state = _ui.value
                val online = state.online && !state.config.demoMode
                repo.checkInMedication(state.config.baseUrl, online, planId)
                    .onSuccess {
                        refreshBusiness()
                        toast("打卡成功，已记录本次服药")
                    }
                    .onFailure { error -> toast(error.message ?: "打卡失败，请稍后重试") }
                return@launch
            }
            if (repo.toggleCheckIn(planId, slot)) {
                _ui.update { it.copy(checkIns = repo.checkIns()) }
            } else {
                val today = java.time.LocalDate.now().toString()
                val done = _ui.value.checkIns
                    .filter { it.planId == planId && it.date == today }
                    .map { it.slot }
                    .toSet()
                if (slot in done) {
                    toast("撤销打卡要从最后一次开始，请先撤销第 ${(done.maxOrNull() ?: slot) + 1} 次")
                } else {
                    val next = (0..slot).firstOrNull { it !in done } ?: slot
                    toast("请先完成第 ${next + 1} 次打卡，再打第 ${slot + 1} 次")
                }
            }
        }
    }

    /* ---------------- 在线咨询 ---------------- */

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val state = _ui.value
        val isDemo = state.config.demoMode || state.session?.demo == true
        viewModelScope.launch {
            if (!isDemo) {
                // 真实模式的在线问诊回复以后端/医生端消息为准，本地不生成自动回复。
                _ui.update { it.copy(messages = emptyList()) }
                return@launch
            }
            repo.sendMessage(text)
            val list = repo.messages().toMutableList()
            val reply = autoReply(text)
            if (reply != null) {
                list.add(reply)
                repo.saveMessages(list)
            }
            _ui.update { it.copy(messages = list) }
        }
    }

    private fun autoReply(text: String): ConsultMessage? {
        val answer = when {
            text.contains("发烧") || text.contains("发热") ->
                "请先测量体温并多饮水；若超过 38.5℃ 或持续 3 天不退，请尽快到发热门诊就诊。"
            text.contains("咳嗽") || text.contains("咽") ->
                "注意休息、保持室内湿度；若出现呼吸困难或痰中带血，请立即就医。"
            text.contains("药") || text.contains("服用") ->
                "请按处方剂量服用，不要自行加量；出现皮疹、胸闷等不适请停药并联系医生。"
            text.contains("挂号") || text.contains("预约") ->
                "可在首页「挂号预约」选择科室与时段，支付后按候诊叫号就诊。"
            text.contains("谢谢") || text.contains("好的") -> "不客气，祝您早日康复。"
            else -> null
        } ?: return null
        return ConsultMessage(
            id = "C" + System.currentTimeMillis(),
            fromDoctor = true,
            text = answer,
            time = java.time.LocalTime.now().toString().take(5),
        )
    }

    /* ---------------- 智能分诊 ---------------- */

    /** 小蓉助手对话：转发到后端 AI（DeepSeek）；离线或失败返回 null，由本地规则兜底。 */
    suspend fun xiaorongChat(message: String): String? {
        val state = _ui.value
        if (state.config.demoMode) return null
        var online = state.online
        if (!online) {
            // 启动时的健康检查可能因冷启动超时误判离线：发消息前再探一次，通了就恢复在线状态。
            online = repo.serverReachable(state.config.baseUrl)
            if (online) _ui.update { it.copy(online = true) }
        }
        if (!online) return null
        return repo.xiaorongChat(state.config.baseUrl, true, message)
    }

    fun runTriage(name: String, gender: String, age: String, symptom: String) {
        if (symptom.isBlank()) {
            toast("请描述症状")
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            val state = _ui.value
            val result = repo.triage(state.config.baseUrl, state.online && !state.config.demoMode, name, gender, age, symptom)
            _ui.update { it.copy(busy = false, triage = result) }
        }
    }

    fun clearTriage() = _ui.update { it.copy(triage = null) }

    /* ---------------- 扫码确认登录电脑网页端 ---------------- */

    /**
     * 上报扫码结果：仅调用后端 scan 接口（使用当前 App 登录令牌），
     * 成功后进入 Scanned 状态等待用户确认。演示模式 / 未登录直接拒绝。
     */
    fun scanQrTicket(ticket: String) {
        val current = _ui.value
        if (current.qrLogin is QrLoginState.Scanning ||
            current.qrLogin is QrLoginState.Confirming ||
            current.qrLogin is QrLoginState.Scanned ||
            current.qrLogin is QrLoginState.Confirmed
        ) {
            return
        }
        val session = current.session
        if (session == null) {
            _ui.update { it.copy(qrLogin = QrLoginState.Failed("请先登录后再扫码确认电脑端登录", needLogin = true)) }
            return
        }
        if (session.demo) {
            _ui.update { it.copy(qrLogin = QrLoginState.Failed("演示模式不支持扫码登录")) }
            return
        }
        _ui.update { it.copy(qrLogin = QrLoginState.Scanning) }
        viewModelScope.launch {
            if (repo.demoMode()) {
                _ui.update { it.copy(qrLogin = QrLoginState.Failed("演示模式不支持扫码登录")) }
                return@launch
            }
            val state = _ui.value
            val active = state.session
            if (active == null) {
                _ui.update { it.copy(qrLogin = QrLoginState.Failed("请先登录后再扫码确认电脑端登录", needLogin = true)) }
                return@launch
            }
            val device = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
            runCatching { repo.qrScan(state.config.baseUrl, active.token, ticket, device) }
                .onSuccess { dto ->
                    val user = active.user
                    _ui.update {
                        it.copy(
                            qrLogin = QrLoginState.Scanned(
                                ticket = ticket,
                                portal = dto.portal?.takeIf { p -> p.isNotBlank() } ?: "staff",
                                expiresInSeconds = (dto.expiresInSeconds ?: 120).coerceAtLeast(1),
                                userName = user.realName.ifBlank { user.username },
                                userAccount = user.loginCode.ifBlank { user.email.orEmpty() }
                                    .ifBlank { user.phoneNumber.orEmpty() }
                                    .ifBlank { user.username },
                                roleLabel = user.roleLabel,
                            )
                        )
                    }
                }
                .onFailure { err ->
                    if (err is CancellationException) return@onFailure
                    _ui.update {
                        it.copy(qrLogin = QrLoginState.Failed(err.message?.takeIf { m -> m.isNotBlank() } ?: "扫码确认失败，请稍后重试"))
                    }
                }
        }
    }

    /**
     * 确认 / 取消电脑端登录：approve=true 确认登录，false 取消。
     * 成功后 App 自身保持原登录账号与会话，不用后端返回状态覆盖本地会话。
     */
    fun confirmQrLogin(approve: Boolean) {
        val state = _ui.value
        val scanned = state.qrLogin as? QrLoginState.Scanned ?: return
        val session = state.session
        if (session == null) {
            _ui.update { it.copy(qrLogin = QrLoginState.Failed("请先登录后再扫码确认电脑端登录", needLogin = true)) }
            return
        }
        if (session.demo) {
            _ui.update { it.copy(qrLogin = QrLoginState.Failed("演示模式不支持扫码登录")) }
            return
        }
        _ui.update { it.copy(qrLogin = QrLoginState.Confirming(scanned)) }
        viewModelScope.launch {
            if (repo.demoMode()) {
                _ui.update { it.copy(qrLogin = QrLoginState.Failed("演示模式不支持扫码登录")) }
                return@launch
            }
            runCatching { repo.qrConfirm(state.config.baseUrl, session.token, scanned.ticket, approve) }
                .onSuccess { dto ->
                    val portal = dto.portal?.takeIf { it.isNotBlank() } ?: scanned.portal
                    if (approve) {
                        _ui.update { it.copy(qrLogin = QrLoginState.Confirmed(portal)) }
                    } else {
                        _ui.update { it.copy(qrLogin = QrLoginState.Idle, message = "已取消本次电脑端登录") }
                    }
                }
                .onFailure { err ->
                    if (err is CancellationException) return@onFailure
                    _ui.update {
                        it.copy(qrLogin = QrLoginState.Failed(err.message?.takeIf { m -> m.isNotBlank() } ?: "确认登录失败，请稍后重试"))
                    }
                }
        }
    }

    /** 重置扫码登录状态（关闭弹窗、离开扫码页或重新扫描）。 */
    fun resetQrLoginState() = _ui.update { it.copy(qrLogin = QrLoginState.Idle) }

    fun resetData() {
        viewModelScope.launch {
            repo.resetBusinessData()
            refreshBusiness()
            toast("演示数据已重置")
        }
    }

    fun consumeMessage() = _ui.update { it.copy(message = null) }

    private fun toast(text: String) = _ui.update { it.copy(message = text) }

    class Factory(private val repo: HisRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = AppViewModel(repo) as T
    }
}