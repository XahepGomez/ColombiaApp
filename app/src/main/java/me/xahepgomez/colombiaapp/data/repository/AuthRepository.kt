package me.xahepgomez.colombiaapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import me.xahepgomez.colombiaapp.data.remote.awaitResult
import javax.inject.Inject
import javax.inject.Singleton

interface AuthRepository {
    val isLoggedInFlow: Flow<Boolean>
    val currentUserId: String?
    val currentUserName: String
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun signUp(fullName: String, email: String, password: String): Result<Unit>
    fun signOut()
}

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override val isLoggedInFlow: Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser != null)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    override val currentUserName: String
        get() = firebaseAuth.currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: firebaseAuth.currentUser?.email?.substringBefore("@")
            ?: "Viajero Colombia"

    override suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        firebaseAuth.signInWithEmailAndPassword(email.trim(), password).awaitResult()
        Unit
    }

    override suspend fun signUp(
        fullName: String,
        email: String,
        password: String
    ): Result<Unit> = runCatching {
        val authResult = firebaseAuth
            .createUserWithEmailAndPassword(email.trim(), password)
            .awaitResult()
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(fullName.trim())
            .build()
        authResult.user?.updateProfile(profileUpdates)?.awaitResult()
        Unit
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }
}
