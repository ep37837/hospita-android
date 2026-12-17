package com.rongchengyishu.his.data

import android.content.Context

/**
 * 登录页「记住密码」的本地存储（课程实验）。
 *
 * 安全说明：这里为了演示 SharedPreferences 读写，把账号与口令以明文保存在
 * 应用私有目录中。真实产品不应在客户端保存明文口令，应改用
 * EncryptedSharedPreferences / Android Keystore，或只保存短期令牌，
 * 并提供「退出即清除」等策略。清理应用数据可移除本文件内容。
 */
class RememberPrefs(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("his_remember_login", Context.MODE_PRIVATE)

    val remember: Boolean
        get() = prefs.getBoolean(KEY_REMEMBER, false)

    val loginId: String
        get() = prefs.getString(KEY_LOGIN_ID, "").orEmpty()

    /** 只有勾选「记住密码」时才返回保存的口令。 */
    val password: String
        get() = if (remember) prefs.getString(KEY_PASSWORD, "").orEmpty() else ""

    fun save(loginId: String, password: String) {
        prefs.edit()
            .putString(KEY_LOGIN_ID, loginId)
            .putString(KEY_PASSWORD, password)
            .putBoolean(KEY_REMEMBER, true)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_LOGIN_ID = "loginId"
        private const val KEY_PASSWORD = "password"
        private const val KEY_REMEMBER = "remember"

        fun get(context: Context): RememberPrefs = RememberPrefs(context)
    }
}