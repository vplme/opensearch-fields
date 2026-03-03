package com.example.opensearchfields.users.model

data class UserSearchResponse(
    val hits: Hits?,
    val aggregations: Map<String, Any>?
) {
    data class Hits(val total: Total?, val hits: List<UserHit>?)
    data class Total(val value: Long, val relation: String)
}
