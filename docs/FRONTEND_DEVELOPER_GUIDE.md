# Frontend Developer Guide – Polymarket Momentum Bot

This document is for frontend developers integrating with the Polymarket Momentum Bot backend. It covers tech stack, dependencies, data schemas, API design, how to run the project, trading logic, and wallet/Polymarket API details.

---

## 1. Purpose of the Project (with Simple Example)

### What It Does

The **Polymarket Momentum Bot** is a backend service that:

1. **Detects momentum** in prediction market prices (e.g. “price is rising/falling with enough persistence”).
2. **Tracks positions** (open/closed) per user and per market.
3. **Monitors open positions** with a trailing stop (auto-close when price hits the stop).
4. **Exposes REST APIs** for signals, positions, and analytics so a frontend (or other client) can show buy/hold/sell context and PnL.

There is **no bank account**. Trading on Polymarket uses a **crypto wallet** (USDC). The backend is currently in **sandbox mode**: it does not place real orders; it uses dummy wallet and stub Polymarket API calls.

### Simple Example Flow

1. **Frontend** calls `GET /api/v1/trading/signals/test-market-signal`.
   - **200** → Backend detected a momentum signal (e.g. UP, price 0.55). Frontend can show “Potential buy” or “Signal: UP”.
   - **204** → No signal. Frontend shows “Hold” or “No signal”.
2. **Frontend** calls `GET /api/v1/trading/positions?userId=1`.
   - **200** → List of active positions (market, side, entry price, size, unrealized PnL). Frontend shows “What you hold”.
3. **Frontend** calls `GET /api/v1/analytics/performance?userId=1`.
   - **200** → `{ realizedPnl, unrealizedPnl, totalPnl }`. Frontend shows portfolio summary.

Selling is handled **inside the backend** when the trailing stop is hit (no “sell” button API). The frontend sees closed positions indirectly (e.g. position no longer in the active list, or status CLOSED if you fetch by ID).

---

## 2. Tech Stack

| Layer | Technology |
|-------|------------|
| **Runtime** | Java 17 |
| **Framework** | Spring Boot 3.2.2 |
| **API** | REST, JSON (Jackson), Spring MVC |
| **Database** | PostgreSQL (Supabase); JPA/Hibernate |
| **Auth** | Spring Security (configurable; local profile can be permissive) |
| **Docs** | OpenAPI 3 (SpringDoc), Swagger UI |
| **Metrics** | Micrometer + Spring Boot Actuator (no Prometheus by default) |
| **Build** | Maven 3.x |

---

## 3. Main Dependencies (Backend)

Relevant for frontend context (what the backend uses to serve APIs and data):

| Dependency | Purpose |
|------------|--------|
| `spring-boot-starter-web` | REST APIs, JSON |
| `spring-boot-starter-data-jpa` | Database access, entities |
| `spring-boot-starter-security` | Security (can be relaxed for local) |
| `spring-boot-starter-actuator` | Health, metrics, info endpoints |
| `postgresql` | Database driver |
| `jackson-datatype-jsr310` | JSON dates (e.g. `Instant`) as ISO-8601 |
| `springdoc-openapi-starter-webmvc-ui` | OpenAPI spec + Swagger UI |
| `micrometer-core` | Metrics (Actuator) |
| `caffeine` | In-memory cache |
| `dotenv-java` | Load `.env` for config |
| `commons-math3` | Stats for momentum (backend-only) |
| `resilience4j-*` | Circuit breaker, rate limit, retry (backend-only) |

Frontend needs only: **HTTP client**, **JSON parsing**, and optionally **OpenAPI client** (from `/v3/api-docs`).

---

## 4. Schemas and Relationships

### Entity Relationship (High Level)

```
users (1) ──────< positions (N)   (one user has many positions)
                      │
                      └──────< orders (N)   (one position has many orders)

users (1) ──────< performance_metrics (N)   (one user has many aggregated metrics)

price_history   (no user; per market_id – global time series)
```

