package com.arboy.nulis.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.util.Log
import com.arboy.nulis.model.NoteModel
import com.arboy.nulis.utils.COLUMN_NAME_DESCRIPTION
import com.arboy.nulis.utils.COLUMN_NAME_TITLE
import com.arboy.nulis.utils.TABLE_NAME

private const val TAG = "NoteRepository"

/** Reads and writes notes; the only class that talks to [DBOpenHelper]. */
class NoteRepository(context: Context) {

    private val dbOpenHelper = DBOpenHelper(context.applicationContext)

    fun addNote(title: String, description: String) {

        val db = dbOpenHelper.writableDatabase
        db.insert(TABLE_NAME, null, valuesOf(title, description))
        db.close()

    }

    fun readNotes(): MutableList<NoteModel> {

        val db = dbOpenHelper.readableDatabase
        val cursorNotes: Cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        val notesList: MutableList<NoteModel> = mutableListOf()

        if (cursorNotes.moveToFirst()) {
            do {
                notesList.add(
                    NoteModel(
                        cursorNotes.getInt(0),
                        cursorNotes.getString(1),
                        cursorNotes.getString(2)
                    )
                )
            } while (cursorNotes.moveToNext())
        }
        cursorNotes.close()
        return notesList

    }

    fun updateNote(id: String, title: String, description: String) {

        val db = dbOpenHelper.writableDatabase
        try {
            db.update(TABLE_NAME, valuesOf(title, description), "_id = ?", arrayOf(id))
            db.close()
        } catch (e: Exception) {
            Log.e(TAG, "Update failed: ${e.javaClass.simpleName}")
        }

    }

    fun deleteNote(id: String) {

        val db = dbOpenHelper.writableDatabase
        try {
            db.delete(TABLE_NAME, "_id = ?", arrayOf(id))
            db.close()
        } catch (e: Exception) {
            Log.e(TAG, "Delete failed: ${e.javaClass.simpleName}")
        }

    }

    private fun valuesOf(title: String, description: String) = ContentValues().apply {
        put(COLUMN_NAME_TITLE, title)
        put(COLUMN_NAME_DESCRIPTION, description)
    }

}
