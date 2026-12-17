package com.rongchengyishu.his.data

import android.content.Context
import java.io.File

/**
 * 患者个人资料偏好（课程实验）：目前只保存「我的」页头像的本地文件路径。
 *
 * 使用普通 SharedPreferences，仅作课堂演示；头像文件存放在应用私有目录
 * filesDir/avatar_<userId>.jpg，卸载或清除应用数据后随之失效。
 */
class UserPrefs(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("his_user_prefs", Context.MODE_PRIVATE)

    /** 读取头像路径；文件已被删除时返回 null，调用方回退到默认头像。 */
    fun avatarPath(userId: Int): String? =
        prefs.getString(KEY_AVATAR_PREFIX + userId, null)
            ?.takeIf { it.isNotBlank() && File(it).exists() }

    fun saveAvatarPath(userId: Int, path: String) {
        prefs.edit().putString(KEY_AVATAR_PREFIX + userId, path).apply()
    }

    fun clearAvatar(userId: Int) {
        prefs.edit().remove(KEY_AVATAR_PREFIX + userId).apply()
    }

    companion object {
        private const val KEY_AVATAR_PREFIX = "avatar_"

        fun get(context: Context): UserPrefs = UserPrefs(context)
    }
}