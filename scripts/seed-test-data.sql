-- Seed test data for Postman / API testing
-- Run this in Supabase SQL Editor to get 200 responses from:
--   GET /api/v1/trading/signals/test-market-signal
--   GET /api/v1/trading/positions/1

-- 1. Ensure user id=1 exists (required for positions)
INSERT INTO users (id, email, max_position_size, max_positions, active, role)
VALUES (1, 'test@local.dev', 100.00, 5, true, 'USER')
ON CONFLICT (id) DO NOTHING;

-- If your schema uses SERIAL and already has rows, use this instead to avoid id conflict:
-- INSERT INTO users (email, max_position_size, max_positions, active, role)
-- SELECT 'test@local.dev', 100.00, 5, true, 'USER'
-- WHERE NOT EXISTS (SELECT 1 FROM users WHERE id = 1);

-- 2. Price history for market "test-market-signal" (30 points, rising trend so momentum signal triggers)
-- Clear existing so we have a known state (optional)
DELETE FROM price_history WHERE market_id = 'test-market-signal';

INSERT INTO price_history (market_id, price, timestamp)
SELECT
  'test-market-signal',
  0.45 + (30 - gs.n) * (0.58 - 0.45) / 29.0,
  NOW() - (gs.n || ' minutes')::INTERVAL
FROM generate_series(0, 29) AS gs(n);

-- 3. One position for user 1 (so GET /positions/1 returns 200)
-- Remove existing test position if re-running
DELETE FROM positions WHERE market_id = 'test-market-signal' AND user_id = 1;

INSERT INTO positions (
  user_id, market_id, side, entry_price, entry_time, size, trailing_stop,
  highest_price, lowest_price, unrealized_pnl, status, version
)
VALUES (
  1,
  'test-market-signal',
  'YES',
  0.50,
  NOW() - INTERVAL '1 hour',
  10.00,
  0.49,
  0.52,
  0.50,
  0.20,
  'ACTIVE',
  0
);

-- Show the position id to use in Postman (e.g. Get position by ID)
SELECT id AS position_id FROM positions WHERE user_id = 1 AND market_id = 'test-market-signal' ORDER BY id DESC LIMIT 1;

-- After running:
-- GET .../api/v1/trading/signals/test-market-signal  -> 200 + signal JSON
-- GET .../api/v1/trading/positions/<position_id>      -> 200 + position JSON (use position_id from query above)
