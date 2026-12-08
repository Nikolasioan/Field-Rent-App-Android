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
)
