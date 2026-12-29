package com.revivelabs.caspianbrowser.storage

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class SavedPage(
    val id: Long,
    val profileId: String,
    val url: String,
    val title: String,
    val timestamp: Long
)

/** Local bookmark and normal-browsing history storage. */
class BrowserDataStore(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE bookmarks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                profile_id TEXT NOT NULL,
                url TEXT NOT NULL,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                UNIQUE(profile_id, url)
            )"""
        )
        db.execSQL(
            """CREATE TABLE history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                profile_id TEXT NOT NULL,
                url TEXT NOT NULL,
                title TEXT NOT NULL,
                visited_at INTEGER NOT NULL
            )"""
        )
        db.execSQL("CREATE INDEX history_profile_time ON history(profile_id, visited_at DESC)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun addBookmark(profileId: String, url: String, title: String): Boolean {
        val values = ContentValues().apply {
            put("profile_id", profileId)
            put("url", url)
            put("title", title.ifBlank { url })
            put("created_at", System.currentTimeMillis())
        }
        return writableDatabase.insertWithOnConflict(
            "bookmarks", null, values, SQLiteDatabase.CONFLICT_IGNORE
        ) != -1L
    }

    fun bookmarks(profileId: String): List<SavedPage> =
        readPages("bookmarks", "created_at", profileId)

    fun addVisit(profileId: String, url: String, title: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("profile_id", profileId)
            put("url", url)
            put("title", title.ifBlank { url })
            put("visited_at", System.currentTimeMillis())
        }
        db.insert("history", null, values)
        db.execSQL(
            """DELETE FROM history WHERE profile_id = ? AND id NOT IN
                (SELECT id FROM history WHERE profile_id = ? ORDER BY visited_at DESC LIMIT $MAX_HISTORY)""",
            arrayOf(profileId, profileId)
        )
    }

    fun history(profileId: String): List<SavedPage> =
        readPages("history", "visited_at", profileId)

    fun clearHistory(profileId: String) {
        writableDatabase.delete("history", "profile_id = ?", arrayOf(profileId))
    }

    fun deleteProfile(profileId: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("bookmarks", "profile_id = ?", arrayOf(profileId))
            db.delete("history", "profile_id = ?", arrayOf(profileId))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun readPages(table: String, timeColumn: String, profileId: String): List<SavedPage> {
        val result = mutableListOf<SavedPage>()
        readableDatabase.query(
            table,
            arrayOf("id", "profile_id", "url", "title", timeColumn),
            "profile_id = ?",
            arrayOf(profileId),
            null,
            null,
            "$timeColumn DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += SavedPage(
                    id = cursor.getLong(0),
                    profileId = cursor.getString(1),
                    url = cursor.getString(2),
                    title = cursor.getString(3),
                    timestamp = cursor.getLong(4)
                )
            }
        }
        return result
    }

    private companion object {
        const val DATABASE_NAME = "caspian_browser_data.db"
        const val DATABASE_VERSION = 1
        const val MAX_HISTORY = 500
    }
}
