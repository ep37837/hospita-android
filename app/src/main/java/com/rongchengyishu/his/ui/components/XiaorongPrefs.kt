package com.rongchengyishu.his.ui.components

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * 小蓉助手的本地偏好（SharedPreferences）：
 * - hidden：是否在「连接设置」里被彻底关闭
 * - side：攀附在哪一侧边框（right / left），长按小蓉可切换
 */
object XiaorongPrefs {
    private const val FILE = "xiaorong_prefs"
    private const val KEY_HIDDEN = "hidden"
    private const val KEY_SIDE = "side"

    private var appCtx: Context? = null

    var hidden by mutableStateOf(false)
        private set

    var side by mutableStateOf("right")
        private set

    fun init(context: Context) {
        if (appCtx != null) return
        val ctx = context.applicationContext
        appCtx = ctx
        val sp = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        hidden = sp.getBoolean(KEY_HIDDEN, false)
        side = sp.getString(KEY_SIDE, "right") ?: "right"
    }

    fun setHidden(context: Context, value: Boolean) {
        init(context)
        hidden = value
        appCtx?.getSharedPreferences(FILE, Context.MODE_PRIVATE)?.edit()?.putBoolean(KEY_HIDDEN, value)?.apply()
    }

    fun setSide(context: Context, value: String) {
        init(context)
        side = value
        appCtx?.getSharedPreferences(FILE, Context.MODE_PRIVATE)?.edit()?.putString(KEY_SIDE, value)?.apply()
    }

    fun toggleSide(context: Context) {
        setSide(context, if (side == "left") "right" else "left")
    }
}