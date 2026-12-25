package com.arboy.nulis.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns

internal const val TABLE = "NoteTable"
internal const val COL_ID = BaseColumns._ID
internal const val COL_TITLE = "NoteTitle"
internal const val COL_BODY = "NoteDescription"
internal const val COL_COLOR = "NoteColor"
internal const val COL_PINNED = "NotePinned"
internal const val COL_UPDATED = "NoteUpdatedAt"

class NoteDatabase(context: Context, name: String = FILE_NAME) :
    SQLiteOpenHelper(context, name, null, VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE (" +
                "$COL_ID INTEGER PRIMARY KEY," +
                "$COL_TITLE TEXT," +
                "$COL_BODY TEXT)"
        )
        addVersion2Columns(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) addVersion2Columns(db)
    }

    private fun addVersion2Columns(db: SQLiteDatabase) {
        for (column in listOf(COL_COLOR, COL_PINNED, COL_UPDATED)) {
            db.execSQL("ALTER TABLE $TABLE ADD COLUMN $column INTEGER NOT NULL DEFAULT 0")
        }
    }

    companion object {
        private const val VERSION = 2

        // The odd extension dates from v1; renaming the file would orphan existing notes.
        const val FILE_NAME = "NoteApp.dp"
    }
}
