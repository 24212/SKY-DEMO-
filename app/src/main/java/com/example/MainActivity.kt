package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SmartSpendApp
import com.example.ui.SmartSpendViewModel
import com.example.ui.theme.SmartSpendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SmartSpendViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            SmartSpendTheme(themeMode = uiState.themeMode) {
                SmartSpendApp(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }
    }
}
