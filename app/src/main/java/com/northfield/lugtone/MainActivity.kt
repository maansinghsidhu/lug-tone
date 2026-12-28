package com.northfield.lugtone

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.lugtone.ui.LugToneApp
import com.northfield.lugtone.ui.LugToneViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LugToneViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val initialShortcutShell = if (savedInstanceState == null) {
            intent?.data?.getQueryParameter("shell")
        } else {
            null
        }

        setContent {
            LugToneApp(
                viewModel = viewModel,
                initialShortcutShell = initialShortcutShell,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val shellParam = intent.data?.getQueryParameter("shell")
        if (!shellParam.isNullOrBlank()) {
            viewModel.handleShortcutShellType(shellParam)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeBillingRefresh()
    }
}
