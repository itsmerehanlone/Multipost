package com.example.data.repository

import com.example.data.model.AuthState
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository {
    private val defaultUser = UserProfile(
        id = "user_creator_01",
        name = "Alex Rivera",
        email = "alex@multipost.app",
        username = "alexrivera",
        bio = "Multi-platform creator & indie founder building tools for digital storytellers.",
        avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80",
        planName = "PRO PLAN",
        defaultTimeZone = "PST",
        autoHashtagEnabled = true,
        smartShortenEnabled = true,
        notifyOnPublish = true,
        notifyOnFailure = true
    )

    private val _authState = MutableStateFlow<AuthState>(AuthState.Authenticated(defaultUser))
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun login(email: String, pass: String): Boolean {
        if (email.isNotBlank() && pass.length >= 6) {
            _authState.value = AuthState.Authenticated(
                defaultUser.copy(
                    email = email,
                    name = email.substringBefore("@").replace(".", " ").capitalize()
                )
            )
            return true
        }
        return false
    }

    fun loginWithGoogle(): Boolean {
        _authState.value = AuthState.Authenticated(defaultUser)
        return true
    }

    fun register(name: String, email: String, pass: String): Boolean {
        if (name.isNotBlank() && email.isNotBlank() && pass.length >= 6) {
            _authState.value = AuthState.Authenticated(
                defaultUser.copy(name = name, email = email)
            )
            return true
        }
        return false
    }

    fun logout() {
        _authState.value = AuthState.Unauthenticated
    }

    fun updateUserProfile(profile: UserProfile) {
        _authState.value = AuthState.Authenticated(profile)
    }
}
