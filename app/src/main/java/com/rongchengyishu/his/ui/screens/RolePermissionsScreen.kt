package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.InfoRow
import com.rongchengyishu.his.ui.components.LoadingBox
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 管理员：角色权限配置。
 * 覆盖式保存某角色的权限点；保存后该角色全部会话被后端撤销，需要重新登录。
 */
@Composable
fun RolePermissionsScreen(ui: AppUiState, vm: AppViewModel, onBack: () -> Unit) {
    val staff = ui.staff
    var selectedRole by remember { mutableStateOf("DOCTOR") }
    var error by remember { mutableStateOf("") }
    var dirty by remember { mutableStateOf(false) }

    LaunchedEffect(ui.session?.user?.id) {
        vm.loadRolesPermissions()
    }

    val role = staff.roles.firstOrNull { it.roleCode == selectedRole }
    var selected by remember(selectedRole, role?.permissions) {
        mutableStateOf(role?.permissions.orEmpty().toSet())
    }

    Scaffold(
        containerColor = Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            HisTopBar(
                title = "角色权限",
                onBack = onBack,
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Eyebrow("ROLE PERMISSIONS")
                    Text("角色权限配置", style = MaterialTheme.typography.headlineSmall, color = Pine)
                    Text(
                        "权限点来自数据库，是唯一权威来源；保存后立即生效并撤销该角色已有登录会话。",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }

            if (staff.permissionsLoading && staff.roles.isEmpty()) {
                item { LoadingBox("正在加载角色与权限点…") }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    staff.roles.forEach { r ->
                        FilterChip(
                            selected = selectedRole == r.roleCode,
                            onClick = {
                                selectedRole = r.roleCode
                                error = ""
                                dirty = false
                            },
                            label = { Text("${r.roleName} ${r.permissions?.size ?: 0}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Pine,
                                selectedLabelColor = Mint,
                                labelColor = Muted,
                            ),
                        )
                    }
                }
            }

            if (role != null) {
                item {
                    HisCard {
                        InfoRow("当前角色", "${role.roleName}（${role.roleCode}）")
                        InfoRow("已选权限点", "${selected.size} / ${staff.permissions.size}")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (role.roleCode == ui.session?.user?.roleCode?.uppercase()) {
                                "⚠ 你正在修改自己所属角色的权限，保存后当前账号也会被强制重新登录。"
                            } else {
                                "保存后「${role.roleName}」角色的所有在线会话将失效，需要重新登录。"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandRed,
                        )
                    }
                }

                staff.permissions.groupBy { it.module }.forEach { (module, perms) ->
                    item {
                        Text(
                            "模块 · $module",
                            style = MaterialTheme.typography.titleSmall,
                            color = Ink,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    item {
                        HisCard {
                            perms.forEach { perm ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(perm.name.ifBlank { perm.code }, style = MaterialTheme.typography.bodyMedium, color = Ink)
                                        if (perm.name.isNotBlank() && perm.name != perm.code) {
                                            Text(perm.code, style = MaterialTheme.typography.labelSmall, color = Muted)
                                        }
                                    }
                                    Switch(
                                        checked = perm.code in selected,
                                        onCheckedChange = { checked ->
                                            dirty = true
                                            selected = if (checked) selected + perm.code else selected - perm.code
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    if (error.isNotBlank()) {
                        Text(error, style = MaterialTheme.typography.labelSmall, color = BrandRed)
                        Spacer(Modifier.height(6.dp))
                    }
                    HisPrimaryButton(
                        text = if (!dirty) "保存权限（未修改）" else "保存「${role.roleName}」权限",
                        enabled = dirty && !staff.permissionsLoading,
                        onClick = {
                            error = ""
                            vm.saveRolePermissions(selectedRole, selected.toList()) { ok, err ->
                                if (ok) {
                                    dirty = false
                                } else {
                                    error = err
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}