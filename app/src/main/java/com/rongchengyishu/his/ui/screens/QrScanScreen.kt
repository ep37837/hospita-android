package com.rongchengyishu.his.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.rongchengyishu.his.data.HisRepository
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.QrLoginState
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

/**
 * 扫一扫确认登录电脑网页端：
 * 1) 仅负责扫码后调后端 scan / confirm（用当前 App 登录令牌），网页端自行轮询与兑换令牌；
 * 2) 二维码原文必须为 rcqr://login?t= 开头，整串原样作为 ticket 上报，不拆分不校验内部字段；
 * 3) 演示模式 / 未登录禁止确认；确认成功后不改变 App 自身登录状态。
 */
@Composable
fun QrScanScreen(
    ui: AppUiState,
    vm: AppViewModel,
    onBack: () -> Unit,
    onNeedLogin: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val session = ui.session
    val demoBlocked = session?.demo == true
    val needLogin = session == null && !ui.guest
    val qrState = ui.qrLogin

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var permissionRequestKey by remember { mutableIntStateOf(0) }
    var invalidHint by remember { mutableStateOf<String?>(null) }
    val gate = remember { ScanGate() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        permissionDenied = !granted
    }

    // 离开扫码页时重置扫码状态，避免残留弹窗状态影响下次进入
    DisposableEffect(Unit) {
        onDispose { vm.resetQrLoginState() }
    }

    // 进入页面动态申请相机权限（演示模式 / 未登录无需申请）
    LaunchedEffect(demoBlocked, needLogin, permissionRequestKey) {
        if (!demoBlocked && !needLogin && !hasPermission && !permissionDenied) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // 从系统设置返回时重新检查权限
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                if (granted) {
                    hasPermission = true
                    permissionDenied = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 失败弹窗关闭 / 状态重置后解除扫码锁定，允许重新扫描；其它状态保持锁定避免重复请求
    LaunchedEffect(qrState) {
        if (qrState is QrLoginState.Idle) gate.unlock()
    }

    // 非法二维码提示 2.2 秒后自动消失
    LaunchedEffect(invalidHint) {
        if (invalidHint != null) {
            delay(2200)
            invalidHint = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF07140F))) {
        when {
            demoBlocked -> BlockedCard(
                title = "演示模式不支持扫码登录",
                body = "当前为演示会话，确认电脑端登录需要后端真实账号会话。请退出演示模式，使用真实账号登录后再扫一扫。",
                primaryText = "返回",
                onPrimary = onBack,
            )

            needLogin -> BlockedCard(
                title = "请先登录后再扫码",
                body = "扫码确认电脑端登录需要使用已登录的 App 账号会话，登录后回到「我的 - 扫一扫」即可继续。",
                primaryText = "去登录",
                onPrimary = onNeedLogin,
                secondaryText = "返回",
                onSecondary = onBack,
            )

            else -> {
                if (hasPermission) {
                    CameraPreview(
                        gate = gate,
                        onQrDecoded = { text ->
                            invalidHint = null
                            vm.scanQrTicket(text)
                        },
                        onInvalidQr = {
                            invalidHint = "请扫描蓉城医家电脑端登录二维码"
                        },
                    )
                    ScanOverlay(
                        scanning = qrState is QrLoginState.Scanning,
                        invalidHint = invalidHint,
                    )
                } else {
                    PermissionRequestCard(
                        denied = permissionDenied,
                        onOpenSettings = {
                            runCatching {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null),
                                )
                                context.startActivity(intent)
                            }
                        },
                        onRetry = {
                            permissionDenied = false
                            permissionRequestKey += 1
                        },
                    )
                }

                // 顶部返回按钮 + 标题
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .align(Alignment.TopStart),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = Color.White,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "扫一扫",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                }
            }
        }

        // 已扫码待确认 / 确认中：弹确认对话框
        val scanned = when (qrState) {
            is QrLoginState.Scanned -> qrState
            is QrLoginState.Confirming -> qrState.scanned
            else -> null
        }
        if (scanned != null && !demoBlocked && !needLogin) {
            QrConfirmDialog(
                scanned = scanned,
                confirming = qrState is QrLoginState.Confirming,
                onApprove = { vm.confirmQrLogin(true) },
                onCancel = { vm.confirmQrLogin(false) },
            )
        }

        // 确认成功：提示完成
        if (qrState is QrLoginState.Confirmed && !demoBlocked && !needLogin) {
            ConfirmedCard(portal = qrState.portal, onDone = onBack)
        }

        // 失败原因：可重新扫描 / 未登录引导去登录
        if (qrState is QrLoginState.Failed && !demoBlocked && !needLogin) {
            AlertDialog(
                onDismissRequest = { vm.resetQrLoginState() },
                containerColor = Paper,
                shape = RoundedCornerShape(26.dp),
                title = {
                    Text(
                        if (qrState.needLogin) "请先登录" else "扫码未成功",
                        style = MaterialTheme.typography.titleLarge,
                        color = Ink,
                    )
                },
                text = {
                    Text(
                        qrState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ink,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (qrState.needLogin) onNeedLogin() else vm.resetQrLoginState()
                        },
                    ) {
                        Text(if (qrState.needLogin) "去登录" else "重新扫描", color = Pine, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    if (qrState.needLogin) {
                        TextButton(onClick = onBack) { Text("返回", color = Muted) }
                    }
                },
            )
        }
    }
}

