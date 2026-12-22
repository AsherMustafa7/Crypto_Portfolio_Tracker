# Crypto Portfolio Tracker — Master Project Documentation & Execution Blueprint

> **Repository:** `https://github.com/AsherMustafa7/Crypto_Portfolio_Tracker`  
> **Architecture Style:** Full-Stack Monorepo (Spring Boot Backend + React/Vite Frontend)  
> **Project Scope:** Core Simulation Requirements + Flexible Enterprise Extensions  

---

## 1. Executive Summary & Project Vision

**Crypto Portfolio Tracker** is a full-stack cryptocurrency investment management platform designed to act as an intelligent personal crypto finance hub. Users can securely register and authenticate, record and maintain their cryptocurrency holdings across coins (BTC, ETH, SOL, etc.), automatically track live market valuations via the **CoinGecko API**, analyze real-time profit/loss (P&L) and asset allocation through interactive visualizations, receive automated **Price Alerts** when target thresholds are crossed, maintain a **Watchlist**, review an immutable **Transaction Ledger**, and bulk import/export their portfolio via **Excel (`.xlsx`)**.

### Core vs. Flexible Value-Add Scope

To ensure complete alignment with the base project specification while keeping the architecture flexible for creative enhancements, every capability is categorized as either **Core (Mandatory Base Specification)** or **Value-Add Extension (Modular Enhancement)**:

| Category | Modules |
|---|---|
| **Core Specification** | User Authentication & JWT Security, Holdings Management (CRUD), Real-Time CoinGecko Price Fetcher (`@Scheduled`), Gain/Loss & Portfolio Valuation Calculator, Target Price Alert Engine, Full React Frontend UI |
| **Value-Add Extensions** | Interactive Analytics & Allocation Charts, Immutable Buy/Sell Transaction Ledger, Coin Watchlist (Track Before Buying), Redis-Backed OTP Forgot/Reset Password, Real Email Alerts (Gmail SMTP) + In-App Notification Bell, Excel (`.xlsx`) Bulk Import & Portfolio Report Export, Spring AOP Logging & Performance Monitoring, Swagger/OpenAPI Interactive Docs, Dark/Light Fintech Theme |

---

## 2. Technology Stack

### 2.1 Backend (`backend/`)

| Layer | Technology | Purpose |
|---|---|---|
| Language | Java 21 (LTS) | Strongly typed backend development with records & modern syntax |
| Framework | Spring Boot 3.4+ (Web MVC, Validation) | REST API server, dependency injection, auto-configuration |
| Security | Spring Security + BCrypt + JJWT (`0.12.x`) | Stateless JWT authentication, password hashing, per-user data isolation |
| Persistence | Spring Data JPA / Hibernate + MySQL 8 | Relational storage with `BigDecimal` (`DECIMAL(19,8)`) financial precision |
| External API Client | Spring `RestClient` / `WebClient` | Consuming CoinGecko Public Market API with timeout & retry handling |
| Task Scheduling | Spring Scheduler (`@Scheduled`) | Automated 5–10 minute price sync & price alert evaluation cron jobs |
| Caching & OTP | Redis / Spring Cache (with DB fallback) | Fast price lookups, rate-limit protection, TTL-based OTP storage |
| Notifications | Spring Boot Starter Mail (Gmail SMTP) | Automated email delivery for triggered price alerts & password reset OTPs |
| Excel & Batch | Apache POI / Spring Batch | Bulk `.xlsx` holdings import & portfolio P&L report export |
| Observability | Spring AOP + SLF4J | Centralized service logging & method execution time tracking |
| API Docs | SpringDoc OpenAPI (Swagger UI) | Interactive API exploration & testing at `/swagger-ui.html` |
| Build & Testing | Maven + JUnit 5 + Mockito | Dependency management, unit & controller testing |

### 2.2 Frontend (`frontend/`)

| Layer | Technology | Purpose |
|---|---|---|
| UI Library | React 19 | Component-driven SPA with functional components and hooks |
| Build Tool | Vite 6+ | Instant HMR dev server, `/api` dev proxy, optimized production builds |
| Routing | React Router DOM 7 | Client-side navigation with `ProtectedRoute` & `PublicOnlyRoute` guards |
| HTTP Client | Axios | Centralized API client with automatic JWT Bearer injection & `401` handling |
| Charts & Visuals | Recharts | Portfolio allocation Donut chart, P&L bar charts, and KPI trend cards |
| Styling | Modular CSS3 (CSS Variables) | Responsive Dark/Light fintech theme with zero shared-file conflicts |

---

## 3. System Architecture

