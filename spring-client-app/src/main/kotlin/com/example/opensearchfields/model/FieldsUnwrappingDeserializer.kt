package com.example.opensearchfields.model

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
        val collProps = ctx.config.introspect(type).findProperties()
            .filter { it.primaryType.isCollectionLikeType }
            .mapTo(mutableSetOf()) { it.name }
        return FieldsUnwrappingDeserializer(type, collProps)
    }

    override fun deserialize(p: JsonParser, ctx: DeserializationContext): Any {
        val type = checkNotNull(targetType) {
            "FieldsUnwrappingDeserializer must be resolved via createContextual before deserialize"
        }

        val node = p.codec.readTree<ObjectNode>(p)
        val flat = ctx.nodeFactory.objectNode()
        node.properties().forEach { (k, v) -> flat.set<JsonNode>(k, v.unwrap(k)) }
        return ctx.readTreeAsValue(flat, type)
    }

    private fun JsonNode.unwrap(key: String): JsonNode {
        if (key in collectionProps || !isArray) return this
        check(size() <= 1) {
            "Field '$key' has ${size()} values but is not a collection type. Declare it as a List?"
        }
        return if (size() == 1) get(0) else this
    }
}
