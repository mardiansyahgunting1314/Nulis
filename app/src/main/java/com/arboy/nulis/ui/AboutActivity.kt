package com.arboy.nulis.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.arboy.nulis.R
import com.arboy.nulis.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.language.setUp()
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.version.text =
            getString(R.string.version, packageManager.getPackageInfo(packageName, 0).versionName)
        binding.github.setOnClickListener { openInBrowser(getString(R.string.author_url)) }
    }

    private fun openInBrowser(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, url, Toast.LENGTH_LONG).show()
        }
    }
}
