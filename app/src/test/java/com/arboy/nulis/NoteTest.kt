package com.arboy.nulis

import com.arboy.nulis.data.Note
import com.arboy.nulis.data.NoteColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteTest {
    private val note = Note(title = "Belanja mingguan", body = "Telur dan Kopi")

    @Test
    fun searchIgnoresCaseAndLooksInTitleAndBody() {
        assertTrue(note.matches("BELANJA"))
        assertTrue(note.matches("  kopi belanja "))
        assertFalse(note.matches("belanja teh"))
    }

    @Test
    fun plainTextSkipsMissingParts() {
        assertEquals("Belanja mingguan\n\nTelur dan Kopi", note.asPlainText())
        assertEquals("Isi", Note(body = "Isi").asPlainText())
    }

    @Test
    fun colorKeysAreUniqueAndUnknownKeysFallBack() {
        assertEquals(NoteColor.entries.size, NoteColor.entries.map { it.key }.toSet().size)
        NoteColor.entries.forEach { assertEquals(it, NoteColor.fromKey(it.key)) }
        assertEquals(NoteColor.DEFAULT, NoteColor.fromKey(99))
    }
}
