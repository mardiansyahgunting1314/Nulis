package com.arboy.nulis

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.arboy.nulis.data.Note
import com.arboy.nulis.data.NoteColor
import com.arboy.nulis.data.NoteDatabase
import com.arboy.nulis.data.NoteRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private const val TEST_DB = "test.db"

/** Uses its own database file, so the notes on the device are left alone. */
@RunWith(AndroidJUnit4::class)
class NoteRepositoryTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val repository by lazy { NoteRepository(NoteDatabase(context, TEST_DB)) }

    @Before
    fun setUp() {
        context.deleteDatabase(TEST_DB)
    }

    @After
    fun tearDown() {
        repository.close()
        context.deleteDatabase(TEST_DB)
    }

    @Test
    fun upgradeFromVersion1KeepsNotes() {
        val file = context.getDatabasePath(TEST_DB).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use {
            it.execSQL("CREATE TABLE NoteTable (_id INTEGER PRIMARY KEY,NoteTitle TEXT,NoteDescription TEXT)")
            it.execSQL("INSERT INTO NoteTable VALUES (7, 'Lama', 'Isi lama')")
            it.version = 1
        }
        assertEquals(listOf(Note(id = 7, title = "Lama", body = "Isi lama")), repository.getAll())
    }

    @Test
    fun ordersPinnedThenNewest() {
        repository.insert(Note(title = "a", updatedAt = 1))
        repository.insert(Note(title = "b", updatedAt = 2))
        repository.insert(Note(title = "c", pinned = true))
        assertEquals(listOf("c", "b", "a"), repository.getAll().map { it.title })
    }

    @Test
    fun updateDeleteAndUndo() {
        val id = repository.insert(Note(title = "x"))
        val edited = Note(id, "y", "isi", NoteColor.PINK, true, 5)
        repository.update(edited)
        assertEquals(edited, repository.get(id))
        repository.delete(id)
        assertNull(repository.get(id))
        repository.insert(edited)
        assertEquals(edited, repository.get(id))
    }
}
