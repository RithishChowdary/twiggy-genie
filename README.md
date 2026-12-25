# Twiggy Genie — AI-Powered Food Ordering Platform

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring_AI-2.1.1-6DB33F?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-ai)
[![React](https://img.shields.io/badge/React-18-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)](https://vite.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-v4-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)](https://tailwindcss.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![MCP](https://img.shields.io/badge/Model_Context_Protocol-MCP-5B5BD6?style=for-the-badge)](https://modelcontextprotocol.io/)
[![JWT](https://img.shields.io/badge/JWT-Authentication-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)](https://jwt.io/)

**Twiggy Genie** is a full-stack AI-powered food ordering platform that combines a modern React and TypeScript frontend with a Spring Boot backend, MySQL database, Google Gemini AI, and the Model Context Protocol (MCP). It enables users to discover restaurants, explore menus, manage shopping carts, and place orders through both a conventional web application and conversational AI.

The platform integrates AI-assisted food discovery with dietary preference and allergen awareness, authenticated MCP tools, transparent order previews, and explicit order confirmation to create a more controlled conversational food-ordering experience.

> [!IMPORTANT]
> **Order Safety & User Confirmation:** AI-assisted ordering does not bypass the order confirmation workflow. Users must review the order preview and explicitly confirm before an order is placed. Additional acknowledgment is required for orders exceeding INR 2,000.

---

## 🔗 Project Links

<p align="center">
  <a href="https://twiggy-genie-1-2t5y.onrender.com"><b>🚀 Live Application</b></a> |
  <a href="https://twiggy-genie-1b29.onrender.com/swagger-ui/index.html"><b>📄 Swagger API Docs</b></a> |
  <a href="https://github.com/RithishChowdary/twiggy-genie"><b>💻 GitHub Repository</b></a>
</p>

---

## Key Features

| Feature | Implemented | Notes |
|---------|-------------|-------|
| User registration and login | ✅ | JWT authentication with Spring Security |
| JWT authentication | ✅ | HS256 algorithm, 1-hour expiry |
| Restaurant discovery | ✅ | Cuisine-based and city-based filtering |
| Cuisine-based browsing | ✅ | 8 cuisines: South Indian, North Indian, Biryani, Chinese, Street Food, Healthy, Seafood, Desserts |
| Restaurant menus | ✅ | Full menu with dietary compatibility |
| Dish search and filtering | ✅ | By spice level, price, veg/non-veg |
| Dietary preferences and allergen awareness | ✅ | VEG, NONVEG, JAIN, EGGETARIAN; allergen filtering per user profile |
| Shopping cart management | ✅ | Multi-restaurant cart, item quantity control |
| Order preview and confirmation | ✅ | Explicit user confirmation required before placement |
| Order placement | ✅ | With high-value acknowledgement for orders > INR 2,000 |
| Order history and tracking | ✅ | Full order status lifecycle |
| Order cancellation | ✅ | Cancelled orders in PLACED, ACCEPTED, PREPARING states |
| AI-powered conversational ordering | ✅ | Genie assistant with MCP tool integration |
| MCP tool integration | ✅ | 8 registered tools with Streamable HTTP transport |
| Responsive interface | ✅ | Mobile-first design with Tailwind CSS |
| Theme preferences | ✅ | Light/dark mode persistence |

---

## Technology Stack

### Frontend
- **React 19** with TypeScript
- **Vite 8.4.5** for development and building
- **Tailwind CSS 4.3.5** for styling
- **Lucide React** for icons
- **React Router DOM 7** for navigation
- **Axios** for API client

### Backend
- **Java 21** with Spring Boot 3.2+
- **Spring Boot Starter**: Web MVC, Security, Data JPA, Actuator
- **Spring AI 2.1.1**: Google Genai and MCP starter
- **Maven** for build management
- **Nimbus JOSE JWT 10.5** for token handling
- **MySQL Connector J** for database

### Database
- **MySQL 8.0** with Hibernate JPA
- Schema migrations managed via SQL files

### AI and Integrations
- **Google Gemini** (gemini-3.5-flash-lite) for AI chat
- **Spring AI** for MCP integration
- **Model Context Protocol (MCP)** with Streamable HTTP

### Deployment and Tooling
- **Render** for production deployment
- **Aiven** for MySQL database hosting
- **Docker** for containerized deployment
- **Git/GitHub** for version control

---

## System Architecture

### High-Level System Architecture

```mermaid
flowchart TD
    subgraph Frontend [React Frontend]
        A[Browser] -->|HTTP/HTTPS| B[Vite Dev Server / Nginx]
        B -->|API Calls| C[Spring Boot Backend]
    end

    subgraph Backend [Spring Boot Backend]
        C -->|JPA/Hibernate| D[MySQL Database]
        C -->|Spring Security| E[JWT Authentication]
        C -->|ChatClient| F[Google Gemini AI]
        C -->|MCP Client| G[MCP Server]
    end

    style Frontend fill:#e3f2fd,stroke:#1976d2,stroke-width:2px
    style Backend fill:#e8f5e9,stroke:#388e3c,stroke-width:2px
    style Database fill:#fff3e0,stroke:#fb8c00,stroke-width:2px
```

### Standard Food Ordering Flow

```mermaid
flowchart TD
    User[User] -->|Register/Login| Auth[Auth Controller]
    Auth -->|JWT Token| User[Authenticated User]
    User -->|Browse Restaurants| RestaurantSvc[RestaurantCommerceService]
    RestaurantSvc -->|Search/Filter| DB[MySQL]
    DB -->|Restaurant List| RestaurantSvc
    RestaurantSvc -->|Show Menu| User
    User -->|Add to Cart| CartSvc[CartService]
    CartSvc -->|Validate Diet/Allergen| User
    User -->|Preview Order| OrderSvc[OrderService]
    OrderSvc -->|Generate Confirmation| Confirm[OrderConfirmation]
    User -->|Confirm Preview| User
    User -->|Place Order| OrderSvc
    OrderSvc -->|Create FoodOrder| DB
    DB -->|Order Tracked| User
```

### AI/MCP Interaction Flow

```mermaid
flowchart TD
    Subscriber[User Message] -->|POST /api/genie/chat| GenieController
    GenieController -->|GenieService| ChatClient[Google Gemini]
    ChatClient -->|MCP Tool Call| MCP[Streamable HTTP MCP Client]
    MCP -->|Tool Execution| Backend[Spring Boot]
    Backend -->|Tool Result| MCP
    MCP -->|Tool Output| ChatClient
    ChatClient -->|Natural Language Reply| GenieService
    GenieService -->|Chat Response| GenieController
    GenieService -->|Tool Calls List| Frontend
```

---

## Application Workflow

### User Journey

1. **Register or log in**
   - New users register with email, password, city, diet preference, allergens, and default budget
   - Existing users log in with email and password
   - JWT token is issued upon successful authentication

2. **Discover restaurants**
   - User selects city (default from profile or manual selection)
   - User can filter by cuisine, rating, price band, max dish price, and veg-only option
   - Restaurants shown with images, ratings, and estimated delivery times

3. **Browse cuisine categories**
   - 8 cuisine categories available: South Indian, North Indian, Biryani, Chinese, Street Food, Healthy, Seafood, Desserts
   - Category cards with real restaurant photography

4. **Explore restaurant menus**
   - Click on a restaurant to view its full menu
   - Menu includes dish names, prices, spice levels, preparation time, and dietary compatibility
   - Allergens are filtered based on user profile

5. **Select dishes**
   - User adds dishes to cart
   - Cart validates that all items are from the same restaurant and compatible with dietary restrictions
   - Incompatible dishes are rejected with explanation

6. **Add items to cart**
   - Items added with specified quantity
   - Cart revision incremented for change tracking
   - Cart total updated automatically

7. **Preview order**
   - Genie generates order preview with confirmation code
   - Preview shows items, restaurant name, total amount in INR, and expiration (5 minutes)
   - Orders above INR 2,000 flagged for additional confirmation

8. **Confirm and place order**
   - User explicitly confirms the preview
   - For orders > INR 2,000, high-value acknowledgement required
   - Order placed with status "PLACED"
   - Confirmation code consumed, cart cleared

9. **View order history and tracking**
   - Users can view all their orders with status tracking
   - Order status lifecycle: PLACED → ACCEPTED → PREPARING → OUT_FOR_DELIVERY → DELIVERED
   - Orders can be cancelled in PLACED, ACCEPTED, or PREPARING states

### AI-Assisted Ordering Journey

1. User initiates chat with Genie assistant
2. Genie analyzes message and determines needed MCP tools
3. Genie calls MCP tools (search_restaurants, get_menu, add_to_cart, preview_order, place_order, track_order, cancel_order)
4. Tool results are fed back to Gemini for natural language response
5. Conversation history maintained per user and conversation ID
6. Explicit user confirmation required before order placement
7. High-value orders (> INR 2,000) require additional acknowledgment

---

## MCP Integration

### MCP Server Implementation

The Twiggy Genie MCP server is implemented using **Spring AI's `spring-ai-starter-mcp-server-webmvc`** dependency. The server uses **Streamable HTTP** transport on endpoint `/mcp` and is protected by the application's existing Spring Security JWT filter.

### Transport Mechanism

- **Protocol**: Streamable HTTP
- **Endpoint**: `http://localhost:8080/mcp`
- **Authentication**: Bearer JWT token forwarded on every outbound MCP request
- **Implementation Type**: SYNC (type configured in application.yaml)

### Available Tools (8 total)

| Tool Name | Description | Parameters |
|-----------|-------------|------------|
| `search_restaurants` | Search orderable restaurants and compatible dishes | city (optional), cuisine (optional), maxDishPrice (optional), minRating (optional), maxDeliveryMinutes (optional), minSpiceLevel (optional), maxSpiceLevel (optional), vegOnly (optional) |
| `get_menu` | Get a restaurant menu and authenticated dietary compatibility | restaurantId (required) |
| `add_to_cart` | Add a compatible dish to the authenticated user's cart | dishId (required), quantity (required, positive) |
| `view_cart` | View the authenticated user's active cart | none |
| `preview_order` | Create an order confirmation preview without placing an order | none |
| `place_order` | Place an order using a valid owned confirmation | confirmationId (required), highValueAcknowledgement (optional, boolean) |
| `track_order` | Track an order owned by the authenticated user | orderId (required) |
| `cancel_order` | Cancel an owned order while it is in an allowed state | orderId (required) |

### Tool Invocation Workflow

1. User sends a message to `POST /api/genie/chat` with conversationId and message text
2. GenieService creates a Streamable HTTP MCP client connected to `http://localhost:8080/mcp`
3. The verified JWT is added as an `Authorization: Bearer <token>` header to every MCP request
4. MCP client initializes and discovers available tools
5. Gemini ChatClient registers all 8 discovered tool callbacks
6. Gemini determines which tools to call based on the user message
7. Tool callbacks are executed with diagnostic logging
8. Results are fed back to Gemini for natural language response generation
9. MCP client is closed gracefully after the chat loop completes

### Authentication Propagation

- The authenticated user's JWT is extracted from the HTTP request
- The JWT is forwarded to the MCP server on every outbound request
- The MCP server's tools derive their user identity from the verified JWT
- Each chat request creates its own Streamable HTTP MCP client (no shared application-scoped session)

### Order Confirmation Protection

- Genie calls `preview_order` before placing any order
- Preview presents cart items, restaurant name, total amount, and expiration (5 minutes)
- User must explicitly confirm before `place_order` is called
- Orders above INR 2,000 require `highValueAcknowledgement=true` parameter
- Confirmation is tracked via `OrderConfirmation` entity with consumed/expiry checks

---

## API Documentation

### Live API Documentation

- **Swagger UI**: https://twiggy-genie-1b29.onrender.com/swagger-ui/index.html
- **Live Application**: https://twiggy-genie-1-2t5y.onrender.com

### API Endpoint Groups

#### Authentication Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/auth/register` | POST | Register new user |
| `/api/auth/login` | POST | Login existing user |
| `/api/auth/me` | GET | Get current user profile |
| `/api/eval/token` | POST | Generate evaluation token |

#### Restaurant Discovery Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/restaurants` | GET | Search restaurants with filters |
| `/api/restaurants/{id}/menu` | GET | Get restaurant menu |

#### Menu Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/genie/chat` | POST | AI-powered conversational ordering |

#### Cart Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/cart` | GET | View active cart |
| `/api/cart/items` | POST | Add item to cart |
| `/api/cart/items/{id}` | PATCH | Update cart item quantity |
| `/api/cart/items/{id}` | DELETE | Remove item from cart |
| `/api/cart/clear` | DELETE | Clear cart |

#### Order Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/orders/preview` | POST | Get order preview/confirmation |
| `/api/orders/place` | POST | Place order (requires confirmation) |
| `/api/orders` | GET | List user's orders |
| `/api/orders/{id}` | GET | Get specific order |
| `/api/orders/{id}/cancel` | POST | Cancel order |

#### AI Chat Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/genie/chat` | POST | Chat with AI assistant using MCP tools |

#### MCP Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/mcp` | POST/GET | MCP server tools (Streamable HTTP) |

---

## Database Design

### Main Entities

| Entity | Tables | Primary Key | Description |
|--------|--------|-------------|-------------|
| `AppUser` | `app_users` | `id` (BIGINT, AUTO_INCREMENT) | User account with email, password, active status |
| `UserProfile` | `user_profiles` | `id` (BIGINT, AUTO_INCREMENT) | User profile with city, diet, allergens, budget |
| `UserProfileAllergen` | `user_profile_allergens` | `id` (BIGINT, AUTO_INCREMENT) | Many-to-many link between profiles and allergens |
| `Restaurant` | `restaurants` | `id` (VARCHAR, R001-R120) | Restaurant info: name, city, cuisine, rating, open status |
| `Dish` | `dishes` | `id` (VARCHAR, D0001-D3000) | Dish details: name, type, price, spice level, allergens |
| `FoodOrder` | `food_orders` | `id` (BIGINT, AUTO_INCREMENT) | Placed orders with status and totals |
| `OrderItem` | `order_items` | `id` (BIGINT, AUTO_INCREMENT) | Individual items within orders |
| `OrderConfirmation` | `order_confirmations` | `id` (BIGINT, AUTO_INCREMENT) | Order confirmations with expiry and consumption tracking |

### Entity Relationships

```mermaid
erDiagram
    APP_USER ||--o{ USER_PROFILE : "has one"
    USER_PROFILE ||--o{ USER_PROFILE_ALLERGEN : "has many"
    USER_PROFILE ||--o{ FOOD_ORDER : "placed by"
    RESTAURANT ||--o{ DISH : "has many"
    USER_PROFILE ||--o{ CART : " owns"
    CART ||--o{ ORDER_ITEM : "contains"
    FOOD_ORDER ||--o{ ORDER_ITEM : "contains items"
    ORDER_CONFIRMATION }o--|| FOOD_ORDER : "links to"
```

### Important Database Constraints

- **`uk_user_profile_allergen`**: Unique constraint on (user_profile_id, allergen) in `user_profile_allergens` table
- **`idx_user_profile_allergen_profile`**: Index on `user_profile_id` for efficient allergen lookups
- **FK cascade**: `user_profile_allergens.user_profile_id` references `user_profiles.id` with ON DELETE CASCADE
- **InnoDB engine**: All tables use InnoDB storage engine
- **JWT secret**: Must be at least 32 bytes when decoded to UTF-8
- **Order status**: Validated against allowed states for cancellation

---

## Project Structure

```
twiggy-genie-main/
├── .mvn/                  # Maven wrapper configuration
├── Dockerfile             # Backend Docker configuration
├── dataset/               # Seed data (JSON files for restaurants and dishes)
│   └── twiggy_genie_v1/
│       ├── restaurants.json  # 120 restaurants
│       ├── dishes.json       # 3,000 dishes
│       └── intents.json      # 40 sample user requests
├── docs/                  # Project documentation
│   ├── GENIE.md          # Gemini agent documentation
│   └── MCP.md            # MCP server documentation
├── evaluation/            # Test evaluation files
├── mvnw                 # Maven wrapper (Unix)
├── mvnw.cmd             # Maven wrapper (Windows)
├── pom.xml              # Maven project configuration
├── schema-migrations/     # Database migration SQL files
│   ├── 20261223_order_confirmations_nullable_food_order.sql
│   └── 20261224_user_profile_allergens_primary_key.sql
├── schema-migrations/tests/ # Migration test files
├── src/
│   ├── main/
│   │   ├── java/com/twiggy/genie/
│   │   │   ├── auth/           # Authentication (AuthController, AuthService, JwtService, SecurityConfig)
│   │   │   ├── cart/           # Cart service and entities
│   │   │   ├── dish/           # Dish entities and repository
│   │   │   ├── genie/          # AI chat and MCP integration
│   │   │   ├── mcp/            # MCP tools (CommerceTools)
│   │   │   ├── order/          # Order service, entities, and repositories
│   │   │   ├── restaurant/     # Restaurant service, DTOs, and entities
│   │   │   ├── schema-migration/ # Migration utilities
│   │   │   └── user/           # User entity, repository, and authentication
│   │   ├── resources/
│   │   │   ├── application.yaml    # Main Spring config
│   │   │   ├── application-seed.yaml # Seed data
│   │   │   └── data/           # JSON data files
│   │   └── frontend/           # React frontend
│   │       ├── package.json    # Frontend dependencies
│   │       ├── vite.config.ts  # Vite configuration with API proxy
│   │       ├── src/
│   │       │   ├── api/        # API client (services, types, client)
│   │       │   ├── components/ # UI components
│   │       │   ├── context/    # Auth, Cart, Theme contexts
│   │       │   ├── pages/      # Page components
│   │       │   ├── lib/        # Constants and utilities
│   │       │   ├── index.html    # HTML entry point
│   │       │   └── main.tsx    # React entry point
│   │       └── Dockerfile      # Frontend Docker configuration
│   └── test/              # JUnit test classes
│       ├── auth/           # Auth integration and JWT tests
│       ├── cart/           # Cart service tests
│       ├── dataset/        # Dataset import and seed tests
│       ├── genie/          # Genie memory and MCP tests
│       ├── order/          # Order confirmation and status tests
│       ├── restaurant/     # Restaurant service and commerce tests
│       └── user/           # User profile and allergen tests
└── outputs/               # This README and project outputs
```

---

## Installation and Local Setup

### Prerequisites

| Requirement | Version |
|-------------|---------|
| Java | JDK 21 (or Oracle Temurin 21) |
| Maven | 3.9+ (or use `mvnw` wrapper) |
| Node.js | 22+ (for frontend) |
| MySQL | 8.0+ |

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/RithishChowdary/twiggy-genie.git
   cd twiggy-genie
   ```

2. **Configure environment variables**
   Create a `.env` file in the project root:
   ```env
   DB_URL=jdbc:mysql://localhost:3306/twiggy_genie?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false
   DB_USERNAME=twiggy
   DB_PASSWORD=your_mysql_password
   JWT_SECRET=your_32_byte_jwt_secret_minimum
   GOOGLE_API_KEY=your_google_api_key_for_gemini
   ```

3. **Configure the database**
   - Create a MySQL database named `twiggy_genie`
   - The application will auto-create tables on first run (Hibernate ddl-auto: validate)
   - Run schema migrations if needed:
     ```bash
     ./mvnw spring-boot:run -Dspring.datasource.url=jdbc:mysql://localhost:3306/twiggy_genie
     ```

4. **Start Spring Boot**
   ```bash
   ./mvnw spring-boot:run
   ```
   - Backend will be available at `http://localhost:8080`
   - Swagger UI at `http://localhost:8080/swagger-ui/index.html`

### Frontend Setup

1. **Install npm dependencies**
   ```bash
   cd frontend
   npm install
   ```

2. **Configure API base URL**
   The Vite development server proxies `/api` to `http://localhost:8080` by default.
   You can override with:
   ```bash
   VITE_API_BASE_URL=http://localhost:8080 npm run dev
   ```

3. **Start Vite development server**
   ```bash
   npm run dev
   ```
   - Frontend will be available at `http://localhost:5173`

### Full Stack Setup

Run both backend and frontend:
```bash
# Terminal 1 - Backend
./mvnw spring-boot:run

# Terminal 2 - Frontend
cd frontend
npm run dev
```

---

## Environment Variables

| Variable | Purpose | Required |
|----------|---------|----------|
| `DB_URL` | MySQL database connection URL | Yes |
| `DB_USERNAME` | MySQL username | Yes |
| `DB_PASSWORD` | MySQL password | Yes |
| `JWT_SECRET` | HMAC-SHA256 JWT secret (min 32 bytes) | Yes |
| `GOOGLE_API_KEY` | Google API key for Gemini AI | Yes |
| `MYSQL_ROOT_PASSWORD` | MySQL root password (Docker only) | No |

**Safe example placeholders:**

```env
# Never commit actual secrets to version control
DB_URL=jdbc:mysql://localhost:3306/twiggy_genie?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false
DB_USERNAME=twiggy
DB_PASSWORD=**********
JWT_SECRET=this-is-a-32-byte-secret-key-minimum-length
GOOGLE_API_KEY=**********
```

**Important notes:**
- Secrets must be configured locally or in deployment environment settings
- The JWT secret must be at least 32 bytes when decoded to UTF-8
- Google API key is read from `spring.ai.google.genai.api-key` and never logged or stored in source
- Production deployment should use managed secrets (Render, Aiven, or cloud secret managers)

---

## Testing

### Backend Tests

Run all backend tests:
```bash
./mvnw clean test
```

Test categories:
- **Auth tests**: `AuthIntegrationTest`, `JwtServiceTest`
- **Cart tests**: `CartServiceTest`
- **Dataset tests**: `DatasetImportTest`, `DatasetSeedDtoTest`, `DatasetSeederProfileTest`
- **Genie tests**: `GenieMemoryTest`, `RemoteMcpToolCallbackTest`, `McpSecurityIntegrationTest`
- **Order tests**: `OrderConfirmationPreviewTest`, `OrderStatusSimulatorTest`
- **Restaurant tests**: `DeliveryEtaServiceTest`, `RestaurantCommerceServiceTest`
- **User profile tests**: `UserProfileAllergenPersistenceTest`

### Frontend Tests

Run frontend linting:
```bash
cd frontend
npm run lint
```

Build the frontend:
```bash
cd frontend
npm run build
```

### Test Configuration

- Tests use `twiggy_genie_test` database
- Gemini chat is set to `none` mode for unit tests
- Unit tests mock `ChatModel` and must not make real Gemini calls
- Integration tests use actual database connections

---

## Deployment

### Production Deployment Architecture

| Component | Deployment Method |
|-----------|------------------|
| **Frontend** | Static hosting on Render (served from Nginx in Docker) |
| **Backend** | Java Spring Boot on Render (Java runtime) |
| **Database** | MySQL on Aiven (cloud-hosted) |
| **Environment Config** | Render environment variables |
| **Docker** | Multi-stage builds with `Dockerfile` |

### Docker Deployment

```bash
# Build and run with docker-compose
docker-compose up --build
```

Services:
- **mysql**: MySQL 8.0 container with `twiggy_genie` database
- **backend**: Spring Boot application on port 8080
- **frontend**: Nginx serving React app on port 5173

### Production API Connection

- Frontend proxies `/api` requests to backend during development
- Production uses direct API calls to the deployed backend URL
- CORS configured for `https://twiggy-genie-1-2t5y.onrender.com`

### Swagger URL (Production)

- https://twiggy-genie-1b29.onrender.com/swagger-ui/index.html

---

## Security Considerations

### Implemented Security Features

| Security Area | Implementation |
|---------------|----------------|
| **Password handling** | BCrypt password encoder with automatic salting |
| **JWT authentication** | HS256 algorithm with 1-hour token expiry |
| **Authorization rules** | Spring Security regex-based request matching |
| **User-specific resource access** | All orders/confirmations filtered by authenticated user email |
| **Order confirmation safeguards** | Explicit user confirmation before placement; high-value acknowledgement for > INR 2,000 |
| **Database constraints** | Unique constraints on user emails and allergen profiles; FK cascades with CASCADE delete |
| **CORS configuration** | Allowed origins limited to `https://twiggy-genie-1-2t5y.onrender.com`; credentials enabled |
| **JWT decoder validation** | Secret must be at least 32 bytes; invalid secrets throw initialization error |

### CORS Configuration

- Allowed origins: `https://twiggy-genie-1-2t5y.onrender.com`
- Allowed methods: GET, POST, PUT, PATCH, DELETE, OPTIONS
- Allowed headers: Authorization, Content-Type, Accept
- Exposed headers: Authorization
- Credentials: true (supports cookie-based auth where needed)
- Max age: 3600 seconds (1 hour)

### Known Security Limitations

- JWT tokens have 1-hour expiry (configurable via `jwt.secret` and token generation)
- Stateless session management (no server-side session storage)
- CORS restricted to single production origin (development uses wildcard via Vite proxy)

---

## Known Limitations and Future Improvements

### Current Limitations

1. **No real-time delivery tracking** - Order status simulation via `OrderStatusSimulator`; actual GPS tracking not implemented
2. **Limited city support** - Only 6 cities supported (Bengaluru, Mumbai, Delhi, Hyderabad, Chennai, Pune)
3. **MCP client per chat request** - No application-scoped shared MCP session; each conversation creates its own client
4. **In-memory conversation history** - Resets on application restart; not persisted across sessions
5. **No offline mode** - Application requires backend connectivity for all operations
6. **Fixed delivery ETA calculation** - Uses city-center coordinates; precise location-based ETA not implemented

### Potential Improvements

1. **Persistent conversation history** - Store chat history in database or Redis for cross-session continuity
2. **Additional cuisine types** - Expand beyond the 8 current categories
3. **Real delivery ETA** - Integrate with mapping APIs for precise location-based estimates
4. **Wallet/payment integration** - Add payment processing for completed orders
5. **Restaurant owner dashboard** - Allow restaurants to manage menus and view orders
6. **Multi-language support** - Add regional language support for broader accessibility

### Future Roadmap

- **Q1**: Add payment integration with Razorpay/Stripe
- **Q2**: Implement real GPS-based delivery tracking
- **Q3**: Expand to 20+ cities with localized cuisine
- **Q4**: Add restaurant owner portal and analytics dashboard

---

## Author and Project Information

**Project**: Twiggy Genie  
**Description**: AI-powered food ordering platform with MCP integration  
**Repository**: https://github.com/RithishChowdary/twiggy-genie  
**Live Application**: https://twiggy-genie-1-2t5y.onrender.com  
**Live Swagger UI**: https://twiggy-genie-1b29.onrender.com/swagger-ui/index.html  

This project was built as a full-stack demonstration of AI-powered conversational ordering with proper authentication, dietary awareness, and order confirmation safeguards. The architecture combines traditional Spring Boot backend practices with modern AI integration via the Model Context Protocol
