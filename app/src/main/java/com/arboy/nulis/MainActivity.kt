package com.arboy.nulis

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.arboy.nulis.adapter.NoteAdapter
import com.arboy.nulis.db.NoteRepository
import com.arboy.nulis.utils.DialogBox

class MainActivity : AppCompatActivity() {


    private lateinit var mainRecyclerView: RecyclerView
    private lateinit var fabCreate: FloatingActionButton
    private val noteRepository by lazy { NoteRepository(this) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mainRecyclerView = findViewById(R.id.main_recycler_view)
        fabCreate = findViewById(R.id.fab_create)

        mainRecyclerView.setHasFixedSize(true)

        fabCreate.setOnClickListener {
            val intentToAddNoteActivity = Intent(this, AddNoteActivity::class.java)
            startActivity(intentToAddNoteActivity)
        }

    }

    /** Reloads the list, so it is up to date after returning from the add or edit screen. */
    override fun onResume() {
        super.onResume()
        showNotes()
    }

    private fun showNotes() {
        mainRecyclerView.adapter = NoteAdapter(this, noteRepository.readNotes(), DialogBox(noteRepository, ::showNotes))
    }
}