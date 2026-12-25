package com.arboy.nulis.data

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.arboy.nulis.R

/** [key] is what the database stores, so it must stay stable. */
enum class NoteColor(val key: Int, @ColorRes val background: Int, @StringRes val label: Int) {
    DEFAULT(0, R.color.note_default, R.string.color_default),
    YELLOW(1, R.color.note_yellow, R.string.color_yellow),
    GREEN(2, R.color.note_green, R.string.color_green),
    BLUE(3, R.color.note_blue, R.string.color_blue),
    PINK(4, R.color.note_pink, R.string.color_pink),
    PURPLE(5, R.color.note_purple, R.string.color_purple);

    companion object {
        fun fromKey(key: Int): NoteColor = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}
