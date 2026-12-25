package com.arboy.nulis.ui

import android.content.Context
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.arboy.nulis.R
import com.arboy.nulis.data.Note
import com.arboy.nulis.data.NoteColor
import com.arboy.nulis.data.NoteRepository
import com.arboy.nulis.databinding.ActivityEditorBinding
import com.arboy.nulis.databinding.ItemColorBinding

/** Writes a new note or edits an existing one. Changes are saved automatically on leaving. */
class EditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditorBinding
    private val repository by lazy { NoteRepository(this) }

    /** The note as last stored; id 0 until the first save. */
    private var saved = Note()
    private var color = NoteColor.DEFAULT
    private var pinned = false
    private val autosave = Runnable { save(); showStatus(R.string.saved) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = savedInstanceState?.getLong(EXTRA_ID) ?: intent.getLongExtra(EXTRA_ID, 0L)
        saved = repository.get(id) ?: Note()
        if (savedInstanceState == null) {
            color = saved.color
            pinned = saved.pinned
            binding.title.setText(saved.title)
            binding.body.setText(saved.body)
            if (saved.id == 0L) {
                binding.body.requestFocus()
                window.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE or
                        WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                )
            }
        } else {
            // The views restore their own text.
            color = NoteColor.fromKey(savedInstanceState.getInt(STATE_COLOR))
            pinned = savedInstanceState.getBoolean(STATE_PINNED)
        }

        val date = saved.formattedDate(this)
        binding.date.text = if (date.isEmpty()) "" else getString(R.string.last_edited, date)
        binding.date.isVisible = date.isNotEmpty()

        setUpToolbar()
        setUpColors()
        showColor()
        showPinned()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        // Registered only now, so that filling in or restoring the text does not count as typing.
        binding.title.doAfterTextChanged { scheduleSave() }
        binding.body.doAfterTextChanged { scheduleSave() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(EXTRA_ID, saved.id)
        outState.putInt(STATE_COLOR, color.key)
        outState.putBoolean(STATE_PINNED, pinned)
    }

    override fun onPause() {
        super.onPause()
        binding.root.removeCallbacks(autosave)
        save()
        if (isFinishing && saved.id != 0L && saved.isBlank) {
            repository.delete(saved.id)
            Toast.makeText(this, R.string.empty_note_discarded, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        repository.close()
        super.onDestroy()
    }

    private fun currentNote() = saved.copy(
        title = binding.title.text.toString().trim(),
        body = binding.body.text.toString().trimEnd(),
        color = color,
        pinned = pinned
    )

    /** Saves once the user pauses for a moment, and says so. */
    private fun scheduleSave() {
        showStatus(R.string.saving)
        binding.root.removeCallbacks(autosave)
        binding.root.postDelayed(autosave, AUTOSAVE_DELAY_MILLIS)
    }

    private fun showStatus(@StringRes status: Int) {
        // A new note without text is not stored, so there is nothing to report.
        val hasStatus = saved.id != 0L || !currentNote().isBlank
        binding.date.isVisible = hasStatus
        if (hasStatus) binding.date.setText(status)
    }

    private fun save() {
        val note = currentNote()
        if (note == saved || (note.id == 0L && note.isBlank)) return
        // Pinning or recolouring alone does not count as an edit.
        val textChanged = note.title != saved.title || note.body != saved.body
        val stamped = if (textChanged) note.copy(updatedAt = System.currentTimeMillis()) else note
        saved = if (stamped.id == 0L) {
            stamped.copy(id = repository.insert(stamped))
        } else {
            repository.update(stamped)
            stamped
        }
    }

    private fun setUpToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_pin -> {
                    pinned = !pinned
                    showPinned()
                    scheduleSave()
                }
                R.id.action_share -> {
                    val note = currentNote()
                    if (note.isBlank) {
                        Toast.makeText(this, R.string.nothing_to_share, Toast.LENGTH_SHORT).show()
                    } else {
                        shareNote(note)
                    }
                }
                R.id.action_delete -> {
                    // The list deletes the note, so that it can offer to undo it.
                    save()
                    if (saved.id != 0L && !saved.isBlank) {
                        setResult(RESULT_OK, Intent().putExtra(EXTRA_DELETE_ID, saved.id))
                    }
                    finish()
                }
            }
            true
        }
    }

    private fun setUpColors() {
        for (option in NoteColor.entries) {
            val item = ItemColorBinding.inflate(layoutInflater, binding.colors, true)
            item.swatch.background.mutate().setTint(ContextCompat.getColor(this, option.background))
            item.root.tag = option
            item.root.contentDescription = getString(option.label)
            item.root.setOnClickListener {
                color = option
                showColor()
                scheduleSave()
            }
        }
    }

    private fun showColor() {
        val background = ContextCompat.getColor(this, color.background)
        // The window background also shows behind the transparent system bars.
        window.setBackgroundDrawable(ColorDrawable(background))
        for (i in 0 until binding.colors.childCount) {
            val item = binding.colors.getChildAt(i) as FrameLayout
            item.isSelected = item.tag == color
            item.findViewById<ImageView>(R.id.check).isVisible = item.isSelected
        }
    }

    private fun showPinned() {
        binding.toolbar.menu.findItem(R.id.action_pin).apply {
            setIcon(if (pinned) R.drawable.ic_pin else R.drawable.ic_pin_outline)
            setTitle(if (pinned) R.string.unpin else R.string.pin)
        }
    }

    companion object {
        const val EXTRA_DELETE_ID = "delete_id"
        private const val AUTOSAVE_DELAY_MILLIS = 600L
        private const val EXTRA_ID = "id"
        private const val STATE_COLOR = "color"
        private const val STATE_PINNED = "pinned"

        /** Pass 0 as [id] for a new note. */
        fun intent(context: Context, id: Long): Intent =
            Intent(context, EditorActivity::class.java).putExtra(EXTRA_ID, id)
    }
}
