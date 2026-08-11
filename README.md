# 🏦 Financial Transaction Engine with Double-Entry Bookkeeping & Saga Pattern

A production-grade, highly available financial transaction processing engine built with **Java 21**, **Spring Boot 3**, **PostgreSQL**, **Kafka**, **Redis**, **Spring Security 6**, and **React + Vite**.

Designed for zero money loss (ACID compliance), distributed transaction orchestration with multi-currency handling, automated balance reservations, regional operator scoping, PDF/CSV report generation, and enterprise banking tools.

---

## 🌟 Core Architectural Features

1. **Multi-Currency Double-Entry Ledger**:
   - Invariant: `SUM(Debit) == SUM(Credit)` for every journal entry.
   - Banker's Rounding (`HALF_EVEN`) multi-currency engine (`USD`, `EUR`, `GBP`, `INR`).
   - Transaction fee postings (`ACC-REV-9001`).

2. **Distributed Saga Pattern Orchestration**:
   - 4-step state machine: `STARTED` → `FUNDS_RESERVED` → `RISK_APPROVED` → `LEDGER_POSTED` → `COMPLETED` / `REVERTED`.
   - Real-time event streaming over Server-Sent Events (SSE).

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

## 🚀 Quick Start Guide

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
