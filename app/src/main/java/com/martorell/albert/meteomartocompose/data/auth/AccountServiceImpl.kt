package com.martorell.albert.meteomartocompose.data.auth

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.martorell.albert.meteomartocompose.data.auth.mappers.AuthErrorMapper
import com.martorell.albert.meteomartocompose.data.auth.sources.AccountService
import com.martorell.albert.meteomartocompose.data.util.safeCall
import com.martorell.albert.meteomartocompose.di.IoDispatcher
import com.martorell.albert.meteomartocompose.domain.auth.UserDomain
import com.martorell.albert.meteomartocompose.domain.model.DomainError
import com.martorell.albert.meteomartocompose.domain.model.Result
import com.martorell.albert.meteomartocompose.utils.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Internal Firebase Auth boundary enabling deterministic pure-JVM testing of dispatcher offloading and lifecycle cleanup. */
internal interface FirebaseAuthClientAdapter {
    fun observeAuthState(onAuthStateChanged: (Boolean) -> Unit): () -> Unit
    fun hasCurrentUser(): Boolean
    suspend fun signUp(email: String, password: String): UserDomain?
    suspend fun logIn(email: String, password: String): UserDomain?
    fun signOut()
}

/**
 * Firebase Authentication implementation of [AccountService] that offloads cold-start `Firebase.auth`
 * initialization, listener registration/removal, and suspending auth operations onto [ioDispatcher].
 * [signOut] remains synchronous to avoid cancellation races when logout immediately pops the dashboard graph.
 */
class AccountServiceImpl internal constructor(
    private val authErrorMapper: AuthErrorMapper,
    private val ioDispatcher: CoroutineDispatcher,
    private val authClient: FirebaseAuthClientAdapter,
) : AccountService {

    @Inject
    constructor(
        authErrorMapper: AuthErrorMapper,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ) : this(
        authErrorMapper = authErrorMapper,
        ioDispatcher = ioDispatcher,
        authClient = DefaultFirebaseAuthClientAdapter(),
    )

    override val authState: Flow<Boolean> = callbackFlow {
        val unregister = authClient.observeAuthState { isLoggedIn ->
            trySend(isLoggedIn)
        }
        awaitClose {
            unregister()
        }
    }.flowOn(ioDispatcher)

    override suspend fun hasUser(): Boolean = withContext(ioDispatcher) {
        authClient.hasCurrentUser()
    }

    override suspend fun singUp(email: String, password: String): Result<UserDomain?, DomainError> =
        withContext(ioDispatcher) {
            safeCall(mapper = authErrorMapper::map) {
                authClient.signUp(email, password)
            }
        }

    override suspend fun logIn(email: String, password: String): Result<UserDomain?, DomainError> =
        withContext(ioDispatcher) {
            safeCall(mapper = authErrorMapper::map) {
                authClient.logIn(email, password)
            }
        }

    override fun signOut() {
        authClient.signOut()
    }
}

private class DefaultFirebaseAuthClientAdapter : FirebaseAuthClientAdapter {

    override fun observeAuthState(onAuthStateChanged: (Boolean) -> Unit): () -> Unit {
        val auth = Firebase.auth
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            onAuthStateChanged(firebaseAuth.currentUser != null)
        }
        auth.addAuthStateListener(listener)
        return { auth.removeAuthStateListener(listener) }
    }

    override fun hasCurrentUser(): Boolean = Firebase.auth.currentUser != null

    override suspend fun signUp(email: String, password: String): UserDomain? =
        Firebase.auth.createUserWithEmailAndPassword(email, password).await().user?.toDomain()

    override suspend fun logIn(email: String, password: String): UserDomain? =
        Firebase.auth.signInWithEmailAndPassword(email, password).await().user?.toDomain()

    override fun signOut() {
        Firebase.auth.signOut()
    }
}
