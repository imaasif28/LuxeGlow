package com.example.luxeglow.data.remote.api

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Automatically attaches the Firebase ID Token (`Authorization: Bearer <token>`)
 * to every outgoing REST API request when Firebase Auth is active.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    @ApplicationContext private val context: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()
            .header("Accept", "application/json")
            .header("X-Brand", "Aafiya-Glam-Studio")

        if (FirebaseApp.getApps(context).isNotEmpty()) {
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                val token = runBlocking {
                    runCatching { currentUser.getIdToken(false).await()?.token }.getOrNull()
                }
                if (!token.isNullOrBlank()) {
                    requestBuilder.header("Authorization", "Bearer $token")
                }
            }
        }

        return chain.proceed(requestBuilder.build())
    }
}
