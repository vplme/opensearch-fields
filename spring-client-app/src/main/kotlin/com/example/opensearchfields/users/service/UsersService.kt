package com.example.opensearchfields.users.service

import com.example.opensearchfields.users.model.User
import com.example.opensearchfields.users.model.UserSearchResponse
import com.example.opensearchfields.users.model.UserSummary
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient

@Service
class UsersService(
    private val restClient: RestClient,
    private val objectMapper: ObjectMapper
) {

    fun search(q: String?, role: String?): List<User> {
        val body = mapOf("query" to buildQuery(q, role), "size" to 50)

        val response = restClient.post()
            .uri("/users/_search")
            .body(body)
            .retrieve()
            .body(UserSearchResponse::class.java)!!

        return response.hits?.hits?.map { hit ->
            hit.source!!.copy(id = hit.id)
        } ?: emptyList()
    }

    fun quickSearch(q: String?, role: String?): List<UserSummary> {
        val body = mapOf(
            "query"   to buildQuery(q, role),
            "size"    to 50,
            "_source" to false,
            "fields"  to listOf("username", "name", "roles")
        )

        val response = restClient.post()
            .uri("/users/_search")
            .body(body)
            .retrieve()
            .body(UserSearchResponse::class.java)!!

        return response.hits?.hits?.map { hit ->
            UserSummary(
                id       = hit.id,
                username = hit.fields?.username,
                name     = hit.fields?.name,
                roles    = hit.fields?.roles
            )
        } ?: emptyList()
    }

    fun getById(id: String): User {
        try {
            @Suppress("UNCHECKED_CAST")
            val response = restClient.get()
                .uri("/users/_doc/$id")
                .retrieve()
                .body(Map::class.java)!! as Map<String, Any>

            val responseId = response["_id"] as String
            val source = response["_source"]
            val user = objectMapper.convertValue(source, User::class.java)
            return user.copy(id = responseId)
        } catch (e: HttpClientErrorException.NotFound) {
            throw NoSuchElementException("User with id '$id' not found")
        }
    }

    fun getRoles(): List<String> {
        val body = mapOf(
            "size" to 0,
            "aggs" to mapOf(
                "all_roles" to mapOf(
                    "terms" to mapOf("field" to "roles", "size" to 100)
                )
            )
        )

        val response = restClient.post()
            .uri("/users/_search")
            .body(body)
            .retrieve()
            .body(UserSearchResponse::class.java)!!

        @Suppress("UNCHECKED_CAST")
        val buckets = (response.aggregations?.get("all_roles") as? Map<*, *>)
            ?.get("buckets") as? List<*>

        return buckets?.mapNotNull { bucket ->
            (bucket as? Map<*, *>)?.get("key") as? String
        } ?: emptyList()
    }

    private fun buildQuery(q: String?, role: String?): Map<String, Any> {
        val must: List<Map<String, Any>> = if (!q.isNullOrBlank()) {
            listOf(
                mapOf(
                    "multi_match" to mapOf(
                        "query" to q,
                        "fields" to listOf("username^2", "name", "email")
                    )
                )
            )
        } else {
            listOf(mapOf("match_all" to emptyMap<String, Any>()))
        }

        val filter = mutableListOf<Map<String, Any>>()
        if (!role.isNullOrBlank()) {
            filter.add(mapOf("term" to mapOf("roles" to role)))
        }

        return if (filter.isEmpty()) {
            mapOf("bool" to mapOf("must" to must))
        } else {
            mapOf("bool" to mapOf("must" to must, "filter" to filter))
        }
    }
}
