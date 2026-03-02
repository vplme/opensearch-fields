package com.example.movies.model

import com.fasterxml.jackson.annotation.JsonProperty

data class Hit(
    @JsonProperty("_id")     val id: String,
    @JsonProperty("_score")  val score: Float?,
    @JsonProperty("_source") val source: Movie? = null,
    @JsonProperty("fields")  val fields: Map<String, List<Any>>? = null
)
