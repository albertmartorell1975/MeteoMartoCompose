package com.martorell.albert.meteomartocompose.ui

import app.cash.turbine.test
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import com.martorell.albert.meteomartocompose.testutil.fakes.FakeAuthRepository
import com.martorell.albert.meteomartocompose.usecases.splash.UserLoggedUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private fun createViewModel(
        authRepository: FakeAuthRepository,
    ): MainViewModel = MainViewModel(
        userLoggedUseCase = UserLoggedUseCase(authRepository),
    )

    @Test
    fun `passive startup stays Loading until subscribed and delivers buffered alert temperature once`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val loggedInDeferred = CompletableDeferred<Boolean>()
            val authRepository = FakeAuthRepository().apply {
                onUserLogged = { loggedInDeferred.await() }
            }
            val viewModel = createViewModel(authRepository)

            assertEquals(0, authRepository.userLoggedCallCount)
            assertEquals(MainUiState.Loading, viewModel.state.value)

            viewModel.state.test {
                assertEquals(MainUiState.Loading, awaitItem())
                runCurrent()
                assertEquals(1, authRepository.userLoggedCallCount)
                assertEquals(MainUiState.Loading, viewModel.state.value)

                viewModel.onAlertDeepLinkReceived(36.0)
                viewModel.onAlertDeepLinkReceived(38.5)
                expectNoEvents()

                loggedInDeferred.complete(true)
                runCurrent()

                assertEquals(MainUiState.Authenticated, awaitItem())
                assertEquals(MainUiState.Authenticated, viewModel.state.value)
            }

            viewModel.pendingAlertTemperatures.test {
                assertEquals(38.5, awaitItem(), 0.0)
                expectNoEvents()
            }

            viewModel.pendingAlertTemperatures.test {
                expectNoEvents()
            }
        }

    @Test
    fun `passive startup resolves Unauthenticated once without re-running on resubscription`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val authRepository = FakeAuthRepository().apply { isLoggedIn = false }
            val viewModel = createViewModel(authRepository)

            assertEquals(0, authRepository.userLoggedCallCount)
            assertEquals(MainUiState.Loading, viewModel.state.value)

            viewModel.state.test {
                assertEquals(MainUiState.Loading, awaitItem())
                runCurrent()
                assertEquals(MainUiState.Unauthenticated, awaitItem())
                assertEquals(1, authRepository.userLoggedCallCount)
            }

            viewModel.state.test {
                assertEquals(MainUiState.Unauthenticated, awaitItem())
                runCurrent()
                expectNoEvents()
                assertEquals(1, authRepository.userLoggedCallCount)
            }
        }
}