### Tables and Main Fields (for API responses)

- **users**  
  `id`, `auth_user_id`, `email`, `wallet_address`, `max_position_size`, `max_positions`, `active`, `role`, `created_at`, `updated_at`.  
  Not exposed directly by the current APIs; used for positions and analytics by `userId`.

- **positions**  
  `id`, `user_id`, `market_id`, `token_id`, `side` (YES/NO), `entry_price`, `exit_price`, `entry_time`, `exit_time`, `size`, `trailing_stop`, `highest_price`, `lowest_price`, `unrealized_pnl`, `realized_pnl`, `status` (PENDING | ACTIVE | CLOSED | FAILED | REJECTED), `close_reason`, `created_at`, `updated_at`, `version`.  
  Returned by: `GET /api/v1/trading/positions`, `GET /api/v1/trading/positions/{id}`.

- **orders**  
  `id`, `position_id`, `market_id`, `side` (BUY/SELL), `order_type`, `price`, `size`, `external_order_id`, `status`, `created_at`, `updated_at`.  
  Not exposed by current REST APIs; used internally for execution.

- **price_history**  
  `id`, `market_id`, `price`, `timestamp`, `created_at`.  
  Used by backend for momentum; not exposed as a public API.

- **performance_metrics**  
  `id`, `user_id`, `period_start`, `period_end`, `total_pnl`, `trades_count`, `wins_count`, `losses_count`, `win_rate`, `profit_factor`, `max_drawdown`, `created_at`.  
  Returned by: `GET /api/v1/analytics/performance/history`.

### Relationships Summary

- Every **position** has a **user_id** (FK to users) and optionally many **orders** (FK from orders to positions).
- **Performance metrics** are per **user_id** and per time period.
- **Price history** is per **market_id** only (no user).

---

## 5. API Design

### Base URL

- Local: `http://localhost:8080`
- All application APIs are under: `/api/v1/`

### Content Type

- **Request:** `Content-Type: application/json` (for any future POST/PUT).
- **Response:** `Content-Type: application/json` for all JSON endpoints. Dates in ISO-8601 (e.g. `"2024-01-15T12:00:00Z"`).

### Application APIs (for Frontend)

| Method | Path | Query | Purpose |
|--------|------|-------|---------|
| GET | `/api/v1/trading/signals/{marketId}` | – | Momentum signal for one market. 200 = signal; 204 = no signal. |
| GET | `/api/v1/trading/positions` | `userId` (default 1) | List **active** positions for user. 200 = array. |
| GET | `/api/v1/trading/positions/{id}` | – | One position by ID. 200 = body; 404 = not found. |
| GET | `/api/v1/analytics/performance` | `userId` (default 1) | PnL summary. 200 = `{ userId, realizedPnl, unrealizedPnl, totalPnl }`. |
| GET | `/api/v1/analytics/performance/history` | `userId` (default 1) | Aggregated performance per period. 200 = array of metrics. |

### Response Shapes (Typical)

**GET /api/v1/trading/signals/{marketId}** (200)

```json
{
  "marketId": "test-market-signal",
  "momentum": 0.05,
  "direction": "UP",
  "strength": 0.5,
  "persistence": 0.67,
  "volatility": 0.02,
  "price": 0.55,
  "timestamp": "2024-01-15T12:00:00Z"
}
```

**GET /api/v1/trading/positions?userId=1** (200)

```json
[
  {
    "id": 1,
    "userId": 1,
    "marketId": "test-market-signal",
    "tokenId": null,
    "side": "YES",
    "entryPrice": 0.50,
    "exitPrice": null,
    "entryTime": "2024-01-15T11:00:00Z",
    "exitTime": null,
    "size": 10.00,
    "trailingStop": 0.49,
    "highestPrice": 0.52,
    "lowestPrice": 0.50,
    "unrealizedPnl": 0.20,
    "realizedPnl": null,
    "status": "ACTIVE",
    "closeReason": null,
    "createdAt": "...",
    "updatedAt": "...",
    "version": 0
  }
]
```

