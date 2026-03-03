package com.example.opensearchfields.movies.model

data class OpenSearchResponse(
    val hits: Hits?,
    val aggregations: Map<String, Any>?
) {
    data class Hits(val total: Total?, val hits: List<Hit>?)
    data class Total(val value: Long, val relation: String)
}
