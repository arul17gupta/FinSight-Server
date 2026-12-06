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

- **RESTful API** — CRUD for transactions, plus filtering by category and date range
- **Layered design** — controller → service (interface + implementation) → Spring Data JPA repository
- **Analytics engine** — totals, spending by category and payment method, monthly income vs expense trends
- **Financial health score and tips** — rule-based, from savings rate and top spending category
- **Demo mode** — loads a year of realistic sample data (refreshed nightly) and can run read-only
- **SMS simulator** — Python script with sample SMS templates from BOI, SBI, HDFC and ICICI
- **Health check** — `/api/health` for Render and the monitoring script

**Roadmap:** JWT sign-in with user/admin roles (Spring Security), LLM-generated spending summaries, per-bank SMS parsers.

## 🏗️ Architecture

```
src/main/java/finance_tracker/backend/
├── modules/
│   ├── transaction/        # Transaction CRUD, DTOs, not-found exception
│   ├── analytics/          # Analytics aggregation, health score and tips
│   └── demo/               # Sample-data generator, nightly reset, read-only filter
├── core/
│   ├── config/             # CORS configuration
│   └── exception/          # Global error handling (404 / 400)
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
Optional demo settings: `FINSIGHT_DEMO_SEED=true` loads a year of sample data on startup and nightly (**it deletes existing transactions first**), and `FINSIGHT_DEMO_READ_ONLY=true` rejects every write request.

### 3. Run
```bash
./mvnw spring-boot:run
```
Server starts at `http://localhost:8080`

### 4. Seed Data (Optional)
```bash
pip install -r requirements.txt
python python_monitor.py --seed --count 30    # Seed 30 days of transactions
python python_monitor.py --real-sms           # Process real BOI SMS samples
```

## 📡 API Endpoints

### Transactions
| Method | Endpoint | Description |
|--------|---------|-------------|
| `GET` | `/api/transactions` | List all transactions |
| `GET` | `/api/transactions/{id}` | Get one transaction (404 if missing) |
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
| `GET` | `/api/config` | Tells the web app whether the demo is read-only |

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
| Framework | Spring Boot 3.5.3 |
| Language | Java 17 |
| Database | PostgreSQL + Spring Data JPA |
| Build | Maven |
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
   | `FINSIGHT_DEMO_SEED` | `true` for the public demo only (wipes and reloads sample data) |
   | `FINSIGHT_DEMO_READ_ONLY` | `true` for the public demo only |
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

