package org.vaadin.stefan.fullcalendar;

import com.vaadin.flow.dom.JsFunction;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.node.POJONode;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts JSON that may hold snippet callbacks for Java serialization. Java serialization writes a {@link JsonNode}
 * as JSON text, which loses a {@link JsFunction} inside. So objects and arrays become Java collections, in which the
 * function stays a Java object. Any other value stays the node it is.
 */
final class SerializableJson {

    private SerializableJson() {
    }

    static Serializable toSerializable(JsonNode json) {
        if (json instanceof ObjectNode object) {
            LinkedHashMap<String, Serializable> map = new LinkedHashMap<>();
            object.properties().forEach(property -> map.put(property.getKey(), toSerializable(property.getValue())));
            return map;
        }
        if (json instanceof ArrayNode array) {
            ArrayList<Serializable> list = new ArrayList<>();
            array.forEach(item -> list.add(toSerializable(item)));
            return list;
        }
        if (json instanceof POJONode pojo && pojo.getPojo() instanceof JsFunction function) {
            return function;
        }
        return (Serializable) json; // every node of Jackson is a BaseJsonNode, which is Serializable
    }

    static JsonNode fromSerializable(Object value) {
        if (value instanceof Map<?, ?> map) {
            ObjectNode object = JsonFactory.createObject();
            map.forEach((key, item) -> object.set((String) key, fromSerializable(item)));
            return object;
        }
        if (value instanceof List<?> list) {
            ArrayNode array = JsonFactory.createArray();
            list.forEach(item -> array.add(fromSerializable(item)));
            return array;
        }
        if (value instanceof JsFunction function) {
            return JsonFactory.createObject().pojoNode(function);
        }
        return (JsonNode) value;
    }
}
