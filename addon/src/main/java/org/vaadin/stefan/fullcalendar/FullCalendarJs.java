package org.vaadin.stefan.fullcalendar;

import com.vaadin.flow.dom.Element;
import com.vaadin.flow.dom.JsFunction;
import com.vaadin.flow.js.JsDefinition;
import com.vaadin.flow.js.JsExpression;
import com.vaadin.flow.js.JsSnippets;
import tools.jackson.databind.node.ObjectNode;

/**
 * The initializer that creates the calendar on the client, see ADR 0007.
 */
@JsDefinition
interface FullCalendarJs extends JsSnippets {

    /**
     * Creates the calendar from the given options, which may hold snippet callbacks. Used with
     * {@link Element#addJsInitializer(JsFunction)}, which runs it on a new client element before any other call.
     */
    @JsExpression("this.createCalendar($0);")
    JsFunction createCalendar(ObjectNode options);
}
