package com.martorell.albert.meteomartocompose

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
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
    private var splashExitAnimator: ObjectAnimator? = null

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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S || savedInstanceState == null) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                var removed = false
                fun removeSplashOnce() {
                    if (!removed) {
                        removed = true
                        splashExitAnimator = null
                        splashScreenView.remove()
                    }
                }

                splashExitAnimator?.cancel()
                val animator = ObjectAnimator.ofFloat(
                    splashScreenView.view,
                    View.ALPHA,
                    1f,
                    0f,
                ).apply {
                    duration = SPLASH_EXIT_FADE_DURATION_MS
                    interpolator = AccelerateInterpolator()
                    addListener(
                        object : AnimatorListenerAdapter() {
                            override fun onAnimationEnd(animation: Animator) {
                                removeSplashOnce()
                            }

                            override fun onAnimationCancel(animation: Animator) {
                                removeSplashOnce()
                            }
                        },
                    )
                }
                splashExitAnimator = animator
                animator.start()
            }
        }

        setContent {
            Navigation(
                mainViewModel = viewModel,
            )
        }
    }

    override fun onDestroy() {
        splashExitAnimator?.cancel()
        splashExitAnimator = null
        super.onDestroy()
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

    companion object {
        // Brief fade softens the transition from the static DayBaseline splash into hydrated weather palettes.
        private const val SPLASH_EXIT_FADE_DURATION_MS = 200L
    }
}
