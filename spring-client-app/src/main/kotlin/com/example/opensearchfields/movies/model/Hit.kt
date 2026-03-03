package com.example.opensearchfields.movies.model

import com.example.opensearchfields.model.FieldsUnwrappingDeserializer
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonDeserialize

data class Hit(
    @JsonProperty("_id")     val id: String,
    @JsonProperty("_score")  val score: Float?,
    @JsonProperty("_source") val source: Movie? = null,
    @JsonProperty("fields")
    @JsonDeserialize(using = FieldsUnwrappingDeserializer::class)
    val fields: MovieSearchFields? = null
)
