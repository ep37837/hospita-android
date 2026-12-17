package com.rongchengyishu.his.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDateTime

/**
 * 本地用药打卡表（课程实验：SQLiteOpenHelper + 参数化 SQL）。
 *
 * 表 medication_checkin 以 (user_id, plan_id, date, slot) 唯一约束保证同一天
 * 同一个计划、同一个时段只记一次，重复点击不会产生脏数据。
 */
class CheckInDbHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DB_NAME,
    null,
    DB_VERSION,
) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_CHECK_IN (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id TEXT NOT NULL,
                plan_id TEXT NOT NULL,
                date TEXT NOT NULL,
                slot INTEGER NOT NULL,
                created_at TEXT NOT NULL,
                UNIQUE(user_id, plan_id, date, slot)
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 实验阶段只有 v1，后续升级在此按版本迁移，避免直接丢数据。
    }

    /**
     * 写入一条打卡记录；同一 (user_id, plan_id, date, slot) 已存在时忽略。
     * @return 新插入行的 id，冲突或被忽略时返回 -1。
     */
    fun insert(userId: String, planId: String, date: String, slot: Int): Long {
        val values = ContentValues().apply {
            put(COL_USER_ID, userId)
            put(COL_PLAN_ID, planId)
            put(COL_DATE, date)
            put(COL_SLOT, slot)
            put(COL_CREATED_AT, LocalDateTime.now().toString())
        }
        return writableDatabase.insertWithOnConflict(
            TABLE_CHECK_IN,
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE,
        )
    }

    /** 某用户的本地打卡总次数。 */
    fun countByUser(userId: String): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_CHECK_IN WHERE $COL_USER_ID = ?",
            arrayOf(userId),
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    /** 某用户的本地打卡记录，按时间倒序。 */
    fun listByUser(userId: String): List<CheckInRecord> {
        val result = mutableListOf<CheckInRecord>()
        readableDatabase.rawQuery(
            """
            SELECT id, user_id, plan_id, date, slot, created_at
            FROM $TABLE_CHECK_IN
            WHERE $COL_USER_ID = ?
            ORDER BY created_at DESC, id DESC
            """.trimIndent(),
            arrayOf(userId),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += CheckInRecord(
                    id = cursor.getLong(0),
                    userId = cursor.getString(1),
                    planId = cursor.getString(2),
                    date = cursor.getString(3),
                    slot = cursor.getInt(4),
                    createdAt = cursor.getString(5),
                )
            }
        }
        return result
    }

    companion object {
        const val DB_NAME = "his_local.db"
        const val DB_VERSION = 1

        const val TABLE_CHECK_IN = "medication_checkin"
        const val COL_USER_ID = "user_id"
        const val COL_PLAN_ID = "plan_id"
        const val COL_DATE = "date"
        const val COL_SLOT = "slot"
        const val COL_CREATED_AT = "created_at"

        fun get(context: Context): CheckInDbHelper = CheckInDbHelper(context)
    }
}

/** 本地打卡记录行。 */
data class CheckInRecord(
    val id: Long,
    val userId: String,
    val planId: String,
    val date: String,
    val slot: Int,
    val createdAt: String,
)