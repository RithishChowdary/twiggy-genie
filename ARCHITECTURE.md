# Twiggy Genie Architecture

## Runtime components

- React/Vite frontend for authenticated discovery, menus, cart, orders and Genie chat.
- Spring Boot REST backend for authentication, commerce and order operations.
- MySQL persistence through Spring Data JPA.
- Spring Security OAuth2 resource server with JWT.
- Spring AI Gemini ChatModel.
- Spring AI MCP server exposing exactly eight commerce tools over Streamable HTTP.
- Per-Genie-request MCP client with verified bearer-token forwarding.

## MCP tools

`search_restaurants`, `get_menu`, `add_to_cart`, `view_cart`, `preview_order`, `place_order`,
`track_order`, and `cancel_order`.

The MCP server delegates to existing commerce/order/cart services. Genie must not bypass remote MCP
for commerce operations.

## Order confirmation

Previews are bound to the authenticated user, cart, revision and recalculated amount and expire after
five minutes. Placement consumes confirmations transactionally and locks confirmation/cart records.
Values above INR 2,000 require explicit acknowledgement.

## Data safety

Development and test data sources are separate. Automated tests use `twiggy_genie_test`.
Dataset import code is not a test cleanup mechanism.

## Deployment

Deploy the backend and frontend separately or behind one origin/reverse proxy. Configure HTTPS,
database credentials, JWT secret and Gemini key through platform environment variables.
Run schema migrations explicitly before application startup against the target database.
Confirm `/actuator/health`, `/mcp`, `/api/auth/*`, frontend static assets and CORS/origin routing.

The repository's Compose stack includes MySQL, backend and nginx frontend services. Compose uses
`mysql:3306` for the backend datasource and a named volume for MySQL persistence. Docker execution
requires Docker Desktop/Linux engine availability and populated environment variables; cloud
deployment still requires a selected platform, registry and credentials.
