# Twiggy Genie Gemini Agent

Set `GOOGLE_API_KEY` in the process environment before starting the application. The key is read from
`spring.ai.google.genai.api-key`; it is never logged or stored in source.

```powershell
$env:GOOGLE_API_KEY="<key>"
.\mvnw.cmd spring-boot:run
```

## Chat endpoint

`POST /api/genie/chat` requires `Authorization: Bearer <JWT>`.

```json
{
  "conversationId": "client-generated-uuid",
  "message": "Find me vegetarian dosa under 200"
}
```

The response contains `conversationId`, `reply`, and basic tool-call outcomes.

## MCP isolation

Each chat request creates its own Streamable HTTP MCP client for `http://localhost:8080/mcp`, forwards
the verified request JWT on every outbound MCP request, and closes the client after the Gemini tool loop.
No application-scoped MCP session is shared between users.

In-memory conversation history is keyed by authenticated subject and conversation ID, bounded, and resets
on application restart.

## Confirmation flow

Genie calls `preview_order` before placing; it presents the returned cart and total and requires a later
explicit user confirmation before `place_order`. Totals above INR 2,000 require a separate explicit
high-value acknowledgement.

## Tests

Run `.\mvnw.cmd clean test`. Tests use `twiggy_genie_test` and set Gemini chat to `none`; unit tests mock
`ChatModel` and must not make real Gemini calls.
