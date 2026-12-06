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
        val APPOINTMENTS = stringPreferencesKey("appointments")
        val CHECK_INS = stringPreferencesKey("check_ins")
        val MESSAGES = stringPreferencesKey("messages")
    }

    suspend fun baseUrl(default: String): String =
        context.dataStore.data.first()[Keys.BASE_URL] ?: default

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

    suspend fun appointments(): List<Appointment> =
        decode(context.dataStore.data.first()[Keys.APPOINTMENTS])

    suspend fun saveAppointments(list: List<Appointment>) {
        context.dataStore.edit { it[Keys.APPOINTMENTS] = gson.toJson(list) }
    }

    suspend fun checkIns(): List<CheckInRecord> =
        decode(context.dataStore.data.first()[Keys.CHECK_INS])

    suspend fun saveCheckIns(list: List<CheckInRecord>) {
        context.dataStore.edit { it[Keys.CHECK_INS] = gson.toJson(list) }
    }

    suspend fun messages(): List<ConsultMessage> =
        decode(context.dataStore.data.first()[Keys.MESSAGES])

    suspend fun saveMessages(list: List<ConsultMessage>) {
        context.dataStore.edit { it[Keys.MESSAGES] = gson.toJson(list) }
    }

    suspend fun clearBusinessData() {
        context.dataStore.edit {
            it.remove(Keys.APPOINTMENTS)
            it.remove(Keys.CHECK_INS)
            it.remove(Keys.MESSAGES)
        }
    }

    private inline fun <reified T> decode(json: String?): List<T> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            gson.fromJson<List<T>>(json, object : TypeToken<List<T>>() {}.type)
        }.getOrDefault(emptyList())
    }
}