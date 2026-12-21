package com.rongchengyishu.his

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Forum 
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import androidx.navigation.compose.rememberNavController
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.LoadingBox
import com.rongchengyishu.his.ui.screens.AccountSecurityScreen
import com.rongchengyishu.his.ui.screens.AdminScreen
import com.rongchengyishu.his.ui.screens.BillingScreen
import com.rongchengyishu.his.ui.screens.EditProfileScreen
import com.rongchengyishu.his.ui.screens.FamilyMembersScreen
import com.rongchengyishu.his.ui.screens.HelpFeedbackScreen
import com.rongchengyishu.his.ui.screens.PatientSettingsScreen
import com.rongchengyishu.his.ui.screens.RecordsScreen
import com.rongchengyishu.his.ui.screens.ReportsScreen
import com.rongchengyishu.his.ui.screens.ApiDocScreen
import com.rongchengyishu.his.ui.screens.AppointmentsScreen
import com.rongchengyishu.his.ui.screens.RemoteConsultScreen
import com.rongchengyishu.his.ui.screens.RemoteDoctorConsultScreen 
import com.rongchengyishu.his.ui.screens.DoctorScreen
import com.rongchengyishu.his.ui.screens.HomeScreen
import com.rongchengyishu.his.ui.screens.LoginScreen
import com.rongchengyishu.his.ui.screens.ForgotPasswordScreen
import com.rongchengyishu.his.ui.screens.NotificationsScreen
import com.rongchengyishu.his.ui.screens.MedicationScreen
import com.rongchengyishu.his.ui.screens.PharmacyScreen
import com.rongchengyishu.his.ui.screens.ProfileScreen
import com.rongchengyishu.his.ui.screens.QrScanScreen
import com.rongchengyishu.his.ui.screens.QueueScreen
import com.rongchengyishu.his.ui.screens.RegistrationScreen
import com.rongchengyishu.his.ui.screens.RolePermissionsScreen
import com.rongchengyishu.his.ui.screens.ScheduleScreen
import com.rongchengyishu.his.ui.screens.AnnouncementAdminScreen
import com.rongchengyishu.his.ui.screens.DoctorsAdminScreen
import com.rongchengyishu.his.data.demo.DemoRxStore
import com.rongchengyishu.his.data.notify.MedicationReminder
import com.rongchengyishu.his.data.chat.RealtimeChat
import com.rongchengyishu.his.data.demo.NotificationStore
import com.rongchengyishu.his.data.demo.XiaorongBrain
import com.rongchengyishu.his.ui.components.XiaorongAssistant
import com.rongchengyishu.his.ui.components.XiaorongPrefs
import com.rongchengyishu.his.ui.screens.SettingsScreen
import com.rongchengyishu.his.ui.screens.SignupScreen
import com.rongchengyishu.his.ui.screens.StaffAccountsScreen
import com.rongchengyishu.his.ui.screens.StatsScreen
import com.rongchengyishu.his.ui.screens.TriageResultScreen
import com.rongchengyishu.his.ui.screens.TriageScreen
import com.rongchengyishu.his.ui.theme.HisTheme

class MainActivity : ComponentActivity() {

    private val repository by lazy { (application as HisApplication).container.repository }

