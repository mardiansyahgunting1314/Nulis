package com.arboy.nulis

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputLayout
import com.arboy.nulis.db.NoteRepository

class AddNoteActivity : AppCompatActivity() {


    private lateinit var etTitle: TextInputLayout
    private lateinit var etDescription: TextInputLayout
    private lateinit var fabSend: FloatingActionButton
    private val noteRepository by lazy { NoteRepository(this) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        etTitle = findViewById(R.id.et_title)
        etDescription = findViewById(R.id.et_description)
        fabSend = findViewById(R.id.fab_send)

        fabSend.setOnClickListener {
            fabSendData()
        }

    }

    private fun fabSendData() {

        if (etTitle.editText?.text.toString().isEmpty()) {
            etTitle.error = "Please enter your Title"
            etTitle.requestFocus()
            return
        }

        if (etDescription.editText?.text.toString().isEmpty()) {
            etDescription.error = "Please enter your Description"
            etDescription.requestFocus()
            return
        }

        if (notEmpty()) {
            noteRepository.addNote(
                etTitle.editText?.text.toString(),
                etDescription.editText?.text.toString()
            )
            Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show()
            finish()
        }

    }


    private fun notEmpty(): Boolean {
        return (etTitle.editText?.text.toString().isNotEmpty()
                && etDescription.editText?.text.toString().isNotEmpty())
    }

}