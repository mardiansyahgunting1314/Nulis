package com.arboy.nulis.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.arboy.nulis.data.Note
import com.arboy.nulis.databinding.ItemNoteBinding

class NoteAdapter(
    private val onClick: (Note) -> Unit,
    private val onLongClick: (View, Note) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(Diff) {

    class NoteViewHolder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = NoteViewHolder(
        ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        val context = holder.itemView.context
        val date = note.formattedDate(context)
        with(holder.binding) {
            noteTitle.text = note.title
            noteTitle.isVisible = note.title.isNotBlank()
            noteBody.text = note.body
            noteBody.isVisible = note.body.isNotBlank()
            noteDate.text = date
            noteDate.isVisible = date.isNotEmpty()
            notePin.isVisible = note.pinned
            root.setCardBackgroundColor(ContextCompat.getColor(context, note.color.background))
            root.setOnClickListener { onClick(note) }
            root.setOnLongClickListener { onLongClick(it, note); true }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note) = oldItem == newItem
    }
}
