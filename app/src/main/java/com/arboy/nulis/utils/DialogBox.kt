package com.arboy.nulis.utils

import android.content.Context
import android.content.Intent
import android.provider.BaseColumns
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.arboy.nulis.R
import com.arboy.nulis.UpdateNoteActivity
import com.arboy.nulis.db.NoteRepository
import com.arboy.nulis.model.NoteModel

class DialogBox(
    private val noteRepository: NoteRepository,
    private val onNoteDeleted: () -> Unit
) {

    fun editDialog(context: Context, note: NoteModel) {

        val dialog = MaterialAlertDialogBuilder(context)
        dialog.setTitle("Edit")
        dialog.setMessage("Do you want to update?")
        dialog.setIcon(R.drawable.ic_baseline_edit_24)

        dialog.setPositiveButton("Update") { _, _ ->

            val intent = Intent(context, UpdateNoteActivity::class.java).apply {
                putExtra(BaseColumns._ID, note.id)
                putExtra(COLUMN_NAME_TITLE, note.title)
                putExtra(COLUMN_NAME_DESCRIPTION, note.description)
            }
            context.startActivity(intent)

        }

        dialog.setNeutralButton("Cancel") { _, _ ->
            Toast.makeText(context, "Cancelled!", Toast.LENGTH_SHORT).show()
        }

        dialog.create()
        dialog.setCancelable(false)
        dialog.show()
    }

    fun deleteDialog(context: Context, note: NoteModel) {

        val dialog = MaterialAlertDialogBuilder(context)
        dialog.setTitle("Delete")
        dialog.setMessage("Do you really want to delete?")
        dialog.setIcon(R.drawable.ic_baseline_delete_forever_24)

        dialog.setPositiveButton("Delete") { _, _ ->

            noteRepository.deleteNote(note.id.toString())

            Toast.makeText(context, "Deleted!", Toast.LENGTH_SHORT).show()
            onNoteDeleted()

        }

        dialog.setNeutralButton("Cancel") { _, _ ->
            Toast.makeText(context, "Cancelled!", Toast.LENGTH_SHORT).show()
        }

        dialog.create()
        dialog.setCancelable(false)
        dialog.show()
    }

}
