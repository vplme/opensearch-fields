package com.example.opensearchfields.model

import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class FieldsUnwrappingDeserializerTest {

    private val mapper = jacksonObjectMapper()

    data class Wrapper<T>(
        @param:JsonDeserialize(using = FieldsUnwrappingDeserializer::class)
        val fields: T
    )

    data class ScalarFields(
        val title: String? = null,
        val year: Int? = null
    )

    data class CollectionFields(
        val tags: List<String>? = null,
        val scores: List<Int>? = null
    )

    data class MixedFields(
        val title: String? = null,
        val year: Int? = null,
        val tags: List<String>? = null
    )

    @Test
    fun `unwraps single-element arrays into scalars`() {
        val json = """{ "fields": { "title": ["Godfather"], "year": [1972] } }"""

        val result = mapper.readValue<Wrapper<ScalarFields>>(json)

        assertThat(result.fields.title).isEqualTo("Godfather")
        assertThat(result.fields.year).isEqualTo(1972)
    }

    @Test
    fun `keeps arrays intact for collection properties`() {
        val json = """{ "fields": { "tags": ["drama", "crime"], "scores": [8, 9, 10] } }"""

        val result = mapper.readValue<Wrapper<CollectionFields>>(json)

        assertThat(result.fields.tags).containsExactly("drama", "crime")
        assertThat(result.fields.scores).containsExactly(8, 9, 10)
    }

    @Test
    fun `unwraps scalars and keeps collections in mixed object`() {
        val json = """{ "fields": { "title": ["Godfather"], "year": [1972], "tags": ["drama", "crime"] } }"""

        val result = mapper.readValue<Wrapper<MixedFields>>(json)

        assertThat(result.fields.title).isEqualTo("Godfather")
        assertThat(result.fields.year).isEqualTo(1972)
        assertThat(result.fields.tags).containsExactly("drama", "crime")
    }

    @Test
    fun `passes through non-array values as-is`() {
        val json = """{ "fields": { "title": "Godfather", "year": 1972 } }"""

        val result = mapper.readValue<Wrapper<ScalarFields>>(json)

        assertThat(result.fields.title).isEqualTo("Godfather")
        assertThat(result.fields.year).isEqualTo(1972)
    }

    @Test
    fun `empty array on scalar property is passed through as empty array`() {
        // OpenSearch never returns empty arrays for scalar fields in practice,
        // but if it did, the deserializer passes it through (v.size() == 0),
        // which causes Jackson to fail deserializing [] as a scalar.
        // This documents current behavior: empty arrays on scalars are not supported.
        val json = """{ "fields": { "title": [], "year": [1972] } }"""

        assertThat(
            runCatching { mapper.readValue<Wrapper<ScalarFields>>(json) }.isFailure
        ).isTrue()
    }

    @Test
    fun `handles empty array on collection property`() {
        val json = """{ "fields": { "tags": [] } }"""

        val result = mapper.readValue<Wrapper<CollectionFields>>(json)

        assertThat(result.fields.tags).isEmpty()
    }

    @Test
    fun `handles null values`() {
        val json = """{ "fields": { "title": null, "year": null } }"""

        val result = mapper.readValue<Wrapper<ScalarFields>>(json)

        assertThat(result.fields.title).isNull()
        assertThat(result.fields.year).isNull()
    }

    @Test
    fun `handles empty object`() {
        val json = """{ "fields": {} }"""

        val result = mapper.readValue<Wrapper<ScalarFields>>(json)

        assertThat(result.fields.title).isNull()
        assertThat(result.fields.year).isNull()
    }

    @Test
    fun `handles single-element array on collection property`() {
        val json = """{ "fields": { "tags": ["drama"] } }"""

        val result = mapper.readValue<Wrapper<CollectionFields>>(json)

        assertThat(result.fields.tags).containsExactly("drama")
    }

    @Test
    fun `throws on multi-element array for scalar property`() {
        val json = """{ "fields": { "title": ["First", "Second"] } }"""

        assertThatThrownBy { mapper.readValue<Wrapper<ScalarFields>>(json) }
            .hasCauseInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining("Field 'title' has 2 values but is not a collection type")
    }
}
