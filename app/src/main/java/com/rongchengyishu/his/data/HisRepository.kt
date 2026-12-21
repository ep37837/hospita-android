package com.rongchengyishu.his.data

import com.rongchengyishu.his.data.demo.DemoData
import com.rongchengyishu.his.data.demo.ConsultStore
import com.rongchengyishu.his.data.demo.DemoRxStore
import com.rongchengyishu.his.data.demo.NotificationStore
import com.rongchengyishu.his.data.demo.PatientCenterStore
import com.rongchengyishu.his.data.demo.TriageRules
import com.rongchengyishu.his.data.local.AppStore
import com.rongchengyishu.his.data.model.MedicalRecordDto
import com.rongchengyishu.his.data.model.ScheduleRowDto
import com.rongchengyishu.his.data.model.AdviceRequestDto
import com.rongchengyishu.his.data.model.AnnouncementCreateDto
import com.rongchengyishu.his.data.model.AnnouncementDto
import com.rongchengyishu.his.data.model.AiResponseDto
import com.rongchengyishu.his.data.model.DoctorUpdateRequestDto
import com.rongchengyishu.his.data.model.ApiEnvelope
import com.rongchengyishu.his.data.model.AppConfig
import com.rongchengyishu.his.data.model.Appointment
import com.rongchengyishu.his.data.model.CaptchaDto
import com.rongchengyishu.his.data.model.ChangePasswordDto
import com.rongchengyishu.his.data.model.CheckInRecord
import com.rongchengyishu.his.data.model.ConsultMessage
import com.rongchengyishu.his.data.model.DaySlots
import com.rongchengyishu.his.data.model.Department
import com.rongchengyishu.his.data.model.Doctor
import com.rongchengyishu.his.data.model.LoginRequestDto
import com.rongchengyishu.his.data.model.MedicationPlan
import com.rongchengyishu.his.data.model.MyAppointmentDto
import com.rongchengyishu.his.data.model.PageResultDto
import com.rongchengyishu.his.data.model.ProfileUpdateDto
import com.rongchengyishu.his.data.model.RegistrationCreateDto
import com.rongchengyishu.his.data.model.isWaiting
import com.rongchengyishu.his.data.model.toAppointment
import com.rongchengyishu.his.data.model.PatientRegisterDto
import com.rongchengyishu.his.data.model.PatientRegisterResponseDto
import com.rongchengyishu.his.data.model.XiaorongChatRequestDto
import com.rongchengyishu.his.data.model.QueueNode
import com.rongchengyishu.his.data.model.QrConfirmRequestDto
import com.rongchengyishu.his.data.model.QrScanRequestDto
import com.rongchengyishu.his.data.model.QrStatusDto
import com.rongchengyishu.his.data.model.QueueTicket
import com.rongchengyishu.his.data.model.Session
import com.rongchengyishu.his.data.model.SlotCell
import com.rongchengyishu.his.data.model.SlotState
import com.rongchengyishu.his.data.model.EmailCodeSendRequestDto
import com.rongchengyishu.his.data.model.ResetPasswordRequestDto
import com.rongchengyishu.his.data.model.EmailCodeSendResponseDto
import com.rongchengyishu.his.data.model.SmsCodeSendRequestDto
import com.rongchengyishu.his.data.model.SmsCodeSendResponseDto
import com.rongchengyishu.his.data.model.AccountStatsDto
import com.rongchengyishu.his.data.model.AnalyticsRespDto
import com.rongchengyishu.his.data.model.DaySlotBatchRequestDto
import com.rongchengyishu.his.data.model.DiagnosisItemDto
import com.rongchengyishu.his.data.model.DiagnosisSaveRequestDto
import com.rongchengyishu.his.data.model.DiagnosisSaveResultDto
import com.rongchengyishu.his.data.model.DoctorDirItemDto
import com.rongchengyishu.his.data.model.DoctorMedicationAiRequestDto
import com.rongchengyishu.his.data.model.PrescriptionSaveRequestDto
import com.rongchengyishu.his.data.model.QueueBoardDto
import com.rongchengyishu.his.data.model.HourlyStatsDto
import com.rongchengyishu.his.data.model.InventoryAdjustRequestDto
import com.rongchengyishu.his.data.model.InventoryAdjustResultDto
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
import com.rongchengyishu.his.data.model.StatsOverview
import com.rongchengyishu.his.data.model.TriageResult
import com.rongchengyishu.his.data.model.User
import com.rongchengyishu.his.data.model.UserSummaryDto
import com.rongchengyishu.his.data.remote.ApiFactory
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.URI
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * 服务端要求图形验证码（连续失败达阈值）：UI 需展示验证码并带上 captchaId / captchaCode 重试。
 */
class CaptchaRequiredException(message: String) : Exception(message)

/** 用药页一次刷新拿到的数据：fromServer=true 为后端真实用药计划，false 为本地演示数据。 */
data class MedicationOverview(
    val plans: List<MedicationPlan>,
    val checkIns: List<CheckInRecord>,
    val fromServer: Boolean,
    val demo: Boolean = false,
)

/**
 * 数据仓储：
 * 1) 后端在线时优先走 Retrofit（登录、智能分诊建议）；
 * 2) 仅当用户显式开启演示模式时，才使用本地演示数据；
 *    远程登录失败会直接抛错给 UI，不再静默降级为演示登录。
 */
