# 🏦 Financial Transaction Engine with Double-Entry Bookkeeping & Saga Pattern

[![Live Demo](https://img.shields.io/badge/Live_Demo-Vercel-000000?style=for-the-badge&logo=vercel)](https://financial-transaction-engine-planni.vercel.app)
[![Backend API](https://img.shields.io/badge/Backend_API-Render-46E3B7?style=for-the-badge&logo=render)](https://financial-transaction-engine-planning.onrender.com)
[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](backend/pom.xml)
[![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](backend/pom.xml)

A production-grade, highly available financial transaction processing engine built with **Java 21**, **Spring Boot 3**, **PostgreSQL**, **Apache Kafka**, **Redis**, **Spring Security 6**, and **React + Vite**.

Designed for **zero money loss (ACID compliance)**, distributed transaction orchestration using the **Orchestrated Saga Pattern**, multi-currency handling with banker's rounding, distributed balance reservations, multi-region operator RBAC, PDF/CSV audit reporting, and enterprise banking workflows.

> **Live Demo:** **[https://financial-transaction-engine-planni.vercel.app](https://financial-transaction-engine-planni.vercel.app)**  
> *(Note: The backend runs on Render's free tier, so the first request after inactivity may take ~30–50 seconds to wake up. Use the one-click Demo Login buttons on the login page to sign in immediately.)*

---

## ☁️ Production Cloud Architecture

```
  React + Vite UI (Vercel) ──[/api/v1/* + SSE]──▶ Spring Boot 3 Docker API (Render)
                                                        │
                          ┌─────────────────────────────┼─────────────────────────────┐
                          ▼                             ▼                             ▼
                PostgreSQL (Neon)               TLS Redis (Upstash)          Apache Kafka (Aiven)
          ACID Ledger + Flyway + Row Locks    Distributed Mutex Locks      Saga Lifecycle Events
```

| Layer | Technology | Hosting |
| :--- | :--- | :--- |
| **Frontend Dashboard** | React 18, Vite, Glassmorphic Multi-Page UI | **Vercel** |
| **Backend Engine** | Java 21, Spring Boot 3.2, Spring Security 6 (JWT) | **Render** (Docker) |
| **Primary Ledger DB** | PostgreSQL, Flyway (`V1`–`V4`), Pessimistic Locking | **Neon** |
| **Distributed Locking** | Spring Data Redis (`SETNX` + TTL locks) | **Upstash** (TLS) |
| **Event Streaming** | Apache Kafka (`SASL_SSL`, `saga-events` / `saga-commands`) | **Aiven** |

---

## 🌟 Core Architectural Features

1. **Multi-Currency Double-Entry Ledger**:
   - Enforces the invariant `SUM(Debit) == SUM(Credit)` for every journal entry (`LedgerService`).
   - Banker's Rounding (`HALF_EVEN`) multi-currency engine (`USD`, `EUR`, `GBP`, `INR`).
   - Automated transaction fee postings (`ACC-REV-9001`).

2. **Distributed Saga Pattern Orchestration**:
   - 4-step state machine: `STARTED` → `FUNDS_RESERVED` → `RISK_APPROVED` → `LEDGER_POSTED` → `COMPLETED` / `REVERTED`.
   - Automatic compensating rollbacks (reversing journal entries + releasing reserved holds) on simulated or real failures.
   - Real-time state streaming to the UI via Server-Sent Events (SSE) and Kafka event publishing (`saga-events`).

3. **Multi-Region & Granular Operator Permission Management**:
   - `SUPERADMIN` user management dashboard to provision regional operators.
   - Regional jurisdictions: `US-EAST`, `EU-WEST`, `APAC-INDIA`, `GLOBAL`.
   - Fine-grained permission delegation (`EXECUTE_TRANSFERS`, `RESERVE_FUNDS`, `OVERRIDE_RISK`, `MANAGE_ACCOUNTS`, `VIEW_REPORTS`).

4. **🔍 Automated Ledger Reconciliation Engine**:
   - Real-time audit checks validating zero-money-loss double-entry balance across all postings and accounts.

5. **📈 Daily Compound Interest Engine (4.5% APY)**:
   - Batch yield payouts with double-entry debits (`ACC-EXP-8001` Interest Expense Pool → Customer Account).

6. **🛡️ High-Value Risk Compliance Holds**:
   - Automated `PENDING_APPROVAL` holds on transfers > **$50,000 USD** requiring Superadmin sign-off.

7. **💱 Dynamic FX Rates & Conversion Spread Markup Engine**:
   - Editable base exchange rates & customizable bank markup fees (e.g. 0.50% spread).

8. **🔔 Async Webhook Notification Engine**:
   - Asynchronous HTTP POST event dispatchers with HMAC secret validation.

9. **Stateless JWT Security & RBAC**:
   - Spring Security 6 stateless filter chain with `ROLE_SUPERADMIN`, `ROLE_OPERATOR`, `ROLE_AUDITOR`.

10. **PDF & CSV Financial Audit Reports**:
    - Downloadable Trial Balance statements and Account transaction histories using OpenPDF & Apache Commons CSV.

---

## 🔑 Demo Account Credentials

| Account | Role | Region Jurisdiction | Password |
| :--- | :--- | :--- | :--- |
| **`admin`** | `SUPERADMIN` | `GLOBAL` | `Admin@123456` |
| **`us_operator`** | `OPERATOR` | `US-EAST` | `Operator@123456` |
| **`eu_operator`** | `OPERATOR` | `EU-WEST` | `Operator@123456` |
| **`apac_operator`** | `OPERATOR` | `APAC-INDIA` | `Operator@123456` |

---

## 🚀 Local Quick Start Guide

### 1. Start Infrastructure (Docker)
```bash
docker compose up -d postgres redis zookeeper kafka
```

### 2. Start Backend Service
```bash
cd backend
./mvnw spring-boot:run
```

### 3. Start Frontend Dashboard
```bash
cd frontend
npm install
npm run dev
```

Open your browser at `http://localhost:3000`.
