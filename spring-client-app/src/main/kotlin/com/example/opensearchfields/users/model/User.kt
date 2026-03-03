package com.example.opensearchfields.users.model

data class User(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null,
    val name: String? = null,
    val roles: List<UserRole>? = null
)
