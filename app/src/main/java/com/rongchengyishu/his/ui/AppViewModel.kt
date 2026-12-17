package com.rongchengyishu.his.ui

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rongchengyishu.his.data.CaptchaRequiredException
import com.rongchengyishu.his.data.HisRepository
import com.rongchengyishu.his.data.model.AppConfig
import com.rongchengyishu.his.data.model.Appointment
import com.rongchengyishu.his.data.model.CheckInRecord
import com.rongchengyishu.his.data.model.ConsultMessage
import com.rongchengyishu.his.data.model.ConflictWarningDto
import com.rongchengyishu.his.data.model.DaySlots
import com.rongchengyishu.his.data.model.Department
import com.rongchengyishu.his.data.model.DiagnosisSaveDto
import com.rongchengyishu.his.data.model.Doctor
import com.rongchengyishu.his.data.model.DoctorAiRequestDto
import com.rongchengyishu.his.data.model.DoctorAiResponseDto
import com.rongchengyishu.his.data.model.DoctorRegDto
import com.rongchengyishu.his.data.model.InventoryDrugDto
import com.rongchengyishu.his.data.model.MedicalRecordDto
import com.rongchengyishu.his.data.model.MedicationItemDto
import com.rongchengyishu.his.data.model.MedicationPlan
import com.rongchengyishu.his.data.model.PatientRegisterDto
import com.rongchengyishu.his.data.model.PrescriptionSaveDto
import com.rongchengyishu.his.data.model.QueueTicket
import com.rongchengyishu.his.data.model.ScheduleRowDto
import com.rongchengyishu.his.data.model.Session
import com.rongchengyishu.his.data.model.SlotCell
import com.rongchengyishu.his.data.model.StaffCreateDto
import com.rongchengyishu.his.data.model.StatsOverview
import com.rongchengyishu.his.data.model.TriageResult
import com.rongchengyishu.his.data.model.User
import com.rongchengyishu.his.data.remote.ApiFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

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
    val plans: List<MedicationPlan> = emptyList(),
    val checkIns: List<CheckInRecord> = emptyList(),
    /** 用药页数据来自后端真实计划（true）还是本地演示流转（false）。 */
    val medicationFromServer: Boolean = false,
    val messages: List<ConsultMessage> = emptyList(),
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
    // ---- 医生工作台 ----
    val doctorQueue: List<DoctorRegDto> = emptyList(),
    val doctorQueueLoading: Boolean = false,
    val doctorSchedules: List<ScheduleRowDto> = emptyList(),
    val doctorRecord: MedicalRecordDto? = null,
    val doctorRecordLoading: Boolean = false,
    val doctorDrugs: List<InventoryDrugDto> = emptyList(),
    val doctorAdvice: String? = null,
    val doctorAdviceLoading: Boolean = false,
    val doctorSaving: Boolean = false,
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

    private suspend fun refreshBusiness() {
        val state = _ui.value
        val online = state.online && !state.config.demoMode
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

    /** 管理员端：开通医生 / 药房账号。 */
    fun createStaffAccount(
        realName: String,
        email: String,
        roleCode: String,
        deptName: String,
        registLevel: String,
        password: String,
    ) {
        val token = _ui.value.session?.token ?: return toast("请先登录管理员账号")
        if (realName.isBlank()) return toast("请输入姓名")
        if (!email.trim().matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) return toast("请输入正确的邮箱")
        if (!password.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$"))) {
            return toast("初始密码需 8~64 位且同时包含字母与数字")
        }
        if (roleCode == "DOCTOR" && (deptName.isBlank() || registLevel.isBlank())) {
            return toast("医生账号需填写科室与号别")
        }
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            runCatching {
                repo.createStaff(
                    baseUrl = _ui.value.config.baseUrl,
                    token = token,
                    body = StaffCreateDto(
                        realName = realName.trim(),
                        email = email.trim().lowercase(),
                        password = password,
                        roleCode = roleCode,
                        deptName = deptName.trim().takeIf { it.isNotEmpty() },
                        registLevel = registLevel.trim().takeIf { it.isNotEmpty() },
                    ),
                )
            }.onSuccess { created ->
                _ui.update { it.copy(busy = false, message = "已开通：${created.loginCode}（${created.roleLabel}）") }
                loadStaffAccounts()
            }.onFailure { error ->
                _ui.update { it.copy(busy = false, message = "开通失败：${error.message}") }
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
            // 非白名单域名的明文 HTTP 会被系统拦截：给出明确提示，不静默保存失败。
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
            repo.book(
                state.config.baseUrl,
                online,
                date,
                slot,
                doctor,
                dept,
                patientName = com.rongchengyishu.his.data.demo.PatientCenterStore.selectedMember?.name,
            )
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
        viewModelScope.launch {
            repo.sendMessage(text)
            val list = repo.messages().toMutableList()
            // 演示模式：医生自动回复，体现问诊闭环
            if (list.isNotEmpty()) {
                val reply = autoReply(text)
                if (reply != null) {
                    list.add(reply)
                    repo.saveMessages(list)
                }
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

    /* ---------------- 医生工作台 ---------------- */

    /** 加载今日接诊队列与未来 7 天排班；status 为空表示全部。 */
    fun loadDoctorWorkbench(status: Int? = null) {
        val state = _ui.value
        val session = state.session ?: return
        if (state.guest) return
        val baseUrl = state.config.baseUrl
        viewModelScope.launch {
            _ui.update { it.copy(doctorQueueLoading = true) }
            val queue = runCatching {
                repo.doctorRegistrations(baseUrl, session.token, status, null)
            }.onFailure { toast(it.message ?: "加载接诊列表失败") }.getOrDefault(emptyList())
            val today = LocalDate.now().toString()
            val doctorId = session.user.doctorId?.takeIf { it.isNotBlank() } ?: session.user.loginCode
            val schedules = runCatching {
                repo.doctorSchedules(baseUrl, session.token, doctorId, today, LocalDate.now().plusDays(7).toString())
            }.getOrDefault(emptyList())
            _ui.update { it.copy(doctorQueue = queue, doctorSchedules = schedules, doctorQueueLoading = false) }
        }
    }

    fun doctorCheckIn(id: Int, onChecked: () -> Unit = {}) {
        val state = _ui.value
        val session = state.session ?: return
        val baseUrl = state.config.baseUrl
        viewModelScope.launch {
            runCatching { repo.checkInRegistration(baseUrl, session.token, id) }
                .onSuccess {
                    toast("${it.realname.ifBlank { "患者" }} 签到成功")
                    onChecked()
                }
                .onFailure { toast(it.message ?: "签到失败") }
            loadDoctorWorkbench()
        }
    }

    fun loadDoctorRecord(patientUserId: Int) {
        val state = _ui.value
        val session = state.session ?: return
        val baseUrl = state.config.baseUrl
        viewModelScope.launch {
            _ui.update { it.copy(doctorRecordLoading = true) }
            val record = runCatching { repo.medicalRecord(baseUrl, session.token, patientUserId) }
                .onFailure { toast(it.message ?: "加载病历失败") }
                .getOrNull()
            _ui.update { it.copy(doctorRecord = record, doctorRecordLoading = false) }
        }
    }

    fun searchDoctorDrugs(keyword: String) {
        val state = _ui.value
        val session = state.session ?: return
        val baseUrl = state.config.baseUrl
        viewModelScope.launch {
            val drugs = runCatching { repo.medicationInventory(baseUrl, session.token, keyword) }
                .onFailure { toast(it.message ?: "加载药品失败") }
                .getOrDefault(emptyList())
            _ui.update { it.copy(doctorDrugs = drugs) }
        }
    }

    fun requestDoctorAdvice(patientName: String, gender: String, age: String, diagnosis: String, symptom: String) {
        val state = _ui.value
        val session = state.session ?: return
        val baseUrl = state.config.baseUrl
        viewModelScope.launch {
            _ui.update { it.copy(doctorAdviceLoading = true, doctorAdvice = null) }
            val advice = runCatching {
                repo.doctorMedicationAdvice(
                    baseUrl,
                    session.token,
                    DoctorAiRequestDto(
                        patientName = patientName,
                        gender = gender,
                        age = age,
                        currentDiagnosis = diagnosis,
                        symptomSummary = symptom,
                    ),
                )
            }.onFailure { err ->
                _ui.update { it.copy(doctorAdviceLoading = false) }
                toast(err.message ?: "AI 建议生成失败")
            }.getOrNull()
            val text = advice?.primary?.takeIf { it.isNotBlank() }
                ?: advice?.rawContent?.takeIf { it.isNotBlank() }
                ?: advice?.secondary?.takeIf { it.isNotBlank() }
            _ui.update { it.copy(doctorAdvice = text, doctorAdviceLoading = false) }
        }
    }

    /** 保存诊断并发起真实处方；回调返回是否成功。 */
    fun saveDoctorVisit(
        regId: Int,
        diagnosis: String,
        items: List<MedicationItemDto>,
        onDone: (Boolean) -> Unit,
    ) {
        val state = _ui.value
        val session = state.session ?: return
        val baseUrl = state.config.baseUrl
        viewModelScope.launch {
            var ok = true
            var warnings = emptyList<ConflictWarningDto>()
            runCatching {
                warnings = repo.saveDiagnosis(baseUrl, session.token, regId, DiagnosisSaveDto(diagnosis, medicationItems = items, drugPrice = items.sumOf { (it.unitPrice ?: 0.0) * it.quantity }, purchaseType = 0))
            }.onFailure {
                ok = false
                toast(it.message ?: "保存诊断失败")
            }
            if (ok && items.isNotEmpty()) {
                runCatching {
                    repo.savePrescription(baseUrl, session.token, regId, PrescriptionSaveDto(items))
                }.onFailure {
                    ok = false
                    toast(it.message ?: "保存处方失败")
                }
            }
            if (ok) {
                val warning = warnings.firstOrNull()
                toast(
                    if (warning != null) "已保存，留意用药提醒：${warning.guidance}"
                    else "接诊完成，处方已送药房"
                )
            }
            _ui.update { it.copy(doctorSaving = false) }
            if (ok) loadDoctorWorkbench()
            onDone(ok)
        }
    }

    fun closeConsultSession(id: Int) {
        val state = _ui.value
        val session = state.session ?: return
        val baseUrl = state.config.baseUrl
        viewModelScope.launch {
            runCatching { repo.closeConsultSession(baseUrl, session.token, id) }
                .onSuccess { toast("会话已结束") }
                .onFailure { toast(it.message ?: "关闭会话失败") }
        }
    }

    private fun toast(text: String) = _ui.update { it.copy(message = text) }

    class Factory(private val repo: HisRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = AppViewModel(repo) as T
    }
}