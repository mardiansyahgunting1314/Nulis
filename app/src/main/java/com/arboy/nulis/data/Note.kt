package com.arboy.nulis.data

data class Note(
    val id: Long = 0,
    val title: String = "",
    val body: String = "",
    val color: NoteColor = NoteColor.DEFAULT,
    val pinned: Boolean = false,
    /** Epoch millis; 0 for notes written by v1, which did not record a time. */
    val updatedAt: Long = 0
) {
    val isBlank: Boolean get() = title.isBlank() && body.isBlank()

    /** True when every word of [query] occurs in the title or the body. */
    fun matches(query: String): Boolean =
        query.trim().split(Regex("\\s+")).all {
            title.contains(it, ignoreCase = true) || body.contains(it, ignoreCase = true)
        }

    fun asPlainText(): String =
        listOf(title.trim(), body.trim()).filter { it.isNotEmpty() }.joinToString("\n\n")
}
