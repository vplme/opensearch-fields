package com.example.opensearchfields.movies.service

import com.example.opensearchfields.movies.model.Movie
import com.example.opensearchfields.movies.model.MovieSummary
import com.example.opensearchfields.movies.model.OpenSearchResponse
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient

@Service
class MoviesService(
    private val restClient: RestClient,
    private val objectMapper: ObjectMapper
) {

    fun search(q: String?, genre: String?, minRating: Float?, maxYear: Int?): List<Movie> {
        val body = mapOf("query" to buildQuery(q, genre, minRating, maxYear), "size" to 50)

        val response = restClient.post()
            .uri("/movies/_search")
            .body(body)
            .retrieve()
            .body(OpenSearchResponse::class.java)!!

        return response.hits?.hits?.map { hit ->
            hit.source!!.copy(id = hit.id)
        } ?: emptyList()
    }

    fun quickSearch(q: String?, genre: String?, minRating: Float?, maxYear: Int?): List<MovieSummary> {
        val body = mapOf(
            "query"   to buildQuery(q, genre, minRating, maxYear),
            "size"    to 50,
            "_source" to false,
            "fields"  to listOf("title")
        )

        val response = restClient.post()
            .uri("/movies/_search")
            .body(body)
            .retrieve()
            .body(OpenSearchResponse::class.java)!!

        return response.hits?.hits?.map { hit ->
            MovieSummary(
                id    = hit.id,
                title = hit.fields?.title
            )
        } ?: emptyList()
    }

    fun getById(id: String): Movie {
        try {
            @Suppress("UNCHECKED_CAST")
            val response = restClient.get()
                .uri("/movies/_doc/$id")
                .retrieve()
                .body(Map::class.java)!! as Map<String, Any>

            val responseId = response["_id"] as String
            val source = response["_source"]
            val movie = objectMapper.convertValue(source, Movie::class.java)
            return movie.copy(id = responseId)
        } catch (e: HttpClientErrorException.NotFound) {
            throw NoSuchElementException("Movie with id '$id' not found")
        }
    }

    fun getGenres(): List<String> {
        val body = mapOf(
            "size" to 0,
            "aggs" to mapOf(
                "all_genres" to mapOf(
                    "terms" to mapOf("field" to "genres", "size" to 100)
                )
            )
        )

        val response = restClient.post()
            .uri("/movies/_search")
            .body(body)
            .retrieve()
            .body(OpenSearchResponse::class.java)!!

        @Suppress("UNCHECKED_CAST")
        val buckets = (response.aggregations?.get("all_genres") as? Map<*, *>)
            ?.get("buckets") as? List<*>

        return buckets?.mapNotNull { bucket ->
            (bucket as? Map<*, *>)?.get("key") as? String
        } ?: emptyList()
    }

    private fun buildQuery(q: String?, genre: String?, minRating: Float?, maxYear: Int?): Map<String, Any> {
        val must: List<Map<String, Any>> = if (!q.isNullOrBlank()) {
            listOf(
                mapOf(
                    "multi_match" to mapOf(
                        "query" to q,
                        "fields" to listOf("title^2", "description")
                    )
                )
            )
        } else {
            listOf(mapOf("match_all" to emptyMap<String, Any>()))
        }

        val filter = mutableListOf<Map<String, Any>>()
        if (!genre.isNullOrBlank()) {
            filter.add(mapOf("term" to mapOf("genres" to genre)))
        }
        if (minRating != null) {
            filter.add(mapOf("range" to mapOf("rating" to mapOf("gte" to minRating))))
        }
        if (maxYear != null) {
            filter.add(mapOf("range" to mapOf("year" to mapOf("lte" to maxYear))))
        }

        return if (filter.isEmpty()) {
            mapOf("bool" to mapOf("must" to must))
        } else {
            mapOf("bool" to mapOf("must" to must, "filter" to filter))
        }
    }
}
