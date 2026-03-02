package com.example.movies.model

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.BeanProperty
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JavaType
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.deser.ContextualDeserializer
import com.fasterxml.jackson.databind.node.ObjectNode

class FieldsUnwrappingDeserializer(
    private val targetType: JavaType? = null,
    private val collectionProps: Set<String> = emptySet()
) : JsonDeserializer<Any>(), ContextualDeserializer {

    override fun createContextual(ctx: DeserializationContext, property: BeanProperty?): JsonDeserializer<*> {
        val type = property?.type ?: ctx.contextualType
        val beanDesc = ctx.config.introspect(type)
        val collProps = beanDesc.findProperties()
            .filter { it.primaryType.isCollectionLikeType }
            .map { it.name }
            .toSet()
        return FieldsUnwrappingDeserializer(type, collProps)
    }

    override fun deserialize(p: JsonParser, ctx: DeserializationContext): Any {
        val type = checkNotNull(targetType) {
            "FieldsUnwrappingDeserializer must be resolved via createContextual before deserialize"
        }

        val node = p.codec.readTree<ObjectNode>(p)
        val flat = ctx.nodeFactory.objectNode()
        node.properties().forEach { (k, v) ->
            if (k in collectionProps) {
                flat.set<JsonNode>(k, v)
            } else {
                flat.set<JsonNode>(k, if (v.isArray && v.size() > 0) v[0] else v)
            }
        }

        return ctx.readTreeAsValue(flat, type)
    }
}
