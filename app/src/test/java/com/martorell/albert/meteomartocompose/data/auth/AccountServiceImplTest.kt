package com.martorell.albert.meteomartocompose.data.auth

import com.martorell.albert.meteomartocompose.data.auth.mappers.AuthErrorMapper
import com.martorell.albert.meteomartocompose.data.error.AndroidErrorMapper
import com.martorell.albert.meteomartocompose.domain.auth.UserDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.testutil.MainDispatcherRule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
class AccountServiceImplTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val authErrorMapper = AuthErrorMapper(AndroidErrorMapper())

    @Test
    fun `authState resolves auth client and unregisters listener on ioDispatcher while emitting session transitions`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val ioDispatcher = TrackingDispatcher(testScheduler)
            val fakeClient = FakeFirebaseAuthClientAdapter(ioDispatcher)
            val service = AccountServiceImpl(
                authErrorMapper = authErrorMapper,
                ioDispatcher = ioDispatcher,
                authClient = fakeClient,
            )

            assertFalse(ioDispatcher.isActiveOnCurrentThread)
            val emitted = mutableListOf<Boolean>()
            val collectJob = launch {
                service.authState.collect { emitted += it }
            }

            runCurrent()
            assertTrue(ioDispatcher.dispatchCount > 0)
            assertEquals(listOf(true), fakeClient.observeRanOnIoDispatcher)
            assertEquals(listOf(false), emitted)

            fakeClient.emitAuthState(true)
            fakeClient.emitAuthState(false)
            runCurrent()

            assertEquals(listOf(false, true, false), emitted)
            assertEquals(0, fakeClient.unregisterCallCount)

            collectJob.cancel()
            runCurrent()

            assertEquals(1, fakeClient.unregisterCallCount)
            assertEquals(listOf(true), fakeClient.unregisterRanOnIoDispatcher)
            assertFalse(ioDispatcher.isActiveOnCurrentThread)
        }

    @Test
    fun `hasUser runs on ioDispatcher without blocking caller dispatcher and reflects current user presence`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val ioDispatcher = TrackingDispatcher(testScheduler)
            val fakeClient = FakeFirebaseAuthClientAdapter(ioDispatcher)
            val service = AccountServiceImpl(
                authErrorMapper = authErrorMapper,
                ioDispatcher = ioDispatcher,
                authClient = fakeClient,
            )

            val results = mutableListOf<Boolean>()
            fakeClient.currentUserPresent = true
            launch(start = CoroutineStart.UNDISPATCHED) {
                assertFalse(ioDispatcher.isActiveOnCurrentThread)
                results += service.hasUser()
            }
            assertEquals(0, fakeClient.hasCurrentUserCallCount)

            runCurrent()
            assertEquals(listOf(true), results)
            assertEquals(listOf(true), fakeClient.hasCurrentUserRanOnIoDispatcher)
            assertTrue(ioDispatcher.dispatchCount > 0)

            fakeClient.currentUserPresent = false
            launch(start = CoroutineStart.UNDISPATCHED) {
                assertFalse(ioDispatcher.isActiveOnCurrentThread)
                results += service.hasUser()
            }
            assertEquals(1, fakeClient.hasCurrentUserCallCount)

            runCurrent()
            assertEquals(listOf(true, false), results)
            assertEquals(listOf(true, true), fakeClient.hasCurrentUserRanOnIoDispatcher)
        }

    @Test
    fun `logIn and singUp run on ioDispatcher map errors via AuthErrorMapper and rethrow CancellationException`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val ioDispatcher = TrackingDispatcher(testScheduler)
            val fakeClient = FakeFirebaseAuthClientAdapter(ioDispatcher)
            val service = AccountServiceImpl(
                authErrorMapper = authErrorMapper,
                ioDispatcher = ioDispatcher,
                authClient = fakeClient,
            )
            val expectedUser = UserDomain(uid = "uid-1", email = "user@test.com", name = "Meteo User")

            fakeClient.onLogIn = { _, _ -> expectedUser }
            fakeClient.onSignUp = { _, _ -> expectedUser }
            assertEquals(Result.Success(expectedUser), service.logIn("user@test.com", "secret"))
            assertEquals(Result.Success(expectedUser), service.singUp("user@test.com", "secret"))
            assertEquals(listOf(true), fakeClient.logInRanOnIoDispatcher)
            assertEquals(listOf(true), fakeClient.signUpRanOnIoDispatcher)

            fakeClient.onLogIn = { _, _ -> throw IOException("offline") }
            fakeClient.onSignUp = { _, _ -> throw IOException("offline") }
            assertEquals(
                Result.Error(DomainError.Network.NoInternet),
                service.logIn("user@test.com", "secret"),
            )
            assertEquals(
                Result.Error(DomainError.Network.NoInternet),
                service.singUp("user@test.com", "secret"),
            )
            assertEquals(listOf(true, true), fakeClient.logInRanOnIoDispatcher)
            assertEquals(listOf(true, true), fakeClient.signUpRanOnIoDispatcher)

            val logInCancellation = CancellationException("login cancelled")
            fakeClient.onLogIn = { _, _ -> throw logInCancellation }
            val caughtLogIn = try {
                service.logIn("user@test.com", "secret")
                null
            } catch (e: CancellationException) {
                e
            }
            assertEquals("login cancelled", caughtLogIn?.message)

            val signUpCancellation = CancellationException("signup cancelled")
            fakeClient.onSignUp = { _, _ -> throw signUpCancellation }
            val caughtSignUp = try {
                service.singUp("user@test.com", "secret")
                null
            } catch (e: CancellationException) {
                e
            }
            assertEquals("signup cancelled", caughtSignUp?.message)

            assertEquals(0, fakeClient.signOutCallCount)
            service.signOut()
            assertEquals(1, fakeClient.signOutCallCount)
            assertTrue(ioDispatcher.dispatchCount > 0)
            assertFalse(ioDispatcher.isActiveOnCurrentThread)
        }

    private class TrackingDispatcher(
        scheduler: TestCoroutineScheduler,
    ) : CoroutineDispatcher() {
        private val delegate = StandardTestDispatcher(scheduler)
        private val active = ThreadLocal.withInitial { false }

        var dispatchCount: Int = 0
            private set

        val isActiveOnCurrentThread: Boolean
            get() = active.get() == true

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            dispatchCount++
            delegate.dispatch(context) {
                val previous = active.get()
                active.set(true)
                try {
                    block.run()
                } finally {
                    active.set(previous)
                }
            }
        }
    }

    private class FakeFirebaseAuthClientAdapter(
        private val ioDispatcher: TrackingDispatcher,
    ) : FirebaseAuthClientAdapter {

        var currentUserPresent: Boolean = false
        var hasCurrentUserCallCount: Int = 0
        var unregisterCallCount: Int = 0
        var signOutCallCount: Int = 0
        val observeRanOnIoDispatcher = mutableListOf<Boolean>()
        val unregisterRanOnIoDispatcher = mutableListOf<Boolean>()
        val hasCurrentUserRanOnIoDispatcher = mutableListOf<Boolean>()
        val logInRanOnIoDispatcher = mutableListOf<Boolean>()
        val signUpRanOnIoDispatcher = mutableListOf<Boolean>()
        var onLogIn: suspend (String, String) -> UserDomain? = { _, _ -> null }
        var onSignUp: suspend (String, String) -> UserDomain? = { _, _ -> null }
        private var authListener: ((Boolean) -> Unit)? = null

        fun emitAuthState(isLoggedIn: Boolean) {
            authListener?.invoke(isLoggedIn)
        }

        override fun observeAuthState(onAuthStateChanged: (Boolean) -> Unit): () -> Unit {
            observeRanOnIoDispatcher += ioDispatcher.isActiveOnCurrentThread
            authListener = onAuthStateChanged
            onAuthStateChanged(currentUserPresent)
            return {
                unregisterCallCount++
                unregisterRanOnIoDispatcher += ioDispatcher.isActiveOnCurrentThread
                authListener = null
            }
        }

        override fun hasCurrentUser(): Boolean {
            hasCurrentUserCallCount++
            hasCurrentUserRanOnIoDispatcher += ioDispatcher.isActiveOnCurrentThread
            return currentUserPresent
        }

        override suspend fun signUp(email: String, password: String): UserDomain? {
            signUpRanOnIoDispatcher += ioDispatcher.isActiveOnCurrentThread
            return onSignUp(email, password)
        }

        override suspend fun logIn(email: String, password: String): UserDomain? {
            logInRanOnIoDispatcher += ioDispatcher.isActiveOnCurrentThread
            return onLogIn(email, password)
        }

        override fun signOut() {
            signOutCallCount++
        }
    }
}
