
package com.example.data.repository

import com.example.data.model.AuthState
import com.example.data.model.UserProfile
import com.example.data.remote.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

data class AuthResult(
    val success: Boolean,
    val message: String
)

class AuthRepository {

    private val client = OkHttpClient()

    private val _authState =
        MutableStateFlow<AuthState>(AuthState.Unauthenticated)

    val authState: StateFlow<AuthState> =
        _authState.asStateFlow()

    private val jsonType =
        "application/json; charset=utf-8".toMediaType()

    suspend fun login(
        email: String,
        pass: String
    ): AuthResult = withContext(Dispatchers.IO) {

        if (email.isBlank() || pass.isBlank()) {
            return@withContext AuthResult(
                false,
                "Enter email and password."
            )
        }

        _authState.value = AuthState.Loading

        try {
            val body = JSONObject()
                .put("email", email.trim())
                .put("password", pass)
                .toString()
                .toRequestBody(jsonType)

            val request = Request.Builder()
                .url("${SupabaseConfig.URL}/auth/v1/token?grant_type=password")
                .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->

                val responseText = response.body?.string().orEmpty()

                if (!response.isSuccessful) {
                    _authState.value = AuthState.Unauthenticated

                    val error = try {
                        JSONObject(responseText)
                            .optString("msg")
                            .ifBlank {
                                JSONObject(responseText)
                                    .optString("message")
                            }
                    } catch (_: Exception) {
                        ""
                    }

                    return@withContext AuthResult(
                        false,
                        error.ifBlank {
                            "Login failed. Check your email and password."
                        }
                    )
                }

                val data = JSONObject(responseText)
                val user = data.optJSONObject("user")
                    ?: throw IOException("User information missing")

                val id = user.optString("id")
                val userEmail = user.optString("email", email)
                val metadata = user.optJSONObject("user_metadata")
                val name = metadata?.optString("full_name")
                    ?.takeIf { !it.isNullOrBlank() }
                    ?: userEmail.substringBefore("@")

                _authState.value = AuthState.Authenticated(
                    UserProfile(
                        id = id,
                        name = name,
                        email = userEmail,
                        username = userEmail.substringBefore("@"),
                        bio = "",
                        avatarUrl = ""
                    )
                )

                AuthResult(true, "Login successful.")
            }

        } catch (_: Exception) {
            _authState.value = AuthState.Unauthenticated
            AuthResult(false, "Network error. Please try again.")
        }
    }

    suspend fun register(
        name: String,
        email: String,
        pass: String
    ): AuthResult = withContext(Dispatchers.IO) {

        if (name.isBlank() || email.isBlank() || pass.length < 6) {
            return@withContext AuthResult(
                false,
                "Enter your name, a valid email and a password of at least 6 characters."
            )
        }

        _authState.value = AuthState.Loading

        try {
            val body = JSONObject()
                .put("email", email.trim())
                .put("password", pass)
                .put(
                    "data",
                    JSONObject().put("full_name", name.trim())
                )
                .toString()
                .toRequestBody(jsonType)

            val request = Request.Builder()
                .url("${SupabaseConfig.URL}/auth/v1/signup")
                .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->

                val responseText = response.body?.string().orEmpty()

                if (!response.isSuccessful) {
                    _authState.value = AuthState.Unauthenticated

                    val error = try {
                        JSONObject(responseText)
                            .optString("msg")
                            .ifBlank {
                                JSONObject(responseText)
                                    .optString("message")
                            }
                    } catch (_: Exception) {
                        ""
                    }

                    return@withContext AuthResult(
                        false,
                        error.ifBlank { "Signup failed. Please try again." }
                    )
                }

                val data = JSONObject(responseText)

                // Email confirmation is enabled in your Supabase project.
                // Signup may succeed without creating a login session.
                val accessToken = data.optString("access_token")

                if (accessToken.isNullOrBlank()) {
                    _authState.value = AuthState.Unauthenticated

                    return@withContext AuthResult(
                        true,
                        "Account created! Please check your email and verify your account before logging in."
                    )
                }

                val user = data.optJSONObject("user")
                val userId = user?.optString("id").orEmpty()

                _authState.value = AuthState.Authenticated(
                    UserProfile(
                        id = userId,
                        name = name.trim(),
                        email = email.trim(),
                        username = email.substringBefore("@"),
                        bio = "",
                        avatarUrl = ""
                    )
                )

                AuthResult(true, "Account created successfully.")
            }

        } catch (_: Exception) {
            _authState.value = AuthState.Unauthenticated
            AuthResult(false, "Network error. Please try again.")
        }
    }

    // Google login is not connected yet.
    // Never pretend that a Google login succeeded.
    fun loginWithGoogle(): Boolean {
        return false
    }

    fun logout() {
        _authState.value = AuthState.Unauthenticated
    }

    fun updateUserProfile(profile: UserProfile) {
        _authState.value = AuthState.Authenticated(profile)
    }
}
