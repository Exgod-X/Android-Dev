package com.example.smartorganizer.auth

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleAuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // Using Calendar API scopes and Gmail API scopes
    private val calendarScope = Scope("https://www.googleapis.com/auth/calendar.readonly")
    private val gmailScope = Scope("https://www.googleapis.com/auth/gmail.readonly")

    fun getSignInClient(): GoogleSignInClient {
        val clientId = "12552949208-usdlrl4155eod345pstok5dqd24u938p.apps.googleusercontent.com"
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestServerAuthCode(clientId) // Allows backend access if needed, or we just use GoogleAccountCredential
            .requestScopes(calendarScope, gmailScope)
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun getLastSignedInAccount(): GoogleSignInAccount? {
        return GoogleSignIn.getLastSignedInAccount(context)
    }
}
