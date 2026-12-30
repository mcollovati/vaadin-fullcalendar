package org.vaadin.stefan.fullcalendar;

import com.vaadin.flow.dom.JsFunction;
import com.vaadin.flow.js.JsDefinition;
import com.vaadin.flow.js.JsExpression;
import com.vaadin.flow.js.JsSnippets;
import org.junit.jupiter.api.Test;
import org.vaadin.stefan.fullcalendar.option.JsCallback;
import tools.jackson.databind.node.ObjectNode;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class SerializableJsonTest {

    @JsDefinition
    public interface Snippets extends JsSnippets {
        @JsExpression("return function() { return $0; };")
        JsFunction value(String value);
    }

    @Test
    void roundTrip_keepsSnippetsAtEveryLevel() throws Exception {
        Snippets snippets = JsSnippets.of(Snippets.class);
        ObjectNode json = JsonFactory.createObject();
        json.set("top", JsCallback.of(snippets.value("a")).toMarkerJson());
        json.putArray("list").add(1).add(JsCallback.of(snippets.value("b")).toMarkerJson());
        json.putObject("nested").set("deep", JsCallback.of(snippets.value("c")).toMarkerJson());
        json.put("text", "x").put("number", 1.5).put("flag", true).putNull("nothing");
        json.putObject("empty");

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(SerializableJson.toSerializable(json));
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            assertEquals(json, SerializableJson.fromSerializable(in.readObject()));
        }
    }
}
