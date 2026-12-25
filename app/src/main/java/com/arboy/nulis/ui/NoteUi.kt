package com.arboy.nulis.ui

import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.core.os.ConfigurationCompat
import com.arboy.nulis.R
import com.arboy.nulis.data.Note
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** The time for today, otherwise a short date. Empty when the time is unknown. */
fun Note.formattedDate(context: Context): String {
    if (updatedAt == 0L) return ""
    // The app's own language, which may differ from the phone's.
    val locale = ConfigurationCompat.getLocales(context.resources.configuration)[0]
        ?: Locale.getDefault()
    val fields = when {
        !DateUtils.isToday(updatedAt) -> if (isThisYear(updatedAt)) "dMMM" else "dMMMy"
        DateFormat.is24HourFormat(context) -> "Hm"
        else -> "hm"
    }
    val pattern = DateFormat.getBestDateTimePattern(locale, fields)
    return SimpleDateFormat(pattern, locale).format(Date(updatedAt))
}

private fun isThisYear(time: Long): Boolean {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = time }
    return now.get(Calendar.YEAR) == then.get(Calendar.YEAR)
}

fun Context.shareNote(note: Note) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, note.title)
        .putExtra(Intent.EXTRA_TEXT, note.asPlainText())
    startActivity(Intent.createChooser(send, getString(R.string.share)))
}
