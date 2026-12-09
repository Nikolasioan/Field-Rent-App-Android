package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    @SerialName("player") PLAYER,
    @SerialName("owner") OWNER,
    @SerialName("admin") ADMIN,
}

@Serializable
data class User(
    val id: String,
    val email: String,
    val fullName: String,
    val phone: String? = null,
    val role: UserRole,
    val createdAt: String,
    // Defaults keep sessions saved by older app versions readable; the profile is refreshed on start.
    val emailVerified: Boolean = true,
    val hasPassword: Boolean = true,
    val providers: List<String> = emptyList(),
    /** Explore's "Recommended" order learns from the person's activity. */
    val personalizationEnabled: Boolean = true,
) {
    val isOwner: Boolean get() = role == UserRole.OWNER || role == UserRole.ADMIN
    val initials: String
        get() = fullName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
}

@Serializable
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val user: User,
    val isNewUser: Boolean = false,
)

/** A signed-in device, as listed in Account security. */
@Serializable
data class DeviceSession(
    val id: String,
    val deviceName: String? = null,
    val authMethod: String? = null,
    val startedAt: String,
    val lastActiveAt: String,
    val current: Boolean,
)