**GET /api/v1/analytics/performance?userId=1** (200)

```json
{
  "userId": 1,
  "realizedPnl": 0.00,
  "unrealizedPnl": 0.20,
  "totalPnl": 0.20
}
```

**GET /api/v1/analytics/performance/history?userId=1** (200)

```json
[
  {
    "id": 1,
    "userId": 1,
    "periodStart": "2024-01-14T00:00:00Z",
    "periodEnd": "2024-01-15T00:00:00Z",
    "totalPnl": 5.00,
    "tradesCount": 3,
    "winsCount": 2,
    "lossesCount": 1,
    "winRate": 0.6667,
    "profitFactor": 1.5,
    "maxDrawdown": 0.5,
    "createdAt": "..."
  }
]
```

### Other Useful Endpoints (Health, Docs)

- `GET /actuator/health` – Health (app, DB, trading system).
- `GET /v3/api-docs` – OpenAPI 3 JSON (for codegen or docs).
- `GET /swagger-ui.html` – Swagger UI in the browser.

---

## 6. How to Run the Code

### Prerequisites

- **Java 17** (JDK).
- **Maven** 3.9+ (or use project’s `mvnw` / `mvnw.cmd`).
- **Supabase** project (for PostgreSQL). Run the schema + seed script once (see below).

### One-time: Database (Supabase)

1. In Supabase **SQL Editor**, run the script: **`scripts/supabase-run-now.sql`** (creates tables, indexes, seed data).
2. Copy **Database** settings (host, port, user, password) from Supabase **Settings → Database** (use **Connection pooling**, port **6543**).

### Environment

1. Copy `.env.example` to `.env`.
2. Fill in at least:
   - `SUPABASE_DB_HOST`, `SUPABASE_DB_PORT`, `SUPABASE_DB_USER`, `SUPABASE_DB_PASSWORD`
   - Optionally `SUPABASE_URL`, `SUPABASE_ANON_KEY`, etc.

### Build and Run

```bash
# From project root (e.g. c:\Auxle 24)

# Build
mvnw.cmd clean install
# Or: mvn clean install

# Run (Windows PowerShell)
mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"

# Or run JAR
java -jar target/momentum-bot-1.0.0-SNAPSHOT.jar --spring.profiles.active=local
```

### Verify

- **Health:** http://localhost:8080/actuator/health  
- **Swagger UI:** http://localhost:8080/swagger-ui.html  
- **Signal (after seed):** http://localhost:8080/api/v1/trading/signals/test-market-signal  

Postman collection: **`postman/Polymarket-Momentum-Bot.postman_collection.json`** (import and use `baseUrl` = `http://localhost:8080`).

---

## 7. Main Trading Logic and APIs

### Logic (Backend)

1. **Momentum detection**  
   Backend uses recent **price_history** for a `market_id`, computes momentum (e.g. price change over lookback), persistence, and volatility. If thresholds are met, it returns a **signal** (UP or DOWN) with price and strength.

2. **Signals API**  
   `GET /api/v1/trading/signals/{marketId}` runs this logic.  
   - **200** = tradeable signal (frontend can treat as “potential buy” for that market).  
   - **204** = no signal (“hold” for new entry).

3. **Positions**  
   - **List:** `GET /api/v1/trading/positions?userId=` → only **ACTIVE** positions (what the user currently holds).  
   - **One:** `GET /api/v1/trading/positions/{id}` → single position (ACTIVE or CLOSED).  
   Closing (sell) is done **inside the backend** when the trailing stop is hit; there is no “sell” API for the frontend to call.

4. **Analytics**  
   - **Performance:** `GET /api/v1/analytics/performance?userId=` → realized/unrealized/total PnL.  
   - **History:** `GET /api/v1/analytics/performance/history?userId=` → past periods (win rate, profit factor, max drawdown).

### APIs to Use for “Buy / Hold / Sell” UX

