package com.example.opensearchfields.users.model

data class UserSummary(
    val id: String? = null,
    val username: String? = null,
    val name: String? = null,
    val roles: List<UserRole>? = null
)
