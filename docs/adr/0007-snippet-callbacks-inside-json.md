# Snippet callbacks are sent inside the JSON

Supersedes ADR 0006.

A `JsCallback` can be a snippet, a `JsFunction` that a `@JsDefinition` interface extending `JsSnippets` declares (#479). Our callbacks sit inside JSON: in the options, in entry sources, resources, resource columns and draggables. Since Flow 25.5 (vaadin/flow#28087), Flow turns a declared snippet anywhere in the argument of a client call into a function. So the add-on no longer takes the functions out of the JSON and puts them back on the client:

- The marker keeps the `JsFunction` in the JSON, as a POJO node: `{"__jsSnippet": <JsFunction>}`. It is sent as it is, with a plain `callJsFunction`.
- An element property still cannot hold a function. So the initial options are no longer the element property `initialOptions`. The first option sync registers an initializer with `Element.addJsInitializer`, declared on `FullCalendarJs`, which passes the options to `createCalendar` on the client.
- Flow runs an initializer before the other calls of a new client element, also before calls made before the attach. So the add-on no longer holds client calls back until the initial options are sent.
- Flow would run the same initializer again on a new client element, with the options it was registered with. So the calendar removes it when the client element is gone, and the next sync registers a new one with the current options.

`FullCalendar` keeps its custom Java serialization. Java serialization writes a `JsonNode` as JSON text, which loses the functions inside, so `SerializableJson` writes the JSON options as Java collections. A new field that holds such JSON has to be added there (`SerializationTest`).

## Consequences

- The add-on needs Vaadin 25.5.
- The element property `initialOptions` is gone. A test of an application that read it has to read the options from `options()`.
- Flow refuses an undeclared function, one of `JsFunction.of("...")`, inside JSON. `JsCallback.of(JsFunction)` turns it into a string callback, and throws an `IllegalArgumentException` if it has captured values, which a string cannot hold.

## Considered Options

- Keep the element property and create the calendar from it when the options hold no snippet: two ways to create the calendar, and the client needs a flag to tell them apart.
- Register the initializer once, with a JSON object that each sync updates: it relies on Flow reading the captured object only when it sends the call, and Java serialization breaks the link between the two.
