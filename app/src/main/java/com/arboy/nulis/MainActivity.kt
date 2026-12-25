package com.arboy.nulis

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.arboy.nulis.data.Note
import com.arboy.nulis.data.NoteRepository
import com.arboy.nulis.databinding.ActivityMainBinding
import com.arboy.nulis.ui.AboutActivity
import com.arboy.nulis.ui.EditorActivity
import com.arboy.nulis.ui.IntroActivity
import com.arboy.nulis.ui.NoteAdapter
import com.arboy.nulis.ui.shareNote
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val repository by lazy { NoteRepository(this) }
    private val adapter = NoteAdapter(onClick = { openEditor(it.id) }, onLongClick = ::showNoteMenu)

    private val editor =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val id = result.data?.getLongExtra(EditorActivity.EXTRA_DELETE_ID, 0L) ?: 0L
            repository.get(id)?.let(::deleteWithUndo)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.notes.layoutManager = StaggeredGridLayoutManager(
            resources.getInteger(R.integer.note_columns), StaggeredGridLayoutManager.VERTICAL
        )
        binding.notes.adapter = adapter
        binding.search.doAfterTextChanged { showNotes() }
        binding.clearSearch.setOnClickListener { binding.search.text?.clear() }
        binding.addNote.setOnClickListener { openEditor(0L) }
        binding.about.setOnClickListener { startActivity(Intent(this, AboutActivity::class.java)) }

        if (savedInstanceState == null && !IntroActivity.wasSeen(this)) {
            startActivity(Intent(this, IntroActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        showNotes()
    }

    override fun onDestroy() {
        repository.close()
        super.onDestroy()
    }

    private fun showNotes() {
        val query = binding.search.text?.toString().orEmpty()
        val all = repository.getAll()
        val shown = if (query.isBlank()) all else all.filter { it.matches(query) }

        adapter.submitList(shown)
        binding.clearSearch.isVisible = query.isNotEmpty()
        binding.noteCount.text =
            if (all.isEmpty()) getString(R.string.tagline)
            else resources.getQuantityString(R.plurals.note_count, all.size, all.size)

        binding.empty.isVisible = shown.isEmpty()
        binding.emptyTitle.setText(
            if (all.isEmpty()) R.string.empty_title else R.string.no_results_title
        )
        binding.emptyBody.setText(
            if (all.isEmpty()) R.string.empty_body else R.string.no_results_body
        )
    }

    private fun openEditor(id: Long) = editor.launch(EditorActivity.intent(this, id))

    private fun showNoteMenu(anchor: View, note: Note) {
        PopupMenu(this, anchor).apply {
            inflate(R.menu.note)
            menu.findItem(R.id.action_pin).setTitle(if (note.pinned) R.string.unpin else R.string.pin)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_pin -> {
                        repository.update(note.copy(pinned = !note.pinned))
                        showNotes()
                    }
                    R.id.action_share -> shareNote(note)
                    R.id.action_delete -> deleteWithUndo(note)
                }
                true
            }
            show()
        }
    }

    private fun deleteWithUndo(note: Note) {
        repository.delete(note.id)
        showNotes()
        Snackbar.make(binding.root, R.string.note_deleted, UNDO_MILLIS)
            .setAnchorView(binding.addNote)
            .setAction(R.string.undo) {
                repository.insert(note)
                showNotes()
            }
            .show()
    }

    private companion object {
        const val UNDO_MILLIS = 6000
    }
}
