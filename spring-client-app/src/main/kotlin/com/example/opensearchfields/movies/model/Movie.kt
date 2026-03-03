package com.example.opensearchfields.movies.model

import com.fasterxml.jackson.annotation.JsonProperty

data class Movie(
    val id: String? = null,
    val title: String? = null,
    val year: Int? = null,
    val genres: List<String>? = null,
    val director: String? = null,
    val cast: List<String>? = null,
    val rating: Float? = null,
    val votes: Int? = null,
    @JsonProperty("duration_minutes") val duration_minutes: Int? = null,
    val language: String? = null,
    val description: String? = null
)
