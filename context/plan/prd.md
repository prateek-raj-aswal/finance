# APOS Finance — Product Requirements Document

**Version**: 1.0  
**Date**: 2026-05-19  
**Status**: Approved for implementation

---

## 1. Problem Statement

Most personal finance applications solve a narrow slice of the problem: expense trackers ignore investments, portfolio apps ignore budgets, and planning tools ignore cash flow. Users managing real financial lives — salaries, SIPs, EMIs, goals, and savings — are forced to maintain disconnected spreadsheets and switch between multiple apps, resulting in fragmented visibility and poor decision-making.

APOS Finance solves this by providing a unified, AI-assisted financial workspace that brings together every dimension of a user's financial life — spending, budgeting, goals, investments, liabilities, and forecasting — under one coherent interface, with intelligence layered on top.

---

## 2. Target Users

### Persona 1 — Financially Aware Professional
Salaried professional managing monthly cash flow, SIP contributions, and budget goals. Tech-literate but not a power user. Uses the app daily. Needs fast, clear answers to "am I on track this month?"

### Persona 2 — Wealth Builder / Investor
Tracks equity, mutual funds, and crypto holdings across multiple folios. High tech literacy. Uses the app multiple times per week. Needs portfolio allocation clarity, net-worth trend visibility, and goal-linked investment tracking.

### Persona 3 — Systems & Productivity Enthusiast
Builds personal operating systems. Wants financial automation, recurring rules, and AI-assisted planning. High tech literacy. Uses the app daily as their financial command centre.

---

## 3. Goals and Success Metrics

| Goal | Metric | Target |
|------|--------|--------|
| Fast, responsive dashboard | Dashboard initial load | < 2s |
| Snappy transaction queries | Transaction search response | < 500ms |
| Reliable imports | Import success rate | > 95% |
| Accurate budget tracking | Budget calculation accuracy | > 99.9% |
| Actionable AI insights | AI insight generation latency | < 5s |
| User retention | Monthly active retention | > 70% |
| Financial data integrity | Zero data-loss events | 100% |

---

## 4. Non-Goals (All Milestones)

- No live bank API aggregation (import-only)
- No multi-currency support (INR only for all milestones)
- No native mobile apps (responsive web only)
- No external platform integrations (APOS ecosystem is standalone automation)
- No live market data or real-time price feeds (manual investment entry only)
- No email + password authentication (OAuth2 social login only)
- No payment processing or PCI-DSS scope
- No multi-user workspace exposure in MVP UI (schema supports it, UI does not)
- No conversational AI chat until APOS Integrated Release (December 2026)

---

## 5. Milestones

| ID | Name | Date | Type |
|----|------|------|------|
| M1 | Foundation MVP | 2026-07-15 | Hard |
| M2 | Financial Core Beta | 2026-09-01 | Hard |
| M3 | AI Finance Assistant | 2026-10-15 | Soft |
| M4 | APOS Integrated Release | 2026-12-01 | Hard |

---

## 6. Feature Requirements

---

### MODULE: Infrastructure & DevOps

**F-INF-01 — Docker Compose Development Environment**  
Single-command local startup: PostgreSQL 16, Redis 7, MinIO, Spring Boot backend, Next.js frontend, NGINX reverse proxy.

**F-INF-02 — Database Migration Pipeline**  
Flyway-managed migrations. All schema changes via versioned migration scripts. Rollback-safe forward-only migrations.

**F-INF-03 — CI/CD Pipeline**  
GitHub Actions: lint, test, build, Docker image push on PR merge to main. Failing tests block merge.

**F-INF-04 — Observability Stack**  
Prometheus metrics exposed from backend. Grafana dashboards for API latency, error rates, queue depths. Loki for structured JSON log aggregation.

**F-INF-05 — OpenAPI Documentation**  
All REST endpoints documented via OpenAPI 3.0 + Swagger UI. Generated on build.

