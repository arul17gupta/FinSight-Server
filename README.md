<h1 align="center">🖥️ FinSight-Server</h1>
<p align="center">
  <em>Backend REST API & analytics engine for the FinSight platform</em>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.3-6DB33F?style=flat-square&logo=springboot&logoColor=white"/>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white"/>
  <img src="https://img.shields.io/badge/Python-3.11-3776AB?style=flat-square&logo=python&logoColor=white"/>
</p>

---

## 🔗 FinSight Ecosystem

> **FinSight** is a multi-repo project. See all components:
> - 📦 [**FinSight**](https://github.com/arul17gupta/FinSight) — Umbrella repo & project overview
> - 🖥️ [**FinSight-Server**](https://github.com/arul17gupta/FinSight-Server) — Backend API & analytics *(you are here)*
> - 🎨 [**FinSight-Web**](https://github.com/arul17gupta/FinSight-Web) — Analytics Dashboard
> - 📱 [**FinSight-Android**](https://github.com/arul17gupta/FinSight-Android) — SMS Ingestion Service

---

## ✨ Features

- **Accounts and roles** — Spring Security with JWT sign-in; `USER` (own data only), `ADMIN` (plus the user list) and `DEMO` (read-only)
- **Recruiter demo** — one call (`POST /api/auth/demo`) signs in to a shared read-only account with a year of sample data, no sign-up
- **RESTful API** — CRUD for the signed-in user's transactions, plus filtering by category and date range, with request validation
- **Layered design** — controller → service (interface + implementation) → Spring Data JPA repository
- **Analytics engine** — totals, spending by category and payment method, monthly income vs expense trends
- **Financial health score and tips** — rule-based, from savings rate and top spending category
- **Demo data** — a year of realistic sample data for the demo account, refreshed nightly; other users' data is never touched
- **SMS simulator** — Python script with sample SMS templates from BOI, SBI, HDFC and ICICI
- **Health check** — `/api/health` for Render and the monitoring script

**Roadmap:** budgets with alerts, CSV import/export, LLM-generated spending summaries, per-bank SMS parsers, an API key for the Android app.

## 🏗️ Architecture

```
src/main/java/finance_tracker/backend/
├── modules/
│   ├── auth/               # Users, JWT service and filter, SecurityConfig, sign-up/sign-in
│   ├── admin/              # Admin-only user list
│   ├── transaction/        # Transaction CRUD scoped to the owner, DTO validation
│   ├── analytics/          # Analytics aggregation, health score and tips
│   └── demo/               # Demo account, sample-data generator, nightly refresh
├── core/
│   ├── config/             # CORS configuration
│   └── exception/          # Global error handling: {"error": "..."} for 400/401/403/404/409
└── BackendApplication.java
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- PostgreSQL 12+
- Python 3.8+ (for SMS simulator)

### 1. Database Setup
```bash
createdb finsight_db
```

### 2. Configure
Set the database connection with environment variables (defaults point at a local PostgreSQL):
```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/finsight_db
export SPRING_DATASOURCE_USERNAME=your_username
export SPRING_DATASOURCE_PASSWORD=your_password
```
Optional settings:

| Variable | Default | What it does |
|---|---|---|
| `JWT_SECRET` | random at startup | Signing key for sign-in tokens. Set any long random string so sign-ins survive restarts |
| `JWT_TTL_HOURS` | `24` | How long a sign-in lasts |
| `FINSIGHT_ADMIN_EMAIL` | empty | The account that signs up with this email becomes `ADMIN` |
| `FINSIGHT_DEMO_SEED` | `true` | Refresh the demo account's sample data on startup and nightly |

### 3. Run
```bash
./mvnw spring-boot:run
```
Server starts at `http://localhost:8080`

### 4. Test
```bash
./mvnw test   # unit tests plus role tests against in-memory H2; no database needed
```

### 5. Simulator data (optional)
The simulator posts without signing in, so it needs an API key or token first (not built yet).
```bash
pip install -r requirements.txt
python python_monitor.py --seed --count 30    # Seed 30 days of transactions
python python_monitor.py --real-sms           # Process real BOI SMS samples
```

## 📡 API Endpoints

Everything except the auth and health endpoints needs `Authorization: Bearer <token>`. Errors come back as `{"error": "message"}`.

### Auth
| Method | Endpoint | Description |
|--------|---------|-------------|
| `POST` | `/api/auth/register` | `{name, email, password}` → token, user, permissions |
| `POST` | `/api/auth/login` | `{email, password}` → token, user, permissions |
| `POST` | `/api/auth/demo` | Recruiter view: token for the read-only demo account |
| `GET` | `/api/auth/me` | Current user and permissions, with a fresh token |
| `GET` | `/api/admin/users` | ADMIN only: users with their transaction counts |

### Transactions (the signed-in user's own; writes need USER or ADMIN)
| Method | Endpoint | Description |
|--------|---------|-------------|
| `GET` | `/api/transactions` | List your transactions |
| `GET` | `/api/transactions/{id}` | Get one transaction (404 if missing or not yours) |
| `POST` | `/api/transactions` | Create transaction |
| `PUT` | `/api/transactions/{id}` | Update transaction |
| `DELETE` | `/api/transactions/{id}` | Delete transaction |
| `GET` | `/api/transactions/category/{category}` | Filter by category |
| `GET` | `/api/transactions/date-range?startDate=&endDate=` | Filter by date range |

### Analytics
| Method | Endpoint | Description |
|--------|---------|-------------|
| `GET` | `/api/analytics` | Overall analytics summary |
| `GET` | `/api/analytics/monthly?months=6` | Monthly trends |
| `GET` | `/api/analytics/category/{category}` | Category breakdown |
| `GET` | `/api/analytics/insights` | Health score and spending tips |

### System
| Method | Endpoint | Description |
|--------|---------|-------------|
| `GET` | `/api/health` | Health check |

## 🧪 SMS Simulator

The included Python monitor simulates real Indian bank SMS messages:

```bash
# Parse and send real BOI SMS samples
python python_monitor.py --real-sms

# Continuous simulation (new SMS every 30s)
python python_monitor.py --simulate-sms

# Seed historical data
python python_monitor.py --seed --count 30
```

Includes sample SMS templates from Bank of India, SBI, HDFC and ICICI, parsed with a shared set of regex rules.

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Framework | Spring Boot 3.5.3, Spring Security 6, JJWT |
| Language | Java 17 |
| Database | PostgreSQL + Spring Data JPA |
| Build | Maven |
| Tests | JUnit 5, MockMvc, H2 |
| Code Gen | Lombok |
| Simulator | Python 3 + Requests |

## ☁️ Deployment Guide (Render)

### Step 1: Create a PostgreSQL Database
You can use **[Neon.tech](https://neon.tech)** (100% free PostgreSQL) or Render's PostgreSQL service:
1. Create a database on [Neon.tech](https://neon.tech) or Render.
2. Note your JDBC connection details:
   - **JDBC URL**: `jdbc:postgresql://<host>/<database>?sslmode=require`
   - **Username**: `<username>`
   - **Password**: `<password>`

### Step 2: Deploy FinSight-Server (Backend) on Render
1. Go to [Render Dashboard](https://dashboard.render.com/) and click **New + > Web Service**.
2. Connect your GitHub repository `FinSight-Server`.
3. Configure the service:
   - **Name**: `finsight-server`
   - **Runtime**: `Docker` (or `Java` with build command `./mvnw clean package -DskipTests` and start command `java -Dserver.port=$PORT -jar target/backend-0.0.1-SNAPSHOT.jar`)
   - **Plan**: `Free`
4. Add **Environment Variables**:
   | Key | Value / Example |
   |-----|-----------------|
   | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://<neon-host>/<db>?sslmode=require` |
   | `SPRING_DATASOURCE_USERNAME` | `<db-username>` |
   | `SPRING_DATASOURCE_PASSWORD` | `<db-password>` |
   | `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` |
   | `JAVA_TOOL_OPTIONS` | `-Xmx380m -Xms256m` |
   | `JWT_SECRET` | any long random string (keeps people signed in across restarts) |
   | `FINSIGHT_ADMIN_EMAIL` | optional: your email, to become ADMIN when you sign up |
5. Click **Create Web Service**.
6. Once deployed, test your health check at: `https://<your-service>.onrender.com/api/health`

---

## 🐳 Self-Hosted Deployment (Docker Compose)

To run the entire backend and a PostgreSQL database locally or on a VPS:

```bash
docker-compose up -d --build
```

- Backend runs at: `http://localhost:8080`
- PostgreSQL runs at: `localhost:5432`

---

## 📄 License

MIT License — see [LICENSE](LICENSE) for details.

