package com.example.opensearchfields.users.service

import com.example.opensearchfields.users.model.UserRole
import com.example.opensearchfields.users.model.UserSummary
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

class UsersQuickSearchTest {

    private lateinit var server: MockRestServiceServer
    private lateinit var service: UsersService

    @BeforeEach
    fun setUp() {
        val builder = RestClient.builder()
        server = MockRestServiceServer.bindTo(builder).build()
        val objectMapper = jacksonObjectMapper()
        service = UsersService(builder.build(), objectMapper)
    }

    @Test
    fun `returns user summaries with unwrapped field arrays`() {
        server.expect(requestTo("/users/_search"))
            .andRespond(withSuccess(TWO_HITS_RESPONSE, MediaType.APPLICATION_JSON))

        val results = service.quickSearch(q = "doe", role = null)

        assertThat(results).containsExactly(
            UserSummary(id = "1", username = "jdoe", name = "John Doe", roles = listOf(UserRole.ADMIN, UserRole.DEVELOPER)),
            UserSummary(id = "5", username = "dgarcia", name = "Diana Garcia", roles = listOf(UserRole.RATER))
        )
        server.verify()
    }

    @Test
    fun `returns empty list when no hits`() {
        server.expect(requestTo("/users/_search"))
            .andRespond(withSuccess(EMPTY_RESPONSE, MediaType.APPLICATION_JSON))

        val results = service.quickSearch(q = "nonexistent", role = null)

        assertThat(results).isEmpty()
        server.verify()
    }

    @Test
    fun `sends filters in request body`() {
        server.expect(requestTo("/users/_search"))
            .andExpect(content().json("""{ "_source": false, "fields": ["username", "name", "roles"] }""", false))
            .andRespond(withSuccess(SINGLE_HIT_RESPONSE, MediaType.APPLICATION_JSON))

        val results = service.quickSearch(q = null, role = "admin")

        assertThat(results).hasSize(1)
        assertThat(results[0].username).isEqualTo("clee")
        assertThat(results[0].name).isEqualTo("Carol Lee")
        assertThat(results[0].roles).containsExactly(UserRole.ADMIN)
        server.verify()
    }

    companion object {
        private val TWO_HITS_RESPONSE = """
        {
          "hits": {
            "total": { "value": 2, "relation": "eq" },
            "hits": [
              { "_id": "1", "_score": 5.2, "fields": { "username": ["jdoe"], "name": ["John Doe"], "roles": ["admin", "developer"] } },
              { "_id": "5", "_score": 4.1, "fields": { "username": ["dgarcia"], "name": ["Diana Garcia"], "roles": ["rater"] } }
            ]
          }
        }
        """.trimIndent()

        private val SINGLE_HIT_RESPONSE = """
        {
          "hits": {
            "total": { "value": 1, "relation": "eq" },
            "hits": [
              { "_id": "4", "_score": 3.8, "fields": { "username": ["clee"], "name": ["Carol Lee"], "roles": ["admin"] } }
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