```mermaid
flowchart TB
    subgraph Client["React + Vite Frontend (Port 5173)"]
        UI["Pages & Components\n(Dashboard, Holdings, Analytics, Alerts, Watchlist, Import/Export)"]
        Router["React Router\n(ProtectedRoute / PublicOnlyRoute)"]
        Axios["Axios apiClient\n(Bearer JWT Interceptor)"]
        UI --> Router --> Axios
    end

    subgraph Backend["Spring Boot Backend (Port 8080)"]
        Security["JWT Authentication Filter\n& Spring Security Chain"]
        Controllers["REST Controllers\n(/api/auth, /api/holdings, /api/prices,\n/api/portfolio, /api/alerts, /api/watchlist, /api/transactions)"]
        AOP["Spring AOP\n(Logging & Performance Metrics)"]
        Services["Service Layer\n(Auth, Holding, PriceFetcher, GainLoss,\nAlertEvaluator, Notification, Excel)"]
        Cron["@Scheduled Cron Engine\n(Every 5-10 min)"]

        Security --> Controllers --> Services
        AOP -.-> Services
        Cron --> Services
    end

    subgraph Infra["Data & External Services"]
        MySQL[("MySQL 8 Database\n(users, holdings, coin_prices,\nprice_alerts, transactions, watchlist, notifications)")]
        Redis[("Redis Cache\n(Live Prices + 5-min OTP TTL)")]
        CoinGecko(("CoinGecko Public API\n/api/v3/simple/price"))
        SMTP(("Gmail SMTP\nAlert & OTP Emails"))
    end

    Axios -->|HTTP JSON + JWT| Security
    Services --> MySQL
    Services --> Redis
    Services -->|Batched GET| CoinGecko
    Services -->|Async Email| SMTP
```

---

## 4. Monorepo Structure & Branching Strategy

### 4.1 Single-Repository Directory Layout

Both the Spring Boot backend and React frontend reside inside one clean monorepo (`Crypto_Portfolio_Tracker`):

```text
Crypto_Portfolio_Tracker/
├── README.md                                 # Project overview (ONLY file on `main`)
├── .gitignore                                # Unified Java/Maven + Node/Vite + Secrets ignore rules
├── docs/
│   ├── PROJECT_DOCUMENTATION.md              # Master technical specification & API contracts
│   └── postman_collection.json               # Ready-to-import Postman test suite
├── backend/                                  # Spring Boot Application (Java 21 + Maven)
│   ├── pom.xml
│   ├── .env.example                          # Template for DB, JWT, Mail, Redis env vars
│   └── src/
│       ├── main/
│       │   ├── java/com/crypto/tracker/
│       │   │   ├── CryptoPortfolioApplication.java
│       │   │   ├── config/                   # SecurityConfig, CorsConfig, RestClientConfig, RedisConfig, OpenApiConfig
│       │   │   ├── security/                 # JwtUtil, JwtAuthFilter, CustomUserDetailsService
│       │   │   ├── controller/               # AuthController, HoldingController, PriceController, PortfolioController, AlertController, WatchlistController, TransactionController, ExcelController
│       │   │   ├── dto/
│       │   │   │   ├── request/              # Validated request payloads
│       │   │   │   └── response/             # Standardized response DTOs & ApiErrorResponse
│       │   │   ├── entity/                   # User, Holding, CoinPrice, PriceAlert, Transaction, WatchlistItem, Notification
│       │   │   ├── repository/               # Spring Data JPA repositories
│       │   │   ├── service/                  # Service interfaces
│       │   │   │   └── impl/                 # Service implementations
│       │   │   ├── scheduler/                # PriceSyncScheduler (fetches CoinGecko + runs AlertEvaluator)
│       │   │   ├── exception/                # GlobalExceptionHandler & custom exceptions
│       │   │   └── aspect/                   # LoggingAspect & PerformanceAspect
│       │   └── resources/
│       │       └── application.properties    # Env-var-driven configuration (zero hardcoded secrets)
│       └── test/
│           └── java/com/crypto/tracker/      # JUnit 5 & Mockito test suites
└── frontend/                                 # React + Vite Application
    ├── index.html
    ├── package.json
    ├── vite.config.js                        # Dev proxy `/api` -> `http://localhost:8080`
    ├── .env.example                          # `VITE_API_BASE_URL=http://localhost:8080`
    └── src/
        ├── main.jsx
        ├── App.jsx
        ├── router/                           # AppRoutes.jsx
        ├── context/                          # AuthContext.jsx, ThemeContext.jsx, ToastContext.jsx
        ├── utils/                            # apiClient.js, token.js, formatters.js, validators.js
        ├── services/                         # authService.js, holdingService.js, priceService.js, portfolioService.js, alertService.js, watchlistService.js, transactionService.js, excelService.js
        ├── components/                       # Layout, Navbar, Sidebar, ProtectedRoute, PublicOnlyRoute, KpiCard, HoldingModal, AlertModal, Charts, NotificationBell
        ├── pages/                            # LoginPage, RegisterPage, ForgotPasswordPage, DashboardPage, HoldingsPage, MarketsPage, AlertsPage, WatchlistPage, TransactionsPage, ImportExportPage
        └── styles/                           # Modular per-feature CSS files (theme.css, layout.css, auth.css, dashboard.css, holdings.css, alerts.css, import-export.css)
```

---

### 4.2 Git Branching Model

```mermaid
gitGraph
    commit id: "docs: initial README on main"
    branch develop
    checkout develop
    branch feature/monorepo-setup
    checkout feature/monorepo-setup
    commit id: "chore: scaffold backend & frontend"
    checkout develop
    merge feature/monorepo-setup id: "merge: monorepo-setup"
    branch feature/be-auth-jwt
    checkout feature/be-auth-jwt
    commit id: "feat: JWT register & login"
    checkout develop
    merge feature/be-auth-jwt id: "merge: be-auth-jwt"
    branch feature/be-price-fetcher
    branch feature/be-holdings-crud
    checkout feature/be-price-fetcher
    commit id: "feat: CoinGecko cron fetcher"
    checkout feature/be-holdings-crud
    commit id: "feat: holdings CRUD APIs"
    checkout develop
    merge feature/be-price-fetcher id: "merge: be-price-fetcher"
    merge feature/be-holdings-crud id: "merge: be-holdings-crud"
