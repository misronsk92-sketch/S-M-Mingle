package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "Auth"
const val OFFICIAL_OWNER_GOOGLE_EMAIL = "misronsk92@gmail.com"

sealed class SessionCheckResult {
    data class Valid(val isOwner: Boolean) : SessionCheckResult()
    data class Expired(val message: String) : SessionCheckResult()
    data object OfflinePreserved : SessionCheckResult()
}

fun isVerifiedOwnerAccount(user: FirebaseUser?): Boolean {
    if (user == null) return false
    return user.isEmailVerified &&
        user.email?.trim()?.equals(OFFICIAL_OWNER_GOOGLE_EMAIL, ignoreCase = true) == true
}

fun mapGoogleAuthError(error: Throwable): String = when (error) {
    is GetCredentialCancellationException ->
        "Google সাইন-ইন বাতিল করা হয়েছে। পুনরায় চেষ্টা করতে আবার ট্যাপ করুন।"
    is NoCredentialException ->
        "এই ডিভাইসে লগইন করার মতো কোনো Google অ্যাকাউন্ট পাওয়া যায়নি। ডিভাইসে Gmail অ্যাকাউন্ট যুক্ত করে আবার চেষ্টা করুন।"
    is GetCredentialInterruptedException ->
        "Google সংযোগ সাময়িকভাবে বিঘ্নিত হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
    is GetCredentialProviderConfigurationException ->
        "Google Play Services বা Google Sign-In কনফিগারেশনে সমস্যা হয়েছে। Google Play Services আপডেট আছে কিনা পরীক্ষা করুন।"
    is GetCredentialException ->
        "Google অ্যাকাউন্ট যাচাই করা যায়নি: ${error.localizedMessage ?: "অনুগ্রহ করে আবার চেষ্টা করুন।"}"
    is FirebaseNetworkException ->
        "ইন্টারনেট সংযোগ নেই। Google দিয়ে লগইন করতে ইন্টারনেট চালু করে পুনরায় চেষ্টা করুন।"
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException ->
        "আপনার Google সেশন মেয়াদোত্তীর্ণ বা অকার্যকর হয়েছে। নিরাপত্তার জন্য পুনরায় Google দিয়ে লগইন করুন।"
    is FirebaseAuthException ->
        "Google অনুমোদন ব্যর্থ হয়েছে (${error.errorCode}): ${error.localizedMessage ?: "অনুগ্রহ করে আবার চেষ্টা করুন।"}"
    else ->
        "Google সংযোগ ব্যর্থ হয়েছে: ${error.localizedMessage ?: "অনুগ্রহ করে আবার চেষ্টা করুন।"}"
}

suspend fun validateSessionAndRefresh(user: FirebaseUser): SessionCheckResult {
    return try {
        user.reload().await()
        user.getIdToken(false).await()
        val refreshed = Firebase.auth.currentUser ?: user
        SessionCheckResult.Valid(isOwner = isVerifiedOwnerAccount(refreshed))
    } catch (e: CancellationException) {
        throw e
    } catch (_: FirebaseNetworkException) {
        // Keep session active offline so SSM Offline Connect continues working without internet
        SessionCheckResult.OfflinePreserved
    } catch (e: FirebaseAuthInvalidUserException) {
        Log.w(AUTH_TAG, "Session invalid user: ${e.errorCode}", e)
        SessionCheckResult.Expired("আপনার সেশন শেষ হয়েছে বা অ্যাকাউন্ট পাওয়া যায়নি। পুনরায় Google দিয়ে লগইন করুন।")
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        Log.w(AUTH_TAG, "Session invalid credentials: ${e.errorCode}", e)
        SessionCheckResult.Expired("আপনার লগইন সেশন মেয়াদোত্তীর্ণ হয়েছে। পুনরায় Google দিয়ে লগইন করুন।")
    } catch (e: FirebaseAuthException) {
        val expiredCodes = setOf(
            "ERROR_USER_TOKEN_EXPIRED",
            "ERROR_INVALID_USER_TOKEN",
            "ERROR_USER_NOT_FOUND",
            "ERROR_USER_DISABLED",
            "ERROR_TOKEN_REFRESH_FAILED"
        )
        if (e.errorCode in expiredCodes) {
            Log.w(AUTH_TAG, "Session expired (${e.errorCode})", e)
            SessionCheckResult.Expired("নিরাপত্তার কারণে আপনার সেশন শেষ হয়েছে। পুনরায় Google দিয়ে লগইন করুন।")
        } else {
            Log.w(AUTH_TAG, "Session check auth warning (${e.errorCode}), preserving session", e)
            SessionCheckResult.OfflinePreserved
        }
    } catch (e: Exception) {
        Log.w(AUTH_TAG, "Session check non-fatal error, preserving local session", e)
        SessionCheckResult.OfflinePreserved
    }
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
    onAuthError: (String) -> Unit = {},
    onSessionExpired: (String) -> Unit = {}
) {
    val existingUser = Firebase.auth.currentUser
    if (existingUser != null) {
        scope.launch {
            when (val check = validateSessionAndRefresh(existingUser)) {
                is SessionCheckResult.Expired -> {
                    Firebase.auth.signOut()
                    onSessionExpired(check.message)
                    onUnauthenticated()
                }
                is SessionCheckResult.Valid,
                SessionCheckResult.OfflinePreserved -> {
                    onAuthSuccess()
                }
            }
        }
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In কনফিগারেশন পাওয়া যায়নি (default_web_client_id অনুপস্থিত)।")
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            onUnauthenticated()
        } catch (_: GetCredentialCancellationException) {
            onUnauthenticated()
        } catch (e: Exception) {
            Log.w(AUTH_TAG, "Silent Google auto sign-in did not complete: ${e.message}")
            if (e is FirebaseNetworkException || e is FirebaseAuthException) {
                onAuthError(mapGoogleAuthError(e))
            }
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Google Sign-In চালু করতে অ্যাক্টিভিটি কনটেক্সট পাওয়া যায়নি।")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In কনফিগারেশন পাওয়া যায়নি: default_web_client_id অনুপস্থিত।")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                runCatching { Firebase.auth.currentUser?.reload()?.await() }
                onAuthSuccess()
            } else {
                onAuthError("Google Sign-In থেকে অপ্রত্যাশিত ক্রেডেনশিয়াল পাওয়া গেছে। আবার চেষ্টা করুন।")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(mapGoogleAuthError(e))
        }
    }
}

fun signOutFromMingle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
