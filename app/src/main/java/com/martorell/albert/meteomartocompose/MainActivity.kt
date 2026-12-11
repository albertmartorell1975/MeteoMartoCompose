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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val pendingDeepLinks = Channel<Intent>(Channel.CONFLATED)
    private val deepLinkIntents = pendingDeepLinks.receiveAsFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val sanitizedIntent = AlertDeepLinkValidator.sanitizeIncomingIntent(intent, this)
        if (savedInstanceState == null && AlertDeepLinkValidator.isAlertDeepLink(sanitizedIntent)) {
            pendingDeepLinks.trySend(sanitizedIntent)
            setIntent(AlertDeepLinkValidator.neutralIntent(this))
        } else {
            setIntent(sanitizedIntent)
        }

        enableEdgeToEdge()
        window.isNavigationBarContrastEnforced = false

        splashScreen.setKeepOnScreenCondition {
            viewModel.state.value is MainUiState.Loading
        }

        setContent {
            Navigation(
                mainViewModel = viewModel,
                deepLinkIntents = deepLinkIntents,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val sanitizedIntent = AlertDeepLinkValidator.sanitizeIncomingIntent(intent, this)
        if (AlertDeepLinkValidator.isAlertDeepLink(sanitizedIntent)) {
            pendingDeepLinks.trySend(sanitizedIntent)
            setIntent(AlertDeepLinkValidator.neutralIntent(this))
        } else {
            setIntent(sanitizedIntent)
        }
    }
}
