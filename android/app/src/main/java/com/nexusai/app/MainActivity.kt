package com.nexusai.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nexusai.app.data.Preferences
import com.nexusai.app.ui.NexusRoot
import com.nexusai.app.ui.theme.NexusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleShareIntent(intent)
        setContent {
            NexusTheme {
                NexusRoot()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        if (intent.type != "text/plain") return
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)?.trim().orEmpty()
        if (text.isBlank()) return
        val url = Regex("https?://\\S+").find(text)?.value ?: text
        val title = subject.ifBlank {
            text.removePrefix(url).trim().ifBlank { "Shared to NEXUS" }
        }
        Preferences(this).saveLink(title, url)
        Toast.makeText(this, "Saved to NEXUS", Toast.LENGTH_SHORT).show()
    }
}
