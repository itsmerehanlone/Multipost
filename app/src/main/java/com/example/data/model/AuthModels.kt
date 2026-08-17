package com.example.data.model

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val username: String,
    val bio: String,
    val avatarUrl: String,
    val planName: String = "Creator Pro",
    val defaultTimeZone: String = "PST",
    val autoHashtagEnabled: Boolean = true,
    val smartShortenEnabled: Boolean = true,
    val notifyOnPublish: Boolean = true,
    val notifyOnFailure: Boolean = true
)

sealed class AuthState {
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: UserProfile) : AuthState()
    data class Error(val message: String) : AuthState()
}
