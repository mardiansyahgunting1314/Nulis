package com.arboy.nulis.ui

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.arboy.nulis.databinding.ActivityIntroBinding

/** One-screen welcome, shown the first time the app is opened. */
class IntroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.language.setUp()
        binding.start.setOnClickListener { finish() }
    }

    override fun onPause() {
        super.onPause()
        // Leaving with the back button counts as having seen it too.
        if (isFinishing) preferences(this).edit().putBoolean(KEY_SEEN, true).apply()
    }

    companion object {
        private const val KEY_SEEN = "intro_seen"

        private fun preferences(context: Context) =
            context.getSharedPreferences("nulis", Context.MODE_PRIVATE)

        fun wasSeen(context: Context): Boolean = preferences(context).getBoolean(KEY_SEEN, false)
    }
}