/** 扫码闸门：连续识别到二维码时加锁，只发一次 scan 请求；失败重置后再放开。 */
private class ScanGate {
    @Volatile
    private var locked: Boolean = false

    @Volatile
    var lastInvalidAt: Long = 0L

    @Synchronized
    fun isLocked(): Boolean = locked

    @Synchronized
    fun tryLock(): Boolean {
        if (locked) return false
        locked = true
        return true
    }

    @Synchronized
    fun unlock() {
        locked = false
    }
}

@Composable
private fun CameraPreview(
    gate: ScanGate,
    onQrDecoded: (String) -> Unit,
    onInvalidQr: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val decodedState by rememberUpdatedState(onQrDecoded)
    val invalidState by rememberUpdatedState(onInvalidQr)

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize(),
    )

    DisposableEffect(lifecycleOwner) {
        val executor = Executors.newSingleThreadExecutor()
        val reader = MultiFormatReader()
        val hints = mapOf(
            DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
            DecodeHintType.TRY_HARDER to true,
        )
        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
            .build()
        analysis.setAnalyzer(executor) { image ->
            try {
                val text = if (!gate.isLocked()) decodeQr(image, reader, hints) else null
                if (text != null) {
                    if (text.startsWith(HisRepository.QR_LOGIN_PREFIX)) {
                        // 只锁一次：连续帧识别到同一二维码不会重复发 scan
                        if (gate.tryLock()) {
                            mainHandler.post { decodedState(text) }
                        }
                    } else {
                        val now = SystemClock.elapsedRealtime()
                        if (now - gate.lastInvalidAt > 1800L) {
                            gate.lastInvalidAt = now
                            mainHandler.post { invalidState() }
                        }
                    }
                }
            } catch (_: Throwable) {
                // 单帧解码异常忽略，继续下一帧
            } finally {
                image.close()
            }
        }
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener(
            {
                try {
                    val provider = future.get()
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis,
                    )
                } catch (_: Throwable) {
                    // 相机不可用（无后置摄像头 / 被占用）时保持页面不崩溃
                }
            },
            ContextCompat.getMainExecutor(context),
        )
        onDispose {
            runCatching { analysis.clearAnalyzer() }
            runCatching { if (future.isDone) future.get().unbindAll() }
            executor.shutdownNow()
        }
    }
}

/** 用 ZXing 纯 Java 解码 Y 平面亮度数据中的二维码。 */
private fun decodeQr(
    image: ImageProxy,
    reader: MultiFormatReader,
    hints: Map<DecodeHintType, Any>,
): String? {
    val plane = image.planes.firstOrNull() ?: return null
    val width = image.width
    val height = image.height
    if (width <= 0 || height <= 0) return null
    if (plane.pixelStride != 1) return null
    val buffer = plane.buffer
    val rowStride = plane.rowStride
    val y = ByteArray(width * height)
    buffer.rewind()
    if (rowStride == width) {
        val n = minOf(buffer.remaining(), y.size)
        if (n < y.size) return null
        buffer.get(y, 0, y.size)
    } else {
        for (row in 0 until height) {
            val start = row * rowStride
            if (start + width > buffer.limit()) return null
            buffer.position(start)
            buffer.get(y, row * width, width)
        }
    }
    return try {
        val source = PlanarYUVLuminanceSource(y, width, height, 0, 0, width, height, false)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        reader.decode(bitmap, hints)?.text
    } catch (_: ReaderException) {
        null
    } catch (_: Throwable) {
        null
    } finally {
        reader.reset()
    }
}

