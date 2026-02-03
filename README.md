# Polymarket Momentum Bot

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)
![License](https://img.shields.io/badge/License-MIT-blue)

Algorithmic trading bot for Polymarket prediction markets that detects and capitalizes on directional price momentum.

## 🎯 Features

- **Automated Momentum Detection**: Multi-timeframe analysis with persistence validation
- **Dynamic Trailing Stops**: Intelligent position management with profit protection
- **Non-Custodial Trading**: User maintains control of funds via transaction signing
- **Real-time Monitoring**: Spring Boot Actuator with custom trading metrics
- **Risk Management**: Position limits, volatility filters, and slippage protection
- **Production-Ready**: Comprehensive error handling, circuit breakers, and rate limiting

## 🏗️ Architecture

```
┌─────────────────────────────────────────┐
│     Spring Boot Application             │
│                                         │
│  ┌─────────┐  ┌──────────┐  ┌────────┐│
│  │Trading  │  │Analytics │  │ Admin  ││
│  │ Module  │  │  Module  │  │ Module ││
│  └─────────┘  └──────────┘  └────────┘│
│         │           │           │      │
│         └───────────┼───────────┘      │
│                     │                  │
└─────────────────────┼──────────────────┘
                      │
        ┌─────────────┼─────────────┐
        ▼             ▼             ▼
   ┌─────────┐  ┌─────────┐  ┌─────────┐
   │Supabase │  │In-Memory│  │Polymarket│
   │   DB    │  │  Cache  │  │   API   │
   └─────────┘  └─────────┘  └─────────┘
```

## 🚀 Quick Start

### Prerequisites

- **Java 21** JDK (OpenJDK or Oracle)
- **Maven 3.9+**
- **Supabase Account** (free tier: https://supabase.com)
- **Git**

### 1. Clone Repository

```bash
git clone https://github.com/yourusername/polymarket-momentum-bot.git
cd polymarket-momentum-bot
```

### 2. Supabase Setup

1. Create a new project at https://supabase.com
2. Go to **Settings > Database** and copy:
   - Connection String (Pooler)
   - Database Password
3. Go to **Settings > API** and copy:
   - Project URL
   - API Key (anon/public)
   - Service Role Key
4. Run the schema from `docs/TECHNICAL_DESIGN.md` in **SQL Editor**

### 3. Configure Environment

Create `.env` file in project root:

```bash
cp .env.example .env
```

Edit `.env` with your credentials:

```bash
SUPABASE_DB_PASSWORD=your_password
SUPABASE_ANON_KEY=your_anon_key
SUPABASE_SERVICE_ROLE_KEY=your_service_role_key
SUPABASE_URL=https://xxxxx.supabase.co
SUPABASE_DB_HOST=db.xxxxx.supabase.co
```

### 4. Build & Run

```bash
# Build the project
mvn clean install

# Run with local profile
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Or run the JAR
java -jar target/momentum-bot-1.0.0-SNAPSHOT.jar --spring.profiles.active=local
```

### 5. Verify Setup

```bash
# Check health
curl http://localhost:8080/actuator/health

# View metrics
curl http://localhost:8080/actuator/metrics

# Access Swagger UI
open http://localhost:8080/swagger-ui.html
```

## 📊 Monitoring & Metrics

### Actuator Endpoints

| Endpoint | Description |
|----------|-------------|
| `/actuator/health` | Application health status |
| `/actuator/metrics` | All available metrics |
| `/actuator/prometheus` | Prometheus-formatted metrics |
| `/actuator/info` | Application information |
| `/actuator/loggers` | View/change log levels |

### Custom Trading Metrics

```bash
# View active positions
curl http://localhost:8080/actuator/metrics/trading.positions.active

# View signals detected
curl http://localhost:8080/actuator/metrics/trading.signals.detected

# View trade P&L distribution
curl http://localhost:8080/actuator/metrics/trading.trade.pnl

# View API call duration
curl http://localhost:8080/actuator/metrics/trading.api.call.duration
```

### Prometheus Integration

```bash
# Scrape metrics for Prometheus
curl http://localhost:8080/actuator/prometheus

# Filter trading metrics
curl http://localhost:8080/actuator/prometheus | grep ^trading_
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=MomentumDetectorTest

# Run with coverage
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

## 📖 API Documentation

### Swagger UI
Access interactive API documentation at: http://localhost:8080/swagger-ui.html

### REST Endpoints

#### Trading
- `POST /api/v1/trading/signals` - Detect momentum signals
- `POST /api/v1/positions` - Open position
- `GET /api/v1/positions` - List positions
- `GET /api/v1/positions/{id}` - Get position details
- `POST /api/v1/positions/{id}/close` - Close position

#### Analytics
- `GET /api/v1/analytics/performance` - Performance metrics
- `GET /api/v1/analytics/trades` - Trade history

#### Admin
- `GET /api/v1/admin/markets` - List monitored markets
- `POST /api/v1/admin/markets` - Add market to watchlist
- `PUT /api/v1/admin/config` - Update trading configuration

## ⚙️ Configuration

### Trading Parameters

Edit `src/main/resources/application-local.yml`:

```yaml
trading:
  momentum:
    momentum-threshold: 0.02      # 2% minimum momentum
    min-persistence: 0.6          # 60% directional consistency
    max-volatility: 0.15          # 15% maximum volatility
  
  position:
    max-position-size: 100.0      # Maximum position size in USD
    max-positions: 5              # Maximum concurrent positions
    initial-stop-pct: 0.03        # 3% initial stop loss
    trailing-pct: 0.02            # 2% trailing stop distance
```

### Scheduler Configuration

```yaml
trading:
  scheduler:
    market-scan-rate: 30000       # Scan markets every 30s
    position-monitor-rate: 10000  # Monitor positions every 10s
    price-update-rate: 5000       # Update prices every 5s
```

## 🔒 Security

### Best Practices

1. **Never commit `.env` file** - Contains sensitive credentials
2. **Use environment variables** - For all secrets
3. **Enable RLS in Supabase** - Row Level Security for data isolation
4. **Rotate API keys regularly** - Update Polymarket and Supabase keys
5. **Test with small amounts** - Start with minimal capital

### Wallet Security

- Private keys are encrypted at rest
- Transaction signing happens locally
- Non-custodial architecture - you control your funds

## 📈 Trading Strategy

### Core Algorithm

```
M = price(t) - price(t-k)
```

The bot identifies when real information causes directional repricing with persistence:

1. **Signal Detection**: Calculate momentum across multiple timeframes
2. **Validation**: Check persistence, strength, and volatility
3. **Entry**: Open position when all criteria met
4. **Management**: Trail stop dynamically as price moves favorably
5. **Exit**: Close position when trailing stop hit or conditions change

### Risk Management

- **Position Sizing**: Maximum position size and count limits
- **Stop Losses**: Initial and trailing stops on every position
- **Volatility Filter**: Reject signals in high volatility conditions
- **Slippage Protection**: Maximum acceptable slippage on orders

## 🐛 Troubleshooting

### Common Issues

**Cannot connect to Supabase**
```bash
# Verify connection string
echo $SUPABASE_DB_HOST

# Test connection
psql "postgresql://postgres:$SUPABASE_DB_PASSWORD@$SUPABASE_DB_HOST:5432/postgres"
```

**Application won't start**
```bash
# Check Java version
java -version  # Should be 21

# Rebuild
mvn clean install -U

# Check logs
tail -f logs/momentum-bot.log
```

**Tests failing**
```bash
# Clean and rebuild
mvn clean test

# Run with debug
mvn test -X
```

## 📚 Documentation

- [Technical Design Document](docs/TECHNICAL_DESIGN.md)
- [Implementation Plan](IMPLEMENTATION_PLAN.md)
- [API Reference](http://localhost:8080/swagger-ui.html)
- [Supabase Schema](docs/schema.sql)

## 🛣️ Roadmap

### Phase 1: Foundation ✅
- [x] Project setup
- [x] Database integration
- [x] Core entities and repositories

### Phase 2: Core Trading (In Progress)
- [ ] Momentum detection algorithm
- [ ] Position management
- [ ] Order execution
- [ ] Trading orchestration

### Phase 3: Monitoring
- [ ] Custom metrics
- [ ] Performance analytics
- [ ] Prometheus integration

### Phase 4: Testing
- [ ] Unit tests (80% coverage)
- [ ] Integration tests
- [ ] Performance tests

## 🤝 Contributing

Contributions are welcome! Please:

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## ⚠️ Disclaimer

**This software is for educational purposes only. Trading involves substantial risk of loss. Use at your own risk.**

- Not financial advice
- No guarantees of profitability
- Test thoroughly before live trading
- Start with small amounts

## 📞 Support

- **Issues**: https://github.com/yourusername/polymarket-momentum-bot/issues
- **Discussions**: https://github.com/yourusername/polymarket-momentum-bot/discussions

## 🙏 Acknowledgments

- Spring Boot Team
- Polymarket
- Supabase
- Open source community

---

**Built with ☕ and Spring Boot**
