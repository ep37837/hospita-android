package com.rongchengyishu.his

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.LoadingBox
import com.rongchengyishu.his.ui.screens.ApiDocScreen
import com.rongchengyishu.his.ui.screens.AppointmentsScreen
import com.rongchengyishu.his.ui.screens.ConsultScreen
import com.rongchengyishu.his.ui.screens.DoctorScreen
import com.rongchengyishu.his.ui.screens.HomeScreen
import com.rongchengyishu.his.ui.screens.LoginScreen
import com.rongchengyishu.his.ui.screens.MedicationScreen
import com.rongchengyishu.his.ui.screens.ProfileScreen
import com.rongchengyishu.his.ui.screens.QueueScreen
import com.rongchengyishu.his.ui.screens.RegistrationScreen
import com.rongchengyishu.his.ui.screens.SettingsScreen
import com.rongchengyishu.his.ui.screens.StatsScreen
import com.rongchengyishu.his.ui.screens.TriageScreen
import com.rongchengyishu.his.ui.theme.HisTheme

class MainActivity : ComponentActivity() {

    private val repository by lazy { (application as HisApplication).container.repository }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HisTheme {
                val vm: AppViewModel = viewModel(factory = AppViewModel.Factory(repository))
                HisApp(vm)
            }
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "首页", Icons.Filled.Home),
    Tab("appointments", "预约", Icons.Filled.DateRange),
    Tab("medication", "用药", Icons.Filled.Medication),
    Tab("profile", "我的", Icons.Filled.Person),
)

@Composable
fun HisApp(vm: AppViewModel) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val backstack by nav.currentBackStackEntryAsState()
    val route = backstack?.destination?.route

    LaunchedEffect(ui.message) {
        ui.message?.let {
            snackbar.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    LaunchedEffect(ui.loading) {
        if (!ui.loading) {
            val target = if (ui.session == null) "login" else "home"
            if (nav.currentDestination?.route == null) {
                nav.navigate(target) { popUpTo(0) { inclusive = true } }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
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
                                    if (route != tab.route) {
                                        // 不保存/恢复二级页面状态：否则从「挂号预约」深栈点「首页」时，
                                        // restoreState 会把刚被弹出的预约页恢复回来，表现为“点了没反应”。
                                        nav.navigate(tab.route) {
                                            popUpTo("home") { inclusive = false }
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
            startDestination = if (ui.session == null) "login" else "home",
            modifier = Modifier.padding(padding),
        ) {
            composable("login") { LoginScreen(ui, vm) }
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
                AppointmentsScreen(ui, vm) { nav.navigate(it) }
            }
            composable("medication") { MedicationScreen(ui, vm) }
            composable("profile") {
                ProfileScreen(ui, vm) { nav.navigate(it) }
            }
            composable("triage") {
                Frame("智能分诊", onBack = { nav.popBackStack() }) {
                    TriageScreen(ui, vm) { nav.navigate(it) }
                }
            }
            composable("register") {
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
            composable("queue") {
                Frame("候诊查询", onBack = { nav.popBackStack() }) { QueueScreen(ui) }
            }
            composable("consult") {
                Frame("在线咨询", onBack = { nav.popBackStack() }) { ConsultScreen(ui, vm) }
            }
            composable("doctor") {
                Frame("医生工作台", onBack = { nav.popBackStack() }) {
                    DoctorScreen(ui) { nav.navigate(it) }
                }
            }
            composable("stats") {
                Frame("运营看板", onBack = { nav.popBackStack() }) { StatsScreen(ui) }
            }
            composable("settings") {
                Frame("连接设置", onBack = { nav.popBackStack() }) { SettingsScreen(ui, vm) }
            }
            composable("api-doc") {
                Frame("接口清单", onBack = { nav.popBackStack() }) { ApiDocScreen() }
            }
        }
    }
}

@Composable
private fun Frame(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { HisTopBar(title = title, onBack = onBack) },
    ) { inner ->
        Box(modifier = Modifier.fillMaxSize().padding(inner)) { content() }
    }
}