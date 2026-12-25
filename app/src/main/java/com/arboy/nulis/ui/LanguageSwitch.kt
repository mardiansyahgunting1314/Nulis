package com.arboy.nulis.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.arboy.nulis.R
import com.arboy.nulis.databinding.ViewLanguageBinding

/** Until the user picks a language here, the app follows the phone. */
fun ViewLanguageBinding.setUp() {
    val current = root.context.getString(R.string.language_tag)
    for ((button, tag) in listOf(indonesian to "id", english to "en")) {
        if (tag == current) root.check(button.id)
        button.setOnClickListener {
            // Recreates the open screens in the new language, and is remembered.
            if (tag != current) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
            }
        }
    }
}
