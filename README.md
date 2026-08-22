<h1 align="center">🖥️ FinSight-Server</h1>
<p align="center">
  <em>Backend REST API & AI Analytics Engine for the FinSight platform</em>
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
> - 🖥️ [**FinSight-Server**](https://github.com/arul17gupta/FinSight-Server) — Backend API & AI Engine *(you are here)*
> - 🎨 [**FinSight-Web**](https://github.com/arul17gupta/FinSight-Web) — Analytics Dashboard
> - 📱 [**FinSight-Android**](https://github.com/arul17gupta/FinSight-Android) — SMS Ingestion Service

---

## ✨ Features

- **RESTful API** — Full CRUD for transactions with pagination and filtering
- **Role-Based Access Control** — JWT authentication with Admin/User role separation via Spring Security
- **Analytics Engine** — Real-time aggregation of spending data across categories, payment methods, and time periods
- **AI-Powered Insights** — Spending pattern analysis, anomaly detection, and predictive budgeting
- **Multi-Bank SMS Simulator** — Python-based simulator supporting BOI, SBI, HDFC, ICICI SMS formats
- **Health Monitoring** — Built-in health check endpoints with continuous monitoring daemon

## 🏗️ Architecture

```
src/main/java/finance_tracker/backend/
├── modules/
│   ├── transaction/        # Transaction CRUD & DTOs
│   └── analytics/          # Analytics aggregation & AI insights
├── core/
│   ├── config/             # CORS, Security, JWT configuration
│   └── security/           # RBAC filters & role management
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
Update `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/finsight_db
    username: your_username
    password: your_password
```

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
| Method | Endpoint | Description | Auth |
|--------|---------|-------------|------|
| `GET` | `/api/transactions` | List all transactions | User |
| `POST` | `/api/transactions` | Create transaction | User |

### Analytics
| Method | Endpoint | Description | Auth |
|--------|---------|-------------|------|
| `GET` | `/api/analytics` | Overall analytics summary | User |
| `GET` | `/api/analytics/monthly?months=6` | Monthly trends | User |
| `GET` | `/api/analytics/category/{category}` | Category breakdown | User |

### System
| Method | Endpoint | Description | Auth |
|--------|---------|-------------|------|
| `GET` | `/api/health` | Health check | Public |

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

Supports templates from **4+ banks**: Bank of India, SBI, HDFC, ICICI

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Framework | Spring Boot 3.5.3 |
| Language | Java 17 |
| Database | PostgreSQL + Spring Data JPA |
| Auth | Spring Security + JWT + RBAC |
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

