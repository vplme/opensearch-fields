package com.example.opensearchfields.users.model

import com.example.opensearchfields.model.FieldsUnwrappingDeserializer
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.databind.annotation.JsonDeserialize

data class UserHit(
    @JsonProperty("_id")     val id: String,
    @JsonProperty("_score")  val score: Float?,
    @JsonProperty("_source") val source: User? = null,
    @JsonProperty("fields")
    @JsonDeserialize(using = FieldsUnwrappingDeserializer::class)
    val fields: UserSearchFields? = null
)
