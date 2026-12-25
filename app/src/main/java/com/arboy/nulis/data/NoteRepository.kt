package com.arboy.nulis.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor

/** Reads and writes notes; the only class that talks to [NoteDatabase]. */
class NoteRepository(private val database: NoteDatabase) {

    constructor(context: Context) : this(NoteDatabase(context.applicationContext))

    /** Pinned notes first, then the most recently edited. */
    fun getAll(): List<Note> = query(null, null)

    fun get(id: Long): Note? = query("$COL_ID = ?", arrayOf(id.toString())).firstOrNull()

    /** Inserts [note], keeping its id if it has one (used to undo a deletion). Returns the id. */
    fun insert(note: Note): Long {
        val values = note.toValues()
        if (note.id != 0L) values.put(COL_ID, note.id)
        return database.writableDatabase.insertOrThrow(TABLE, null, values)
    }

    fun update(note: Note) {
        database.writableDatabase
            .update(TABLE, note.toValues(), "$COL_ID = ?", arrayOf(note.id.toString()))
    }

    fun delete(id: Long) {
        database.writableDatabase.delete(TABLE, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun close() = database.close()

    private fun query(selection: String?, args: Array<String>?): List<Note> =
        database.readableDatabase.query(
            TABLE, null, selection, args, null, null,
            "$COL_PINNED DESC, $COL_UPDATED DESC, $COL_ID DESC"
        ).use { cursor -> List(cursor.count) { cursor.moveToPosition(it); cursor.toNote() } }

    private fun Cursor.toNote() = Note(
        id = getLong(getColumnIndexOrThrow(COL_ID)),
        title = getString(getColumnIndexOrThrow(COL_TITLE)).orEmpty(),
        body = getString(getColumnIndexOrThrow(COL_BODY)).orEmpty(),
        color = NoteColor.fromKey(getInt(getColumnIndexOrThrow(COL_COLOR))),
        pinned = getInt(getColumnIndexOrThrow(COL_PINNED)) != 0,
        updatedAt = getLong(getColumnIndexOrThrow(COL_UPDATED))
    )

    private fun Note.toValues() = ContentValues().apply {
        put(COL_TITLE, title)
        put(COL_BODY, body)
        put(COL_COLOR, color.key)
        put(COL_PINNED, if (pinned) 1 else 0)
        put(COL_UPDATED, updatedAt)
    }
}
