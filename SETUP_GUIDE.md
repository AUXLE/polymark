# Polymarket Momentum Bot - Setup Guide

This guide will help you set up the development environment and run the application locally.

---

## Prerequisites

### Required Software

1. **Java 21 JDK**
   ```bash
   # Check if installed
   java -version
   
   # Download from:
   # - https://adoptium.net/ (Temurin)
   # - https://www.oracle.com/java/technologies/downloads/
   ```

2. **Maven 3.9+**
   ```bash
   # Check if installed
   mvn -version
   
   # Download from:
   # - https://maven.apache.org/download.cgi
   
   # Windows: Add to PATH
   # setx PATH "%PATH%;C:\path\to\maven\bin"
   ```

3. **Git**
   ```bash
   # Check if installed
   git --version
   
   # Download from:
   # - https://git-scm.com/downloads
   ```

4. **IDE (Optional but Recommended)**
   - IntelliJ IDEA Community/Ultimate
   - Eclipse
   - VS Code with Java extensions

---

## Step 1: Supabase Setup

### 1.1 Create Supabase Project

1. Go to https://supabase.com
2. Sign up/login
3. Click "New Project"
4. Fill in details:
   - **Name:** polymarket-bot
   - **Database Password:** (save this!)
   - **Region:** Choose closest to you
5. Wait for project to be created (~2 minutes)

### 1.2 Get Connection Details

**Database Credentials:**
1. Go to **Settings > Database**
2. Scroll to "Connection String"
3. Copy:
   - **Host:** `db.xxxxxxxxxxxxx.supabase.co`
   - **Database Password:** (from step 1.1)

**API Credentials:**
1. Go to **Settings > API**
2. Copy:
   - **Project URL:** `https://xxxxxxxxxxxxx.supabase.co`
   - **anon/public key:** `eyJhbG...`
   - **service_role key:** `eyJhbG...` (keep secret!)

### 1.3 Run Database Schema

1. Go to **SQL Editor** in Supabase dashboard
2. Open `TECHNICAL_DESIGN.md` in this project
3. Copy the entire SQL schema section (search for "Schema SQL")
4. Paste into SQL Editor
5. Click "Run"
6. Verify tables created: Go to **Table Editor**

---

## Step 2: Project Setup

### 2.1 Clone Repository

```bash
# If you haven't already
cd c:\Auxle 24

# Or clone from git
git clone https://github.com/yourusername/polymarket-momentum-bot.git
cd polymarket-momentum-bot
```

### 2.2 Configure Environment

Create `.env` file in project root:

```bash
# Copy template
cp .env.example .env

# Edit .env (use Notepad, VS Code, etc.)
```

Fill in your Supabase credentials:

```bash
# Supabase Configuration
# Database - use pooler (port 6543) from Settings > Database > Connection pooling
SUPABASE_DB_HOST=aws-0-<region>.pooler.supabase.com
SUPABASE_DB_PORT=6543
SUPABASE_DB_USER=postgres.<project-ref>
SUPABASE_DB_PASSWORD=your_database_password

# API - from Settings > API (Publishable = anon, Secret = service role)
SUPABASE_URL=https://<project-ref>.supabase.co
SUPABASE_ANON_KEY=your_anon_key
SUPABASE_SERVICE_ROLE_KEY=your_service_role_key
# Or use: SUPABASE_PUBLISHABLE_KEY=... and SUPABASE_SECRET_KEY=...

# Optional: Polymarket API (free for developers - CLOB/Gamma). Currently stub; use sandbox.
POLYMARKET_API_KEY=

# Optional: Wallet (NOT a bank - Polymarket uses USDC + crypto wallet). Use dummy for sandbox; replace later.
# Example dummy for local only: WALLET_ADDRESS=0x0000000000000000000000000000000000000001
WALLET_PRIVATE_KEY=
WALLET_ADDRESS=
```

See **docs/API_AND_WALLET.md** for: which Polymarket APIs we use (free CLOB/Gamma), current stub status, and wallet vs bank (no bank account; buy/sell uses wallet + OrderExecutor).

---

## Step 3: Build and Run

### 3.1 Build Project

```bash
# Install dependencies and compile
mvn clean install

# This will:
# - Download all dependencies (~200MB first time)
# - Compile Java code
# - Run tests (if any)
# - Create target/ directory with JAR file

# Expected output:
# [INFO] BUILD SUCCESS
```

**Troubleshooting Build:**

If you get errors:

```bash
# Clear Maven cache
mvn dependency:purge-local-repository

# Rebuild
mvn clean install -U

# Skip tests if failing
mvn clean install -DskipTests
```

### 3.2 Run Application

