package com.example.movies.users.model

import com.fasterxml.jackson.annotation.JsonValue

enum class UserRole(@JsonValue val value: String) {
    ADMIN("admin"),
    DEVELOPER("developer"),
    RATER("rater")
}
