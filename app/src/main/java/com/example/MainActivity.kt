package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.service.AlertManager
import com.example.ui.screens.MainDashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OffWhiteBackground
import com.example.viewmodel.FluidViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FluidViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create alert notification channel for high-priority alerts
        AlertManager.createNotificationChannel(this)

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = OffWhiteBackground
                ) {
                    MainDashboardScreen(viewModel = viewModel)
                }
            }
        }
    }
}