    /** 通知点击等外部入口带来的目标页，消费后清空。 */
    private var pendingTarget by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
        pendingTarget = intent?.getStringExtra("target")
        XiaorongPrefs.init(applicationContext)
        setContent {
            HisTheme {
                val vm: AppViewModel = viewModel(factory = AppViewModel.Factory(repository))
                HisApp(vm, pendingTarget) { pendingTarget = null }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        pendingTarget = intent.getStringExtra("target")
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private fun roleHome(ui: AppUiState): String = when (ui.session?.user?.roleCode?.uppercase()) {
    "DOCTOR" -> "doctor"
    "PHARMACIST" -> "pharmacy"
    "ADMIN" -> "admin"
    else -> "home"
}

/** 每个角色只看到自己的功能：看病相关入口仅出现在患者端。 */
private fun tabsFor(ui: AppUiState): List<Tab> = when (ui.session?.user?.roleCode?.uppercase()) {
    "DOCTOR" -> listOf(
        Tab("doctor", "接诊", Icons.Filled.Medication),
        Tab("doctor-consult", "咨询", Icons.Filled.Forum),
        Tab("profile", "我的", Icons.Filled.Person),
    )
    "PHARMACIST" -> listOf(
        Tab("pharmacy", "配药", Icons.Filled.LocalPharmacy),
        Tab("profile", "我的", Icons.Filled.Person),
    )
    "ADMIN" -> listOf(
        Tab("admin", "管理", Icons.Filled.Assessment),
        Tab("profile", "我的", Icons.Filled.Person),
    )
    else -> buildList {
        add(Tab("home", "首页", Icons.Filled.Home))
        add(Tab("appointments", "预约", Icons.Filled.DateRange))
        // 用药页始终可见：未挂号/未接诊/未配药时由页面给出对应提示
        add(Tab("medication", "用药", Icons.Filled.Medication))
        add(Tab("profile", "我的", Icons.Filled.Person))
    }
}

@Composable
fun HisApp(vm: AppViewModel, pendingTarget: String? = null, onTargetConsumed: () -> Unit = {}) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val backstack by nav.currentBackStackEntryAsState()
    val route = backstack?.destination?.route
    val tabs = tabsFor(ui)

    LaunchedEffect(ui.message) {
        ui.message?.let {
            snackbar.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    // 登录成功后进入对应角色首页
    LaunchedEffect(ui.session?.user?.id) {
        if (ui.session != null && route == "login") {
            nav.navigate(roleHome(ui)) {
                popUpTo("login") { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(ui.loading, ui.session?.user?.id) {
        if (!ui.loading && nav.currentDestination == null) {
            val start = when {
                ui.guest -> "home"
                ui.session == null -> "login"
                else -> roleHome(ui)
            }
            nav.navigate(start) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // 登录后在 App 级别常驻实时通道：离开咨询页也能收到消息并弹通知
    val appContext = LocalContext.current.applicationContext
    LaunchedEffect(ui.session?.user?.id, ui.config.baseUrl) {
        val s = ui.session
        if (s != null) {
            RealtimeChat.bind(ui.config.baseUrl, s.token, s.user, appContext)
        } else {
            RealtimeChat.unbind()
        }
    }

    // 从通知点进来时直接落到用药页
    LaunchedEffect(ui.session?.user?.id, pendingTarget) {
        if (pendingTarget != null && ui.session != null) {
            nav.navigate(pendingTarget) { launchSingleTop = true }
            onTargetConsumed()
        }
    }

    // 用药到点提醒：前台时弹对话框（后台由系统通知栏负责）
    MedicationReminder.alert.value?.let { medAlert ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { MedicationReminder.alert.value = null },
            title = { Text(medAlert.title, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold) },
            text = { Text(medAlert.body) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    MedicationReminder.alert.value = null
                    nav.navigate("medication") { launchSingleTop = true }
                }) { Text("去打卡") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { MedicationReminder.alert.value = null }) {
                    Text("知道了")
                }
            },
        )
    }

    val xrPatientName = ui.session?.user?.realName.orEmpty()
    val xrCtx = XiaorongBrain.Context(
        patientName = xrPatientName,
        appointments = ui.appointments,
        queue = ui.queue,
        plans = ui.plans,
        checkIns = ui.checkIns,
        prescriptions = DemoRxStore.records.filter { it.patientName == xrPatientName },
        departments = ui.departments,
        doctors = ui.doctors,
        unreadNotifications = NotificationStore.unreadCount(xrPatientName) + RealtimeChat.unreadTotal,
    )
    val rootRoute = roleHome(ui)

    Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                androidx.compose.material3.Snackbar(
                    snackbarData = data,
                    containerColor = com.rongchengyishu.his.ui.theme.Paper,
                    contentColor = com.rongchengyishu.his.ui.theme.Ink,
                    actionColor = com.rongchengyishu.his.ui.theme.Pine,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        },
        bottomBar = {
            if (route in tabs.map { it.route }) {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = route == tab.route,
                                onClick = {
                                    if (ui.guest && tab.route != "home") {
                                        // 游客只能逛首页；其余入口一律引导登录
                                        nav.navigate("login") {
                                            popUpTo(rootRoute) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    } else if (route != tab.route) {
                                        nav.navigate(tab.route) {
                                            popUpTo(rootRoute) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = com.rongchengyishu.his.ui.theme.Pine,
                                    selectedTextColor = com.rongchengyishu.his.ui.theme.Pine,
                                    indicatorColor = com.rongchengyishu.his.ui.theme.MintSoft,
                                    unselectedIconColor = com.rongchengyishu.his.ui.theme.Muted,
                                    unselectedTextColor = com.rongchengyishu.his.ui.theme.Muted,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        if (ui.loading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) { LoadingBox("正在初始化蓉城医枢…") }
            return@Scaffold
        }
        NavHost(
            navController = nav,
            startDestination = when {
                ui.guest -> "home"
                ui.session == null -> "login"
                else -> rootRoute
            },
            modifier = Modifier.padding(padding),
        ) {
            composable("login") {
                LoginScreen(
                    ui,
                    vm,
                    onNavigate = { nav.navigate(it) },
                    onGuest = {
                        vm.enterGuest()
                        nav.navigate("home") {
                            popUpTo("login") { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
        composable("forgot") {
            ForgotPasswordScreen(ui, vm, onBack = { nav.popBackStack() })
        }
            composable("signup") {
                SignupScreen(ui, vm, onBack = { nav.popBackStack() })
            }
            composable("home") {
                HomeScreen(ui) { target ->
                    when (target) {
                        "stats" -> nav.navigate("stats")
                        "doctor" -> nav.navigate("doctor")
                        "settings" -> nav.navigate("settings")
                        else -> nav.navigate(target)
                    }
                }
            }
            composable("appointments") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    AppointmentsScreen(ui, vm) { nav.navigate(it) }
                }
            }
            composable("medication") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    MedicationScreen(ui, vm) { nav.navigate(it) }
                }
            }
            composable("profile") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    ProfileScreen(ui, vm) { nav.navigate(it) }
                }
            }
            // 扫一扫确认登录电脑网页端：全屏相机页，不带外层顶部栏
            composable("qr-scan") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    QrScanScreen(
                        ui = ui,
                        vm = vm,
                        onBack = { nav.popBackStack() },
                        onNeedLogin = {
                            nav.navigate("login") {
                                popUpTo(rootRoute) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                    )
                }
            }
            composable("triage") {
                Frame("智能分诊", onBack = { nav.popBackStack() }) {
                    TriageScreen(ui, vm) {
                        nav.navigate("triage-result") { launchSingleTop = true }
                    }
                }
            }
            composable("triage-result") {
                Frame("分诊结果", onBack = { nav.popBackStack() }) {
                    TriageResultScreen(
                        ui = ui,
                        onBack = { nav.popBackStack() },
                        onRegister = {
                            nav.navigate("register") {
                                popUpTo("triage-result") { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }
            }
            composable(
                route = "register?dept={dept}",
                arguments = listOf(navArgument("dept") { defaultValue = "" }),
            ) { entry ->
                GuestGuard(ui.guest, nav, rootRoute) {
                    Frame("挂号预约", onBack = { nav.popBackStack() }) {
                        RegistrationScreen(
                            ui = ui,
                            vm = vm,
                            initialDept = entry.arguments?.getString("dept")?.takeIf { it.isNotBlank() },
                        ) { target ->
                            nav.navigate(target) {
                                popUpTo("register?dept={dept}") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }
            composable("register") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    Frame("挂号预约", onBack = { nav.popBackStack() }) {
                        RegistrationScreen(ui, vm) { target ->
                            // 预约成功后直接替换掉挂号页，避免返回栈里堆积 register/appointments 两层
                            nav.navigate(target) {
                                popUpTo("register") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                }
            }
            composable("queue") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    Frame("候诊查询", onBack = { nav.popBackStack() }) { QueueScreen(ui, onRefresh = { vm.refreshQueue() }) }
                }
            }
            composable("consult") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    // 在线咨询页自带绿色页头，不需要外层返回箭头模块
                    RemoteConsultScreen(ui, vm)
                }
            }
            composable("consult/{threadId}") { entry ->
                GuestGuard(ui.guest, nav, rootRoute) {
                    RemoteConsultScreen(
                        ui = ui,
                        vm = vm,
                        initialThreadId = entry.arguments?.getString("threadId")?.toIntOrNull(),
                        onCloseThread = { nav.popBackStack() },
                    )
                }
            }
            composable("notifications") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    // 消息中心不需要顶部返回箭头模块，整页直接由内容区铺满
                    NotificationsScreen(
                        ui,
                        vm,
                        onOpenConsult = { id -> nav.navigate("consult/$id") { launchSingleTop = true } },
                        onOpenMedication = {
                            nav.navigate("medication") {
                                popUpTo(rootRoute) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                    )
                }
            }
            // 角色工作台是各自的一级页面，没有返回箭头
            composable("doctor") {
                GuestGuard(ui.guest, nav, rootRoute) { DoctorScreen(ui, vm) { nav.navigate(it) } }
            }
            composable("doctor-consult") {
                GuestGuard(ui.guest, nav, rootRoute) { RemoteDoctorConsultScreen(ui, vm) }
            }
            composable("pharmacy") {
                GuestGuard(ui.guest, nav, rootRoute) { PharmacyScreen(ui, vm) }
            }
            composable("admin") {
                GuestGuard(ui.guest, nav, rootRoute) { AdminScreen(ui, vm) { nav.navigate(it) } }
            }
            composable("staff") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    StaffAccountsScreen(ui, vm, onBack = { nav.popBackStack() })
                }
            }
            composable("stats") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    Frame("", onBack = { nav.popBackStack() }) { StatsScreen(ui, vm) }
                }
            }
            composable("schedule") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    ScheduleScreen(ui, vm, onBack = { nav.popBackStack() })
                }
            }
            composable("permissions") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    RolePermissionsScreen(ui, vm, onBack = { nav.popBackStack() })
                }
            }
            composable("doctors_admin") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    DoctorsAdminScreen(ui, vm, onBack = { nav.popBackStack() })
                }
            }
            composable("announcements_admin") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    AnnouncementAdminScreen(ui, vm, onBack = { nav.popBackStack() })
                }
            }
            composable("settings") {
                // 连接设置必须在登录前可达：服务器地址填错导致登录失败时，要能从登录页返回修改。
                Frame("连接设置", onBack = { nav.popBackStack() }) { SettingsScreen(ui, vm) }
            }
            composable("profile-edit") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    EditProfileScreen(
                        ui,
                        onBack = { nav.popBackStack() },
                        onSaved = {},
                        onSave = { profile ->
                            vm.syncProfileToServer(profile.realName, profile.phone, profile.email)
                        },
                    )
                }
            }
            composable("family") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    FamilyMembersScreen(onBack = { nav.popBackStack() })
                }
            }
            composable("records-rx") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    RecordsScreen(ui, initialTab = 0, onBack = { nav.popBackStack() })
                }
            }
            composable("records-visits") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    RecordsScreen(ui, initialTab = 1, onBack = { nav.popBackStack() })
                }
            }
            composable("reports") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    ReportsScreen(ui, onBack = { nav.popBackStack() })
                }
            }
            composable("billing") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    BillingScreen(ui, onBack = { nav.popBackStack() })
                }
            }
            composable("patient-settings") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    PatientSettingsScreen(
                        onBack = { nav.popBackStack() },
                        onNavigate = { nav.navigate(it) },
                    )
                }
            }
            composable("help") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    HelpFeedbackScreen(onBack = { nav.popBackStack() })
                }
            }
            composable("account-security") {
                GuestGuard(ui.guest, nav, rootRoute) {
                    AccountSecurityScreen(ui, vm, onBack = { nav.popBackStack() })
                }
            }
            composable("api-doc") {
                Frame("接口清单", onBack = { nav.popBackStack() }) { ApiDocScreen() }
            }
        }
    }
        XiaorongAssistant(
            // 挂号选时段页底部是摘要卡与确认按钮，候诊叫号页是整页信息卡，我的预约页是列表卡片，
            // 悬浮球都会压住内容；「我的」页是密集的功能列表，悬浮球会挡住右侧箭头与退出按钮，这里也隐藏。
            // 注意 register 路由带可选参数，只能按前缀判断。
            visible = ui.session?.user?.roleCode.equals("PATIENT", true) &&
                !XiaorongPrefs.hidden &&
                !route.orEmpty().startsWith("register") &&
                !route.orEmpty().startsWith("queue") &&
                !route.orEmpty().startsWith("appointments") &&
                !route.orEmpty().startsWith("qr-scan") &&
                route.orEmpty() != "profile",
            currentRoute = route,
            ctx = xrCtx,
            onNavigate = { target -> nav.navigate(target) { launchSingleTop = true } },
            askAi = { text -> vm.xiaorongChat(text) },
        )
    }
}

@Composable
private fun Frame(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    // 外层 Scaffold 已经把状态栏 / 导航栏的 insets 算进 padding，
    // 这里再让内层 Scaffold 和 TopAppBar 各消费一次就会顶出一大块空白。
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            HisTopBar(
                title = title,
                onBack = onBack,
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        },
    ) { inner ->
        Box(modifier = Modifier.fillMaxSize().padding(inner)) { content() }
    }
}

/** 游客模式兜底：直接进到需要登录的页面时，自动引导去登录。 */
@Composable
private fun GuestGuard(
    guest: Boolean,
    nav: androidx.navigation.NavHostController,
    rootRoute: String,
    content: @Composable () -> Unit,
) {
    if (!guest) {
        content()
        return
    }
    LaunchedEffect(Unit) {
        nav.navigate("login") {
            popUpTo(rootRoute) { inclusive = false }
            launchSingleTop = true
        }
    }
}
