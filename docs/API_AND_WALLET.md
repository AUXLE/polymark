# Polymarket APIs & Wallet (No Bank Account)

## Are we using Polymarket’s free APIs?

**Yes, by design** – the bot is set up to use Polymarket’s **free** developer APIs:

| API | Purpose | Base URL / docs | Used in code |
|-----|---------|-----------------|--------------|
| **CLOB API** | Order book, prices, place/cancel orders | `https://clob.polymarket.com` | `PolymarketApiClient`, `application-local.yml` |
| **Gamma API** | Market metadata, list/fetch markets | `https://gamma-api.polymarket.com` (see [docs](https://docs.polymarket.com/developers/gamma-markets-api/overview)) | Not yet – price history is from DB; can be added for market discovery |

**Current status:** The **PolymarketApiClient** is a **stub**. It does **not** make real HTTP calls yet:

- With `polymarket.api.sandbox-mode: true` (default): returns dummy data (e.g. price `0.50`, fake order IDs).
- With `sandbox-mode: false`: returns empty/no data until real CLOB (and optionally Gamma) calls are implemented.

So we are **configured** to use Polymarket’s free APIs (CLOB base URL, API key placeholder), but **not yet calling them**; that’s left for a later implementation step.

---

## Bank account vs wallet (buy/sell funding)

Polymarket does **not** use a bank account. It uses:

- A **crypto wallet** (Ethereum/Polygon) with **USDC** to fund trading.
- The CLOB API + wallet **signing** to place/cancel orders (buy/sell).

So there is **no** “bank account” code. The equivalent of “account used to buy/sell” is:

1. **Wallet** – holds USDC and is used to sign orders.  
2. **API key** (optional for some CLOB endpoints) – from Polymarket.

---

## Where is the “buy/sell” and wallet code?

| What | Where | Notes |
|------|--------|--------|
| **Wallet config (dummy OK for now)** | `WalletProperties` (`wallet.private-key`, `wallet.address`) | In `application-local.yml` / `.env`: `WALLET_PRIVATE_KEY`, `WALLET_ADDRESS`. Use dummy values for sandbox; replace with real wallet when going live. |
| **Polymarket API config** | `PolymarketApiProperties` | `polymarket.api.base-url` (CLOB), `polymarket.api.api-key`, `polymarket.api.sandbox-mode`. |
| **Placing orders (buy/sell)** | `OrderExecutor` → `PolymarketApiClient.placeOrder(...)` | Today `placeOrder` is a stub (sandbox only). Real implementation will call CLOB API and use **wallet** (private key) to sign orders. |
| **Fetching price / market data** | `PolymarketApiClient.getMarketPrice(...)` | Stub today. Real implementation can use CLOB (order book) and/or Gamma (market data). |

So:

- **“Bank” = wallet** (no bank account code).
- **Buy/sell** = `OrderExecutor` + `PolymarketApiClient.placeOrder()` (stub; use dummy wallet details until you implement real CLOB calls and replace with real wallet).

---

## Dummy wallet details (replace later)

You can run everything in sandbox with **dummy** wallet values:

- In **`.env`** (or `application-local.yml`):
  - `WALLET_ADDRESS` – e.g. `0x0000000000000000000000000000000000000001` for local/sandbox.
  - `WALLET_PRIVATE_KEY` – leave empty or use a **throwaway** test key (never use a key that holds real funds).

When you implement real CLOB integration:

1. Replace with a real wallet (and optionally API key) in `.env`.
2. Implement real HTTP in `PolymarketApiClient` (getMarketPrice, placeOrder, cancelOrder) using CLOB (and optionally Gamma) docs:  
   https://docs.polymarket.com/developers/CLOB/quickstart  
   https://docs.polymarket.com/developers/gamma-markets-api/overview

---

## Summary

- **APIs:** We are **intended** to use Polymarket’s **free** CLOB (and optionally Gamma) APIs; the client is currently a **stub** (no real HTTP calls).
- **Bank:** There is **no** bank account; funding and buy/sell use a **crypto wallet** (USDC).
- **Buy/sell:** Implemented in **OrderExecutor** + **PolymarketApiClient.placeOrder()** (stub). Wallet is configured via **WalletProperties** (`wallet.private-key`, `wallet.address`). Use dummy details now; replace with a real wallet when you add real API calls.
