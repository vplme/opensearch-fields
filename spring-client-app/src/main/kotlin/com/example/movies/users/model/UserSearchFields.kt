package com.example.movies.users.model

data class UserSearchFields(
    val username: String? = null,
    val name: String? = null,
    val roles: List<UserRole>? = null
)
