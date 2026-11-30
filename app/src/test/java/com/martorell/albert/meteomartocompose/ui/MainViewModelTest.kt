package com.martorell.albert.meteomartocompose.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAuthRepository
import com.martorell.albert.meteomartocompose.usecases.splash.SplashInteractors
import com.martorell.albert.meteomartocompose.usecases.splash.UserLoggedUseCase
import com.martorell.albert.meteomartocompose.utils.AppConstants
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private fun createViewModel(
        authRepository: FakeAuthRepository,
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): MainViewModel = MainViewModel(
        splashInteractors = SplashInteractors(
            userLoggedUseCase = UserLoggedUseCase(authRepository),
        ),
        savedStateHandle = savedStateHandle,
    )

    @Test
    fun `passive startup resolves authenticated and unauthenticated states after splash display duration`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val authenticatedRepo = FakeAuthRepository().apply { isLoggedIn = true }
            val authenticatedSavedState = SavedStateHandle()
            val authenticatedViewModel = createViewModel(authenticatedRepo, authenticatedSavedState)

            assertEquals(0, authenticatedRepo.userLoggedCallCount)
            assertEquals(MainUiState.Loading, authenticatedViewModel.state.value)

            authenticatedViewModel.state.test {
                assertEquals(MainUiState.Loading, awaitItem())
                runCurrent()
                assertEquals(1, authenticatedRepo.userLoggedCallCount)

                advanceTimeBy(AppConstants.SPLASH_DISPLAY_DURATION - 1.milliseconds)
                runCurrent()
                expectNoEvents()

                advanceTimeBy(1.milliseconds)
                runCurrent()
                assertEquals(MainUiState.Authenticated, awaitItem())
                assertTrue(authenticatedSavedState.get<Boolean>(MainViewModel.KEY_STARTUP_RESOLVED) == true)
            }

            val unauthenticatedRepo = FakeAuthRepository().apply { isLoggedIn = false }
            val unauthenticatedSavedState = SavedStateHandle()
            val unauthenticatedViewModel = createViewModel(unauthenticatedRepo, unauthenticatedSavedState)

            assertEquals(0, unauthenticatedRepo.userLoggedCallCount)
            assertEquals(MainUiState.Loading, unauthenticatedViewModel.state.value)

            unauthenticatedViewModel.state.test {
                assertEquals(MainUiState.Loading, awaitItem())
                runCurrent()
                assertEquals(1, unauthenticatedRepo.userLoggedCallCount)

                advanceTimeBy(AppConstants.SPLASH_DISPLAY_DURATION - 1.milliseconds)
                runCurrent()
                expectNoEvents()

                advanceTimeBy(1.milliseconds)
                runCurrent()
                assertEquals(MainUiState.Unauthenticated, awaitItem())
                assertTrue(unauthenticatedSavedState.get<Boolean>(MainViewModel.KEY_STARTUP_RESOLVED) == true)
            }
        }

    @Test
    fun `deep link skip and process death SavedStateHandle restoration resolve session without splash delay`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val deepLinkRepo = FakeAuthRepository().apply { isLoggedIn = true }
            val deepLinkSavedState = SavedStateHandle()
            val deepLinkViewModel = createViewModel(deepLinkRepo, deepLinkSavedState)

            deepLinkViewModel.skipSplashDelay()
            assertEquals(0, deepLinkRepo.userLoggedCallCount)

            deepLinkViewModel.state.test {
                assertEquals(MainUiState.Loading, awaitItem())
                runCurrent()
                assertEquals(MainUiState.Authenticated, awaitItem())
                assertEquals(0L, currentTime)
                assertEquals(1, deepLinkRepo.userLoggedCallCount)
                assertTrue(deepLinkSavedState.get<Boolean>(MainViewModel.KEY_STARTUP_RESOLVED) == true)
            }

            val restoredUnauthRepo = FakeAuthRepository().apply { isLoggedIn = false }
            val restoredUnauthViewModel = createViewModel(
                authRepository = restoredUnauthRepo,
                savedStateHandle = SavedStateHandle(
                    mapOf(MainViewModel.KEY_STARTUP_RESOLVED to true),
                ),
            )
            assertEquals(0, restoredUnauthRepo.userLoggedCallCount)

            restoredUnauthViewModel.state.test {
                assertEquals(MainUiState.Loading, awaitItem())
                runCurrent()
                assertEquals(MainUiState.Unauthenticated, awaitItem())
                assertEquals(0L, currentTime)
                assertEquals(1, restoredUnauthRepo.userLoggedCallCount)
            }

            val restoredAuthRepo = FakeAuthRepository().apply { isLoggedIn = true }
            val restoredAuthViewModel = createViewModel(
                authRepository = restoredAuthRepo,
                savedStateHandle = SavedStateHandle(
                    mapOf(MainViewModel.KEY_STARTUP_RESOLVED to true),
                ),
            )
            assertEquals(0, restoredAuthRepo.userLoggedCallCount)

            restoredAuthViewModel.state.test {
                assertEquals(MainUiState.Loading, awaitItem())
                runCurrent()
                assertEquals(MainUiState.Authenticated, awaitItem())
                assertEquals(0L, currentTime)
                assertEquals(1, restoredAuthRepo.userLoggedCallCount)
            }
        }
}
