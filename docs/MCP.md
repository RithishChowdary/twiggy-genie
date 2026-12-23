# Twiggy Genie MCP Server

The MCP endpoint is `POST /mcp` and uses Streamable HTTP.

## Authentication

Send the existing Twiggy Genie JWT as a bearer token:

```text
Authorization: Bearer <JWT>
```

The endpoint is protected by the application's existing Spring Security JWT filter and `JwtDecoder`; it is not permit-all.

A test JWT can be created with:

```powershell
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/eval/token" `
  -Method Post -ContentType "application/json" `
  -Body '{"diet":"veg","allergens":[],"city":"Bengaluru","budget":500}'
$response.token
```

## Tools

All tools derive their user identity from the verified JWT.

| Tool | Parameters | Output |
|---|---|---|
| `search_restaurants` | optional `city`, `cuisine`, `maxDishPrice`, `minRating`, `maxDeliveryMinutes`, `minSpiceLevel`, `maxSpiceLevel`, `vegOnly` | orderable restaurants and compatible dish summaries |
| `get_menu` | required `restaurantId` | restaurant/menu details and per-dish compatibility |
| `add_to_cart` | required `dishId`, `quantity` | updated cart |
| `view_cart` | none | active cart |
| `preview_order` | none | confirmation preview; no order is placed |
| `place_order` | required `confirmationId`; optional `highValueAcknowledgement` | placed order |
| `track_order` | required `orderId` | owned order |
| `cancel_order` | required `orderId` | updated owned order |

Numeric parameters use JSON numbers. Optional booleans default to `null/false` where appropriate.

## MCP Inspector / Claude Desktop

Configure a Streamable HTTP MCP server with URL `http://localhost:8080/mcp`. If the client supports custom headers, configure `Authorization: Bearer <JWT>`. Initialize the connection, then use `tools/list`; the server must list exactly the eight tool names above.

The Claude Desktop transport must be Streamable HTTP and cannot use the JWT if the client does not send custom HTTP headers. Use a client or bridge that supports bearer headers.