```

| Branch | Purpose | Rules & Protection |
|---|---|---|
| `main` | Clean presentation / documentation landing branch (or final verified release). | **Initially contains ONLY `README.md`.** No direct commits of feature code. Protected from direct pushes. |
| `develop` | Primary integration branch where all completed features merge and stay runnable. | Only updated via Pull Request (`--no-ff` merge) after `mvn test` and `npm run build` pass. |
| `feature/<name>` | Isolated branch for a single backend or frontend feature. | Always branched from the latest `develop`. Never merge broken code. |
| `fix/<name>` | Targeted bug fix branch if an issue is found after a feature merge. | Branched from `develop`, tested, and merged back via PR. |

---

### 4.3 Mandatory Git Commit Convention

Every single commit across the repository **must** strictly follow this format:

```text
<commit-type>: [<Full Name of Developer>]: <clear, concise description>
```

**Allowed Commit Types:**
- `feat` — New feature or API/UI module
- `fix` — Bug fix
- `chore` — Build config, dependencies, scaffolding, tooling
- `docs` — Documentation, README, Swagger comments, Postman collection
- `refactor` — Code cleanup without changing behavior
- `style` — CSS styling, layout polish, formatting
- `test` — Unit or integration tests

**Examples:**
```bash
git commit -m "feat: [Developer Name]: Implement CoinGecko batch price fetcher with 5-minute cron schedule"
git commit -m "fix: [Developer Name]: Handle CoinGecko HTTP 429 rate-limit fallback using cached DB prices"
git commit -m "chore: [Developer Name]: Initialize monorepo backend and frontend scaffolding"
```

**Standard Feature Lifecycle Commands:**
```bash
# 1. Always start from latest develop
git switch develop
git pull origin develop

# 2. Create feature branch
git switch -c feature/<feature-name>

# 3. Implement, test (mvn test / npm run build), stage, and commit
git add .
git commit -m "feat: [<Developer Name>]: <summary of work>"

# 4. Push feature branch and open Pull Request into develop
git push -u origin feature/<feature-name>

