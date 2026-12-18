package com.saneenkp.fieldlog.data

import android.content.ContentValues
import android.content.Context
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.saneenkp.fieldlog.model.Day
import com.saneenkp.fieldlog.model.Outcome
import com.saneenkp.fieldlog.model.Visit
import com.saneenkp.fieldlog.model.VisitDraft
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// The visit row is also the outbox. A committed insert is always eligible for recovery.
class VisitStore(context: Context) : SQLiteOpenHelper(context, "visits.db", null, 1) {
    private val revision = MutableStateFlow(0L)
    val changes = revision.asStateFlow()

    fun refresh() = revision.update { it + 1 }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE visits (
                id TEXT PRIMARY KEY NOT NULL, shop TEXT NOT NULL, outcome TEXT NOT NULL,
                note TEXT NOT NULL, created INTEGER NOT NULL, photo TEXT,
                synced INTEGER NOT NULL DEFAULT 0
            )
        """)
        db.execSQL("CREATE INDEX visit_time ON visits(created)")
        db.execSQL("CREATE INDEX outbox ON visits(id) WHERE synced = 0")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        error("Missing migration from $oldVersion to $newVersion")
    }

    fun save(visit: Visit) {
        require(VisitDraft.validText(visit.shop, visit.note))
        writableDatabase.insertOrThrow("visits", null, ContentValues().apply {
            put("id", visit.id)
            put("shop", visit.shop.trim())
            put("outcome", visit.outcome.name)
            put("note", visit.note.trim())
            put("created", visit.createdAt)
            put("photo", visit.photo)
        })
        refresh()
    }

    fun acknowledge(id: String) {
        writableDatabase.execSQL("UPDATE visits SET synced = 1 WHERE id = ?", arrayOf(id))
        refresh()
    }

    fun pendingIds() = readableDatabase.rawQuery("SELECT id FROM visits WHERE synced = 0", null).use {
        buildList { while (it.moveToNext()) add(it.getString(0)) }
    }

    fun pending(id: String) = visits("id = ? AND synced = 0", arrayOf(id)).firstOrNull()

    fun today(zone: ZoneId = ZoneId.systemDefault(), date: LocalDate = LocalDate.now(zone)): Day {
        fun start(day: LocalDate) = day.atStartOfDay(zone).toInstant().toEpochMilli().toString()
        val rows = visits("created >= ? AND created < ?", arrayOf(start(date), start(date.plusDays(1))))
        val pending = DatabaseUtils.queryNumEntries(readableDatabase, "visits", "synced = 0")
        return Day(date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), rows, pending.toInt())
    }

    private fun visits(where: String, args: Array<String>) = readableDatabase.rawQuery(
        "SELECT id, shop, outcome, note, created, synced, photo FROM visits WHERE $where ORDER BY created DESC, rowid DESC",
        args
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(Visit(cursor.getString(0), cursor.getString(1), Outcome.valueOf(cursor.getString(2)),
                    cursor.getString(3), cursor.getLong(4), cursor.getInt(5) == 1, cursor.getString(6)))
            }
        }
    }
}
