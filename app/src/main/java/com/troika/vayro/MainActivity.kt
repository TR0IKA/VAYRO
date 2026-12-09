package com.troika.vayro

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.troika.vayro.ui.LauncherRoot
import com.troika.vayro.ui.LauncherViewModel
import com.troika.vayro.ui.VayroTheme

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VayroTheme { LauncherRoot(viewModel) }
        }
    }

    // Pressing the Home button while VAYRO is running delivers a new MAIN intent.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN) viewModel.goHome()
    }
}
