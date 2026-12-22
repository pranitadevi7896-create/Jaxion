package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.JaxionApp
import com.example.ui.JaxionViewModel
import com.example.ui.theme.JaxionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as JaxionApplication
        setContent {
            val viewModel: JaxionViewModel = viewModel(
                factory = JaxionViewModel.factory(app.repository, app.ownerAuthManager)
            )
            val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
            JaxionTheme(darkTheme = darkMode) {
                JaxionApp(viewModel = viewModel)
            }
        }
    }
}
