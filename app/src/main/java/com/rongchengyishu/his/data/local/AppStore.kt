package com.rongchengyishu.his.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rongchengyishu.his.data.model.Appointment
import com.rongchengyishu.his.data.model.CheckInRecord
import com.rongchengyishu.his.data.model.ConsultMessage
import kotlinx.coroutines.flow.first

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "his_store")

/**
 * 本地持久化：会话令牌、服务器地址、演示状态、预约 / 打卡 / 会话消息。
 * 使用 Jetpack DataStore（Preferences）保存，JSON 序列化交给 Gson。
 */
class AppStore(private val context: Context) {

    private val gson = Gson()

    private object Keys {
        val BASE_URL = stringPreferencesKey("base_url")
        val TOKEN = stringPreferencesKey("token")
        val USER = stringPreferencesKey("user")
        val DEMO = stringPreferencesKey("demo")
        val BIZ_OWNER = stringPreferencesKey("biz_owner")
        val APPOINTMENTS = stringPreferencesKey("appointments")
        val CHECK_INS = stringPreferencesKey("check_ins")
        val MESSAGES = stringPreferencesKey("messages")
        val RX_STATE = stringPreferencesKey("rx_state")
        val CONSULT_STATE = stringPreferencesKey("consult_state")
        val NOTIFICATIONS = stringPreferencesKey("notifications")
        val PATIENT_CENTER = stringPreferencesKey("patient_center")
    }

    /** 三端共享的就诊流转状态（JSON），重启后恢复。 */
    suspend fun rxState(): String? = context.dataStore.data.first()[Keys.RX_STATE]

    suspend fun saveRxState(json: String) {
        context.dataStore.edit { it[Keys.RX_STATE] = json }
    }

    /** 在线咨询会话（JSON），重启后恢复。 */
    suspend fun consultState(): String? = context.dataStore.data.first()[Keys.CONSULT_STATE]

    suspend fun saveConsultState(json: String) {
        context.dataStore.edit { it[Keys.CONSULT_STATE] = json }
    }

    /** 消息中心通知（JSON），重启后恢复。 */
    suspend fun notificationsState(): String? = context.dataStore.data.first()[Keys.NOTIFICATIONS]

    suspend fun saveNotifications(json: String) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = json }
    }

    /** 患者中心：档案覆盖、家庭成员、通知开关、意见反馈（JSON）。 */
    suspend fun patientCenterState(): String? = context.dataStore.data.first()[Keys.PATIENT_CENTER]

    suspend fun savePatientCenterState(json: String) {
        context.dataStore.edit { it[Keys.PATIENT_CENTER] = json }
    }

    /** 业务数据按登录用户隔离，换账号登录不会串数据。 */
    suspend fun setBizOwner(userId: Int) {
        context.dataStore.edit { it[Keys.BIZ_OWNER] = userId.toString() }
    }

    private suspend fun ownerTag(): String =
        context.dataStore.data.first()[Keys.BIZ_OWNER] ?: "0"

    /** 已手动保存过的服务地址；未保存时返回 null，由上层按当前局域网自动生成。 */
    suspend fun savedBaseUrl(): String? =
        context.dataStore.data.first()[Keys.BASE_URL]?.takeIf { it.isNotBlank() }

    suspend fun baseUrl(default: String): String =
        savedBaseUrl() ?: default

    suspend fun saveBaseUrl(url: String) {
        context.dataStore.edit { it[Keys.BASE_URL] = url }
    }

    suspend fun token(): String? = context.dataStore.data.first()[Keys.TOKEN]

    suspend fun userJson(): String? = context.dataStore.data.first()[Keys.USER]

    suspend fun demoFlag(): Boolean =
        context.dataStore.data.first()[Keys.DEMO] == "true"

    suspend fun saveSession(token: String?, userJson: String?, demo: Boolean) {
        context.dataStore.edit { prefs ->
            if (token == null) prefs.remove(Keys.TOKEN) else prefs[Keys.TOKEN] = token
            if (userJson == null) prefs.remove(Keys.USER) else prefs[Keys.USER] = userJson
            prefs[Keys.DEMO] = demo.toString()
        }
    }

    private fun ownerKey(base: Preferences.Key<String>, tag: String) =
        stringPreferencesKey("${base.name}_$tag")

    suspend fun appointments(): List<Appointment> {
        val tag = ownerTag()
        return decode(context.dataStore.data.first()[ownerKey(Keys.APPOINTMENTS, tag)])
    }

    suspend fun saveAppointments(list: List<Appointment>) {
        val tag = ownerTag()
        context.dataStore.edit { it[ownerKey(Keys.APPOINTMENTS, tag)] = gson.toJson(list) }
    }

    suspend fun checkIns(): List<CheckInRecord> {
        val tag = ownerTag()
        return decode(context.dataStore.data.first()[ownerKey(Keys.CHECK_INS, tag)])
    }

    suspend fun saveCheckIns(list: List<CheckInRecord>) {
        val tag = ownerTag()
        context.dataStore.edit { it[ownerKey(Keys.CHECK_INS, tag)] = gson.toJson(list) }
    }

    suspend fun messages(): List<ConsultMessage> {
        val tag = ownerTag()
        return decode(context.dataStore.data.first()[ownerKey(Keys.MESSAGES, tag)])
    }

    suspend fun saveMessages(list: List<ConsultMessage>) {
        val tag = ownerTag()
        context.dataStore.edit { it[ownerKey(Keys.MESSAGES, tag)] = gson.toJson(list) }
    }

    suspend fun clearBusinessData() {
        val tag = ownerTag()
        context.dataStore.edit {
            it.remove(ownerKey(Keys.APPOINTMENTS, tag))
            it.remove(ownerKey(Keys.CHECK_INS, tag))
            it.remove(ownerKey(Keys.MESSAGES, tag))
            it.remove(Keys.RX_STATE)
            it.remove(Keys.CONSULT_STATE)
            it.remove(Keys.NOTIFICATIONS)
        }
    }

    private inline fun <reified T> decode(json: String?): List<T> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            gson.fromJson<List<T>>(json, object : TypeToken<List<T>>() {}.type)
        }.getOrDefault(emptyList())
    }
}