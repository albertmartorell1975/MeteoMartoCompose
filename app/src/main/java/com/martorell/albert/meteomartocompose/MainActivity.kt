package com.martorell.albert.meteomartocompose

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.martorell.albert.meteomartocompose.ui.MainUiState
import com.martorell.albert.meteomartocompose.ui.MainViewModel
import com.martorell.albert.meteomartocompose.ui.navigation.AlertDeepLinkValidator
import com.martorell.albert.meteomartocompose.ui.navigation.Navigation
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        processIncomingIntent(
            incomingIntent = intent,
            shouldDispatchAlert = savedInstanceState == null,
        )

        enableEdgeToEdge()
        window.isNavigationBarContrastEnforced = false

        splashScreen.setKeepOnScreenCondition {
            viewModel.state.value is MainUiState.Loading
        }

        setContent {
            Navigation(
                mainViewModel = viewModel,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        processIncomingIntent(
            incomingIntent = intent,
            shouldDispatchAlert = true,
        )
    }

    private fun processIncomingIntent(incomingIntent: Intent?, shouldDispatchAlert: Boolean) {
        val sanitizedIntent = AlertDeepLinkValidator.sanitizeIncomingIntent(incomingIntent, this)
        val alertTemperature = if (shouldDispatchAlert) {
            AlertDeepLinkValidator.parseAlertTemperature(sanitizedIntent)
        } else {
            null
        }
        if (alertTemperature != null) {
            viewModel.onAlertDeepLinkReceived(alertTemperature)
            setIntent(AlertDeepLinkValidator.neutralIntent(this))
        } else {
            setIntent(sanitizedIntent)
        }
    }
}