---

### MODULE: Authentication (Bounded Context: auth)

**F-AUTH-01 — OAuth2 Social Login**  
Google and GitHub OAuth2 login. No email/password. JWT issued on successful OAuth2 callback. Refresh token rotation. Token stored in httpOnly cookie.

**F-AUTH-02 — Workspace Provisioning**  
On first login, a workspace is automatically created for the user. Workspace ID injected into all subsequent JWT claims.

**F-AUTH-03 — Session Management**  
JWT expiry: 15 minutes access token, 7-day refresh token. Silent refresh via /api/v1/auth/refresh. Logout invalidates refresh token in Redis.

**F-AUTH-04 — Audit Logging**  
All auth events (login, logout, token refresh, token rejection) written to immutable audit_log table with timestamp, IP, user agent.

---

### MODULE: Dashboard (Bounded Context: analytics)

**F-DASH-01 — Dashboard Shell**  
Persistent sidebar navigation. Top header with user avatar, workspace name. Dark theme (#0a0d18). Inter Tight + Fraunces fonts. Responsive layout.

**F-DASH-02 — Net Worth Widget**  
Displays total assets minus total liabilities. Breakdown: liquid assets, investments, property vs loans. Updated on transaction change events.

**F-DASH-03 — Cash Flow Summary Widget**  
Monthly income vs expenses bar chart (Recharts). Current month highlighted. 6-month trend. Click-through to transactions filtered by month.

**F-DASH-04 — Financial Health Score Widget**  
Rules-based score (0–100): savings rate (30%), debt ratio (25%), budget adherence (25%), goal progress (20%). Score band labels: Critical / Needs Attention / Fair / Good / Excellent.

**F-DASH-05 — Savings Rate Widget**  
Current month savings rate percentage. Target vs actual. Sparkline trend (12 months).

**F-DASH-06 — Budget Adherence Widget**  
% of budget categories on-track vs over-budget. Quick drill-down link to budgeting module.

**F-DASH-07 — Recent Transactions Widget**  
Last 10 transactions. Category badge, merchant name, amount, date. Click-through to full transactions list.

**F-DASH-08 — Goals Progress Widget**  
Top 3 active goals by deadline proximity. Progress bar, % complete, days remaining. Link to goals module.

---

### MODULE: Transactions Engine (Bounded Context: transactions)

**F-TXN-01 — Transaction Data Model**  
Schema: id, workspace_id, account_id, amount, currency (INR), type (CREDIT/DEBIT), category_id, merchant_name, merchant_normalized, description, transaction_date, source (MANUAL/CSV/PDF), created_at, updated_at. Indexed on (workspace_id, transaction_date), (workspace_id, category_id), (merchant_normalized).

**F-TXN-02 — Manual Transaction Entry**  
Form: amount, type, category, merchant, description, date. Validation via Zod. Optimistic UI update. POST /api/v1/transactions.

**F-TXN-03 — Transaction List View**  
TanStack Table. Columns: date, merchant, category, amount, type, source. Server-side pagination (page/size). Sort by date, amount. Default: newest first.

**F-TXN-04 — Transaction Search and Filter**  
Full-text search on merchant_name + description (PostgreSQL GIN index). Filter by date range, category, type, amount range. Response < 500ms.

**F-TXN-05 — Transaction Edit and Delete**  
Inline edit: category, merchant, description. Soft delete (deleted_at). Audit log entry on every mutation. PUT /api/v1/transactions/{id}, DELETE /api/v1/transactions/{id}.

**F-TXN-06 — Category Management**  
Default category set (Housing, Food, Transport, Entertainment, Healthcare, Education, Investments, Income, Other). User can add custom categories. Category has: id, workspace_id, name, icon, color, type (INCOME/EXPENSE).

**F-TXN-07 — Recurring Transaction Detection**  
Background Quartz job. Algorithm: group by (merchant_normalized, amount ± 5%, cadence pattern). Flag candidates with confidence score. User confirms/rejects via UI. Status: DETECTED / CONFIRMED / REJECTED.

**F-TXN-08 — Transaction Aggregation API**  
GET /api/v1/transactions/summary. Params: period, group_by (category | merchant | month). Returns totals and percentages. Used by dashboard widgets and budgeting.

---

### MODULE: Budgeting (Bounded Context: budgeting)

**F-BUD-01 — Budget Plan Data Model**  
Schema: budget_id, workspace_id, month (YYYY-MM), category_id, planned_amount, created_at. Unique constraint on (workspace_id, month, category_id).

**F-BUD-02 — Monthly Budget Setup**  
Budget planning form. Select month, set planned amount per category. Copy from previous month. POST /api/v1/budgets.

**F-BUD-03 — Planned vs Actual View**  
Side-by-side: planned budget vs actual spend from transactions. Variance column (+ over / - under). Color-coded rows (green/amber/red). Grouped by category.

**F-BUD-04 — Budget Progress Bars**  
Per-category progress bar showing % of budget consumed. Updates in real-time as transactions are added. Over-budget highlighted in red.

**F-BUD-05 — Month View Calendar**  
Calendar grid view. Each day shows net spend. Click day to see transactions for that date. Monthly totals in footer.

**F-BUD-06 — Budget Analytics**  
Historical budget adherence chart (12-month rolling). Average overage/underage per category. Trend line overlay.

---

### MODULE: Goals (Bounded Context: goals)

**F-GOAL-01 — Goal Data Model**  
Schema: goal_id, workspace_id, name, target_amount, current_amount, target_date, category (EMERGENCY_FUND / INVESTMENT / PURCHASE / TRAVEL / OTHER), status (ACTIVE/PAUSED/COMPLETED), created_at.

**F-GOAL-02 — Goal Creation and Management**  
Create/edit/archive goals. Fields: name, target amount, target date, category, initial deposit. POST /api/v1/goals, PUT /api/v1/goals/{id}.

**F-GOAL-03 — Goal Contribution Tracking**  
Log contributions against a goal. Link transactions to goals (optional). Contribution history list. GET/POST /api/v1/goals/{id}/contributions.

**F-GOAL-04 — Goal Progress and Forecasting**  
Progress bar (current vs target). Projected completion date based on average monthly contribution rate. "On track / Behind / Ahead" status badge.

**F-GOAL-05 — Goals Alignment View**  
All active goals ranked by deadline. Allocation summary: % of monthly savings allocated to goals. Gap analysis: required contribution vs current rate.

---

### MODULE: Investments (Bounded Context: investments)

**F-INV-01 — Investment Holdings Data Model**  
Schema: holding_id, workspace_id, asset_name, asset_type (EQUITY / MUTUAL_FUND / SIP / ETF / CRYPTO / OTHER), units, purchase_price, purchase_date, current_price (manual), account_label, created_at.

**F-INV-02 — Manual Holding Entry**  
Add/edit/delete holdings. Form: asset name, type, units, purchase price, purchase date, current price, account. POST /api/v1/investments/holdings.

**F-INV-03 — Portfolio Summary**  
Total invested, current value (units × current_price), unrealized gain/loss (absolute + %). Asset-type allocation donut chart. Recharts.

**F-INV-04 — Holdings Table**  
TanStack Table. Columns: asset, type, units, buy price, current price, invested, current value, gain/loss %, account. Sortable.

**F-INV-05 — Portfolio Analytics**  
Asset allocation breakdown (equity vs debt vs alternatives). Concentration risk highlight (> 30% single asset). Historical cost basis tracking.

---

### MODULE: Loans and Liabilities (Bounded Context: loans)

**F-LOAN-01 — Liability Data Model**  
Schema: loan_id, workspace_id, name, lender, principal, outstanding_balance, interest_rate, emi_amount, tenure_months, start_date, next_due_date, loan_type (HOME / CAR / PERSONAL / EDUCATION / CREDIT_CARD / OTHER), status (ACTIVE / CLOSED).

**F-LOAN-02 — Loan Entry and Management**  
Create/edit/close loans. Form: name, lender, principal, rate, EMI, start date, tenure. POST /api/v1/loans, PUT /api/v1/loans/{id}.

**F-LOAN-03 — EMI Schedule**  
Amortization table: month, EMI, principal component, interest component, outstanding balance. Computed server-side. GET /api/v1/loans/{id}/schedule.

**F-LOAN-04 — Liabilities Dashboard**  
Total outstanding debt, total monthly EMI commitment, debt-to-income ratio. List of active loans with next due date and outstanding balance. Progress bar per loan (% repaid).

**F-LOAN-05 — Debt Payoff Projections**  
Payoff date per loan based on current EMI. Impact of prepayment simulation (extra amount → new payoff date + interest saved). Displayed as before/after comparison.

---

### MODULE: Import Engine (Bounded Context: imports)

**F-IMP-01 — File Upload Infrastructure**  
MinIO bucket for statement storage. Upload API: POST /api/v1/imports/upload. Accepts CSV and PDF. Max 20MB. Virus-scan placeholder hook. Returns import_job_id.

**F-IMP-02 — CSV Import Parser**  
Configurable column mapping (date, amount, description, type). Detect common bank export formats. Validate rows: required fields, numeric amounts, valid dates. Return preview of first 20 rows before commit.

**F-IMP-03 — PDF Statement Parser**  
Parse Indian bank statement PDFs (HDFC, ICICI, SBI, Axis layouts). Extract transaction rows. Normalize merchant names. Return structured preview.

**F-IMP-04 — Import Job Processing**  
Async background job (Quartz). Status: QUEUED / PROCESSING / REVIEW_REQUIRED / COMPLETED / FAILED. Duplicate detection: same (date, amount, merchant) within 24h. User reviews duplicates before commit.

**F-IMP-05 — Import Review UI**  
Step-through review: column mapping confirmation, duplicate resolution, category assignment for uncategorized transactions, final commit. Progress indicator. Cancel/rollback support.

**F-IMP-06 — Import History**  
List of all import jobs: file name, date, records imported, status, errors. Re-download original file from MinIO. GET /api/v1/imports.

---

### MODULE: Analytics (Bounded Context: analytics)

**F-ANL-01 — Spending Breakdown Chart**  
Pie/donut chart of spending by category for selected period. Toggle: current month / last 3 months / last 12 months / custom range. Click category to see transactions.

**F-ANL-02 — Income vs Expense Trend**  
Monthly bar chart: income bars, expense bars, net savings line. 12-month rolling window. Recharts composite chart.

**F-ANL-03 — Cash Flow Forecasting**  
Project next 3 months of income and expenses based on: recurring transaction patterns + average variable spend. Displayed as forecast bars overlaid on actuals. Confidence band shown.

**F-ANL-04 — Net Worth Trend**  
Monthly net worth data points. Line chart over 12 months. Decomposition: assets vs liabilities trend lines.

**F-ANL-05 — Spending Heatmap**  
Calendar heatmap: intensity = daily spend amount. Full year view. Hover tooltip: date + total spend. Click navigates to month view.

---

### MODULE: AI Finance Assistant (Bounded Context: ai-assistant)

**F-AI-01 — AI Insight Card Engine**  
On-demand user-triggered insight generation. POST /api/v1/ai/insights. Spring AI + Claude API. Prompt registry: versioned, workspace-aware. Response cached in Redis for 1 hour. Non-blocking (async + polling or SSE).

**F-AI-02 — Spending Anomaly Detection**  
Rule-seeded anomaly detection: flag transactions > 2× category monthly average. Surfaced as insight cards. Batch computed on import completion and on-demand trigger.

**F-AI-03 — Budget Recommendations**  
AI-generated suggestions for over-budget categories. Compares user's spending pattern to savings goal requirements. Prompt includes 3 months of category aggregates.

**F-AI-04 — Financial Health Score Breakdown**  
Detailed explanation of health score components. AI-generated natural language summary of score trend. Recommendations for score improvement.

**F-AI-05 — Conversational AI Chat**  
Full chat interface with financial context. Natural language queries about spending, goals, budget. Context window includes: last 90 days aggregates, active goals, health score. Streamed responses via SSE. History persisted per workspace.

**F-AI-06 — Prompt Registry**  
Versioned prompt templates stored in database. Prompt metadata: version, context_vars, model_target, created_at. Admin API to update prompts without redeploy.

---

### MODULE: Automation Routines (Bounded Context: automation)

**F-AUT-01 — Recurring Rules Engine**  
User-defined rules: IF (condition on transaction fields) THEN (assign category / tag / flag). Applied at import time and on manual entry. Rule conditions: merchant contains, amount range, type.

**F-AUT-02 — Scheduled Reports**  
User schedules: monthly summary report delivered as in-app notification + downloadable PDF. Report content: PVA summary, goal progress, net worth change, top spending categories.

**F-AUT-03 — Financial Automation Workflows**  
Preset automation templates: "Auto-categorize salary credits", "Flag transactions above ₹10,000", "Alert if monthly spend exceeds budget by 10%". User activates templates, configures thresholds.

---

### MODULE: Compliance and Security

**F-SEC-01 — GDPR Data Export**  
GET /api/v1/user/export. Produces ZIP: transactions.csv, goals.json, investments.json, budgets.json, loans.json. Async job. Download link emailed on completion.

**F-SEC-02 — Account Deletion**  
DELETE /api/v1/user. Soft-deletes workspace. Hard-deletes all PII after 30-day grace period via scheduled job. Confirmation step required.

**F-SEC-03 — Audit Log**  
Immutable audit_log table. Records: entity_type, entity_id, action (CREATE/UPDATE/DELETE), actor_id, workspace_id, timestamp, before_state (JSON), after_state (JSON). Append-only. No UPDATE or DELETE permitted on this table.

---

## 7. Architecture Decisions

- **Modular monolith**: Single deployable unit, bounded contexts enforced by Java package structure (`com.apos.finance.<context>`).
- **Event-driven internal communication**: Domain events published via Spring ApplicationEventPublisher. Kafka-ready interface — swap publisher without changing producers.
- **Index-optimized schema from day one**: All foreign keys indexed. Composite indexes on common query patterns. No table partitioning in V1.
- **Async-first for long-running operations**: Import processing, AI generation, report generation — all async via Quartz jobs. API returns job ID immediately.
- **JWT stateless auth with Redis refresh token store**: Access token is stateless (15 min). Refresh token stored in Redis for revocation support.
- **Single currency**: All monetary values stored as BIGINT (paise). Display layer divides by 100 for INR formatting.

---

## 8. Data Model Summary

### Core Tables
- `users` — OAuth2 identity, workspace reference
- `workspaces` — tenant root, schema-supports multi-user
- `accounts` — user financial accounts (bank, investment, loan)
- `transactions` — all financial movements
- `categories` — classification taxonomy
- `budget_plans` — monthly planned spend per category
- `goals` — savings and investment targets
- `goal_contributions` — contribution ledger
- `investment_holdings` — portfolio positions
- `loans` — liability records
- `import_jobs` — async import tracking
- `import_files` — MinIO object references
- `ai_insights` — generated insight cards
- `ai_prompts` — versioned prompt registry
- `audit_logs` — immutable financial event history
- `automation_rules` — user-defined categorization rules
- `scheduled_reports` — report schedule config
- `recurring_transactions` — detected recurring patterns

---
