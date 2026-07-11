package com.fitspace.ar.network

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val email: String,
    val password: String,
    val displayName: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

data class AuthMeResponse(
    val user: UserDto
)

data class UserDto(
    @SerializedName("id") val id: String?,
    @SerializedName("_id") val rawId: String?,
    val email: String,
    val displayName: String?,
    val createdAt: String?,
    val updatedAt: String?
) {
    val resolvedId: String
        get() = id ?: rawId ?: ""
}