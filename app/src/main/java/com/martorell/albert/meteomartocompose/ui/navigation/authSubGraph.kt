package com.martorell.albert.meteomartocompose.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.martorell.albert.meteomartocompose.ui.screens.auth.LoginScreen
import com.martorell.albert.meteomartocompose.ui.screens.auth.SignUpScreen

fun NavGraphBuilder.authSubGraph(
    appState: AppState,
) {
    navigation<SubGraphs.Auth>(
        startDestination = AuthScreens.Login,
    ) {
        composable<AuthScreens.Login>(
            enterTransition = {
                if (initialState.destination.hasRoute<AuthScreens.SignUp>()) {
                    popSlideEnter()
                } else {
                    fadeThroughEnter()
                }
            },
            exitTransition = {
                if (targetState.destination.hasRoute<AuthScreens.SignUp>()) {
                    forwardSlideExit()
                } else {
                    fadeThroughExit()
                }
            },
            popEnterTransition = {
                if (initialState.destination.hasRoute<AuthScreens.SignUp>()) {
                    popSlideEnter()
                } else {
                    fadeThroughEnter()
                }
            },
            popExitTransition = {
                if (targetState.destination.hasRoute<AuthScreens.SignUp>()) {
                    forwardSlideExit()
                } else {
                    fadeThroughExit()
                }
            },
        ) {
            LoginScreen(
                snackbarHostState = appState.snackbarHostState,
                goToDashboard = appState::navigateToDashboard,
                goToSignUp = appState::navigateToSignUp,
                modifier = Modifier.fillMaxSize(),
            )
        }

        composable<AuthScreens.SignUp>(
            enterTransition = {
                if (initialState.destination.hasRoute<AuthScreens.Login>()) {
                    forwardSlideEnter()
                } else {
                    fadeThroughEnter()
                }
            },
            exitTransition = {
                if (targetState.destination.hasRoute<AuthScreens.Login>()) {
                    popSlideExit()
                } else {
                    fadeThroughExit()
                }
            },
            popEnterTransition = {
                if (initialState.destination.hasRoute<AuthScreens.Login>()) {
                    forwardSlideEnter()
                } else {
                    fadeThroughEnter()
                }
            },
            popExitTransition = {
                if (targetState.destination.hasRoute<AuthScreens.Login>()) {
                    popSlideExit()
                } else {
                    fadeThroughExit()
                }
            },
        ) {
            SignUpScreen(
                snackbarHostState = appState.snackbarHostState,
                goToDashboard = appState::navigateToDashboard,
                goToLogin = appState::navigateUp,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
