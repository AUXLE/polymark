# Technical Design Document
## Polymarket Momentum/Repricing Detection Bot
### Spring Boot Implementation - Local Development Setup

---

**Document Version:** 1.1 (Local Setup)  
**Date:** February 2, 2026  
**Author:** Technical Architecture Team  
**Status:** Local Development Configuration  

---

## Table of Contents

1. [Executive Summary](#executive-summary)
2. [Local Setup Overview](#local-setup-overview)
3. [Architecture Design (Local)](#architecture-design-local)
4. [Technology Stack (Local)](#technology-stack-local)
5. [Component Design](#component-design)
6. [Data Models](#data-models)
7. [API Design](#api-design)
8. [Database Schema (Supabase)](#database-schema-supabase)
9. [Security Architecture](#security-architecture)
10. [Local Development Setup](#local-development-setup)
11. [Testing Strategy](#testing-strategy)
12. [Future Enhancements](#future-enhancements)

---

## Executive Summary

### Project Overview

The Polymarket Momentum Bot is a production-grade algorithmic trading system designed to detect and capitalize on directional price momentum in prediction markets. This document focuses on **local development setup** using Supabase as the database backend.

### Key Objectives

- **Automated Trading**: Detect momentum signals and execute trades automatically
- **Risk Management**: Implement dynamic trailing stops and position limits
- **Non-Custodial**: Maintain user control of funds through transaction signing
- **Local-First**: Simplified setup for rapid development and testing
- **Supabase Integration**: Leverage Supabase for database, auth, and real-time features

### Core Strategy

**Mathematical Formula:** `M = price(t) - price(t-k)`

The bot identifies when real information causes directional repricing with persistence, entering positions with momentum and exiting via trailing stops.

---

## Local Setup Overview

### Simplified Architecture (Local Development)

```
┌─────────────────────────────────────────────────────────────────┐
│                    Spring Boot Application                       │
│                         (Port 8080)                              │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   Trading    │    │  Analytics   │    │   Admin      │
│   Module     │    │   Module     │    │   Module     │
└──────────────┘    └──────────────┘    └──────────────┘
        │                     │                     │
        └─────────────────────┼─────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
        ▼                     ▼                     ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   Supabase   │    │  Local Cache │    │   H2 DB      │
│  PostgreSQL  │    │   (In-Memory)│    │  (Optional)  │
└──────────────┘    └──────────────┘    └──────────────┘
```

### System Components (Local)

1. **Single Spring Boot Application**: Monolith for local development
2. **Supabase**: Cloud PostgreSQL database with auth and real-time
3. **In-Memory Cache**: Simple caching without Redis dependency
4. **H2 Database**: Optional for testing without Supabase connection

---

## Architecture Design (Local)

### Monolith Structure

Instead of microservices, we use a modular monolith with clear package separation:

```
com.polymarket.bot
├── config/              # Configuration classes
├── controller/          # REST controllers
│   ├── TradingController
│   ├── AnalyticsController
│   └── AdminController
├── service/             # Business logic
│   ├── momentum/
│   │   └── MomentumDetector
│   ├── position/
│   │   └── PositionManager
│   ├── execution/
│   │   └── OrderExecutor
│   └── analytics/
│       └── PerformanceAnalyzer
├── repository/          # Data access
│   ├── PositionRepository
│   ├── OrderRepository
│   └── PriceHistoryRepository
├── entity/              # JPA entities
│   ├── Position
│   ├── Order
│   ├── PricePoint
│   └── User
└── dto/                 # Data transfer objects
```

---

## Technology Stack (Local)

### Core Technologies

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| Framework | Spring Boot | 3.2.x | Application framework |
| Build Tool | Maven | 3.9.x | Dependency management |
| Language | Java | 21 LTS | Programming language |
| Database | Supabase (PostgreSQL) | Latest | Cloud database |
| Cache | Caffeine | 3.1.x | In-memory caching |
| Auth | Supabase Auth | Latest | Authentication |
| Security | Spring Security | 6.2.x | Authorization |
| Metrics | Micrometer | Latest | Application metrics |
| Logging | Logback | Latest | Logging framework |
| Testing DB | H2 | Latest | In-memory test database |

---

## Component Design

### 1. Momentum Detection Module

#### MomentumDetector

- **Input**: Market ID, price history
- **Output**: `Optional<MomentumSignal>`
- **Logic**: 
  - `M = price(t) - price(t-k)` across multiple lookback periods
  - Calculate persistence (directional consistency)
  - Calculate volatility
  - Validate against thresholds (momentum, persistence, volatility)
  - Return signal with direction (UP/DOWN), strength, and recommended side

#### Configuration Properties

```yaml
trading.momentum:
  lookback-periods: 5,10,20
  momentum-threshold: 0.02
  persistence-window: 3
  volatility-window: 20
  min-persistence: 0.6
  min-strength: 0.3
  max-volatility: 0.15
  max-lookback: 30
  min-history-size: 25
```

### 2. Position Management Module

#### PositionManager

- Open positions within limits (max size, max count)
- Close positions (trailing stop, manual, signal reversal)
- Update positions with current prices and P&L
- Optimistic locking for concurrent updates

#### TrailingStopManager

- Calculate initial stop loss: `entry ± (entry * initialStopPct)`
- Trail stop when profit exceeds `minProfitToTrail`
- For YES: trail stop upward as price rises
- For NO: trail stop downward as price falls
- Check if stop hit for exit decision

#### Configuration Properties

```yaml
trading.position:
  max-position-size: 100.0
  max-positions: 5
  initial-stop-pct: 0.03
  trailing-pct: 0.02
  min-profit-to-trail: 0.01
```

### 3. Order Execution Module

#### OrderExecutor

- Place market/limit orders via Polymarket CLOB API
- Sign transactions with user's wallet (non-custodial)
- Validate slippage
- Poll for order confirmation
- Retry with exponential backoff
- Circuit breaker for API failures

---

## Data Models

### Entity Definitions

| Entity | Description | Key Fields |
|--------|-------------|------------|
| User | Trading bot user | id, email, walletAddress, maxPositionSize, maxPositions |
| Position | Active or closed position | marketId, side, entryPrice, size, trailingStop, status |
| Order | Buy/sell order | positionId, side, orderType, price, size, status |
| PricePoint | Historical price | marketId, price, timestamp |
| PerformanceMetrics | Cached performance stats | userId, periodStart, periodEnd, totalPnl, winRate |

### Enums

- **PositionSide**: YES, NO
- **PositionStatus**: PENDING, ACTIVE, CLOSED, FAILED, REJECTED
- **OrderType**: LIMIT, MARKET
- **OrderStatus**: PENDING, SUBMITTED, FILLED, CANCELLED, FAILED
- **Direction**: UP, DOWN

---

## API Design

### REST API Endpoints

#### Trading
- `POST /api/v1/trading/signals` - Detect momentum signals for market
- `POST /api/v1/positions` - Open new position
- `GET /api/v1/positions` - List positions (filtered by user, status)
- `GET /api/v1/positions/{id}` - Get position details
- `POST /api/v1/positions/{id}/close` - Close position

#### Analytics
- `GET /api/v1/analytics/performance` - Performance metrics
- `GET /api/v1/analytics/trades` - Trade history

#### Admin
- `GET /api/v1/admin/markets` - List monitored markets
- `POST /api/v1/admin/markets` - Add market to watchlist
- `PUT /api/v1/admin/config` - Update trading configuration

---

## Database Schema (Supabase)

### Supabase Setup

1. **Create Supabase Project**: Go to https://supabase.com and create a new project
2. **Get Connection String**: From Settings > Database (use **Connection pooling** for port 6543)
3. **Enable Row Level Security (RLS)**: For multi-tenant support

### Schema SQL (Run in Supabase SQL Editor)

```sql
-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Users table (can integrate with Supabase Auth)
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    auth_user_id UUID REFERENCES auth.users(id),
    email VARCHAR(255) UNIQUE NOT NULL,
    wallet_address VARCHAR(42) UNIQUE,
    encrypted_private_key TEXT,
    max_position_size DECIMAL(10,2) NOT NULL DEFAULT 100.00,
    max_positions INTEGER NOT NULL DEFAULT 5,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Positions table
CREATE TABLE positions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    market_id VARCHAR(100) NOT NULL,
    token_id VARCHAR(100),
    side VARCHAR(10) NOT NULL CHECK (side IN ('YES', 'NO')),
    entry_price DECIMAL(10,8) NOT NULL,
    exit_price DECIMAL(10,8),
    entry_time TIMESTAMP WITH TIME ZONE NOT NULL,
    exit_time TIMESTAMP WITH TIME ZONE,
    size DECIMAL(10,2) NOT NULL,
    trailing_stop DECIMAL(10,8) NOT NULL,
    highest_price DECIMAL(10,8),
    lowest_price DECIMAL(10,8),
    unrealized_pnl DECIMAL(10,2),
    realized_pnl DECIMAL(10,2),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'ACTIVE', 'CLOSED', 'FAILED', 'REJECTED')),
    close_reason VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version BIGINT NOT NULL DEFAULT 0
);

-- Orders table
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    position_id BIGINT NOT NULL REFERENCES positions(id) ON DELETE CASCADE,
    market_id VARCHAR(100) NOT NULL,
    side VARCHAR(10) NOT NULL CHECK (side IN ('BUY', 'SELL')),
    order_type VARCHAR(10) NOT NULL CHECK (order_type IN ('LIMIT', 'MARKET')),
    price DECIMAL(10,8) NOT NULL,
    size DECIMAL(10,2) NOT NULL,
    external_order_id VARCHAR(100),
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'SUBMITTED', 'FILLED', 'CANCELLED', 'FAILED')),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Price history table
CREATE TABLE price_history (
    id BIGSERIAL PRIMARY KEY,
    market_id VARCHAR(100) NOT NULL,
    price DECIMAL(10,8) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Performance metrics table
CREATE TABLE performance_metrics (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    period_start TIMESTAMP WITH TIME ZONE NOT NULL,
    period_end TIMESTAMP WITH TIME ZONE NOT NULL,
    total_pnl DECIMAL(10,2),
    trades_count INTEGER,
    wins_count INTEGER,
    losses_count INTEGER,
    win_rate DECIMAL(5,4),
    profit_factor DECIMAL(10,4),
    max_drawdown DECIMAL(10,4),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, period_start, period_end)
);

-- Indexes (JPA entities use same names; partial indexes below require manual run – Hibernate creates full indexes)
CREATE INDEX idx_positions_user_status ON positions(user_id, status) WHERE status = 'ACTIVE';
CREATE INDEX idx_positions_market_status ON positions(market_id, status);
CREATE INDEX idx_orders_position ON orders(position_id);
CREATE INDEX idx_orders_external ON orders(external_order_id) WHERE external_order_id IS NOT NULL;
CREATE INDEX idx_price_history_market_time ON price_history(market_id, timestamp DESC);
-- Optional: UNIQUE(market_id, timestamp) on price_history if one price point per market per timestamp is desired

-- updated_at trigger
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_positions_updated_at BEFORE UPDATE ON positions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_orders_updated_at BEFORE UPDATE ON orders
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Row Level Security (RLS)
ALTER TABLE positions ENABLE ROW LEVEL SECURITY;
ALTER TABLE orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE performance_metrics ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view own positions" ON positions FOR SELECT
    USING (auth.uid() = (SELECT auth_user_id FROM users WHERE id = user_id));
CREATE POLICY "Users can view own orders" ON orders FOR SELECT
    USING (auth.uid() = (SELECT auth_user_id FROM users WHERE id = (SELECT user_id FROM positions WHERE id = position_id)));
CREATE POLICY "Users can view own metrics" ON performance_metrics FOR SELECT
    USING (auth.uid() = (SELECT auth_user_id FROM users WHERE id = user_id));
```

### Supabase Real-time Setup

```sql
ALTER PUBLICATION supabase_realtime ADD TABLE positions;
```

---

## Security Architecture

### Supabase Authentication Integration

- JWT verification of Supabase tokens in `Authorization: Bearer <token>`
- Map `auth.uid()` to user record for RLS
- Admin endpoints require `ROLE_ADMIN`

### Non-Custodial Design

- User's private key encrypted at rest
- Transaction signing happens locally
- Funds never held by the bot

---

## Local Development Setup

### Prerequisites

- Java 21 JDK
- Maven 3.9+
- Git
- Supabase Account (free tier)

### Quick Start

1. Clone repository
2. Create Supabase project and run schema SQL
3. Create `.env` with credentials (see `.env.example`)
4. Build: `mvn clean install`
5. Run: `mvn spring-boot:run -Dspring-boot.run.profiles=local`
6. Verify: `curl http://localhost:8080/actuator/health`

---

## Testing Strategy

### Unit Testing with H2

- Use `@ActiveProfiles("test")` and H2 in-memory database
- Mock external APIs (Polymarket)
- Test momentum algorithm with synthetic price data
- Test trailing stop calculations

### Integration Testing

- Test with real Supabase connection (optional)
- Test full trading cycle
- Test repository queries and transactions

---

## Future Enhancements

### Phase 1: Production Scale
- Microservices architecture
- Apache Kafka for event streaming
- Redis for distributed caching
- Kubernetes deployment
- CI/CD pipeline

### Phase 2: Advanced Features
- Multiple strategy support
- Machine learning signal enhancement
- Advanced risk management
- Portfolio optimization
- Backtesting framework

### Phase 3: Infrastructure
- Prometheus + Grafana monitoring
- ELK stack for centralized logging
- Distributed tracing with Jaeger
- Auto-scaling configuration

### Phase 4: Enterprise
- Multi-user SaaS platform
- Subscription management
- Advanced analytics dashboard
- Mobile app integration

---

## Document Revision History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 2026-02-02 | Architecture Team | Initial design document |
| 1.1 | 2026-02-02 | Architecture Team | Local setup with Supabase |

---

**END OF DOCUMENT**
