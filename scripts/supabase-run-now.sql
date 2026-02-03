-- =============================================================================
-- Polymarket Momentum Bot – Run in Supabase SQL Editor
-- Run this once to create schema + seed test data. Safe to re-run (seed resets).
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 1. EXTENSION
-- -----------------------------------------------------------------------------
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- -----------------------------------------------------------------------------
-- 2. TABLES (skip if you already created them via Hibernate or earlier run)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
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

CREATE TABLE IF NOT EXISTS positions (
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

CREATE TABLE IF NOT EXISTS orders (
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

CREATE TABLE IF NOT EXISTS price_history (
    id BIGSERIAL PRIMARY KEY,
    market_id VARCHAR(100) NOT NULL,
    price DECIMAL(10,8) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS performance_metrics (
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

-- -----------------------------------------------------------------------------
-- 3. INDEXES
-- -----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_positions_user_status ON positions(user_id, status) WHERE status = 'ACTIVE';
CREATE INDEX IF NOT EXISTS idx_positions_market_status ON positions(market_id, status);
CREATE INDEX IF NOT EXISTS idx_positions_entry_time ON positions(entry_time);
CREATE INDEX IF NOT EXISTS idx_orders_position ON orders(position_id);
CREATE INDEX IF NOT EXISTS idx_orders_external ON orders(external_order_id) WHERE external_order_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders(created_at);
CREATE INDEX IF NOT EXISTS idx_price_history_market_time ON price_history(market_id, timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_performance_user_id ON performance_metrics(user_id);
CREATE INDEX IF NOT EXISTS idx_performance_period ON performance_metrics(period_start, period_end);
CREATE UNIQUE INDEX IF NOT EXISTS idx_user_email ON users(email);
CREATE UNIQUE INDEX IF NOT EXISTS idx_user_wallet ON users(wallet_address);

-- -----------------------------------------------------------------------------
-- 4. UPDATED_AT TRIGGERS
-- -----------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS update_users_updated_at ON users;
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_positions_updated_at ON positions;
CREATE TRIGGER update_positions_updated_at BEFORE UPDATE ON positions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_orders_updated_at ON orders;
CREATE TRIGGER update_orders_updated_at BEFORE UPDATE ON orders
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- -----------------------------------------------------------------------------
-- 5. ROW LEVEL SECURITY (optional – skip if your app uses service_role key)
-- -----------------------------------------------------------------------------
ALTER TABLE positions ENABLE ROW LEVEL SECURITY;
ALTER TABLE orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE performance_metrics ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can view own positions" ON positions;
CREATE POLICY "Users can view own positions" ON positions FOR SELECT
    USING (auth.uid() = (SELECT auth_user_id FROM users WHERE id = user_id));

DROP POLICY IF EXISTS "Users can view own orders" ON orders;
CREATE POLICY "Users can view own orders" ON orders FOR SELECT
    USING (auth.uid() = (SELECT auth_user_id FROM users WHERE id = (SELECT user_id FROM positions WHERE id = position_id)));

DROP POLICY IF EXISTS "Users can view own metrics" ON performance_metrics;
CREATE POLICY "Users can view own metrics" ON performance_metrics FOR SELECT
    USING (auth.uid() = (SELECT auth_user_id FROM users WHERE id = user_id));

-- -----------------------------------------------------------------------------
-- 6. SEED TEST DATA (for Postman / API testing)
-- -----------------------------------------------------------------------------
INSERT INTO users (id, email, max_position_size, max_positions, active, role)
VALUES (1, 'test@local.dev', 100.00, 5, true, 'USER')
ON CONFLICT (id) DO UPDATE SET email = EXCLUDED.email, updated_at = NOW();

DELETE FROM price_history WHERE market_id = 'test-market-signal';
INSERT INTO price_history (market_id, price, timestamp)
SELECT
  'test-market-signal',
  0.45 + (30 - gs.n) * (0.58 - 0.45) / 29.0,
  NOW() - (gs.n || ' minutes')::INTERVAL
FROM generate_series(0, 29) AS gs(n);

DELETE FROM positions WHERE market_id = 'test-market-signal' AND user_id = 1;
INSERT INTO positions (
  user_id, market_id, side, entry_price, entry_time, size, trailing_stop,
  highest_price, lowest_price, unrealized_pnl, status, version
)
VALUES (
  1, 'test-market-signal', 'YES', 0.50, NOW() - INTERVAL '1 hour',
  10.00, 0.49, 0.52, 0.50, 0.20, 'ACTIVE', 0
);

-- -----------------------------------------------------------------------------
-- 7. SHOW POSITION ID FOR POSTMAN
-- -----------------------------------------------------------------------------
SELECT id AS position_id FROM positions WHERE user_id = 1 AND market_id = 'test-market-signal' ORDER BY id DESC LIMIT 1;

-- Done. Use in Postman:
--   GET /api/v1/trading/signals/test-market-signal  -> 200 + signal
--   GET /api/v1/trading/positions?userId=1          -> 200 + list
--   GET /api/v1/trading/positions/<position_id>    -> 200 + position (use position_id from query above)
