package com.example.recipes.data.sync.google

import android.accounts.Account
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

private const val GOOGLE_ACCOUNT_TYPE = "com.google"

/** Access only to the hidden folder of this app, not to the user's own files. */
private val DriveAppFolder = Scope("https://www.googleapis.com/auth/drive.appdata")

/** Google wants to show a window, but nobody is there to see it: the user has to sign in again. */
class SignInNeededException : Exception()

/** Asks Google Play services for access to the user's Drive. */
@Singleton
class GoogleAccess @Inject constructor(@ApplicationContext private val context: Context) {

    private val client by lazy { Identity.getAuthorizationClient(context) }

    /** Lets the user choose an account. The result usually has a window that must be shown first. */
    suspend fun signIn(): AuthorizationResult = client.authorize(
        AuthorizationRequest.builder()
            .setRequestedScopes(listOf(DriveAppFolder))
            .setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT)
            .build()
    ).await()

    /** @param data What the window from [signIn] returned. */
    fun readSignInResult(data: Intent?): AuthorizationResult = client.getAuthorizationResultFromIntent(data)

    /** Gets a token without showing anything. */
    suspend fun getToken(email: String): String {
        val result = client.authorize(
            AuthorizationRequest.builder()
                .setRequestedScopes(listOf(DriveAppFolder))
                .setAccount(Account(email, GOOGLE_ACCOUNT_TYPE))
                .build()
        ).await()
        return result.accessToken?.takeIf { !result.hasResolution() } ?: throw SignInNeededException()
    }

    /** Removes a token that Drive no longer accepts, so that the next one is new. */
    suspend fun forgetToken(token: String) {
        client.clearToken(ClearTokenRequest.builder().setToken(token).build()).await()
    }
}