@Composable
private fun ScanOverlay(scanning: Boolean, invalidHint: String?) {
    val transition = rememberInfiniteTransition(label = "qrScanLine")
    val lineProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "line",
    )
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(264.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stroke = 4.dp.toPx()
                val len = 34.dp.toPx()
                val r = 24.dp.toPx()
                // 半透明细边框
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.35f),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                // 四角高亮折线
                val corner = Mint
                val cap = StrokeCap.Round
                // 左上
                drawArc(corner, 180f, 90f, false, Offset(0f, 0f), Size(r * 2, r * 2), style = Stroke(stroke, cap = cap))
                drawLine(corner, Offset(0f, r), Offset(0f, len), stroke, cap)
                drawLine(corner, Offset(r, 0f), Offset(len, 0f), stroke, cap)
                // 右上
                drawArc(corner, 270f, 90f, false, Offset(w - r * 2, 0f), Size(r * 2, r * 2), style = Stroke(stroke, cap = cap))
                drawLine(corner, Offset(w - r, 0f), Offset(w - len, 0f), stroke, cap)
                drawLine(corner, Offset(w, r), Offset(w, len), stroke, cap)
                // 左下
                drawArc(corner, 90f, 90f, false, Offset(0f, h - r * 2), Size(r * 2, r * 2), style = Stroke(stroke, cap = cap))
                drawLine(corner, Offset(0f, h - r), Offset(0f, h - len), stroke, cap)
                drawLine(corner, Offset(r, h), Offset(len, h), stroke, cap)
                // 右下
                drawArc(corner, 0f, 90f, false, Offset(w - r * 2, h - r * 2), Size(r * 2, r * 2), style = Stroke(stroke, cap = cap))
                drawLine(corner, Offset(w - r, h), Offset(w - len, h), stroke, cap)
                drawLine(corner, Offset(w, h - r), Offset(w, h - len), stroke, cap)
                // 扫描线
                val inset = 16.dp.toPx()
                val y = inset + (h - inset * 2) * lineProgress
                drawLine(
                    color = Mint.copy(alpha = 0.9f),
                    start = Offset(inset, y),
                    end = Offset(w - inset, y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        Spacer(Modifier.height(26.dp))
        if (scanning) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x99000000))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Mint,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(10.dp))
                Text("正在校验二维码…", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
        } else {
            Text(
                invalidHint ?: "将电脑端登录二维码放入框内，即可自动识别",
                style = MaterialTheme.typography.bodyMedium,
                color = if (invalidHint != null) Mint else Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x99000000))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "仅支持蓉城医家电脑端登录二维码，扫一扫不会改动 App 当前登录账号",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 36.dp),
        )
    }
}

@Composable
private fun QrConfirmDialog(
    scanned: QrLoginState.Scanned,
    confirming: Boolean,
    onApprove: () -> Unit,
    onCancel: () -> Unit,
) {
    var remaining by remember(scanned.ticket) { mutableIntStateOf(scanned.expiresInSeconds) }
    LaunchedEffect(scanned.ticket) {
        while (remaining > 0) {
            delay(1000)
            remaining -= 1
        }
    }
    val expired = remaining <= 0
    AlertDialog(
        onDismissRequest = { if (!confirming) onCancel() },
        containerColor = Paper,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                "确认在电脑端登录蓉城医家网页？",
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DialogInfoRow("当前登录人", "${scanned.userName}（${scanned.userAccount}）")
                DialogInfoRow("角色", scanned.roleLabel)
                DialogInfoRow("登录入口", portalLabel(scanned.portal))
                DialogInfoRow(
                    "二维码有效期",
                    if (expired) "已过期" else "剩余 %02d:%02d".format(remaining / 60, remaining % 60),
                )
                if (expired) {
                    Text(
                        "二维码已过期，请在电脑端刷新二维码后重新扫描。",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandRed,
                    )
                }
                Text(
                    "确认后电脑端将自动登录为当前账号，App 端保持原登录状态不变。",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onApprove,
                enabled = !confirming && !expired,
            ) {
                Text(
                    if (confirming) "提交中…" else "确认登录",
                    color = if (confirming || expired) Muted else Pine,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onCancel,
                enabled = !confirming,
            ) {
                Text("取消", color = Muted)
            }
        },
    )
}

@Composable
private fun DialogInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            modifier = Modifier.width(92.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = Ink,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ConfirmedCard(portal: String, onDone: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE607140F))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Paper)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = Pine,
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "已确认，请在电脑上继续操作",
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "登录入口：${portalLabel(portal)} · 网页端将自动进入系统，可关闭本页面。",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            HisPrimaryButton(text = "完成", onClick = onDone)
        }
    }
}

@Composable
private fun PermissionRequestCard(
    denied: Boolean,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Paper)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                if (denied) "需要相机权限才能扫码" else "正在申请相机权限…",
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                if (denied) {
                    "相机仅用于扫描电脑端登录二维码，不会保存或上传画面。请在系统设置中允许「蓉城医家」使用相机，或重新申请权限。"
                } else {
                    "请在弹出的系统提示中允许使用相机，用于扫描电脑端登录二维码。"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            if (denied) {
                Spacer(Modifier.height(20.dp))
                HisPrimaryButton(text = "去设置开启权限", onClick = onOpenSettings)
                Spacer(Modifier.height(10.dp))
                HisGhostButton(
                    text = "重新申请权限",
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun BlockedCard(
    title: String,
    body: String,
    primaryText: String,
    onPrimary: () -> Unit,
    secondaryText: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Paper)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            HisPrimaryButton(text = primaryText, onClick = onPrimary)
            if (secondaryText != null && onSecondary != null) {
                Spacer(Modifier.height(10.dp))
                HisGhostButton(
                    text = secondaryText,
                    onClick = onSecondary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun portalLabel(portal: String?): String =
    if (portal?.trim()?.lowercase() == "patient") "患者端" else "员工端"