```bash
# Method 1: Using Maven
mvn spring-boot:run "-Dspring-boot.run.profiles=local"

# Method 2: Using JAR
java -jar target/momentum-bot-1.0.0-SNAPSHOT.jar --spring.profiles.active=local

# Expected output:
#   .   ____          _            __ _ _
#  /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
# ( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
#  \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
#   '  |____| .__|_| |_|_| |_\__, | / / / /
#  =========|_|==============|___/=/_/_/_/
#  :: Spring Boot ::                (v3.2.2)
#
# ...
# Started PolymarketBotApplication in X.XXX seconds
```

### 3.3 Verify Application is Running

Open a new terminal/command prompt:

```bash
# Health check
curl http://localhost:8080/actuator/health

# Expected response:
# {"status":"UP"}

# View all metrics
curl http://localhost:8080/actuator/metrics

# View info
curl http://localhost:8080/actuator/info
```

Or open in browser:
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Health:** http://localhost:8080/actuator/health
- **Metrics:** http://localhost:8080/actuator/metrics

---

## Step 4: Verify Database Connection

### 4.1 Check Database Health

```bash
# Should show database connection status
curl http://localhost:8080/actuator/health | jq .
```

Expected output:
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    }
  }
}
```

### 4.2 Verify Tables in Supabase

1. Go to Supabase dashboard
2. Click **Table Editor**
3. You should see tables:
   - `users`
   - `positions`
   - `orders`
   - `price_history`
   - `performance_metrics`

---

## Step 5: IDE Setup (Optional)

### IntelliJ IDEA

1. **Open Project:**
   - File > Open > Select `c:\Auxle 24`
   - Wait for Maven import

2. **Configure Java 21:**
   - File > Project Structure
   - Project SDK: Java 21
   - Language Level: 21

3. **Enable Lombok:**
   - File > Settings > Plugins
   - Search "Lombok"
   - Install and restart

4. **Run Configuration:**
   - Run > Edit Configurations
   - Add "Spring Boot"
   - Main class: `com.polymarket.bot.PolymarketBotApplication`
   - Active profiles: `local`
   - Click Run

### VS Code

1. **Install Extensions:**
   - Java Extension Pack
   - Spring Boot Extension Pack
   - Lombok Annotations Support

2. **Open Project:**
   - File > Open Folder > Select `c:\Auxle 24`

3. **Run:**
   - Press F5
   - Select "Java"
   - Select Main class

---

## Step 6: Test the Setup

### 6.1 Run Unit Tests (When Available)

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=MomentumDetectorTest

# Run with coverage
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

### 6.2 Check Logs

Logs are written to:
- **Console:** Real-time output
- **File:** `logs/momentum-bot.log`

```bash
# Tail logs (PowerShell)
Get-Content logs/momentum-bot.log -Wait -Tail 50

# Tail logs (Git Bash)
tail -f logs/momentum-bot.log
```

---

## Phase 2: Run and Test (Core Trading Logic)

Use this section to run the application and manually test Phase 2 endpoints (momentum signals, positions, analytics).

### Prerequisites

- Java 17 installed (`java -version`)
- `.env` in project root with Supabase credentials (see Step 2.2)
- Supabase schema applied (see Step 1.3)

### 1. Build

From the project root (`c:\Auxle 24`):

```powershell
# Windows (use Maven Wrapper; no need for global Maven)
.\mvnw.cmd clean install

# Or if Maven is on PATH:
mvn clean install
```

Expect `BUILD SUCCESS`. To skip tests: `.\mvnw.cmd clean install -DskipTests`.

### 2. Run the application

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Or with global Maven:

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

- **Profile `local`** uses `application-local.yml` (Supabase, sandbox mode, relaxed security).
- Wait until you see: `Started PolymarketBotApplication in ... seconds`.

### 3. Quick health check

In a **new** terminal:

**PowerShell (recommended – no script warning, clean JSON):**
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health" -UseBasicParsing
```

**Or use `curl.exe`** (if installed) to get raw JSON:
```powershell
curl.exe http://localhost:8080/actuator/health
```

Note: In PowerShell, `curl` is an alias for `Invoke-WebRequest` and can show a script-execution prompt; use `Invoke-RestMethod -UseBasicParsing` or `curl.exe` to avoid it.

Expected: `{"status":"UP"}` (and DB details if configured).

### 4. Test Phase 2 API endpoints

All Phase 2 APIs are under `/api/v1/` and are open in local profile. Use `Invoke-RestMethod -UseBasicParsing` in PowerShell for clean JSON output.

**Momentum signal for a market** (replace `MARKET_ID` with any string for stub; real ID when integrated):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/trading/signals/any-market-id" -UseBasicParsing
```
- Returns 200 + JSON signal if momentum is detected, or 204 No Content (empty).

**List positions** (default `userId=1`):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/trading/positions?userId=1" -UseBasicParsing
```
- Returns JSON array of positions (often `[]` when none exist).

