package com.example.opensearchfields.movies.service

import com.example.opensearchfields.movies.model.MovieSummary
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.client.MockRestServiceServer
import org.springframework.test.web.client.match.MockRestRequestMatchers.content
import org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo
import org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess
import org.springframework.web.client.RestClient

class QuickSearchTest {

    private lateinit var server: MockRestServiceServer
    private lateinit var service: MoviesService

    @BeforeEach
    fun setUp() {
        val builder = RestClient.builder()
        server = MockRestServiceServer.bindTo(builder).build()
        val objectMapper = jacksonObjectMapper()
        service = MoviesService(builder.build(), objectMapper)
    }

    @Test
    fun `returns movie summaries with unwrapped field arrays`() {
        server.expect(requestTo("/movies/_search"))
            .andRespond(withSuccess(TWO_HITS_RESPONSE, MediaType.APPLICATION_JSON))

        val results = service.quickSearch(q = "godfather", genre = null, minRating = null, maxYear = null)

        assertThat(results).containsExactly(
            MovieSummary(id = "1", title = "The Godfather"),
            MovieSummary(id = "2", title = "The Godfather Part II")
        )
        server.verify()
    }

    @Test
    fun `returns empty list when no hits`() {
        server.expect(requestTo("/movies/_search"))
            .andRespond(withSuccess(EMPTY_RESPONSE, MediaType.APPLICATION_JSON))

        val results = service.quickSearch(q = "nonexistent", genre = null, minRating = null, maxYear = null)

        assertThat(results).isEmpty()
        server.verify()
    }

    @Test
    fun `sends filters in request body`() {
        server.expect(requestTo("/movies/_search"))
            .andExpect(content().json("""{ "_source": false, "fields": ["title"] }""", false))
            .andRespond(withSuccess(SINGLE_HIT_RESPONSE, MediaType.APPLICATION_JSON))

        val results = service.quickSearch(q = null, genre = "Drama", minRating = 8.0f, maxYear = 2000)

        assertThat(results).hasSize(1)
        assertThat(results[0].title).isEqualTo("Schindler's List")
        server.verify()
    }

    companion object {
        private val TWO_HITS_RESPONSE = """
        {
          "hits": {
            "total": { "value": 2, "relation": "eq" },
            "hits": [
              { "_id": "1", "_score": 5.2, "fields": { "title": ["The Godfather"] } },
              { "_id": "2", "_score": 4.1, "fields": { "title": ["The Godfather Part II"] } }
            ]
          }
        }
        """.trimIndent()

        private val SINGLE_HIT_RESPONSE = """
        {
          "hits": {
            "total": { "value": 1, "relation": "eq" },
            "hits": [
              { "_id": "3", "_score": 3.8, "fields": { "title": ["Schindler's List"] } }
            ]
          }
        }
        """.trimIndent()

        private val EMPTY_RESPONSE = """
        {
          "hits": {
            "total": { "value": 0, "relation": "eq" },
            "hits": []
          }
        }
        """.trimIndent()
    }
}
