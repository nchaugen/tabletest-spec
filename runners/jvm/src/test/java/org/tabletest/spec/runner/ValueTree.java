package org.tabletest.spec.runner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Converts a value captured by the JVM parser into the value tree of the fixture format:
 * a string, null, or a tagged list, set, or map.
 */
final class ValueTree {
    private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

    private ValueTree() {
    }

    /** The value tree of one parsed value. */
    static JsonNode of(Object value) {
        return switch (value) {
            case null -> JSON.nullNode();
            case String text -> JSON.textNode(text);
            case List<?> list -> tagged("list", elements(list));
            case Set<?> set -> tagged("set", elements(set));
            case Map<?, ?> map -> tagged("map", pairs(map));
            default -> throw new IllegalArgumentException(
                "The parser captured a value of an unknown type: " + value.getClass().getName());
        };
    }

    /** The value trees of several parsed values, in order. */
    static ArrayNode ofAll(Collection<?> values) {
        return elements(values);
    }

    private static ObjectNode tagged(String tag, ArrayNode content) {
        ObjectNode node = JSON.objectNode();
        node.set(tag, content);
        return node;
    }

    private static ArrayNode elements(Collection<?> values) {
        return values.stream()
            .map(ValueTree::of)
            .collect(JSON::arrayNode, ArrayNode::add, ArrayNode::addAll);
    }

    private static ArrayNode pairs(Map<?, ?> map) {
        return map.entrySet().stream()
            .map(entry -> JSON.arrayNode().add(of(entry.getKey())).add(of(entry.getValue())))
            .collect(JSON::arrayNode, ArrayNode::add, ArrayNode::addAll);
    }
}