**Get one position** (use a real position ID from DB or from list above):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/trading/positions/1" -UseBasicParsing
```
- Returns 200 + position JSON, or **404 Not Found** when no position with that ID exists (expected with an empty DB).

**Performance summary** (default `userId=1`):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/analytics/performance?userId=1" -UseBasicParsing
```
- Returns JSON with `userId`, `realizedPnl`, `unrealizedPnl`, `totalPnl` (e.g. all zeros when no trades).

### 5. Swagger UI (interactive testing)

Open in a browser:

- **Swagger UI:** http://localhost:8080/swagger-ui.html

Use the **Trading** and **Analytics** tags to try the same endpoints from the UI.

### 6. Run tests (when present)

```powershell
# Run all tests
.\mvnw.cmd test

# Run a specific test class
.\mvnw.cmd test -Dtest=YourTestClass
```

Phase 2 temporary tests were removed after validation; add new tests under `src/test/java` and run with the commands above.

### 7. Stop the application

In the terminal where the app is running, press **Ctrl+C**.

---

## Common Issues & Solutions

### Issue: "mvn: command not found"

**Solution:**
```bash
# Windows: Add Maven to PATH
setx PATH "%PATH%;C:\path\to\maven\bin"

# Restart terminal and verify
mvn -version
```

### Issue: "Cannot connect to Supabase"

**Solution:**
```bash
# 1. Check .env file has correct credentials
# 2. Verify Supabase project is running (check dashboard)
# 3. Check connection string format in application-local.yml
# 4. Test connection manually:

# Install psql (PostgreSQL client)
# Then:
psql "postgresql://postgres:YOUR_PASSWORD@db.xxxxx.supabase.co:5432/postgres"
```

### Issue: "Port 8080 already in use"

**Solution:**
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process
taskkill /PID <pid> /F

# Or change port in application-local.yml:
server:
  port: 8081
```

### Issue: "JPA validation errors"

**Solution:**
```bash
# Ensure schema is created in Supabase
# Check that ddl-auto is set to 'validate' in application-local.yml
# Re-run schema SQL in Supabase SQL editor
```

### Issue: "Lombok not working"

**Solution:**
```bash
# IntelliJ: Install Lombok plugin
# Eclipse: Download lombok.jar and run it
# VS Code: Install Lombok extension

# Verify Lombok in pom.xml:
# Should be in dependencies with scope=provided
```

---

## Development Workflow

### Starting Development

```bash
# 1. Pull latest code
git pull

# 2. Clean build
mvn clean install

# 3. Run application
mvn spring-boot:run "-Dspring-boot.run.profiles=local"

# 4. In another terminal, tail logs
tail -f logs/momentum-bot.log

# 5. Make changes to code
# 6. Restart application to see changes
```

### Making Changes

1. Edit code in IDE
2. Save files
3. Restart application (Ctrl+C, then re-run)
4. Test changes via Swagger UI or curl
5. Check logs for errors

### Running Tests

```bash
# Before committing
mvn clean test

# Ensure all tests pass
# Fix any failures before pushing
```

---

## Next Steps

Now that your environment is set up:

1. **Explore the Code:**
   - Look at entity classes in `src/main/java/com/polymarket/bot/entity/`
   - Check configuration in `src/main/java/com/polymarket/bot/config/`

2. **Read Documentation:**
   - `IMPLEMENTATION_PLAN.md` - Full implementation roadmap
   - `TECHNICAL_DESIGN.md` - System architecture
   - `PHASE1_COMPLETE.md` - What's done so far

3. **Start Phase 2:**
   - Implement momentum detection
   - Create position management
   - Add order execution

4. **Test Incrementally:**
   - Write unit tests as you code
   - Test each component independently
   - Verify with integration tests

---

## Useful Commands Reference

```bash
# Build
mvn clean install              # Full build
mvn clean install -DskipTests  # Skip tests
mvn clean package              # Create JAR

# Run
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
java -jar target/momentum-bot-1.0.0-SNAPSHOT.jar --spring.profiles.active=local

# Test
mvn test                       # All tests
mvn test -Dtest=ClassName      # Specific test
mvn verify                     # Integration tests

# Dependencies
mvn dependency:tree            # Show dependency tree
mvn dependency:purge-local-repository  # Clear cache

# Coverage
mvn clean test jacoco:report   # Generate coverage

# Actuator
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/prometheus
curl http://localhost:8080/actuator/info
```

---

## Support

If you encounter issues:

1. Check this guide's "Common Issues" section
2. Search logs for error messages
3. Check Supabase dashboard for database issues
4. Refer to `IMPLEMENTATION_PLAN.md` for detailed specs

---

**Setup Complete! You're ready to develop.** 🚀
