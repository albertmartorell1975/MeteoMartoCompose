package com.martorell.albert.meteomartocompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.martorell.albert.meteomartocompose.ui.MainViewModel
import com.martorell.albert.meteomartocompose.ui.navigation.Navigation
import com.martorell.albert.meteomartocompose.utils.AppConstants
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        window.isNavigationBarContrastEnforced = false

        if (intent?.data?.scheme == AppConstants.DEEP_LINK_SCHEME) {
            viewModel.skipSplashDelay()
        }

        setContent {
            Navigation(mainViewModel = viewModel)
        }
    }
}