# 5. After review/approval, merge into develop with --no-ff
git switch develop
git pull origin develop
git merge --no-ff feature/<feature-name> -m "chore: [<Developer Name>]: Merge feature/<feature-name> into develop"
git push origin develop
```

---

## 5. Database Schema Design (MySQL 8)

> **Critical Financial Precision Rule:** All cryptocurrency quantities, buy prices, current prices, and P&L values **must** use MySQL `DECIMAL(19, 8)` and Java `java.math.BigDecimal`. Never use `double` or `float` for financial calculations.

```mermaid
erDiagram
    USERS ||--o{ HOLDINGS : owns
    USERS ||--o{ PRICE_ALERTS : configures
    USERS ||--o{ TRANSACTIONS : records
    USERS ||--o{ WATCHLIST_ITEMS : watches
    USERS ||--o{ NOTIFICATIONS : receives

    USERS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role
        TIMESTAMP created_at
    }

    HOLDINGS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR coin_id "e.g., bitcoin"
        VARCHAR symbol "e.g., BTC"
        VARCHAR coin_name "e.g., Bitcoin"
        DECIMAL quantity "DECIMAL(19,8)"
        DECIMAL avg_buy_price "DECIMAL(19,8)"
        VARCHAR notes
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    COIN_PRICES {
        VARCHAR coin_id PK "e.g., bitcoin"
        VARCHAR symbol "e.g., BTC"
        VARCHAR coin_name "e.g., Bitcoin"
        DECIMAL current_price_usd "DECIMAL(19,8)"
        DECIMAL price_change_24h_pct "DECIMAL(10,4)"
        DECIMAL market_cap_usd "DECIMAL(24,2)"
        TIMESTAMP last_updated
    }

    PRICE_ALERTS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR coin_id
        VARCHAR symbol
        DECIMAL target_price "DECIMAL(19,8)"
        VARCHAR condition_type "ABOVE or BELOW"
        VARCHAR status "ACTIVE, TRIGGERED, DISABLED"
        TIMESTAMP created_at
        TIMESTAMP triggered_at
    }

    TRANSACTIONS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR coin_id
        VARCHAR symbol
        VARCHAR tx_type "BUY or SELL"
        DECIMAL quantity "DECIMAL(19,8)"
        DECIMAL price_per_coin "DECIMAL(19,8)"
        DECIMAL total_value "DECIMAL(19,8)"
        TIMESTAMP executed_at
    }

    WATCHLIST_ITEMS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR coin_id
        VARCHAR symbol
        VARCHAR coin_name
        TIMESTAMP added_at
    }

    NOTIFICATIONS {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR title
        TEXT message
        BOOLEAN is_read
        TIMESTAMP created_at
    }
```

### Supported Default Coin Registry (CoinGecko ID Mapping)

To guarantee consistent lookups between Holdings, Price Fetcher, Alerts, and Frontend dropdowns, all modules share canonical CoinGecko IDs:

| Symbol | Coin Name | CoinGecko `coinId` |
|---|---|---|
| `BTC` | Bitcoin | `bitcoin` |
| `ETH` | Ethereum | `ethereum` |
| `SOL` | Solana | `solana` |
| `BNB` | BNB | `binancecoin` |
| `XRP` | XRP | `ripple` |
| `ADA` | Cardano | `cardano` |
| `DOGE` | Dogecoin | `dogecoin` |
| `AVAX` | Avalanche | `avalanche-2` |
| `DOT` | Polkadot | `polkadot` |
| `MATIC` | Polygon | `matic-network` |
| `LINK` | Chainlink | `chainlink` |
| `USDT` | Tether | `tether` |

---

## 6. Frozen REST API Contract Specification

Freezing API endpoints and JSON field names upfront allows Backend and Frontend development to proceed smoothly without mismatched field names.

### 6.1 Standardized Error Response Format
Every error handled by `GlobalExceptionHandler` returns:
```json
{
  "timestamp": "2026-12-05T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Quantity must be greater than 0",
  "path": "/api/holdings"
}
```

### 6.2 Authentication & Password Recovery (`/api/auth`)

| Method | Endpoint | Auth | Request Body / Params | Response (`200` / `201`) |
|---|---|---|---|---|
| `POST` | `/api/auth/register` | Public | `{ "fullName", "email", "password" }` | `{ "id", "fullName", "email", "message" }` |
| `POST` | `/api/auth/login` | Public | `{ "email", "password" }` | `{ "token", "type": "Bearer", "user": { "id", "fullName", "email" } }` |
| `GET` | `/api/auth/me` | JWT | — | `{ "id", "fullName", "email", "createdAt" }` |
| `POST` | `/api/auth/forgot-password` | Public | `{ "email" }` | `{ "message": "OTP sent to registered email" }` |
| `POST` | `/api/auth/reset-password` | Public | `{ "email", "otp", "newPassword" }` | `{ "message": "Password reset successfully" }` |

### 6.3 Holdings Management (`/api/holdings`)

| Method | Endpoint | Auth | Request Body | Response |
|---|---|---|---|---|
| `POST` | `/api/holdings` | JWT | `{ "coinId", "symbol", "coinName", "quantity", "avgBuyPrice", "notes" }` | Created `HoldingResponseDto` (`201`) |
| `GET` | `/api/holdings` | JWT | Optional `?search=btc` | `List<HoldingResponseDto>` (user-scoped only) |
| `GET` | `/api/holdings/{id}` | JWT | — | `HoldingResponseDto` (verifies ownership) |
| `PUT` | `/api/holdings/{id}` | JWT | `{ "quantity", "avgBuyPrice", "notes" }` | Updated `HoldingResponseDto` |
| `DELETE` | `/api/holdings/{id}` | JWT | — | `{ "message": "Holding deleted successfully" }` |

### 6.4 Real-Time Market Prices (`/api/prices`)

| Method | Endpoint | Auth | Query / Body | Response |
|---|---|---|---|---|
| `GET` | `/api/prices` | Public/JWT | Optional `?ids=bitcoin,ethereum` | `List<CoinPriceDto>` (`coinId`, `symbol`, `coinName`, `currentPriceUsd`, `priceChange24hPct`, `lastUpdated`) |
| `GET` | `/api/prices/{coinId}` | Public/JWT | — | Single `CoinPriceDto` |
| `POST` | `/api/prices/refresh` | JWT | — | Triggers immediate CoinGecko sync (cooldown-protected) & returns updated prices |

### 6.5 Portfolio Valuation & Gain/Loss Calculator (`/api/portfolio`)

| Method | Endpoint | Auth | Response Structure |
|---|---|---|---|
| `GET` | `/api/portfolio/summary` | JWT | `PortfolioSummaryDto` (see JSON below) |
| `GET` | `/api/portfolio/allocation` | JWT | `List<AllocationSliceDto>` (`symbol`, `coinName`, `currentValue`, `allocationPercent`) |
| `GET` | `/api/portfolio/export` | JWT | Downloads `.xlsx` Portfolio & P&L report (`application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`) |
| `POST` | `/api/portfolio/import` | JWT | Multipart `.xlsx` upload (`file`) → `{ "importedCount", "skippedCount", "message" }` |

**`GET /api/portfolio/summary` Sample Response:**
```json
{
  "totalInvested": 15000.00,
  "totalCurrentValue": 18450.50,
  "totalGainLoss": 3450.50,
  "totalGainLossPercent": 23.00,
  "bestPerformer": { "symbol": "SOL", "gainLossPercent": 42.15 },
  "worstPerformer": { "symbol": "ADA", "gainLossPercent": -4.20 },
  "lastPriceSync": "2026-12-05T12:30:00",
  "holdings": [
    {
      "holdingId": 1,
      "coinId": "bitcoin",
      "symbol": "BTC",
      "coinName": "Bitcoin",
      "quantity": 0.25000000,
      "avgBuyPrice": 48000.00,
      "currentPrice": 62000.00,
      "investedValue": 12000.00,
      "currentValue": 15500.00,
      "gainLoss": 3500.00,
      "gainLossPercent": 29.17,
      "priceChange24hPct": 2.45
    }
  ]
}
```

### 6.6 Price Alerts & Notifications (`/api/alerts`, `/api/notifications`)

| Method | Endpoint | Auth | Request Body | Response |
|---|---|---|---|---|
| `POST` | `/api/alerts` | JWT | `{ "coinId", "symbol", "targetPrice", "conditionType": "ABOVE" \| "BELOW" }` | Created `PriceAlertDto` (`201`) |
| `GET` | `/api/alerts` | JWT | Optional `?status=ACTIVE` | `List<PriceAlertDto>` |
| `PATCH` | `/api/alerts/{id}/toggle` | JWT | — | Toggles `ACTIVE` ↔ `DISABLED` |
| `DELETE` | `/api/alerts/{id}` | JWT | — | `{ "message": "Alert deleted" }` |
| `GET` | `/api/notifications` | JWT | — | `List<NotificationDto>` (unread & triggered alerts) |
| `PATCH` | `/api/notifications/{id}/read` | JWT | — | Marks notification as read |

### 6.7 Transaction History & Watchlist (`/api/transactions`, `/api/watchlist`)

| Method | Endpoint | Auth | Request / Query | Response |
|---|---|---|---|---|
| `GET` | `/api/transactions` | JWT | Optional `?symbol=BTC&type=BUY` | `List<TransactionDto>` (sorted newest first) |
| `POST` | `/api/transactions` | JWT | `{ "coinId", "symbol", "txType": "BUY"\|"SELL", "quantity", "pricePerCoin" }` | Records transaction & recalculates holding avg buy price |
| `GET` | `/api/watchlist` | JWT | — | `List<WatchlistItemDto>` enriched with live `CoinPrice` |
| `POST` | `/api/watchlist` | JWT | `{ "coinId", "symbol", "coinName" }` | Added `WatchlistItemDto` (`201`) |
| `DELETE` | `/api/watchlist/{id}` | JWT | — | `{ "message": "Removed from watchlist" }` |

---

## 7. Phased Development Flow & Feature Branch Breakdown

The project is executed sequentially across **6 Phases** and **16 Feature Branches**, structured so foundational dependencies merge first and subsequent modules can be built cleanly in parallel without conflicts.

```mermaid
flowchart LR
    P0["Phase 0\nMonorepo Setup\n(1 branch)"] --> P1["Phase 1\nAuth & Shell\n(3 branches)"]
    P1 --> P2["Phase 2\nPrices & Holdings\n(4 branches)"]
    P2 --> P3["Phase 3\nGain/Loss & Charts\n(2 branches)"]
    P2 --> P4["Phase 4\nAlerts & Watchlist\n(3 branches)"]
    P3 --> P5["Phase 5\nExcel, AOP & Polish\n(3 branches)"]
    P4 --> P5
```

---

### Phase 0: Foundation & Monorepo Scaffolding

#### Branch 1: `feature/monorepo-setup` *(Core Foundation)*
- **Objective:** Establish a single runnable repository structure for both backend and frontend so all subsequent feature branches have zero setup friction.
- **How We Achieve It:**
  - Initialize `backend/` Spring Boot Maven project (`com.crypto.tracker`) with core starters (`web`, `data-jpa`, `validation`, `security`, `mysql-connector-j`, `springdoc-openapi`, `mail`, `aop`).
  - Configure `application.properties` strictly using environment variables (`${DB_PASSWORD:root}`, `${JWT_SECRET:...}`, `${MAIL_PASSWORD:}`).
  - Add `CorsConfig.java`, `GlobalExceptionHandler.java`, `ApiErrorResponse.java`, and `OpenApiConfig.java`.
  - Initialize `frontend/` React + Vite project with `react-router-dom`, `axios`, and `recharts`.
  - Configure `vite.config.js` with `/api` proxy to `http://localhost:8080`, `.env.example`, and base `src/styles/theme.css`.
  - Add root `.gitignore` excluding `target/`, `node_modules/`, `dist/`, `.env`, and credential scripts.
- **Definition of Done:** `mvn test-compile` passes in `backend/`, `npm run build` passes in `frontend/`, and `/swagger-ui.html` loads cleanly.

---

### Phase 1: Authentication, Security & Application Shell

#### Branch 2: `feature/be-auth-jwt` *(Core — PDF Module 1)*
- **Objective:** Secure user registration, login, JWT authentication, and strict user-level data isolation.
- **How We Achieve It:**
  - Create `User` entity (`id`, `fullName`, `email` unique, `passwordHash`, `role`, `createdAt`) and `UserRepository`.
  - Configure `BCryptPasswordEncoder` and stateless `SecurityFilterChain` in `SecurityConfig.java`.
  - Build `JwtUtil.java` (HMAC-SHA256 signing, 24-hour expiry, subject/userId extraction) and `JwtAuthFilter.java` (`OncePerRequestFilter`).
  - Expose `POST /api/auth/register`, `POST /api/auth/login`, and `GET /api/auth/me` via `AuthController`.
  - Enforce ownership: every downstream controller extracts the authenticated `User` from `SecurityContextHolder`, preventing users from viewing or modifying another user's records.
- **Definition of Done:** Register, Login, and `/api/auth/me` verified via Postman and unit tests; unauthorized requests return `401`.

#### Branch 3: `feature/be-redis-otp-reset` *(Value-Add Extension)*
- **Objective:** Provide secure password recovery using Redis-cached OTPs delivered via Gmail SMTP.
- **How We Achieve It:**
  - Configure `RedisConfig` (or TTL cache fallback) with 5-minute OTP expiry (`OTP:<email>`).
  - Create `EmailService` (`JavaMailSender`) with clean HTML/text templates for OTP and Alert notifications.
  - Expose `POST /api/auth/forgot-password` (generates 6-digit `SecureRandom` OTP, saves with 5-min TTL, emails user — never returns OTP in API response) and `POST /api/auth/reset-password` (verifies OTP, hashes new password with BCrypt, deletes OTP).
- **Definition of Done:** End-to-end OTP generation, email delivery, and password update verified.

#### Branch 4: `feature/fe-auth-and-layout` *(Core Frontend Shell)*
- **Objective:** Build frontend API plumbing, JWT route protection, auth screens, and the persistent fintech dashboard layout.
- **How We Achieve It:**
  - Create `src/utils/apiClient.js` (Axios instance injecting `Authorization: Bearer <token>` and intercepting `401` to clear session & redirect to `/login`).
  - Create `AuthContext.jsx`, `ProtectedRoute.jsx`, and `PublicOnlyRoute.jsx`.
  - Build `LoginPage.jsx`, `RegisterPage.jsx`, and `ForgotPasswordPage.jsx` with controlled forms and validation (`src/utils/validators.js`).
  - Build `DashboardLayout.jsx` containing `Navbar.jsx` (global search, price refresh trigger, theme toggle, notification bell slot, profile menu) and collapsible `Sidebar.jsx` (Dashboard, Holdings, Markets, Alerts, Watchlist, Transactions, Import/Export).
- **Definition of Done:** Full register → login → protected dashboard navigation → logout cycle works smoothly with backend.

---

### Phase 2: Real-Time Market Engine, Holdings CRUD & Transaction Ledger

#### Branch 5: `feature/be-price-fetcher` *(Core — PDF Module 3)*
- **Objective:** Automatically fetch live cryptocurrency prices from CoinGecko every 5–10 minutes and persist them reliably without hitting rate limits.
- **How We Achieve It:**
  - Create `CoinPrice` entity (`coinId`, `symbol`, `coinName`, `currentPriceUsd`, `priceChange24hPct`, `marketCapUsd`, `lastUpdated`) and `CoinPriceRepository`.
  - Build `CoinGeckoClient` using Spring `RestClient` calling CoinGecko's batched endpoint:  
    `GET https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum,...&vs_currencies=usd&include_24hr_change=true&include_market_cap=true`
  - Implement `PriceSyncScheduler` annotated with `@Scheduled(fixedRateString = "${app.price.sync-interval-ms:300000}")` (every 5 minutes) and `@EnableScheduling`.
  - Add **Rate-Limit Resilience**: batch all coins into 1 HTTP request, enforce a 60-second cooldown on manual refresh (`POST /api/prices/refresh`), fall back gracefully to last saved DB price if CoinGecko returns `429`/network error, and support an optional offline mock mode (`app.price.mock-enabled=false`) for testing.
  - Expose `GET /api/prices`, `GET /api/prices/{coinId}`, and `POST /api/prices/refresh`.
- **Definition of Done:** Live prices populate `coin_prices` automatically on startup and on schedule; API returns current prices even if CoinGecko throttles.

#### Branch 6: `feature/be-holdings-crud` *(Core — PDF Module 2)*
- **Objective:** Allow authenticated users to add, edit, view, and delete cryptocurrency holdings securely.
- **How We Achieve It:**
  - Create `Holding` entity (`BigDecimal quantity`, `BigDecimal avgBuyPrice`, `@ManyToOne User`) and `HoldingRepository` (`findByUserId`, `findByIdAndUserId`).
  - Implement `HoldingServiceImpl` with validation (`quantity > 0`, `avgBuyPrice > 0`, valid `coinId`), ownership enforcement (returns `404`/`403` for other users' holdings), and search filtering by coin symbol/name.
  - Expose `POST /api/holdings`, `GET /api/holdings`, `GET /api/holdings/{id}`, `PUT /api/holdings/{id}`, and `DELETE /api/holdings/{id}`.
- **Definition of Done:** Full CRUD verified with strict user isolation and `BigDecimal` 8-decimal precision.

#### Branch 7: `feature/be-transaction-history` *(Value-Add Extension)*
- **Objective:** Maintain an auditable ledger of every `BUY` and `SELL` action across a user's portfolio.
- **How We Achieve It:**
  - Create `Transaction` entity (`txType`, `coinId`, `symbol`, `quantity`, `pricePerCoin`, `totalValue`, `executedAt`) and `TransactionRepository`.
  - Hook into holding additions/updates or expose `POST /api/transactions` to record `BUY`/`SELL` entries and automatically compute weighted average buy price.
  - Expose `GET /api/transactions` with optional `symbol` and `type` filters sorted newest-first.
- **Definition of Done:** Every buy/sell transaction is recorded accurately and filterable via REST API.

#### Branch 8: `feature/fe-holdings-and-market` *(Core Frontend Views)*
- **Objective:** Build the Holdings management workspace, Live Markets table, and Transaction History view.
- **How We Achieve It:**
  - Create `holdingService.js`, `priceService.js`, and `transactionService.js`.
  - Build `HoldingsPage.jsx` with a clean fintech table (Coin badge, Quantity, Avg Buy Price, Live Market Price, Value, P&L badge, Edit/Delete buttons) and `HoldingModal.jsx` (coin dropdown from supported coins, quantity & buy price inputs).
  - Build `MarketsPage.jsx` displaying all tracked coins with live USD price, 24h green/red percentage change, manual "Refresh Prices" button, and 1-click "Add to Portfolio" / "Watch".
  - Build `TransactionsPage.jsx` displaying searchable/filterable `BUY`/`SELL` history.
- **Definition of Done:** Users can add, edit, search, and delete holdings in UI and see live CoinGecko market prices immediately.

---

### Phase 3: Gain/Loss Engine & Portfolio Analytics Dashboard

#### Branch 9: `feature/be-portfolio-analytics` *(Core — PDF Module 4)*
- **Objective:** Compute accurate per-coin and aggregate portfolio profit/loss, ROI percentage, asset allocation, and top/worst performers.
- **How We Achieve It:**
  - Implement `PortfolioAnalyticsServiceImpl` combining user `Holding` records with `CoinPrice` market data using `BigDecimal` with `RoundingMode.HALF_UP`:
    - `investedValue = avgBuyPrice × quantity`
    - `currentValue = currentPrice × quantity`
    - `gainLoss = (currentPrice - avgBuyPrice) × quantity`
    - `gainLossPercent = (gainLoss / investedValue) × 100`
    - `allocationPercent = (currentValue / totalCurrentValue) × 100`
  - Handle edge cases cleanly (empty portfolio returns zeros instead of division-by-zero; missing market price falls back to `avgBuyPrice` with a warning flag).
  - Expose `GET /api/portfolio/summary` and `GET /api/portfolio/allocation`.
- **Definition of Done:** All math formulas verified by dedicated JUnit unit tests with high-precision crypto decimals (e.g., `0.00045123 BTC`).

#### Branch 10: `feature/fe-analytics-dashboard` *(Core + Value-Add Dashboard)*
- **Objective:** Create an executive fintech overview dashboard visualizing total wealth, P&L performance, and asset distribution.
- **How We Achieve It:**
  - Create `portfolioService.js` and `src/utils/formatters.js` (USD currency formatting, signed `+$1,240.50 (+12.4%)` badges, 8-decimal crypto formatting).
  - Build `DashboardPage.jsx` featuring:
    - 4 Executive KPI Cards: **Total Portfolio Value**, **Total Invested**, **Net Profit / Loss ($ & %)**, and **Best / Worst Performer**.
    - **Portfolio Allocation Donut Chart** (`Recharts` `<PieChart>`) showing percentage share per coin.
    - **Per-Coin Gain/Loss Bar Chart** (`Recharts` `<BarChart>`) with green bars for profits and red bars for losses.
    - Compact **Top Holdings** quick-summary table with direct link to `/holdings`.
- **Definition of Done:** Dashboard dynamically reflects live prices and updates immediately whenever holdings are added, edited, or deleted.

---

### Phase 4: Smart Price Alerts, Watchlist & Notifications

#### Branch 11: `feature/be-price-alerts` *(Core — PDF Module 5 + Email Enhancement)*
- **Objective:** Let users configure target price alerts (`ABOVE` or `BELOW`), evaluate them automatically on every price sync cron run, mark them triggered, log/persist notifications, and send Gmail alerts.
- **How We Achieve It:**
  - Create `PriceAlert` entity (`coinId`, `symbol`, `targetPrice`, `conditionType`, `status`, `triggeredAt`) and `Notification` entity (`title`, `message`, `isRead`, `createdAt`).
  - Implement `AlertEvaluationService` called automatically right after `PriceSyncScheduler` updates prices:
    - If `conditionType == ABOVE && currentPrice >= targetPrice` → trigger alert.
    - If `conditionType == BELOW && currentPrice <= targetPrice` → trigger alert.
    - Transition `status` from `ACTIVE` → `TRIGGERED` (prevents duplicate spam on the next cron cycle), set `triggeredAt`, save a `Notification` row, log the event via SLF4J, and asynchronously trigger `EmailService.sendPriceAlertEmail(...)`.
  - Expose CRUD endpoints `/api/alerts`, `PATCH /api/alerts/{id}/toggle`, and `/api/notifications`.
- **Definition of Done:** Setting an alert that matches current price triggers cleanly on cron execution, marks `TRIGGERED` once, saves notification, and sends email.

#### Branch 12: `feature/be-watchlist` *(Value-Add Extension)*
- **Objective:** Allow users to monitor cryptocurrencies they are interested in before purchasing them.
- **How We Achieve It:**
  - Create `WatchlistItem` entity with unique constraint on `(user_id, coin_id)`.
  - Expose `GET /api/watchlist` (joined with live `CoinPrice` data), `POST /api/watchlist`, and `DELETE /api/watchlist/{id}`.
- **Definition of Done:** Duplicate watchlist additions handled gracefully; live price & 24h trend returned per item.

#### Branch 13: `feature/fe-alerts-and-watchlist` *(Core Alerts UI + Watchlist UI)*
- **Objective:** Build interactive UI for managing Price Alerts, viewing live triggered notifications in the Navbar bell, and managing the Watchlist.
- **How We Achieve It:**
  - Create `alertService.js` and `watchlistService.js`.
  - Build `AlertsPage.jsx` and `AlertModal.jsx` (select coin, choose `ABOVE` / `BELOW`, enter target price, see distance from current price, toggle Active/Disabled, filter Active vs Triggered).
  - Build `NotificationBell.jsx` in the Navbar polling `/api/notifications` (with unread badge count and mark-as-read action).
  - Build `WatchlistPage.jsx` with live prices, 24h change badges, remove action, and 1-click **"Add to Holdings"** shortcut.
- **Definition of Done:** Users can create alerts, see triggered alerts in both the Alerts page and Navbar notification bell, and manage their Watchlist effortlessly.

---

### Phase 5: Excel Bulk Operations, AOP Observability & Production Polish

#### Branch 14: `feature/be-excel-import-export` *(Value-Add Extension)*
- **Objective:** Enable bulk portfolio onboarding via `.xlsx` upload and downloadable portfolio valuation reports.
- **How We Achieve It:**
  - Implement `ExcelPortfolioService` using Apache POI:
    - `POST /api/portfolio/import`: Parses `.xlsx` (`CoinId`, `Symbol`, `CoinName`, `Quantity`, `AvgBuyPrice`), validates each row, skips invalid rows with summary counts, and persists valid holdings for the authenticated user.
    - `GET /api/portfolio/export`: Generates a styled `.xlsx` workbook containing all holdings, current market prices, invested value, current value, and Gain/Loss P&L summary row.
- **Definition of Done:** Valid `.xlsx` files import cleanly; exported spreadsheet opens in Excel with accurate totals.

#### Branch 15: `feature/be-aop-logging-and-tests` *(Value-Add Observability & Quality)*
- **Objective:** Add enterprise observability via Spring AOP and comprehensive automated test coverage across services and controllers.
- **How We Achieve It:**
  - Implement `LoggingAspect` and `PerformanceAspect` (`@Around` pointcuts on `com.crypto.tracker.service..*`) logging method entry, completion, exceptions, and execution time in milliseconds.
  - Complete JUnit 5 + Mockito tests covering Auth/JWT, Holdings CRUD, CoinGecko parsing + fallback, `BigDecimal` Gain/Loss calculations, and Alert triggering logic.
  - Export complete Postman collection to `docs/postman_collection.json`.
- **Definition of Done:** `mvn test` passes 100%; AOP execution timing appears cleanly in logs.

#### Branch 16: `feature/fe-import-export-and-polish` *(Frontend Extension & Final QA)*
- **Objective:** Deliver the Excel Import/Export interface, Dark/Light fintech theme toggle, toast feedback, loading skeletons, and responsive mobile polish.
- **How We Achieve It:**
  - Build `ImportExportPage.jsx` with `.xlsx` drag-and-drop upload, import summary card (`importedCount` / `skippedCount`), sample template download, and 1-click **"Export Portfolio Report (.xlsx)"** button.
  - Implement `ThemeContext.jsx` (Dark Mode default for crypto fintech feel + Light Mode toggle persisted in `localStorage`) and global `ToastContext.jsx` notifications.
  - Perform responsive audit (desktop, tablet, mobile) and final `npm run build` verification.
- **Definition of Done:** Zero console errors, zero broken routes, clean `npm run build`, and full end-to-end user journey verified from Register to Excel Export.

---

## 8. Configuration, Security & Reliability Guardrails

1. **Zero Secrets in Git:** Never commit database passwords, JWT secrets, or Gmail App Passwords. Always use environment variable placeholders in `application.properties` and document keys in `.env.example`.
2. **Financial Math Integrity:** Use `BigDecimal` exclusively for all quantities, prices, and P&L calculations (`scale = 8` for quantities/prices, `scale = 2` for USD display totals).
3. **CoinGecko Rate-Limit Protection:** Batch all coins into one API request per cron tick, cache in MySQL/Redis, and gracefully serve last known prices on HTTP `429` or offline errors.
4. **User Data Isolation:** Every holding, alert, transaction, watchlist item, and notification query must filter by `userId` extracted from the verified JWT token—never trust a `userId` sent from the client body.
5. **Merge Safety:** Every feature branch must pass `mvn test` (backend) or `npm run build` (frontend) before being merged into `develop`.

---

## 9. Local Run & Verification Checklist

1. **Start Infrastructure:** Ensure MySQL 8 is running (`CREATE DATABASE crypto_portfolio;`) and Redis is running (if OTP caching is enabled).
2. **Configure Environment:** Copy `backend/.env.example` and `frontend/.env.example` with local credentials.
3. **Run Backend:**
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   - Backend API: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
4. **Run Frontend:**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   - Frontend App: `http://localhost:5173`
5. **End-to-End Smoke Verification:** Register → Login → Verify Live CoinGecko Prices → Add/Edit Holding → Verify Gain/Loss & Allocation Charts → Create Price Alert (`ABOVE`/`BELOW`) → Verify Triggered Alert + Notification Bell + Email → Test Watchlist → Import & Export `.xlsx` Report.