- **Buy vs Hold (new trade):** `GET /api/v1/trading/signals/{marketId}`  
  - 200 → show “Signal: UP/DOWN” or “Potential buy”.  
  - 204 → show “No signal” / “Hold”.
- **What I hold:** `GET /api/v1/trading/positions?userId=...`
- **Sell:** No API; backend auto-closes on trailing stop. Frontend can show “Position closed” when a position disappears from the list or has `status: "CLOSED"` when fetched by ID.

---

## 8. “Bank” and Wallet Details (No Bank APIs)

- There are **no bank account APIs**. Polymarket uses **crypto (USDC) + wallet**.
- **Funding/trading identity** in the backend is:
  - **Wallet:** `wallet.address` (Ethereum/Polygon address) and `wallet.private-key` (for signing orders; not exposed via API).
  - **Polymarket API:** base URL and optional API key for CLOB.

Config lives in **backend config / `.env`**, not in REST:

- `WALLET_ADDRESS` – e.g. dummy `0x0000000000000000000000000000000000000001` for sandbox.
- `WALLET_PRIVATE_KEY` – leave empty or use a throwaway key for sandbox.
- `POLYMARKET_API_KEY`, `POLYMARKET_API_BASE_URL` – for Polymarket CLOB.

So: **there are no “bank details” or “bank” APIs**. The frontend does **not** send or receive wallet private keys or bank data; the backend uses wallet config only to sign orders when/if real Polymarket integration is enabled.

---

## 9. Polymarket APIs (Used by the Backend)

- **CLOB API** (order book, prices, place/cancel orders): `https://clob.polymarket.com` – free for developers.  
- **Gamma API** (market metadata): e.g. `https://gamma-api.polymarket.com` – free; not yet used in code.

**Current status:** The backend’s **Polymarket client is a stub**. With `sandbox-mode: true` (default), it returns dummy prices and fake order IDs. No real HTTP calls to Polymarket are made until the stub is replaced with real CLOB (and optionally Gamma) calls.

So for the frontend: you only call **this backend’s APIs**; the backend (when implemented) will call Polymarket. No Polymarket API keys or wallet keys are required on the frontend.

---

## 10. How to Replace Wallet/Polymarket with Real Details (Backend)

For **backend** operators (not frontend):

1. **Wallet (real trading)**  
   In `.env` (or `application-local.yml`):  
   - Set `WALLET_ADDRESS` to the real Ethereum/Polygon address.  
   - Set `WALLET_PRIVATE_KEY` to the key that holds USDC for trading.  
   Never commit real keys; use env vars only.

2. **Polymarket API**  
   - Set `POLYMARKET_API_BASE_URL` if different (default: `https://clob.polymarket.com`).  
   - Set `POLYMARKET_API_KEY` if required by CLOB.  
   - Set `polymarket.api.sandbox-mode: false` when going live.

3. **Code**  
   The real HTTP calls to Polymarket (get market price, place order, cancel order) must be implemented in **PolymarketApiClient** (see `docs/API_AND_WALLET.md`). Until then, the backend remains in sandbox/dummy mode.

Frontend does not need to change when wallet/Polymarket are switched to real; only backend config and implementation change.

---

## 11. Quick Reference: How to Run This Project

1. **Java 17** + **Maven** (or `mvnw`).  
2. **Supabase:** run **`scripts/supabase-run-now.sql`** once.  
3. **`.env`:** copy from `.env.example`, set Supabase DB vars (and optionally wallet/Polymarket).  
4. **Build:** `mvnw.cmd clean install` (or `mvn clean install`).  
5. **Run:** `mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"`.  
6. **Use:** Base URL `http://localhost:8080`; APIs under `/api/v1/`; Swagger at `/swagger-ui.html`; Postman collection in `postman/Polymarket-Momentum-Bot.postman_collection.json`.

For more detail: **SETUP_GUIDE.md**, **TECHNICAL_DESIGN.md**, **docs/API_AND_WALLET.md**.