class HisRepository(
    private val store: AppStore,
    private val defaultBaseUrl: String,
) {

    /** 探测端口跟随兜底地址，避免地址与端口两处各写一个常量。 */
    private val serverPort: Int = runCatching {
        URI(defaultBaseUrl.trim().let { if (it.startsWith("http")) it else "http://$it" }).port
    }.getOrNull()?.takeIf { it > 0 } ?: 8080

    init {
        // 三端共享的就诊流转与咨询会话持久化到本地，重启 App 后自动恢复。
        DemoRxStore.attach(store)
        ConsultStore.attach(store)
        NotificationStore.attach(store)
        PatientCenterStore.attach(store)
    }

    suspend fun config(): AppConfig {
        val saved = store.savedBaseUrl()
        // 手动填过的地址先保留；若已离线（换网段 / 电脑 IP 漂移），重新扫描一次自动发现，
        // 命中后把新地址落盘，避免每次启动都扫一遍。扫描不到仍用原地址。
        val base = if (saved != null && serverReachable(saved)) {
            saved
        } else {
            val discovered = discoverLocalServerUrl()
            if (discovered != defaultBaseUrl && discovered != saved) store.saveBaseUrl(discovered)
            discovered
        }
        // 演示模式不参与后端连通性判断；在线模式下地址仍不可达时，清空旧地址，
        // 下次启动重新走自动发现，避免把一个已失效的旧 IP 一直留在配置里。
        if (!store.demoFlag() && !serverReachable(base)) {
            store.saveBaseUrl(defaultBaseUrl)
        }
        return AppConfig(base, store.demoFlag())
    }

    /**
     * 未手动填写服务地址时，不猜手机本机 IP；改为按手机当前 Wi-Fi 网段和常见教室/家庭网段，
     * 并发探测后端健康检查接口，选中第一个可达的后端。扫描超时返回兜底地址。
     */
    private suspend fun discoverLocalServerUrl(): String = withContext(Dispatchers.IO) {
        val fallback = defaultBaseUrl
        // 主机位分批并发探测，避免一次性给 254 台全部发起请求把启动线程占满。
        val prefixes = collectWifiPrefixes() + listOf("192.168.1", "192.168.0", "192.168.137")
        val hosts = prefixes.distinct().flatMap { prefix ->
            (1..254).map { "$prefix.$it" }
        }
        val results = hosts.chunked(48).flatMap { batch ->
            batch.map { host ->
                async {
                    val url = "http://$host:$serverPort"
                    if (serverReachable(url, 400)) url else null
                }
            }.awaitAll()
        }

        results.firstOrNull() ?: fallback
    }

    /** 取手机当前活动网卡上的 IPv4 前三段，排除回环、链路本地与常见虚拟网卡。 */
    private fun collectWifiPrefixes(): List<String> {
        val candidates = runCatching {
            NetworkInterface.getNetworkInterfaces().toList()
                .filter { it.isUp && !it.isLoopback && !it.isVirtual }
                .flatMap { nic ->
                    val name = nic.displayName.orEmpty()
                    nic.inetAddresses.toList().filter { it is Inet4Address && !it.isLoopbackAddress }
                        .map { name to it.hostAddress.orEmpty() }
                }
                .filter { (name, ip) ->
                    ip.isNotBlank() &&
                        !ip.startsWith("169.254.") &&
                        !name.contains("VMware", true) &&
                        !name.contains("vEthernet", true) &&
                        !name.contains("WSL", true)
                }
                .map { (_, ip) -> ip }
        }.getOrNull().orEmpty()

        return candidates
            .mapNotNull { ip ->
                val parts = ip.split(".")
                if (parts.size == 4) "${parts[0]}.${parts[1]}.${parts[2]}" else null
            }
            .distinct()
    }

    suspend fun saveConfig(config: AppConfig) {
        store.saveBaseUrl(config.baseUrl)
        store.saveSession(store.token(), store.userJson(), config.demoMode)
    }

    suspend fun saveSession(session: Session) {
        // 业务数据按用户隔离（键带 userId 后缀），换账号无需清空上一位用户的数据。
        store.setBizOwner(session.user.id)
        // 跨账号登录：上一个账号的预约 / 打卡 / 咨询缓存不能留给新账号。
        store.saveSession(session.token, Gson().toJson(session.user), session.demo)
    }

    suspend fun currentSession(): Session? {
        val token = store.token() ?: return null
        val json = store.userJson() ?: return null
        val user = runCatching { Gson().fromJson(json, User::class.java) }.getOrNull() ?: return null
        store.setBizOwner(user.id)
        return Session(token, user, store.demoFlag())
    }

    /** 退出登录：同时清除会话与预约 / 打卡 / 咨询等业务缓存，避免被下一个账号看到。 */
    suspend fun clearSession() {
        store.saveSession(null, null, false)
    }

    /** 探测后端健康检查接口；scanTimeout 用于局域网批量扫描，缩短单台等待避免长时间卡住。 */
    suspend fun serverReachable(baseUrl: String, scanTimeout: Long = 2500): Boolean = withContext(Dispatchers.IO) {
        withTimeoutOrNull(scanTimeout) {
            runCatching {
                val env = ApiFactory.api(baseUrl).health()
                env.isSuccess
            }.getOrDefault(false)
        } ?: false
    }

    /**
     * 登录入口不再由页签决定，改为按账号形态推断：
     * 11 位手机号 → 患者端；字母+数字工号（K001/Y001/A001…）→ 员工端；
     * 邮箱等无法判定的返回 null，交给后端按账号自行匹配。
     */
    private fun inferPortal(loginId: String): String? = when {
        loginId.matches(Regex("^1\\d{10}$")) -> "patient"
        loginId.matches(Regex("^[A-Za-z]{1,3}\\d{3,}$")) -> "staff"
        else -> null
    }

    suspend fun login(
        baseUrl: String,
        loginId: String,
        password: String,
        demoMode: Boolean,
        captchaId: String? = null,
        captchaCode: String? = null,
        portal: String? = null,
        /** PASSWORD / SMS_CODE / EMAIL_CODE，默认账号口令登录。 */
        method: String = "PASSWORD",
        emailCode: String? = null,
        smsCode: String? = null,
    ): Pair<Session, Boolean> = withContext(Dispatchers.IO) {
        if (demoMode) {
            // 演示登录必须由用户显式开启演示模式，且真实校验演示口令。
            return@withContext demoLogin(loginId, password) to true
        }
        val env = try {
            ApiFactory.api(baseUrl).login(
                LoginRequestDto(
                    loginId = loginId.trim(),
                    password = password,
                    // 入口按账号形态推断；推不出来的交给后端匹配。
                    portal = portal ?: inferPortal(loginId.trim()),
                    method = method,
                    captchaId = captchaId?.takeIf { it.isNotBlank() },
                    captchaCode = captchaCode?.takeIf { it.isNotBlank() },
                    emailCode = emailCode?.takeIf { it.isNotBlank() },
                    smsCode = smsCode?.takeIf { it.isNotBlank() },
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            // 账号密码错误等业务失败是 HTTP 4xx，响应体里才有真实原因，不能当成网络故障。
            val payload = runCatching {
                e.response()?.errorBody()?.string()
                    ?.let { Gson().fromJson(it, ApiEnvelope::class.java) }
            }.getOrNull()
            if (payload?.code == "AUTH-415") {
                throw CaptchaRequiredException(payload.message ?: "请输入图形验证码")
            }
            throw IllegalStateException(
                payload?.message ?: "登录失败（HTTP ${e.code()}），请检查账号或密码",
                e,
            )
        } catch (e: Exception) {
            // 远程登录失败直接抛给 UI，绝不静默降级为演示登录。
            throw IllegalStateException(
                "无法连接服务器（${e.message ?: "网络异常"}），请检查服务地址或开启演示模式",
                e,
            )
        }
        if (!env.isSuccess) {
            if (env.code == "AUTH-415") {
                throw CaptchaRequiredException(env.message ?: "请输入图形验证码")
            }
            throw IllegalStateException(env.message ?: "账号或密码错误，请重试")
        }
        val data = env.data ?: throw IllegalStateException("登录返回数据为空")
        val token = data.token ?: throw IllegalStateException("登录令牌缺失")
        val user = User.from(data.user ?: throw IllegalStateException("用户信息缺失"))
        Session(token, user, demo = false) to false
    }

    /** 获取图形验证码（后端连续失败达阈值后要求）。 */
    suspend fun captcha(baseUrl: String): CaptchaDto = withContext(Dispatchers.IO) {
        val env = ApiFactory.api(baseUrl).captcha()
        if (!env.isSuccess) throw IllegalStateException(env.message ?: "验证码获取失败")
        env.data ?: throw IllegalStateException("验证码数据为空")
    }

    /** 修改当前登录账号的密码；成功后后端会撤销其它设备上的会话。 */
    suspend fun changePassword(
        baseUrl: String,
        token: String,
        oldPassword: String,
        newPassword: String,
    ) = withContext(Dispatchers.IO) {
        val env = ApiFactory.api(baseUrl).changePassword(
            "Bearer $token",
            ChangePasswordDto(oldPassword = oldPassword, newPassword = newPassword),
        )
        if (!env.isSuccess) throw IllegalStateException(env.message ?: "密码修改失败")
    }

    /** 患者自助注册；成功后直接返回可用的会话（后端已签发令牌）。 */
    /** 发送注册短信验证码；本机演示环境后端会回显 devCode，公网不会。 */
    suspend fun sendSmsCode(baseUrl: String, phone: String): SmsCodeSendResponseDto =
        withContext(Dispatchers.IO) {
            val env = try {
                ApiFactory.api(baseUrl).sendSmsCode(
                    SmsCodeSendRequestDto(phoneNumber = phone.trim(), scene = "REGISTER"),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(apiError(e, "验证码发送失败"), e)
            } catch (e: Exception) {
                throw IllegalStateException("无法连接服务器（${e.message ?: "网络异常"}）", e)
            }
            if (!env.isSuccess) throw IllegalStateException(env.message ?: "验证码发送失败")
            env.data ?: throw IllegalStateException("验证码发送失败")
        }

    /** 发送邮箱验证码（scene：REGISTER / LOGIN / RESET）；本机演示环境后端会回显 devCode，公网不会。 */
    suspend fun sendEmailCode(
        baseUrl: String,
        email: String,
        scene: String = "REGISTER",
    ): EmailCodeSendResponseDto =
        withContext(Dispatchers.IO) {
            val env = try {
                ApiFactory.api(baseUrl).sendEmailCode(
                    EmailCodeSendRequestDto(email = email.trim(), scene = scene),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(apiError(e, "验证码发送失败"), e)
            } catch (e: Exception) {
                throw IllegalStateException("无法连接服务器（${e.message ?: "网络异常"}）", e)
            }
            if (!env.isSuccess) throw IllegalStateException(env.message ?: "验证码发送失败")
            env.data ?: throw IllegalStateException("验证码发送失败")
        }

    /** 忘记密码：邮箱验证码重置密码。 */
    suspend fun resetPassword(baseUrl: String, email: String, emailCode: String, newPassword: String) =
        withContext(Dispatchers.IO) {
            val env = try {
                ApiFactory.api(baseUrl).resetPassword(
                    ResetPasswordRequestDto(
                        email = email.trim(),
                        emailCode = emailCode.trim(),
                        newPassword = newPassword,
                    ),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(apiError(e, "重置密码失败"), e)
            } catch (e: Exception) {
                throw IllegalStateException("无法连接服务器（${e.message ?: "网络异常"}）", e)
            }
            if (!env.isSuccess) throw IllegalStateException(env.message ?: "重置密码失败")
        }

    suspend fun registerPatient(baseUrl: String, body: PatientRegisterDto): Pair<Session, String?> =
        withContext(Dispatchers.IO) {
            val env = try {
                ApiFactory.api(baseUrl).registerPatient(body)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(apiError(e, "注册失败，请稍后重试"), e)
            } catch (e: Exception) {
                throw IllegalStateException(
                    "无法连接服务器（${e.message ?: "网络异常"}），注册需要后端在线",
                    e,
                )
            }
            if (!env.isSuccess) throw IllegalStateException(env.message ?: "注册失败")
            val data = env.data ?: throw IllegalStateException("注册返回数据为空")
            val token = data.token ?: throw IllegalStateException("注册令牌缺失")
            val user = User.from(data.user ?: throw IllegalStateException("注册用户信息缺失"))
            Session(token, user, demo = false) to data.cardNumber
        }

    /** 管理员查看职工账号（医生 / 药房 / 管理员）：按角色分页拉全量。 */
    suspend fun staffList(baseUrl: String, token: String): List<User> = withContext(Dispatchers.IO) {
        val all = mutableListOf<UserSummaryDto>()
        for (role in listOf("ADMIN", "DOCTOR", "PHARMACIST")) {
            var page = 1
            while (page <= 5) {
                val env = try {
                    ApiFactory.api(baseUrl).users(bearer(token), roleCode = role, page = page, size = 200)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: HttpException) {
                    throw IllegalStateException(apiError(e, "账号列表加载失败"), e)
                } catch (e: Exception) {
                    throw IllegalStateException("无法连接服务器（${e.message ?: "网络异常"}）", e)
                }
                if (!env.isSuccess) throw IllegalStateException(env.message ?: "账号列表加载失败")
                val data = env.data ?: break
                val rows = data.list.orEmpty()
                all += rows
                if (rows.size < 200) break
                page++
            }
        }
        all
            .filter { it.roleCode?.uppercase() in setOf("ADMIN", "DOCTOR", "PHARMACIST") }
            .map { User.from(it) }
    }

    /** 管理员开通职工账号（医生 / 药房）。 */
    suspend fun createStaff(baseUrl: String, token: String, body: StaffCreateDto): User =
        withContext(Dispatchers.IO) {
            val env = try {
                ApiFactory.api(baseUrl).createStaff(bearer(token), body)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(apiError(e, "开通账号失败"), e)
            } catch (e: Exception) {
                throw IllegalStateException("无法连接服务器（${e.message ?: "网络异常"}）", e)
            }
            if (!env.isSuccess) throw IllegalStateException(env.message ?: "开通账号失败")
            User.from(env.data ?: throw IllegalStateException("账号数据为空"))
        }

    /**
     * 本人资料更新：姓名 / 手机号 / 邮箱同步到后端账号。
     *
     * <p>后端会校验手机号与邮箱唯一性，冲突时抛出业务提示；医生账号同时更新医生档案姓名。
     */
    suspend fun updateMyProfile(baseUrl: String, token: String, body: ProfileUpdateDto): User =
        withContext(Dispatchers.IO) {
            val env = try {
                ApiFactory.api(baseUrl).updateMyProfile(bearer(token), body)
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(apiError(e, "资料保存失败"), e)
            } catch (e: Exception) {
                throw IllegalStateException("无法连接服务器（${e.message ?: "网络异常"}）", e)
            }
            if (!env.isSuccess) throw IllegalStateException(env.message ?: "资料保存失败")
            User.from(env.data ?: throw IllegalStateException("资料数据为空"))
        }

    private fun bearer(token: String) = "Bearer $token"

    private fun apiError(e: HttpException, fallback: String): String {
        val payload = runCatching {
            e.response()?.errorBody()?.string()?.let { Gson().fromJson(it, ApiEnvelope::class.java) }
        }.getOrNull()
        return payload?.message?.takeIf { it.isNotBlank() } ?: fallback
    }

    /**
     * 本地演示登录：仅在用户显式开启演示模式时调用。
     * 必须校验演示口令；角色只来自 [DemoData.demoAccounts] 白名单，未知账号一律按患者处理，
     * 不再按 loginId 前缀（A/K/Y）直接授予 ADMIN / DOCTOR / PHARMACIST 权限。
     */
    private fun demoLogin(loginId: String, password: String): Session {
        if (password != DemoData.DEMO_PASSWORD) {
            throw IllegalArgumentException("演示口令错误，演示账号口令为 ${DemoData.DEMO_PASSWORD}")
        }
        val id = loginId.trim()
        if (id.isEmpty()) throw IllegalArgumentException("请输入演示账号")
        val matched = DemoData.demoAccounts.firstOrNull {
            it.first.first.equals(id, ignoreCase = true) ||
                it.first.second.equals(id, ignoreCase = true)
        }
        val loginCode: String
        val username: String
        val role: String
        val realName: String
        if (matched != null) {
            loginCode = matched.first.first
            username = matched.first.second
            role = matched.first.third
            realName = matched.second
        } else {
            loginCode = id
            username = id
            role = "PATIENT"
            realName = "演示患者"
        }
        val user = User(
            id = demoUserId(loginCode),
            username = username,
            loginCode = loginCode,
            realName = realName,
            roleCode = role,
            doctorId = if (role == "DOCTOR") loginCode else null,
        )
        return Session("demo-token", user, demo = true)
    }

    /** 演示账号使用稳定且互不相同的 id，便于登录时按 userId 判断是否要清理上一个账号的缓存。 */
    private fun demoUserId(loginCode: String): Int = when (loginCode.uppercase()) {
        "A001" -> 4
        "K001" -> 2
        "Y001" -> 3
        "H001" -> 1
        else -> 100 + (loginCode.hashCode() and 0x7fff)
    }

    /* ---------------- 科室 / 医生 / 排班 ---------------- */

    fun departments(): List<Department> = DemoData.departments

    fun doctors(departmentCode: String?): List<Doctor> =
        DemoData.doctors.filter { departmentCode == null || it.departmentCode == departmentCode }

    fun doctorById(id: String?): Doctor? = DemoData.doctors.firstOrNull { it.id == id }

    fun departmentByCode(code: String): Department =
        DemoData.departments.firstOrNull { it.code == code } ?: DemoData.departments.last()

    /**
     * 某医生某天的 30 分钟号源：在线时读后端真实排班（含余量、停用、已过时间），
     * 离线或请求失败时用本地生成的 16 格兜底，保证演示链路不空。
     */
    suspend fun daySlots(
        baseUrl: String,
        online: Boolean,
        doctorId: String,
        date: String,
    ): DaySlots = withContext(Dispatchers.IO) {
        val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        if (online && bearer != null) {
            val remote = runCatching {
                val data = ApiFactory.api(baseUrl).daySlots(bearer, doctorId, date).data ?: error("无数据")
                val today = LocalDate.now().toString()
                val nowHm = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
                val cells = data.slots.orEmpty().mapNotNull { cell ->
                    val time = cell.slotTime ?: return@mapNotNull null
                    // 三种置灰原因分开：没排班 / 当天该时段已过 / 排了班但号被约满。
                    val state = when {
                        cell.scheduleId == null -> SlotState.NOT_SCHEDULED
                        (data.workDate ?: date) == today && time <= nowHm -> SlotState.PAST
                        cell.available == true -> SlotState.AVAILABLE
                        else -> SlotState.FULL
                    }
                    SlotCell(
                        scheduleId = cell.scheduleId,
                        time = time,
                        label = cell.slotLabel ?: time,
                        remaining = cell.remaining ?: 0,
                        available = state == SlotState.AVAILABLE,
                        state = state,
                    )
                }
                if (cells.isEmpty()) error("号源为空")
                DaySlots(date = data.workDate ?: date, slots = cells)
            }.getOrNull()
            if (remote != null) return@withContext remote
        }
        DemoData.daySlots(doctorId, date)
    }

    /* ---------------- 智能分诊 ---------------- */

    suspend fun triage(
        baseUrl: String,
        online: Boolean,
        patientName: String,
        gender: String,
        age: String,
        symptom: String,
    ): TriageResult = withContext(Dispatchers.IO) {
        // 分诊接口需要登录态：后端安全加固后 /api/ai/patient-advice 不再匿名放行。
        val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        if (online && bearer != null) {
            val remote = runCatching {
                val env = ApiFactory.api(baseUrl).patientAdvice(
                    bearer,
                    AdviceRequestDto(patientName, gender, age, symptom),
                )
                val data = env.data ?: error("无数据")
                val top = data.top3.orEmpty().mapNotNull { map ->
                    val n = (map["name"] ?: map["department"]) as? String ?: return@mapNotNull null
                    val c = ((map["confidence"] ?: map["score"]) as? Number)?.toDouble() ?: 0.0
                    n to c
                }
                // 以模型 top1 的科室名为准；primary 是自然语言判断，不能直接当科室名用。
                val name = top.firstOrNull()?.first ?: data.primary.orEmpty()
                val adviceText = listOfNotNull(
                    data.primary, data.secondary, data.tertiary, data.risk, data.rawContent,
                ).joinToString(" ")
                // 服务端没给结构化科室时，从建议正文里识别科室名（如「建议皮肤科」），避免一律落到全科门诊。
                val dept = DemoData.departments.firstOrNull { it.name == name }
                    ?: DemoData.departments
                        .sortedByDescending { it.name.length }
                        .firstOrNull { adviceText.contains(it.name) }
                    ?: DemoData.departments.last()
                val confidence = data.confidence ?: 0.62
                val alternatives = top.drop(1)
                TriageResult(
                    departmentCode = dept.code,
                    departmentName = dept.name,
                    confidence = confidence,
                    source = data.source ?: "local_model",
                    advice = data.rawContent ?: triageAdvice(dept.name, confidence),
                    alternatives = alternatives,
                )
            }.getOrNull()
            if (remote != null) return@withContext remote
        }
        ruleBasedTriage(age, symptom)
    }

    /** 离线兜底：按关键词规则给出科室建议（与后端 AiService 的 rule 降级同思路）。 */
    fun ruleBasedTriage(age: String, symptom: String): TriageResult {
        val ageValue = age.filter { it.isDigit() }.toIntOrNull() ?: 30
        val (code, reason) = TriageRules.classify(ageValue, symptom)
        val dept = departmentByCode(code)
        return TriageResult(
            departmentCode = dept.code,
            departmentName = dept.name,
            confidence = 0.62,
            source = "rule",
            advice = "$reason。建议优先挂「${dept.name}」；当前为本地规则建议，仅供参考，不替代医生面诊。",
        )
    }

    private fun triageAdvice(dept: String, confidence: Double) =
        "建议挂号科室：$dept（置信度 ${(confidence * 100).toInt()}%）。以上为智能分诊参考，不替代医生面诊。"

    /**
     * 小蓉助手对话：在线且有登录态时调用后端 /api/ai/xiaorong/chat（DeepSeek），
     * 失败或无网络返回 null，由调用方回落到本地规则应答。
     */
    suspend fun xiaorongChat(baseUrl: String, online: Boolean, message: String): String? = withContext(Dispatchers.IO) {
        val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        if (online && bearer != null) {
            runCatching {
                val env = ApiFactory.api(baseUrl).xiaorongChat(bearer, XiaorongChatRequestDto(message))
                env.data?.reply?.takeIf { it.isNotBlank() }
            }.getOrNull()
        } else {
            null
        }
    }

    /* ---------------- 预约 / 候诊 ---------------- */

    /** 演示患者 12（刘小明）首次进入时补一条示例预约，避免演示数据全是空的。 */
    suspend fun ensureBusinessSeed() {
        val user = currentSession()?.user ?: return
        if (user.id != 12) return
        if (store.appointments().isEmpty()) {
            store.saveAppointments(
                listOf(
                    Appointment(
                        id = "A-DEMO-1",
                        doctorName = "张三",
                        doctorTitle = "主任医师",
                        departmentName = "内科",
                        date = LocalDate.now().plusDays(1).toString(),
                        period = "上午 08:00-12:00",
                        status = "待就诊",
                        fee = 30,
                        queueNumber = "A012",
                    ),
                ),
            )
        }
    }

    /**
     * 我的预约：在线时读后端 /api/v1/registrations/mine/appointments（近 12 个月，含已取消：
     * 诊室、取号码、退款与报告/处方数）；后端失败或离线时回落本地存储。
     *
     * <p>本地刚挂、尚未落到后端的预约（id 以 RG 开头）合并到列表最前，避免在线数据把新挂号吞掉。
     */
    suspend fun appointments(baseUrl: String, online: Boolean): List<Appointment> = withContext(Dispatchers.IO) {
        val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        if (online && bearer != null) {
            return@withContext runCatching {
                ApiFactory.api(baseUrl).myAppointments(bearer).data.orEmpty().map { it.toAppointment() }
            }.getOrNull().orEmpty()
        }
        if (store.demoFlag()) {
            return@withContext store.appointments().map { it.sanitized().copy(demo = true) }
        }
        emptyList()
    }

    /**
     * 旧版本地预约 JSON 缺少后加字段时，Gson 会绕过 Kotlin 默认值填入 null，
     * 读取时统一归一成空串/默认值，避免页面空指针。
     */
    private fun Appointment.sanitized(): Appointment = copy(
        id = id.orEmpty(),
        doctorName = doctorName.orEmpty(),
        doctorTitle = doctorTitle.orEmpty(),
        departmentName = departmentName.orEmpty(),
        date = date.orEmpty(),
        period = period.orEmpty(),
        status = listOfNotNull(status).firstOrNull { it.isNotBlank() } ?: "待就诊",
        queueNumber = queueNumber.orEmpty(),
        room = room.orEmpty(),
        patientName = patientName.orEmpty(),
        slotTime = slotTime.orEmpty(),
        cancelTime = cancelTime.orEmpty(),
    )

    /**
     * 挂号：在线且拿到真实排班号格（scheduleId）时走 POST /api/v1/registrations 真实占号；
     * 业务拒绝（重复挂号 / 号源已满 / 时段不可用）把后端文案作为失败原因返回；
     * 离线或网络异常回落本地演示预约，保证演示流程不断。
     */
    suspend fun book(
        baseUrl: String,
        online: Boolean,
        date: String,
        slot: SlotCell,
        doctor: Doctor,
        department: Department,
    ): Result<Appointment> = withContext(Dispatchers.IO) {
        val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        val scheduleId = slot.scheduleId
        if (online && bearer != null && scheduleId != null) {
            val user = currentSession()?.user
            val body = RegistrationCreateDto(
                realname = user?.realName?.takeIf { it.isNotBlank() } ?: "患者",
                gender = "男",
                birthdate = "1990-01-01",
                age = 30,
                cardNumber = "000000000000000000",
                homeAddress = "院内建档",
                deptName = department.name,
                doctorId = doctor.id,
                registLevel = if (doctor.title.contains("主任")) "专家号" else "普通号",
                isBook = "是",
                registDate = date,
                scheduleId = scheduleId,
            )
            try {
                val res = ApiFactory.api(baseUrl).createRegistration(bearer, body)
                if (!res.isSuccess) {
                    return@withContext Result.failure(IllegalStateException(res.message ?: "挂号失败，请稍后重试"))
                }
                val created = res.data
                return@withContext Result.success(
                    Appointment(
                        id = (created?.id ?: 0).toString(),
                        doctorName = created?.doctorName ?: doctor.name,
                        doctorTitle = created?.doctorTitle ?: doctor.title,
                        departmentName = created?.deptName ?: department.name,
                        date = created?.registDate ?: date,
                        period = "${slot.period} ${slot.time}",
                        status = "待就诊",
                        fee = (created?.registfee ?: doctor.fee.toDouble()).toInt(),
                        queueNumber = created?.queueLabel?.takeIf { it.isNotBlank() } ?: "--",
                        patientName = user?.realName.orEmpty(),
                        self = true,
                        slotTime = slot.time,
                    ),
                )
            } catch (e: retrofit2.HttpException) {
                val msg = runCatching {
                    val raw = e.response()?.errorBody()?.string()
                    com.google.gson.JsonParser.parseString(raw).asJsonObject.get("message")?.asString
                }.getOrNull()
                return@withContext Result.failure(IllegalStateException(msg ?: "挂号失败，请稍后重试"))
            } catch (_: Throwable) {
                // 网络异常：回落本地演示预约
            }
        }
        Result.success(bookLocal(date, slot, doctor, department))
    }

    /** 离线兜底：写本地存储并同步演示流转队列。 */
    private suspend fun bookLocal(
        date: String,
        slot: SlotCell,
        doctor: Doctor,
        department: Department,
    ): Appointment {
        val current = store.appointments().map { it.sanitized() }.toMutableList()
        val queueNo = (current.size + 1).let { String.format("A%03d", it) }
        val appointment = Appointment(
            id = "RG" + System.currentTimeMillis().toString().takeLast(6),
            doctorName = doctor.name,
            doctorTitle = doctor.title,
            departmentName = department.name,
            date = date,
            period = "${slot.period} ${slot.time}",
            status = "待就诊",
            fee = doctor.fee,
            queueNumber = queueNo,
            slotTime = slot.time,
        )
        current.add(0, appointment)
        store.saveAppointments(current)
        // 挂号即写入就诊流转：医生端候诊队列、管理员统计都读这份共享数据。
        currentSession()?.user?.let { user ->
            DemoRxStore.book(
                userId = user.id,
                patientName = user.realName,
                department = department.name,
                doctorName = doctor.name,
                symptom = "预约 ${department.name} · ${doctor.name}",
            )
        }
        return appointment
    }

    /**
     * 取消预约：后端预约（纯数字 id）在线时调 DELETE /api/v1/registrations/{id} 真实退号并退款；
     * 本地预约（RG 开头）只更新本地存储。返回是否成功。
     */
    suspend fun cancel(baseUrl: String, online: Boolean, appointmentId: String): Boolean {
        if (appointmentId.all { it.isDigit() }) {
            val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
            if (!online || bearer == null) return false
            val response = runCatching {
                ApiFactory.api(baseUrl).cancelRegistration(bearer, appointmentId.toInt())
            }.getOrNull()
            return response?.isSuccessful == true
        }
        val updated = store.appointments().map {
            // 旧版本地 JSON 缺后加字段（如 room），Gson 读出 null，必须先归一再用 copy
            val item = it.sanitized()
            if (item.id == appointmentId) item.copy(status = "已取消") else item
        }
        store.saveAppointments(updated)
        if (updated.none { it.isWaiting }) {
            currentSession()?.user?.let { DemoRxStore.cancelBooking(it.id) }
        }
        return true
    }

    /**
     * 候诊叫号：在线时读后端 /api/v1/visits/mine/detail；真实模式下离线、空候诊号或请求失败均返回 null。
     * 只有显式开启演示模式时，才使用本地演示候诊数据。
     */
    suspend fun queue(baseUrl: String, online: Boolean): QueueTicket? = withContext(Dispatchers.IO) {
        if (store.demoFlag()) {
            return@withContext localQueue()
        }
        val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        if (online && bearer != null) {
            val remote = runCatching {
                val data = ApiFactory.api(baseUrl).queueDetail(bearer).data ?: return@runCatching null
                val myNumber = data.myNumber?.takeIf { it.isNotBlank() } ?: return@runCatching null
                val active = data.myStatus == null
                    || data.myStatus == "WAITING"
                    || data.myStatus == "CALLED"
                QueueTicket(
                    demo = false,
                    number = myNumber,
                    departmentName = data.deptName ?: "—",
                    doctorName = data.doctorName ?: "—",
                    ahead = data.aheadCount ?: 0,
                    estimateMinutes = data.estimatedMinutes ?: 0,
                    status = data.myStatusLabel ?: "候诊",
                    active = active,
                    currentCalled = data.currentCalledLabel,
                    estimatedAt = data.estimatedAt ?: "--:--",
                    doctorTitle = data.doctorTitle.orEmpty(),
                    room = data.room.orEmpty(),
                    period = data.periodLabel.orEmpty(),
                    patientName = data.patientName.orEmpty(),
                    cardNumber = data.cardNumber.orEmpty(),
                    nodes = data.nodes.orEmpty().mapNotNull { node ->
                        val label = node.queueLabel ?: return@mapNotNull null
                        QueueNode(
                            label = label,
                            status = node.status ?: "WAITING",
                            caption = node.caption ?: node.statusLabel.orEmpty(),
                            mine = node.mine == true,
                        )
                    },
                )
            }.getOrNull()
            if (remote != null) return@withContext remote
            return@withContext null
        }
        null
    }

    /** 离线 / 未挂号时的候诊演示数据（取值对齐设计稿 08-候诊叫号）。 */
    private suspend fun localQueue(): QueueTicket {
        val active = store.appointments().firstOrNull { it.isWaiting }
        val user = currentSession()?.user
        return QueueTicket(
            demo = true,
            number = "A-0231",
            departmentName = active?.departmentName ?: "心血管内科",
            doctorName = active?.doctorName ?: "李明远",
            ahead = 5,
            estimateMinutes = 18,
            status = "候诊",
            currentCalled = "A-0186",
            estimatedAt = java.time.LocalDateTime.now()
                .plusMinutes(18)
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),
            doctorTitle = "主任医师",
            room = "门诊二层 A 区 3 号诊室",
            period = "09:30-10:00",
            patientName = user?.realName ?: "张伟",
            cardNumber = "2024 1106 26",
            nodes = listOf(
                QueueNode("A-0181", "PASSED", "已过号"),
                QueueNode("A-0183", "PASSED", "已过号"),
                QueueNode("A-0186", "CALLED", "叫号中"),
                QueueNode("A-0231", "WAITING", "还有 5 位", mine = true),
            ),
        )
    }

    /**
     * 今日应服剂次：与服务端 MedicationService.doseTimesForPlanOn 同口径。
     *
     * <p>当天开出的计划只算开方时刻之后的剂次；若当天剂次都已过去（晚上发药），
     * 记 1 次，避免出现「今日 2/7 次、依从率 29%」而服务端是「2/2 次、100%」的错位。
     */
    private fun todaySlotsFor(createdAt: String?, perDay: Int): Int {
        val created = createdAt?.trim().orEmpty()
        if (created.length < 16) return perDay
        if (!created.startsWith(LocalDate.now().toString())) return perDay
        val times = when (perDay.coerceIn(1, 4)) {
            1 -> listOf("08:00")
            2 -> listOf("08:00", "20:00")
            3 -> listOf("08:00", "12:00", "19:00")
            else -> listOf("07:00", "08:00", "12:30", "19:30")
        }
        val createdTime = created.substring(11, 16)
        val remaining = times.count { it >= createdTime }
        return if (remaining == 0) 1 else remaining
    }

    /* ---------------- 用药 ---------------- */

    /**
     * 用药页数据：在线且后端有进行中的用药计划时，读真实计划 + 今日各剂次打卡状态
     * （GET /medication-plans/mine 与 /mine/adherence）；否则回落本地演示流程（药房已配药才出计划）。
     */
    suspend fun medicationOverview(baseUrl: String, online: Boolean): MedicationOverview = withContext(Dispatchers.IO) {
        val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
        if (online && bearer != null) {
            val remote = runCatching {
                val api = ApiFactory.api(baseUrl)
                val plans = api.myMedicationPlans(bearer).data?.list.orEmpty()
                    .filter { (it.status ?: "ACTIVE").equals("ACTIVE", ignoreCase = true) }
                    .sortedBy { it.id ?: Int.MAX_VALUE }
                if (plans.isEmpty()) return@runCatching null
                val adh = api.medicationAdherence(bearer).data
                val today = adh?.today?.date?.takeIf { it.isNotBlank() } ?: LocalDate.now().toString()
                val mapped = plans.map { p ->
                    val per = (p.frequencyPerDay ?: 1).coerceIn(1, 4)
                    val extras = listOfNotNull(
                        p.dosage?.takeIf { it.isNotBlank() },
                        p.frequencyLabel?.takeIf { it.isNotBlank() } ?: "每日 $per 次",
                        p.unit?.takeIf { it.isNotBlank() }?.let { u -> "共 ${p.quantity ?: 1} $u" },
                    )
                    MedicationPlan(
                        id = HIS_PLAN_PREFIX + (p.id ?: 0),
                        name = p.medicationName.orEmpty(),
                        dosage = extras.joinToString(" · "),
                        timesPerDay = per,
                        remark = p.instructions?.takeIf { it.isNotBlank() } ?: "按医嘱服用",
                        todaySlots = todaySlotsFor(p.createdAt, per),
                    )
                }
                val takenByPlan = adh?.doses.orEmpty()
                    .filter { (it.status ?: "").equals("TAKEN", ignoreCase = true) }
                    .groupBy { it.planId ?: 0 }
                val checks = plans.flatMap { p ->
                    val pid = p.id ?: 0
                    val taken = takenByPlan[pid].orEmpty().sortedBy { it.time ?: "" }
                    taken.mapIndexed { idx, d ->
                        CheckInRecord(HIS_PLAN_PREFIX + pid, today, idx, d.time)
                    }
                }
                MedicationOverview(mapped, checks, fromServer = true)
            }.getOrNull()
            if (remote != null) return@withContext remote
        }
        if (store.demoFlag()) {
            MedicationOverview(medicationPlans(), checkIns(), fromServer = false, demo = true)
        } else {
            MedicationOverview(emptyList(), emptyList(), fromServer = false)
        }
    }

    /** 后端用药计划服药打卡：PUT /api/v1/medication-plans/{id}/check-in，失败时返回后端文案。 */
    suspend fun checkInMedication(baseUrl: String, online: Boolean, planId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val id = planId.removePrefix(HIS_PLAN_PREFIX).toIntOrNull()
                ?: return@withContext Result.failure(IllegalStateException("用药计划编号无效"))
            val bearer = store.token()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
            if (!online || bearer == null) {
                return@withContext Result.failure(IllegalStateException("当前离线，暂不能提交打卡，请连接院内服务后重试"))
            }
            try {
                val res = ApiFactory.api(baseUrl).medicationCheckIn(bearer, id)
                if (res.isSuccess) Result.success(Unit)
                else Result.failure(IllegalStateException(res.message ?: "打卡失败，请稍后重试"))
            } catch (e: HttpException) {
                val msg = runCatching {
                    val raw = e.response()?.errorBody()?.string()
                    com.google.gson.JsonParser.parseString(raw).asJsonObject.get("message")?.asString
                }.getOrNull()
                Result.failure(IllegalStateException(msg ?: "打卡失败，请稍后重试"))
            } catch (_: Throwable) {
                Result.failure(IllegalStateException("网络异常，打卡失败，请稍后重试"))
            }
        }

    /* ---------------- 扫码确认登录电脑网页端 ---------------- */

    /** 是否处于本地演示模式：演示模式禁止扫码确认电脑端登录。 */
    suspend fun demoMode(): Boolean = store.demoFlag()

    /**
     * App 扫码上报：POST /api/v1/auth/qr/scan，使用 App 当前登录令牌。
     * ticket 为二维码原文，原样发送；失败抛带中文提示的 IllegalStateException。不打印 ticket / 令牌。
     */
    suspend fun qrScan(baseUrl: String, token: String, ticket: String, device: String?): QrStatusDto =
        withContext(Dispatchers.IO) {
            try {
                val env = ApiFactory.api(baseUrl).qrScan(
                    bearer(token),
                    QrScanRequestDto(
                        ticket = ticket,
                        device = device?.trim()?.takeIf { it.isNotEmpty() },
                    ),
                )
                if (!env.isSuccess) {
                    throw IllegalStateException(qrErrorMessage(env.code, env.message ?: "扫码确认失败，请稍后重试"))
                }
                env.data ?: throw IllegalStateException("扫码结果为空，请重试")
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(qrHttpMessage(e, "扫码确认失败，请稍后重试"), e)
            } catch (e: IllegalStateException) {
                throw e
            } catch (e: Exception) {
                throw IllegalStateException(QR_NETWORK_ERROR, e)
            }
        }

    /**
     * App 确认 / 取消电脑端登录：POST /api/v1/auth/qr/confirm，使用 App 当前登录令牌。
     * approve=true 确认登录，false 取消；失败抛带中文提示的 IllegalStateException。
     */
    suspend fun qrConfirm(baseUrl: String, token: String, ticket: String, approve: Boolean): QrStatusDto =
        withContext(Dispatchers.IO) {
            try {
                val env = ApiFactory.api(baseUrl).qrConfirm(
                    bearer(token),
                    QrConfirmRequestDto(ticket = ticket, approve = approve),
                )
                if (!env.isSuccess) {
                    throw IllegalStateException(qrErrorMessage(env.code, env.message ?: "确认登录失败，请稍后重试"))
                }
                env.data ?: throw IllegalStateException("确认结果为空，请重试")
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(qrHttpMessage(e, "确认登录失败，请稍后重试"), e)
            } catch (e: IllegalStateException) {
                throw e
            } catch (e: Exception) {
                throw IllegalStateException(QR_NETWORK_ERROR, e)
            }
        }

    /** HTTP 非 2xx：解析后端信封，先按错误码映射中文文案，其次用后端 message，最后用兜底文案。 */
    private fun qrHttpMessage(e: HttpException, fallback: String): String {
        val payload = runCatching {
            e.response()?.errorBody()?.string()?.let { Gson().fromJson(it, ApiEnvelope::class.java) }
        }.getOrNull()
        val mapped = qrErrorMessage(payload?.code, null)
        if (mapped != null) return mapped
        return payload?.message?.takeIf { it.isNotBlank() } ?: fallback
    }

    companion object {
        /** 后端用药计划在端内的 id 前缀，用来区分本地演示计划（RX- 开头）。 */
        const val HIS_PLAN_PREFIX = "HIS-"

        /** 电脑端登录二维码原文前缀：只校验前缀，内部字段不拆分不校验，整串作为 ticket 发送。 */
        const val QR_LOGIN_PREFIX = "rcqr://login?t="

        /** 扫码相关网络异常统一提示。 */
        const val QR_NETWORK_ERROR = "网络异常，请检查服务端地址与网络后重试"

        /**
         * 扫码确认登录的错误码 → 中文提示映射。
         * AUTH-418 二维码已过期 / AUTH-421 二维码无效 / AUTH-419 已使用或已取消 /
         * AUTH-420 已被其他账号扫描 / AUTH-417 账号不属于该登录入口。
         * 未命中的错误码返回 fallback（可空），由调用方决定使用后端 message 或兜底文案。
         */
        fun qrErrorMessage(code: String?, fallback: String?): String? = when (code?.trim()?.uppercase()) {
            "AUTH-418", "AUTH-421" -> "二维码无效或已过期，请在电脑端刷新二维码"
            "AUTH-419" -> "二维码已被使用或已取消，请在电脑端刷新后重试"
            "AUTH-420" -> "该二维码已被其他账号扫描，请刷新电脑端二维码"
            "AUTH-417" -> "当前账号不属于该登录入口，请切换电脑端入口或使用对应角色账号"
            else -> fallback
        }
    }

    /**
     * 用药计划只来自「药房已配药」的就诊记录：
     * 药房未配药前没有任何计划，患者端只会看到「请前往药房取药」的提示。
     */
    suspend fun medicationPlans(): List<MedicationPlan> {
        val user = currentSession()?.user ?: return emptyList()
        val case = DemoRxStore.recordForPatient(user.id)
        val drugs = if (case?.status == "已配药") {
            case.drugs.map { it.substringBefore(" ").trim() }
        } else {
            DemoRxStore.dispensedDrugsFor(user.realName)
        }
        return drugs.distinct().mapIndexed { index, drug ->
            MedicationPlan(
                id = "RX-${case?.id ?: user.id}-$index",
                name = drug,
                dosage = "按处方剂量",
                timesPerDay = if (drug.contains("布洛芬")) 2 else 3,
                remark = case?.diagnosis?.takeIf { it.isNotBlank() } ?: "药房已配药，请按医嘱服用",
            )
        }
    }

    /**
     * 打卡必须按顺序：只保留「从第 1 次开始连续完成」的记录。
     * 这样历史数据里跳过前面次数留下的脏状态（例如只有第 2、3 次）也会被自动纠正。
     */
    suspend fun checkIns(): List<CheckInRecord> {
        val all = store.checkIns()
        val contiguous = all.filter { record ->
            val done = all
                .filter { it.planId == record.planId && it.date == record.date }
                .map { it.slot }
                .toSet()
            (0 until record.slot).all { it in done }
        }
        if (contiguous.size != all.size) store.saveCheckIns(contiguous)
        return contiguous
    }

    /** 返回 false 表示这次操作违反「按顺序打卡」规则，已被拒绝。 */
    suspend fun toggleCheckIn(planId: String, slot: Int): Boolean {
        val today = LocalDate.now().toString()
        val current = checkIns().toMutableList()
        val checkedSlots = current
            .filter { it.planId == planId && it.date == today }
            .map { it.slot }
            .toSet()
        val index = current.indexOfFirst { it.planId == planId && it.slot == slot && it.date == today }
        if (index >= 0) {
            // 取消打卡只能从最后一次往回撤，避免中间留空
            if (checkedSlots.any { it > slot }) return false
            current.removeAt(index)
        } else {
            // 必须先完成前面的每一次，才能打这一次
            if ((0 until slot).any { it !in checkedSlots }) return false
            current.add(CheckInRecord(planId, today, slot, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))))
        }
        store.saveCheckIns(current)
        return true
    }

    /* ---------------- 在线咨询 ---------------- */

    suspend fun messages(): List<ConsultMessage> {
        if (!store.demoFlag()) return emptyList()
        val saved = store.messages()
        if (saved.isNotEmpty()) return saved
        // 仅演示患者 12（刘小明）有内置问诊记录；新注册患者从空白开始。
        return if (currentSession()?.user?.id == 12) DemoData.consultSeed.map { it.copy(demo = true) } else emptyList()
    }

    suspend fun sendMessage(text: String): ConsultMessage {
        val list = messages().toMutableList()
        val msg = ConsultMessage(
            id = "C" + System.currentTimeMillis(),
            fromDoctor = false,
            text = text,
            time = LocalTime.now().withSecond(0).withNano(0).toString().take(5),
            demo = store.demoFlag(),
        )
        list.add(msg)
        store.saveMessages(list)
        return msg
    }

    suspend fun saveMessages(list: List<ConsultMessage>) = store.saveMessages(list)

    /* ---------------- 管理概览 ---------------- */

    suspend fun stats(): StatsOverview? {
        if (!store.demoFlag()) return null
        val appointments = store.appointments()
        val checkIns = store.checkIns()
        return DemoData.stats.copy(
            todayRegistrations = DemoData.stats.todayRegistrations + appointments.size,
            checkInRate = if (checkIns.isEmpty()) DemoData.stats.checkInRate else {
                (checkIns.size * 100 / (DemoData.medicationPlans.sumOf { it.timesPerDay }).coerceAtLeast(1))
                    .coerceIn(0, 100)
            },
            demo = true,
        )
    }

    suspend fun resetBusinessData() {
        store.clearBusinessData()
        DemoRxStore.reset()
        NotificationStore.reset()
    }

    /* ---------------- 员工端（药房 / 管理员）后端接口 ---------------- */

    private suspend fun <T> envelope(label: String, block: suspend () -> ApiEnvelope<T>): T? =
        withContext(Dispatchers.IO) {
            val env = try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                throw IllegalStateException(apiError(e, label), e)
            } catch (e: Exception) {
                throw IllegalStateException("无法连接服务器（${e.message ?: "网络异常"}）", e)
            }
            if (!env.isSuccess) throw IllegalStateException(env.message ?: label)
            env.data
        }

    suspend fun pharmacyStats(baseUrl: String, token: String): PharmacyStatsDto =
        envelope("药房统计加载失败") { ApiFactory.api(baseUrl).pharmacyStats(bearer(token)) }
            ?: PharmacyStatsDto()

    suspend fun inventory(baseUrl: String, token: String, lowStock: Boolean?, page: Int, size: Int = 200): PageResultDto<InventoryItemDto> =
        envelope("库存加载失败") {
            ApiFactory.api(baseUrl).inventory(bearer(token), lowStock, page, size)
        } ?: PageResultDto()

    suspend fun adjustInventory(
        baseUrl: String,
        token: String,
        inventoryId: Int,
        delta: Int,
        adjustType: String,
        reason: String,
    ): InventoryAdjustResultDto =
        envelope("库存调整失败") {
            ApiFactory.api(baseUrl).adjustInventory(
                bearer(token),
                InventoryAdjustRequestDto(inventoryId.toLong(), delta, adjustType, reason.ifBlank { null }),
            )
        } ?: InventoryAdjustResultDto()

    suspend fun medicationConflicts(baseUrl: String, token: String, page: Int, size: Int = 200): PageResultDto<MedicationConflictDto> =
        envelope("冲突字典加载失败") {
            ApiFactory.api(baseUrl).medicationConflicts(bearer(token), page, size)
        } ?: PageResultDto()

    suspend fun staffRegistrations(
        baseUrl: String,
        token: String,
        status: Int?,
        keyword: String?,
        page: Int,
        size: Int = 50,
        startDate: String? = null,
        endDate: String? = null,
    ): PageResultDto<RegistrationRecordDto> =
        envelope("处方列表加载失败") {
            ApiFactory.api(baseUrl).staffRegistrations(
                bearer(token), status, null, startDate, endDate, keyword?.trim()?.takeIf { it.isNotEmpty() }, page, size,
            )
        } ?: PageResultDto()

    suspend fun prescription(baseUrl: String, token: String, registId: Int): PrescriptionDetailDto =
        envelope("处方明细加载失败") {
            ApiFactory.api(baseUrl).prescription(bearer(token), registId)
        } ?: PrescriptionDetailDto(registId = registId)

    suspend fun updateMedicationCatalog(
        baseUrl: String,
        token: String,
        inventoryId: Int,
        body: com.rongchengyishu.his.data.model.MedicationCatalogUpdateDto,
    ) = envelope("药品字典保存失败") {
        ApiFactory.api(baseUrl).updateMedicationCatalog(bearer(token), inventoryId, body)
    }

    suspend fun returnDispense(baseUrl: String, token: String, registId: Int): RegistrationRecordDto =
        envelope("退药失败") {
            ApiFactory.api(baseUrl).returnDispense(bearer(token), registId)
        } ?: throw IllegalStateException("退药结果为空")

    suspend fun dispenseRegistration(baseUrl: String, token: String, registId: Int): RegistrationRecordDto =
        envelope("发药失败") {
            ApiFactory.api(baseUrl).dispenseRegistration(bearer(token), registId)
        } ?: throw IllegalStateException("发药结果为空")

    suspend fun userSummary(baseUrl: String, token: String): AccountStatsDto =
        envelope("账户统计加载失败") { ApiFactory.api(baseUrl).userSummary(bearer(token)) } ?: AccountStatsDto()

    suspend fun usersPage(baseUrl: String, token: String, roleCode: String?, page: Int, size: Int = 50): PageResultDto<UserSummaryDto> =
        envelope("用户列表加载失败") {
            ApiFactory.api(baseUrl).users(bearer(token), roleCode?.takeIf { it.isNotBlank() }, page, size)
        } ?: PageResultDto()

    suspend fun updateUser(
        baseUrl: String,
        token: String,
        id: Int,
        roleCode: String,
        enabled: Boolean,
        deptName: String?,
        registLevel: String?,
    ): UserSummaryDto = envelope("账号更新失败") {
        ApiFactory.api(baseUrl).updateUser(
            bearer(token), id,
            UserUpdateRequestDto(roleCode, enabled, deptName?.takeIf { it.isNotBlank() }, registLevel?.takeIf { it.isNotBlank() }),
        )
    } ?: throw IllegalStateException("更新结果为空")

    suspend fun updateUserStatus(baseUrl: String, token: String, id: Int, status: String): UserSummaryDto =
        envelope("审核状态更新失败") {
            ApiFactory.api(baseUrl).updateUserStatus(bearer(token), id, UserStatusRequestDto(status))
        } ?: throw IllegalStateException("更新结果为空")

    suspend fun permissions(baseUrl: String, token: String): List<PermissionDto> =
        envelope("权限点加载失败") { ApiFactory.api(baseUrl).permissions(bearer(token)) } ?: emptyList()

    suspend fun roles(baseUrl: String, token: String): List<RolePermissionsDto> =
        envelope("角色加载失败") { ApiFactory.api(baseUrl).roles(bearer(token)) } ?: emptyList()

    suspend fun updateRolePermissions(baseUrl: String, token: String, code: String, perms: List<String>): List<String> =
        envelope("角色权限保存失败") {
            ApiFactory.api(baseUrl).updateRolePermissions(bearer(token), code, RolePermissionUpdateDto(perms))
        } ?: emptyList()

    suspend fun statsOverview(baseUrl: String, token: String, range: String): StatsOverviewRespDto =
        envelope("统计概览加载失败") { ApiFactory.api(baseUrl).statsOverview(bearer(token), range) } ?: StatsOverviewRespDto()

    suspend fun statsAnalytics(baseUrl: String, token: String, days: Int): AnalyticsRespDto =
        envelope("统计分析加载失败") { ApiFactory.api(baseUrl).statsAnalytics(bearer(token), days) } ?: AnalyticsRespDto()

    suspend fun statsWorkbench(baseUrl: String, token: String, date: String? = null): WorkbenchStatsDto =
        envelope("工作台数据加载失败") { ApiFactory.api(baseUrl).statsWorkbench(bearer(token), date) } ?: WorkbenchStatsDto()

    suspend fun statsHourly(baseUrl: String, token: String, date: String? = null): HourlyStatsDto =
        envelope("分时段统计加载失败") { ApiFactory.api(baseUrl).statsHourly(bearer(token), date) } ?: HourlyStatsDto()

    suspend fun schedules(baseUrl: String, token: String, doctorId: String?, from: String?, to: String?): List<ScheduleSummaryDto> =
        envelope("排班加载失败") {
            ApiFactory.api(baseUrl).schedules(bearer(token), doctorId?.takeIf { it.isNotBlank() }, from, to, null)
        } ?: emptyList()

    suspend fun generateSchedules(baseUrl: String, token: String, doctorId: String, workDate: String, capacity: Int, enabled: Boolean) {
        envelope("号源生成失败") {
            ApiFactory.api(baseUrl).generateSchedules(
                bearer(token),
                DaySlotBatchRequestDto(doctorId, workDate, capacity, null, enabled),
            )
        }
    }

    suspend fun updateSchedule(
        baseUrl: String,
        token: String,
        id: Int,
        doctorId: String,
        workDate: String,
        period: String?,
        capacity: Int,
        enabled: Boolean,
        slotTime: String?,
    ): ScheduleSummaryDto = envelope("排班更新失败") {
        ApiFactory.api(baseUrl).updateSchedule(
            bearer(token), id,
            ScheduleUpsertRequestDto(doctorId, workDate, period, capacity, enabled, slotTime),
        )
    } ?: throw IllegalStateException("更新结果为空")

    suspend fun deleteSchedule(baseUrl: String, token: String, id: Int): Boolean = withContext(Dispatchers.IO) {
        val res = try {
            ApiFactory.api(baseUrl).deleteSchedule(bearer(token), id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            throw IllegalStateException(apiError(e, "删除排班失败"), e)
        } catch (e: Exception) {
            throw IllegalStateException("无法连接服务器（${e.message ?: "网络异常"}）", e)
        }
        if (res.isSuccessful) true else throw IllegalStateException("删除排班失败（${res.code()}）")
    }

    suspend fun directoryDoctors(baseUrl: String, token: String): List<DoctorDirItemDto> =
        envelope("医生目录加载失败") {
            ApiFactory.api(baseUrl).directoryDoctors(bearer(token), null, 1, 200)
        }?.list ?: emptyList()

    suspend fun resetBackendDemo(baseUrl: String, token: String) {
        envelope("演示数据重置失败") { ApiFactory.api(baseUrl).resetDemo(bearer(token)) }
    }

    suspend fun queueBoard(baseUrl: String, token: String, doctorId: String, date: String?): QueueBoardDto =
        envelope("候诊队列加载失败") { ApiFactory.api(baseUrl).queueBoard(bearer(token), doctorId, date) }
            ?: QueueBoardDto(doctorId = doctorId)

    suspend fun queueCall(baseUrl: String, token: String, registId: Int): QueueBoardDto =
        envelope("叫号失败") { ApiFactory.api(baseUrl).queueCall(bearer(token), registId) }
            ?: throw IllegalStateException("叫号结果为空")

    suspend fun queuePass(baseUrl: String, token: String, registId: Int): QueueBoardDto =
        envelope("过号失败") { ApiFactory.api(baseUrl).queuePass(bearer(token), registId) }
            ?: throw IllegalStateException("过号结果为空")

    suspend fun queueHold(baseUrl: String, token: String, registId: Int): QueueBoardDto =
        envelope("恢复候诊失败") { ApiFactory.api(baseUrl).queueHold(bearer(token), registId) }
            ?: throw IllegalStateException("候诊结果为空")

    suspend fun saveDiagnosis(baseUrl: String, token: String, registId: Int, body: DiagnosisSaveRequestDto): DiagnosisSaveResultDto =
        envelope("接诊保存失败") { ApiFactory.api(baseUrl).saveDiagnosis(bearer(token), registId, body) }
            ?: throw IllegalStateException("接诊结果为空")

    suspend fun diagnoses(baseUrl: String, token: String, registId: Int): List<DiagnosisItemDto> =
        envelope("诊断加载失败") { ApiFactory.api(baseUrl).diagnoses(bearer(token), registId) } ?: emptyList()

    suspend fun savePrescription(baseUrl: String, token: String, registId: Int, items: List<com.rongchengyishu.his.data.model.MedicationItemRequestDto>): PrescriptionDetailDto =
        envelope("处方保存失败") {
            ApiFactory.api(baseUrl).savePrescription(bearer(token), registId, PrescriptionSaveRequestDto(items))
        } ?: throw IllegalStateException("处方保存结果为空")

    suspend fun doctorMedicationAdvice(baseUrl: String, token: String, body: DoctorMedicationAiRequestDto): AiResponseDto =
        envelope("AI 用药建议获取失败") { ApiFactory.api(baseUrl).doctorMedicationAdvice(bearer(token), body) }
            ?: throw IllegalStateException("AI 建议为空")

    suspend fun closeConsultSession(baseUrl: String, token: String, id: Int) {
        envelope("关闭会话失败") { ApiFactory.api(baseUrl).closeConsultSession(bearer(token), id) }
    }

    /** 患者到诊签到（仅当天待就诊可签到）。 */
    suspend fun patientCheckIn(baseUrl: String, token: String, id: Int) {
        envelope("签到失败") { ApiFactory.api(baseUrl).checkInRegistration(bearer(token), id) }
    }

    /** 患者病历聚合：基本信息 + 历史就诊。 */
    suspend fun patientMedicalRecord(baseUrl: String, token: String, patientUserId: Int): MedicalRecordDto? =
        envelope("病历加载失败") { ApiFactory.api(baseUrl).medicalRecord(bearer(token), patientUserId) }
            ?: MedicalRecordDto()

    /** 医生我的排班。 */
    suspend fun doctorScheduleRows(
        baseUrl: String,
        token: String,
        doctorId: String,
        from: String,
        to: String,
    ): List<ScheduleRowDto> =
        envelope("排班加载失败") {
            ApiFactory.api(baseUrl).doctorSchedules(bearer(token), doctorId, from, to)
        }.orEmpty()

    /** 管理员重置员工密码（默认口令）。 */
    suspend fun resetUserPassword(baseUrl: String, token: String, id: Int): String =
        envelope("密码重置失败") { ApiFactory.api(baseUrl).resetUserPassword(bearer(token), id) }.orEmpty()

    /** 管理员维护医生资料。 */
    suspend fun updateDoctor(
        baseUrl: String,
        token: String,
        doctorId: String,
        body: DoctorUpdateRequestDto,
    ): DoctorDirItemDto? = envelope("医生资料保存失败") {
        ApiFactory.api(baseUrl).updateDoctor(bearer(token), doctorId, body)
    }

    /** 公告列表，targetRole 为空时后端按当前用户角色过滤。 */
    suspend fun announcements(
        baseUrl: String,
        token: String,
        targetRole: String? = null,
        limit: Int = 20,
    ): List<AnnouncementDto> = envelope("公告加载失败") {
        ApiFactory.api(baseUrl).announcements(bearer(token), targetRole, limit)
    }.orEmpty()

    /** 管理员发布公告。 */
    suspend fun publishAnnouncement(baseUrl: String, token: String, body: AnnouncementCreateDto) {
        envelope("公告发布失败") { ApiFactory.api(baseUrl).createAnnouncement(bearer(token), body) }
    }
}
