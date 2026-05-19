# APOS Finance — Phases and User Stories

**Execution Model**: AI agents (Claude sub-agents), each story is a single bounded agent session  
**Story Sizing**: S = ~100–200 LOC | M = ~200–350 LOC | L = ~350–500 LOC  
**Story rule**: One bounded context per story. One story = one agent session.

---

## Phase Overview

```yaml
phases:
  - id: PHASE-001
    name: "Foundation MVP"
    milestone: M1
    target_date: 2026-07-15
    deadline_type: Hard
    depends_on: []
    delivers: >
      Working auth flow, dashboard shell with live widgets, full transaction
      engine (CRUD + search + categories), budgeting (PVA), and analytics
      widgets. End-to-end deployable with Docker Compose.

  - id: PHASE-002
    name: "Financial Core Beta"
    milestone: M2
    target_date: 2026-09-01
    deadline_type: Hard
    depends_on: [PHASE-001]
    delivers: >
      Goals module, portfolio/investment tracking, liabilities and EMI
      management, CSV + PDF import engine, cashflow forecasting, net worth
      trend analytics. All backed by production-grade async import pipeline.

  - id: PHASE-003
    name: "AI Finance Assistant"
    milestone: M3
    target_date: 2026-10-15
    deadline_type: Soft
    depends_on: [PHASE-002]
    delivers: >
      AI insight cards (on-demand, user-triggered), anomaly detection,
      budget recommendations, health score AI breakdown, prompt registry.
      Conversational chat deferred to PHASE-004.

  - id: PHASE-004
    name: "APOS Integrated Release"
    milestone: M4
    target_date: 2026-12-01
    deadline_type: Hard
    depends_on: [PHASE-003]
    delivers: >
      Automation rules engine, scheduled reports, financial workflow templates,
      conversational AI chat with streaming, recurring rules, GDPR/account
      deletion flows. Full APOS standalone financial operating system.
```

---

## PHASE-001 — Foundation MVP

---

### Infrastructure Stories

```yaml
story:
  id: S-001
  title: "Docker Compose development environment"
  description: >
    As a developer, I want a single docker-compose.yml that starts all
    infrastructure services so that the full stack runs locally with one command.
  acceptance_criteria:
    - GIVEN the repository is cloned WHEN `docker compose up` is run THEN
      PostgreSQL 16, Redis 7, MinIO, and NGINX start successfully with health
      checks passing.
    - GIVEN the compose stack is running WHEN the backend Spring Boot app starts
      THEN it connects to PostgreSQL and Redis without errors.
    - GIVEN the compose stack is running WHEN the frontend Next.js dev server
      starts THEN it proxies API calls through NGINX to the backend.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: infrastructure
  dependencies: []
  notes: >
    Includes: docker-compose.yml, .env.example, NGINX config, volume mounts
    for Postgres data and MinIO storage, healthcheck configs.
```

```yaml
story:
  id: S-002
  title: "Spring Boot project scaffold with Gradle multi-module structure"
  description: >
    As a developer, I want a Spring Boot 3.3 / Java 21 project scaffold with
    bounded-context package structure so that all future modules have a clear
    home.
  acceptance_criteria:
    - GIVEN the project is built WHEN `./gradlew build` is run THEN the build
      succeeds with zero compilation errors.
    - GIVEN the app starts WHEN the health endpoint is called THEN
      GET /actuator/health returns 200 with status UP.
    - GIVEN the package structure WHEN reviewed THEN packages exist for:
      auth, transactions, budgeting, goals, investments, loans, analytics,
      ai-assistant, imports, automation, common.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: infrastructure
  dependencies: []
  notes: >
    Includes: build.gradle, application.yml (with profiles: local, prod),
    main application class, package stubs, Flyway dependency wired,
    OpenAPI dependency wired, Actuator enabled.
```

```yaml
story:
  id: S-003
  title: "Next.js 14 frontend scaffold with Tailwind, Zustand, TanStack Query"
  description: >
    As a developer, I want a Next.js 14 App Router project scaffold with all
    core dependencies installed so that UI development can begin immediately.
  acceptance_criteria:
    - GIVEN the project directory WHEN `npm run dev` is run THEN the Next.js
      dev server starts without errors on port 3000.
    - GIVEN the scaffold WHEN reviewed THEN Tailwind CSS, Zustand, TanStack
      Query v5, React Hook Form, Zod, Recharts, TanStack Table, Framer Motion,
      Lucide React, and Vitest are installed and configured.
    - GIVEN the root layout WHEN rendered THEN Inter Tight and Fraunces fonts
      load and the dark background (#0a0d18) is applied globally.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: infrastructure
  dependencies: []
  notes: >
    Includes: tsconfig.json, tailwind.config.ts with custom theme tokens,
    globals.css with CSS variables for design system, font configuration,
    TanStack Query provider wrapper, Zustand store stubs.
```

```yaml
story:
  id: S-004
  title: "Flyway migration pipeline and base schema"
  description: >
    As a developer, I want Flyway configured with a base migration that creates
    the users, workspaces, and audit_logs tables so that auth and workspace
    provisioning have a database foundation.
  acceptance_criteria:
    - GIVEN the app starts WHEN Flyway runs THEN migration V001 applies without
      errors and creates: users, workspaces, workspace_members, audit_logs tables.
    - GIVEN the users table WHEN inspected THEN it has: id (UUID), provider
      (VARCHAR), provider_id, email, display_name, avatar_url, workspace_id (FK),
      created_at, last_login_at, deleted_at columns.
    - GIVEN the audit_logs table WHEN inspected THEN it has no UPDATE or DELETE
      permissions granted — enforced via table comment and application-layer
      constraint.
    - GIVEN any migration script WHEN reviewed THEN all foreign keys have
      corresponding indexes.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: S
  bounded_context: infrastructure
  dependencies: [S-002]
```

```yaml
story:
  id: S-005
  title: "GitHub Actions CI pipeline"
  description: >
    As a developer, I want a GitHub Actions workflow that runs backend tests
    and frontend lint/type-check on every PR so that broken code is caught
    before merge.
  acceptance_criteria:
    - GIVEN a PR is opened WHEN the CI workflow triggers THEN it runs
      `./gradlew test` and fails the PR if any test fails.
    - GIVEN a PR is opened WHEN the CI workflow triggers THEN it runs
      `npm run lint` and `npm run type-check` and fails if either fails.
    - GIVEN all checks pass WHEN the workflow completes THEN the PR shows
      all status checks green.
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: S
  bounded_context: infrastructure
  dependencies: [S-002, S-003]
```

```yaml
story:
  id: S-006
  title: "OpenAPI documentation endpoint"
  description: >
    As a developer, I want OpenAPI 3.0 documentation auto-generated from
    Spring Boot annotations and accessible at /api-docs so that all API
    consumers can discover endpoints.
  acceptance_criteria:
    - GIVEN the app is running WHEN GET /api-docs is called THEN a valid
      OpenAPI 3.0 JSON spec is returned.
    - GIVEN the app is running WHEN GET /swagger-ui.html is visited THEN
      the Swagger UI renders with all registered endpoints visible.
    - GIVEN an endpoint is annotated with @Operation WHEN the spec is
      generated THEN the description and response codes appear in the docs.
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: S
  bounded_context: infrastructure
  dependencies: [S-002]
```

---

### Auth Stories

```yaml
story:
  id: S-007
  title: "OAuth2 Google login backend — token issuance"
  description: >
    As a user, I want to log in with my Google account so that I can access
    APOS Finance without creating a password.
  acceptance_criteria:
    - GIVEN the user clicks "Login with Google" WHEN the OAuth2 flow completes
      THEN the backend receives the callback, looks up or creates the user record,
      and issues a JWT access token (15 min) and refresh token (7 days).
    - GIVEN the JWT is issued WHEN its claims are inspected THEN it contains:
      sub (user_id), workspace_id, email, provider.
    - GIVEN an OAuth2 callback with an invalid code WHEN the endpoint is called
      THEN it returns 401 with a descriptive error.
    - GIVEN a successful login WHEN the audit_log is checked THEN a LOGIN event
      is recorded with user_id, IP, timestamp.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: auth
  dependencies: [S-004]
```

```yaml
story:
  id: S-008
  title: "OAuth2 GitHub login backend"
  description: >
    As a user, I want to log in with my GitHub account as an alternative to
    Google so that I have provider choice.
  acceptance_criteria:
    - GIVEN the user initiates GitHub OAuth2 WHEN the callback is received
      THEN the backend issues JWT + refresh token using the same flow as Google.
    - GIVEN a GitHub account with an existing user record matched by email
      WHEN the user logs in via GitHub THEN the existing account is linked,
      not duplicated.
    - GIVEN a successful GitHub login WHEN the audit_log is checked THEN
      a LOGIN event is recorded with provider=GITHUB.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: S
  bounded_context: auth
  dependencies: [S-007]
```

```yaml
story:
  id: S-009
  title: "JWT refresh token rotation endpoint"
  description: >
    As the frontend, I want a token refresh endpoint so that users stay logged
    in without re-authenticating every 15 minutes.
  acceptance_criteria:
    - GIVEN a valid refresh token WHEN POST /api/v1/auth/refresh is called
      THEN a new access token and a rotated refresh token are returned.
    - GIVEN a refresh token that has already been used WHEN refresh is attempted
      THEN 401 is returned and the token family is invalidated (rotation attack
      protection).
    - GIVEN a refresh token stored in Redis WHEN logout is called THEN the
      token is deleted from Redis and subsequent refresh attempts return 401.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: auth
  dependencies: [S-007]
```

```yaml
story:
  id: S-010
  title: "Workspace auto-provisioning on first login"
  description: >
    As a new user, I want a workspace automatically created for me on first
    login so that I can start using the app without manual setup.
  acceptance_criteria:
    - GIVEN a user logs in for the first time WHEN the OAuth2 callback
      completes THEN a workspace record is created with workspace_id, owner_id,
      name (derived from user display name), created_at.
    - GIVEN the workspace is created WHEN the JWT is issued THEN the
      workspace_id is included in the JWT claims.
    - GIVEN a user logs in a second time WHEN the callback completes THEN
      no duplicate workspace is created — the existing one is reused.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: S
  bounded_context: auth
  dependencies: [S-007]
```

```yaml
story:
  id: S-011
  title: "Auth login page and OAuth2 redirect UI"
  description: >
    As a visitor, I want a login page with Google and GitHub login buttons
    so that I can authenticate via my chosen provider.
  acceptance_criteria:
    - GIVEN the user visits /login WHEN the page renders THEN two buttons
      are visible: "Continue with Google" and "Continue with GitHub".
    - GIVEN the user clicks "Continue with Google" WHEN the button is clicked
      THEN the browser redirects to the Google OAuth2 authorization URL.
    - GIVEN the OAuth2 flow completes WHEN the callback is received THEN
      the JWT is stored in an httpOnly cookie and the user is redirected
      to /dashboard.
    - GIVEN an already-authenticated user visits /login WHEN the page loads
      THEN they are redirected to /dashboard.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: auth
  dependencies: [S-007, S-008, S-003]
```

---

### Dashboard Shell Stories

```yaml
story:
  id: S-012
  title: "Dashboard shell layout — sidebar, header, route structure"
  description: >
    As an authenticated user, I want a persistent sidebar and header so that
    I can navigate between all modules without losing context.
  acceptance_criteria:
    - GIVEN the user is authenticated WHEN /dashboard is visited THEN the
      shell renders with a left sidebar (nav links: Dashboard, Transactions,
      Budgeting, Goals, Investments, Loans, Analytics, Import) and a top
      header with user avatar + workspace name.
    - GIVEN the user is not authenticated WHEN /dashboard is visited THEN
      they are redirected to /login.
    - GIVEN the sidebar WHEN any nav link is clicked THEN the active link
      is visually highlighted and the route changes without full page reload.
    - GIVEN a narrow viewport (< 768px) WHEN the sidebar renders THEN it
      collapses to an icon-only rail.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: analytics
  dependencies: [S-011, S-003]
```

```yaml
story:
  id: S-013
  title: "Net worth widget"
  description: >
    As a user, I want to see my current net worth on the dashboard so that
    I have an immediate snapshot of my financial position.
  acceptance_criteria:
    - GIVEN the user has transactions and loans WHEN the dashboard loads
      THEN the net worth widget displays: total assets, total liabilities,
      net worth (assets - liabilities).
    - GIVEN no financial data exists WHEN the widget renders THEN it shows
      ₹0 with an empty state prompt.
    - GIVEN the widget data is loading WHEN the API call is in flight THEN
      a skeleton loader is displayed.
    - GIVEN the widget data loads WHEN the response time is measured THEN
      it is under 100ms (uses Redis cache with 5-min TTL).
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: analytics
  dependencies: [S-012]
  notes: >
    Backend: GET /api/v1/analytics/net-worth. Aggregates: liquid balances from
    transactions + investment values + loan outstanding balances.
```

```yaml
story:
  id: S-014
  title: "Cash flow summary widget — income vs expense bar chart"
  description: >
    As a user, I want to see my income vs expenses for the last 6 months
    on the dashboard so that I can understand my cash flow trend at a glance.
  acceptance_criteria:
    - GIVEN the user has transaction data WHEN the dashboard loads THEN the
      cash flow widget shows a bar chart with 6 monthly bars (income + expense
      per month) and a net savings line.
    - GIVEN the chart is rendered WHEN the user hovers a bar THEN a tooltip
      shows: month, income, expense, net.
    - GIVEN the current month bar WHEN rendered THEN it is visually
      distinguished from historical months.
    - GIVEN the chart WHEN any bar is clicked THEN the user is navigated to
      /transactions filtered by that month.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: analytics
  dependencies: [S-012]
  notes: Backend: GET /api/v1/analytics/cashflow?months=6
```

```yaml
story:
  id: S-015
  title: "Financial health score widget"
  description: >
    As a user, I want to see my financial health score on the dashboard so
    that I have a single number representing my overall financial wellbeing.
  acceptance_criteria:
    - GIVEN the user has budget, transaction, goal, and loan data WHEN the
      dashboard loads THEN the health score widget displays a score 0–100
      with a label (Critical / Needs Attention / Fair / Good / Excellent).
    - GIVEN the score is computed WHEN the formula is verified THEN it uses:
      savings rate 30%, debt ratio 25%, budget adherence 25%, goal progress 20%.
    - GIVEN insufficient data WHEN the score is computed THEN available
      components are scored and missing ones default to 0 with an explanation.
    - GIVEN the score widget WHEN clicked THEN it navigates to the health
      score detail view.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: analytics
  dependencies: [S-012]
  notes: Backend: GET /api/v1/analytics/health-score. Computation is pure
    deterministic math — no AI at this phase.
```

```yaml
story:
  id: S-016
  title: "Recent transactions and savings rate widgets"
  description: >
    As a user, I want to see my last 10 transactions and current month savings
    rate on the dashboard so that I get a quick spending snapshot.
  acceptance_criteria:
    - GIVEN the user has transactions WHEN the dashboard loads THEN the recent
      transactions widget shows the last 10 sorted by date descending, each
      with merchant, category badge, amount, and date.
    - GIVEN the widget WHEN a transaction row is clicked THEN the user is
      navigated to /transactions with that transaction highlighted.
    - GIVEN the savings rate widget WHEN rendered THEN it shows: this month's
      savings rate %, target savings rate (from user setting or default 20%),
      and a 12-month sparkline.
    - GIVEN no transactions for the current month WHEN the savings rate renders
      THEN it shows 0% with an empty state.
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: M
  bounded_context: analytics
  dependencies: [S-012]
```

```yaml
story:
  id: S-017
  title: "Budget adherence and goals progress widgets"
  description: >
    As a user, I want to see budget adherence and top goals progress on
    the dashboard so that I stay aware of my planning status.
  acceptance_criteria:
    - GIVEN the user has an active budget WHEN the dashboard loads THEN the
      budget adherence widget shows % of categories on-track vs over-budget
      and a quick link to the budgeting module.
    - GIVEN no budget is set WHEN the widget renders THEN an empty state with
      a "Set up your budget" CTA is shown.
    - GIVEN the user has active goals WHEN the dashboard loads THEN the goals
      widget shows the top 3 goals by soonest deadline with progress bar,
      % complete, and days remaining.
    - GIVEN no goals exist WHEN the widget renders THEN an empty state with
      a "Create your first goal" CTA is shown.
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: M
  bounded_context: analytics
  dependencies: [S-012]
```

---

### Transaction Engine Stories

```yaml
story:
  id: S-018
  title: "Transaction and category schema migration"
  description: >
    As a developer, I want Flyway migrations for the transactions and
    categories tables with all required indexes so that the transaction
    engine has a correct database foundation.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN the
      transactions table has all required columns: id, workspace_id,
      account_id (nullable), amount (BIGINT paise), currency, type,
      category_id, merchant_name, merchant_normalized, description,
      transaction_date, source, created_at, updated_at, deleted_at.
    - GIVEN the transactions table WHEN indexes are inspected THEN composite
      indexes exist on (workspace_id, transaction_date DESC),
      (workspace_id, category_id), and a GIN index on
      to_tsvector(merchant_name || ' ' || description).
    - GIVEN the categories table WHEN inspected THEN it has: id, workspace_id
      (nullable for system defaults), name, icon, color, type (INCOME/EXPENSE),
      is_system (boolean), created_at.
    - GIVEN the migration runs WHEN the seed data is checked THEN default
      system categories are inserted: Housing, Food, Transport, Entertainment,
      Healthcare, Education, Investments, Salary, Other.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: S
  bounded_context: transactions
  dependencies: [S-004]
```

```yaml
story:
  id: S-019
  title: "Transaction CRUD API — create, read, update, delete"
  description: >
    As a developer, I want REST endpoints for transaction CRUD so that
    the frontend and import engine can manage transaction records.
  acceptance_criteria:
    - GIVEN valid transaction data WHEN POST /api/v1/transactions is called
      THEN a transaction is created and 201 is returned with the full
      transaction DTO.
    - GIVEN an existing transaction WHEN PUT /api/v1/transactions/{id} is
      called with updated fields THEN the record is updated and an audit
      log entry is written.
    - GIVEN an existing transaction WHEN DELETE /api/v1/transactions/{id}
      is called THEN deleted_at is set (soft delete) and an audit log
      entry is written.
    - GIVEN any mutation WHEN the workspace_id of the transaction does not
      match the caller's JWT THEN 403 is returned.
    - GIVEN any mutation endpoint WHEN called THEN the response time is
      under 300ms.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: transactions
  dependencies: [S-018]
```

```yaml
story:
  id: S-020
  title: "Transaction list API — pagination, sort, filter"
  description: >
    As a developer, I want a paginated transaction list endpoint with
    filtering and sorting so that the frontend can render the transactions
    table efficiently.
  acceptance_criteria:
    - GIVEN GET /api/v1/transactions WHEN called with page=0&size=20 THEN
      it returns a page of 20 transactions with total count and page metadata.
    - GIVEN filter params WHEN date_from, date_to, category_id, type,
      amount_min, amount_max are provided THEN only matching transactions
      are returned.
    - GIVEN sort params WHEN sort=transaction_date&dir=desc is provided
      THEN results are sorted correctly.
    - GIVEN 1000 transactions in the database WHEN the endpoint is called
      THEN response time is under 300ms.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: transactions
  dependencies: [S-019]
```

```yaml
story:
  id: S-021
  title: "Transaction full-text search API"
  description: >
    As a developer, I want a search endpoint that queries merchant name and
    description using PostgreSQL full-text search so that users can find
    transactions by keyword.
  acceptance_criteria:
    - GIVEN a search query "swiggy" WHEN GET /api/v1/transactions/search?q=swiggy
      is called THEN all transactions with "swiggy" in merchant_name or
      description are returned.
    - GIVEN the GIN index on the tsvector column WHEN the search query runs
      THEN response time is under 500ms even with 100k transactions.
    - GIVEN a query with no matches WHEN the endpoint is called THEN an empty
      list with total=0 is returned (not 404).
    - GIVEN a search query combined with filters WHEN both q and date_from
      are provided THEN both constraints are applied.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: S
  bounded_context: transactions
  dependencies: [S-020]
```

```yaml
story:
  id: S-022
  title: "Category management API"
  description: >
    As a developer, I want REST endpoints for custom category management
    so that users can extend the default category set.
  acceptance_criteria:
    - GIVEN GET /api/v1/categories WHEN called THEN system default categories
      plus the user's custom categories are returned.
    - GIVEN POST /api/v1/categories with name, icon, color, type WHEN called
      THEN a workspace-scoped category is created and returned.
    - GIVEN DELETE /api/v1/categories/{id} WHEN the category has transactions
      THEN 409 is returned with a message explaining the conflict.
    - GIVEN DELETE /api/v1/categories/{id} WHEN the category is a system
      default THEN 403 is returned.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: S
  bounded_context: transactions
  dependencies: [S-018]
```

```yaml
story:
  id: S-023
  title: "Transaction aggregation API — summary by category, merchant, month"
  description: >
    As a developer, I want a transaction summary aggregation endpoint so
    that dashboard widgets and budgeting views have an efficient data source.
  acceptance_criteria:
    - GIVEN GET /api/v1/transactions/summary?group_by=category&period=current_month
      WHEN called THEN it returns each category with total_amount, transaction_count,
      percentage_of_total.
    - GIVEN group_by=month WHEN called with period=last_12_months THEN it
      returns 12 monthly rows each with income_total, expense_total, net.
    - GIVEN group_by=merchant WHEN called THEN the top 20 merchants by spend
      are returned with total amounts.
    - GIVEN the summary endpoint WHEN called THEN response time is under 300ms
      (results cached in Redis for 5 minutes, invalidated on transaction mutation).
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: transactions
  dependencies: [S-020]
```

```yaml
story:
  id: S-024
  title: "Transaction list UI — TanStack Table with filters"
  description: >
    As a user, I want to see all my transactions in a sortable, filterable
    table so that I can review and manage my financial activity.
  acceptance_criteria:
    - GIVEN the user navigates to /transactions WHEN the page loads THEN a
      TanStack Table renders with columns: date, merchant, category (badge),
      amount, type (chip), source.
    - GIVEN the filter panel WHEN date range, category, or type filters are
      applied THEN the table updates to show only matching transactions.
    - GIVEN the search box WHEN a keyword is typed THEN the table debounces
      300ms and fires the search API, updating results.
    - GIVEN pagination controls WHEN the user advances to page 2 THEN the
      URL updates with ?page=2 and the correct 20 transactions are shown.
    - GIVEN a transaction row WHEN clicked THEN an edit drawer opens.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: L
  bounded_context: transactions
  dependencies: [S-020, S-021, S-012]
```

```yaml
story:
  id: S-025
  title: "Manual transaction entry form"
  description: >
    As a user, I want to manually add a transaction via a form so that I
    can record transactions that aren't imported.
  acceptance_criteria:
    - GIVEN the user clicks "Add Transaction" WHEN the form renders THEN
      fields are shown: amount (required), type CREDIT/DEBIT (required),
      category (required, select from list), merchant name, description,
      date (required, defaults to today).
    - GIVEN the user submits an invalid form WHEN required fields are empty
      THEN inline validation errors appear without page reload.
    - GIVEN the user submits a valid form WHEN the API call succeeds THEN
      the form closes, the transaction appears in the list optimistically,
      and a success toast shows.
    - GIVEN the API call fails WHEN the form is submitted THEN an error toast
      shows and the form remains open with data intact.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: transactions
  dependencies: [S-024, S-022]
```

```yaml
story:
  id: S-026
  title: "Transaction edit drawer and soft delete"
  description: >
    As a user, I want to edit or delete a transaction so that I can correct
    mistakes in my financial records.
  acceptance_criteria:
    - GIVEN a transaction row is clicked WHEN the edit drawer opens THEN
      category, merchant, description, and date are editable.
    - GIVEN the user saves edits WHEN the API call succeeds THEN the drawer
      closes and the table row updates in-place.
    - GIVEN the user clicks delete WHEN a confirmation dialog appears and
      the user confirms THEN the transaction is soft-deleted and removed
      from the visible list.
    - GIVEN the deletion WHEN the audit_log is checked THEN a DELETE event
      is recorded with before_state containing the original transaction data.
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: S
  bounded_context: transactions
  dependencies: [S-024, S-019]
```

```yaml
story:
  id: S-027
  title: "Recurring transaction detection background job"
  description: >
    As a user, I want recurring transactions auto-detected so that I don't
    have to manually mark subscriptions and regular payments.
  acceptance_criteria:
    - GIVEN a Quartz job runs every 24 hours WHEN transactions are analyzed
      THEN transactions matching (merchant_normalized + amount ± 5% +
      monthly/weekly cadence) with >= 3 occurrences are flagged as candidates.
    - GIVEN flagged candidates WHEN stored THEN each has: merchant_normalized,
      amount, cadence, confidence_score (0–1), status=DETECTED.
    - GIVEN GET /api/v1/transactions/recurring WHEN called THEN DETECTED
      candidates are returned for user review.
    - GIVEN the user confirms a recurring transaction WHEN PUT
      /api/v1/transactions/recurring/{id} with status=CONFIRMED is called
      THEN the status updates and the transaction group is marked.
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: M
  bounded_context: transactions
  dependencies: [S-019]
```

---

### Budgeting Stories

```yaml
story:
  id: S-028
  title: "Budget plan schema migration"
  description: >
    As a developer, I want the budget_plans table migration so that the
    budgeting module has its database foundation.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN budget_plans
      has: id, workspace_id, month (DATE, first day of month), category_id,
      planned_amount (BIGINT), created_at, updated_at.
    - GIVEN the unique constraint WHEN a duplicate (workspace_id, month,
      category_id) is inserted THEN the database rejects it with a unique
      violation.
    - GIVEN the foreign keys WHEN the table is inspected THEN category_id FK
      has an index.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: S
  bounded_context: budgeting
  dependencies: [S-018]
```

```yaml
story:
  id: S-029
  title: "Budget plan CRUD API"
  description: >
    As a developer, I want REST endpoints for budget plan management so
    that users can create and adjust their monthly budgets.
  acceptance_criteria:
    - GIVEN POST /api/v1/budgets WHEN called with month and category amounts
      THEN budget plan rows are created (one per category).
    - GIVEN GET /api/v1/budgets?month=2026-07 WHEN called THEN all budget
      rows for that month are returned.
    - GIVEN PUT /api/v1/budgets/{id} WHEN called with a new planned_amount
      THEN the row is updated.
    - GIVEN POST /api/v1/budgets/copy?from=2026-06&to=2026-07 WHEN called
      THEN the previous month's budget plan is duplicated for the new month.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: budgeting
  dependencies: [S-028, S-022]
```

```yaml
story:
  id: S-030
  title: "Planned vs Actual API — budget vs spend comparison"
  description: >
    As a developer, I want a PVA endpoint that joins budget plans with
    actual transaction aggregates so that the frontend can render the
    PVA view.
  acceptance_criteria:
    - GIVEN GET /api/v1/budgets/pva?month=2026-07 WHEN called THEN each
      category is returned with: planned_amount, actual_amount, variance
      (planned - actual), variance_pct, status (ON_TRACK / OVER / UNDER).
    - GIVEN a category with no budget plan but with transactions WHEN
      included THEN it appears with planned_amount=0.
    - GIVEN a category with a budget plan but no transactions WHEN included
      THEN actual_amount=0 and status=UNDER.
    - GIVEN the endpoint WHEN called THEN response time is under 300ms
      (aggregation uses the cached transaction summary).
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: M
  bounded_context: budgeting
  dependencies: [S-029, S-023]
```

```yaml
story:
  id: S-031
  title: "Budget setup and PVA UI"
  description: >
    As a user, I want to set up a monthly budget and see planned vs actual
    spending side-by-side so that I can track budget discipline.
  acceptance_criteria:
    - GIVEN the user navigates to /budgeting WHEN the page loads THEN the
      current month's PVA table is shown with planned, actual, variance
      columns per category.
    - GIVEN no budget exists for the current month WHEN the page loads THEN
      a "Set up budget" prompt is shown with a quick-entry form.
    - GIVEN the budget form WHEN the user enters amounts per category and
      saves THEN the PVA table refreshes to show the new planned values.
    - GIVEN the PVA table WHEN a row is over budget THEN the row has a red
      background; under budget is green; on track is neutral.
    - GIVEN the "Copy from last month" button WHEN clicked THEN the previous
      month's plan is loaded into the form for the user to adjust.
  phase: PHASE-001
  milestone: M1
  priority: P0
  complexity: L
  bounded_context: budgeting
  dependencies: [S-030, S-012]
```

```yaml
story:
  id: S-032
  title: "Month view calendar UI"
  description: >
    As a user, I want a calendar grid showing daily spend so that I can
    see which days had high financial activity.
  acceptance_criteria:
    - GIVEN the user navigates to /budgeting/calendar WHEN the page loads
      THEN a calendar grid for the current month is rendered with each day
      cell showing net spend for that day.
    - GIVEN a day cell WHEN clicked THEN a side panel lists all transactions
      for that day.
    - GIVEN the month navigation controls WHEN previous/next month is
      clicked THEN the calendar re-fetches data for the selected month.
    - GIVEN a day with no transactions WHEN rendered THEN it shows a neutral
      empty state (not ₹0 as a number).
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: M
  bounded_context: budgeting
  dependencies: [S-031]
```

```yaml
story:
  id: S-033
  title: "Budget analytics — historical adherence chart"
  description: >
    As a user, I want to see my budget adherence over the last 12 months
    so that I can identify patterns in my spending discipline.
  acceptance_criteria:
    - GIVEN GET /api/v1/budgets/analytics?months=12 WHEN called THEN it
      returns monthly adherence percentages (% of categories on-track)
      for the last 12 months.
    - GIVEN the analytics chart UI WHEN rendered THEN a line chart shows
      the 12-month adherence trend with hover tooltips.
    - GIVEN months with no budget data WHEN displayed THEN they are
      shown as gaps in the chart, not zero values.
  phase: PHASE-001
  milestone: M1
  priority: P2
  complexity: S
  bounded_context: budgeting
  dependencies: [S-031]
```

---

### Analytics Stories (Foundation)

```yaml
story:
  id: S-034
  title: "Spending breakdown chart — by category and period"
  description: >
    As a user, I want a donut chart showing spending by category so that
    I can see where my money is going.
  acceptance_criteria:
    - GIVEN the user navigates to /analytics WHEN the page loads THEN a
      donut chart renders showing spending by category for the current month.
    - GIVEN the period selector WHEN "Last 3 months", "Last 12 months",
      or "Custom" is selected THEN the chart re-fetches and re-renders for
      that period.
    - GIVEN a donut segment WHEN clicked THEN the transactions list filters
      to show only transactions in that category for the selected period.
    - GIVEN a category WHEN it represents < 2% of total spend THEN it is
      grouped into an "Other" segment.
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: M
  bounded_context: analytics
  dependencies: [S-023, S-012]
```

```yaml
story:
  id: S-035
  title: "Income vs expense trend chart — 12-month bar chart"
  description: >
    As a user, I want a 12-month income vs expense bar chart so that I
    can see my cash flow trend over time.
  acceptance_criteria:
    - GIVEN the user is on the analytics page WHEN the trend chart renders
      THEN 12 monthly bars show income (green) and expense (red) side-by-side
      with a net savings line overlay.
    - GIVEN the chart WHEN rendered THEN Y-axis is in INR with appropriate
      scale labels.
    - GIVEN a month with no data WHEN rendered THEN it shows an empty bar
      (not omitted from the axis).
  phase: PHASE-001
  milestone: M1
  priority: P1
  complexity: S
  bounded_context: analytics
  dependencies: [S-023, S-012]
```

---

## PHASE-002 — Financial Core Beta

---

### Goals Stories

```yaml
story:
  id: S-036
  title: "Goals schema migration"
  description: >
    As a developer, I want Flyway migrations for goals and goal_contributions
    tables so that the goals module has its database foundation.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN goals has:
      id, workspace_id, name, target_amount (BIGINT), current_amount (BIGINT),
      target_date, category (ENUM), status (ENUM), created_at, updated_at.
    - GIVEN the goal_contributions table WHEN inspected THEN it has: id,
      goal_id (FK indexed), workspace_id, amount, contribution_date,
      transaction_id (nullable FK), notes, created_at.
    - GIVEN the status ENUM WHEN inspected THEN it includes:
      ACTIVE, PAUSED, COMPLETED, ARCHIVED.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: S
  bounded_context: goals
  dependencies: [S-004]
```

```yaml
story:
  id: S-037
  title: "Goals CRUD API"
  description: >
    As a developer, I want REST endpoints for goal management so that
    users can create, edit, and track their savings goals.
  acceptance_criteria:
    - GIVEN POST /api/v1/goals WHEN called with valid data THEN a goal is
      created and returned with status=ACTIVE and current_amount=0.
    - GIVEN PUT /api/v1/goals/{id} WHEN called THEN the goal is updated
      and an audit log entry is written.
    - GIVEN DELETE /api/v1/goals/{id} WHEN called THEN the goal status is
      set to ARCHIVED (not hard deleted).
    - GIVEN GET /api/v1/goals WHEN called THEN active goals are returned
      sorted by target_date ascending.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: M
  bounded_context: goals
  dependencies: [S-036]
```

```yaml
story:
  id: S-038
  title: "Goal contributions API and progress calculation"
  description: >
    As a developer, I want contribution endpoints and a progress calculation
    service so that goal progress is always accurate.
  acceptance_criteria:
    - GIVEN POST /api/v1/goals/{id}/contributions WHEN called with amount
      and date THEN a contribution record is created and the goal's
      current_amount is incremented.
    - GIVEN GET /api/v1/goals/{id}/contributions WHEN called THEN all
      contributions are returned sorted by date descending.
    - GIVEN the goal progress WHEN calculated THEN percentage = current_amount
      / target_amount * 100, capped at 100%.
    - GIVEN a goal reaches 100% WHEN the contribution is saved THEN the
      goal status automatically updates to COMPLETED.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: M
  bounded_context: goals
  dependencies: [S-037]
```

```yaml
story:
  id: S-039
  title: "Goal forecasting — projected completion date"
  description: >
    As a developer, I want a forecasting endpoint that projects when a goal
    will be completed based on historical contribution rate.
  acceptance_criteria:
    - GIVEN GET /api/v1/goals/{id}/forecast WHEN called THEN it returns:
      average_monthly_contribution, months_remaining (projected), projected_completion_date,
      required_monthly_contribution (to meet target_date), status (ON_TRACK /
      BEHIND / AHEAD).
    - GIVEN a goal with fewer than 2 months of contributions WHEN forecast
      is called THEN it returns null for projected date with a message
      explaining insufficient data.
    - GIVEN a goal already completed WHEN forecast is called THEN it returns
      status=COMPLETED with actual completion date.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: S
  bounded_context: goals
  dependencies: [S-038]
```

```yaml
story:
  id: S-040
  title: "Goals UI — list, create, detail, progress view"
  description: >
    As a user, I want to see all my goals with progress and manage them
    from a dedicated goals screen.
  acceptance_criteria:
    - GIVEN the user navigates to /goals WHEN the page loads THEN all active
      goals are shown as cards with: name, progress bar, current/target amount,
      target date, on-track status badge.
    - GIVEN the "New Goal" button WHEN clicked THEN a form modal opens with
      fields: name, target amount, target date, category.
    - GIVEN a goal card WHEN clicked THEN the goal detail view shows:
      contribution history, forecast, progress over time (line chart), and
      a "Log Contribution" button.
    - GIVEN the "Log Contribution" form WHEN submitted THEN the progress
      bar updates optimistically.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: L
  bounded_context: goals
  dependencies: [S-039, S-012]
```

```yaml
story:
  id: S-041
  title: "Goals alignment view — savings allocation gap analysis"
  description: >
    As a user, I want to see how my current savings rate maps against my
    goals' required contributions so that I can identify gaps.
  acceptance_criteria:
    - GIVEN the user navigates to /goals/alignment WHEN the page loads THEN
      a summary shows: total required monthly contribution (sum across all
      active goals), current average monthly savings, gap (positive=surplus,
      negative=shortfall).
    - GIVEN individual goals WHEN listed THEN each shows required monthly
      contribution and the % of current savings it represents.
    - GIVEN a shortfall scenario WHEN displayed THEN a visual warning
      highlights the gap amount.
  phase: PHASE-002
  milestone: M2
  priority: P1
  complexity: M
  bounded_context: goals
  dependencies: [S-040]
```

---

### Investments Stories

```yaml
story:
  id: S-042
  title: "Investment holdings schema migration"
  description: >
    As a developer, I want the investment_holdings table migration so that
    the portfolio module has its database foundation.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN
      investment_holdings has: id, workspace_id, asset_name, asset_type (ENUM),
      units (DECIMAL 18,6), purchase_price (BIGINT paise), purchase_date,
      current_price (BIGINT paise), account_label, created_at, updated_at.
    - GIVEN the asset_type ENUM WHEN inspected THEN it includes:
      EQUITY, MUTUAL_FUND, SIP, ETF, CRYPTO, OTHER.
    - GIVEN the table WHEN indexes are checked THEN (workspace_id, asset_type)
      composite index exists.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: S
  bounded_context: investments
  dependencies: [S-004]
```

```yaml
story:
  id: S-043
  title: "Investment holdings CRUD API"
  description: >
    As a developer, I want REST endpoints for managing investment holdings
    so that users can manually maintain their portfolio.
  acceptance_criteria:
    - GIVEN POST /api/v1/investments/holdings WHEN called with valid data
      THEN a holding is created and 201 is returned.
    - GIVEN PUT /api/v1/investments/holdings/{id} WHEN called THEN the
      holding (including current_price) is updated with an audit log entry.
    - GIVEN DELETE /api/v1/investments/holdings/{id} WHEN called THEN the
      holding is soft-deleted.
    - GIVEN GET /api/v1/investments/holdings WHEN called THEN all active
      holdings for the workspace are returned.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: M
  bounded_context: investments
  dependencies: [S-042]
```

```yaml
story:
  id: S-044
  title: "Portfolio summary and analytics API"
  description: >
    As a developer, I want a portfolio summary endpoint that computes total
    invested, current value, gain/loss, and asset allocation so that the
    UI has all necessary data.
  acceptance_criteria:
    - GIVEN GET /api/v1/investments/summary WHEN called THEN it returns:
      total_invested, current_value, unrealized_gain (absolute + pct),
      allocation breakdown by asset_type (list of {type, amount, pct}).
    - GIVEN a holding WHEN the current_price is updated THEN the summary
      reflects the change immediately (cache TTL: 1 minute).
    - GIVEN an asset with > 30% of portfolio value WHEN the summary is
      returned THEN a concentration_risk flag is set on that asset type.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: M
  bounded_context: investments
  dependencies: [S-043]
```

```yaml
story:
  id: S-045
  title: "Portfolio UI — summary cards, holdings table, allocation chart"
  description: >
    As a user, I want to see my portfolio summary with an allocation donut
    chart and a full holdings table so that I have complete portfolio visibility.
  acceptance_criteria:
    - GIVEN the user navigates to /investments WHEN the page loads THEN
      summary cards show: total invested, current value, unrealized gain/loss
      (with color-coding), and portfolio return %.
    - GIVEN the allocation donut chart WHEN rendered THEN each asset type
      is a segment with label and %.
    - GIVEN the holdings table WHEN rendered THEN columns include: asset name,
      type, units, buy price, current price, invested, current value,
      gain/loss %, account. Sortable by any column.
    - GIVEN a holding with concentration > 30% WHEN the row renders THEN
      a warning icon is shown.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: L
  bounded_context: investments
  dependencies: [S-044, S-012]
```

---

### Loans Stories

```yaml
story:
  id: S-046
  title: "Loans schema migration"
  description: >
    As a developer, I want the loans table migration so that the liabilities
    module has its database foundation.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN loans has:
      id, workspace_id, name, lender, principal (BIGINT), outstanding_balance
      (BIGINT), interest_rate (DECIMAL 5,2), emi_amount (BIGINT),
      tenure_months (INT), start_date, next_due_date, loan_type (ENUM),
      status (ENUM ACTIVE/CLOSED), created_at, updated_at.
    - GIVEN the loan_type ENUM WHEN inspected THEN it includes:
      HOME, CAR, PERSONAL, EDUCATION, CREDIT_CARD, OTHER.
    - GIVEN the index WHEN checked THEN (workspace_id, status) composite
      index exists.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: S
  bounded_context: loans
  dependencies: [S-004]
```

```yaml
story:
  id: S-047
  title: "Loans CRUD API"
  description: >
    As a developer, I want REST endpoints for loan management so that users
    can record and maintain their liabilities.
  acceptance_criteria:
    - GIVEN POST /api/v1/loans WHEN called with valid data THEN a loan is
      created with status=ACTIVE.
    - GIVEN PUT /api/v1/loans/{id} WHEN called THEN the loan is updated with
      an audit log entry.
    - GIVEN PUT /api/v1/loans/{id}/close WHEN called THEN status is set to
      CLOSED and outstanding_balance to 0.
    - GIVEN GET /api/v1/loans WHEN called THEN active loans are returned
      sorted by next_due_date ascending.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: M
  bounded_context: loans
  dependencies: [S-046]
```

```yaml
story:
  id: S-048
  title: "Loan amortization schedule API"
  description: >
    As a developer, I want an amortization schedule endpoint so that users
    can see the full repayment breakdown for any loan.
  acceptance_criteria:
    - GIVEN GET /api/v1/loans/{id}/schedule WHEN called THEN it returns an
      array of monthly rows: month_number, payment_date, emi_amount,
      principal_component, interest_component, outstanding_balance.
    - GIVEN the schedule is computed WHEN the math is verified THEN
      principal_component + interest_component = emi_amount for each row
      (within rounding tolerance of ±1 paisa).
    - GIVEN a loan with tenure_months=240 WHEN the schedule is requested
      THEN all 240 rows are returned without timeout (computation cached
      in Redis on first call).
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: M
  bounded_context: loans
  dependencies: [S-047]
```

```yaml
story:
  id: S-049
  title: "Debt payoff projection — prepayment simulation API"
  description: >
    As a developer, I want a prepayment simulation endpoint so that users
    can see the impact of making extra loan payments.
  acceptance_criteria:
    - GIVEN GET /api/v1/loans/{id}/simulate?extra_payment=50000 WHEN called
      THEN it returns: original_payoff_date, new_payoff_date, months_saved,
      interest_saved (BIGINT paise).
    - GIVEN extra_payment=0 WHEN called THEN the result matches the standard
      schedule payoff date.
    - GIVEN an extra payment larger than outstanding balance WHEN called
      THEN 400 is returned with a message.
  phase: PHASE-002
  milestone: M2
  priority: P1
  complexity: S
  bounded_context: loans
  dependencies: [S-048]
```

```yaml
story:
  id: S-050
  title: "Loans UI — liabilities dashboard and EMI schedule"
  description: >
    As a user, I want to see all my loans with total EMI commitment and
    repayment progress so that I can manage my debt effectively.
  acceptance_criteria:
    - GIVEN the user navigates to /loans WHEN the page loads THEN a header
      shows: total outstanding debt, total monthly EMI, debt-to-income ratio.
    - GIVEN the loans list WHEN rendered THEN each loan shows: name, lender,
      outstanding balance, next due date, progress bar (% repaid), monthly EMI.
    - GIVEN a loan card WHEN clicked THEN the detail view shows the full
      amortization schedule table and a prepayment simulation section.
    - GIVEN the prepayment form WHEN the user enters an extra payment amount
      THEN the simulated payoff date and interest saved are shown immediately.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: L
  bounded_context: loans
  dependencies: [S-049, S-012]
```

---

### Import Engine Stories

```yaml
story:
  id: S-051
  title: "Import infrastructure — MinIO bucket, upload API, job schema"
  description: >
    As a developer, I want the file upload endpoint, MinIO integration, and
    import_jobs schema so that the import pipeline has its infrastructure.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN import_jobs
      has: id, workspace_id, file_name, file_key (MinIO object key), format
      (CSV/PDF), status (ENUM), records_total, records_imported, records_failed,
      error_summary (JSON), created_at, completed_at.
    - GIVEN POST /api/v1/imports/upload WHEN called with a valid CSV file
      THEN the file is stored in MinIO, an import_job record is created with
      status=QUEUED, and the job_id is returned.
    - GIVEN a file > 20MB WHEN uploaded THEN 413 is returned.
    - GIVEN a file with unsupported format WHEN uploaded THEN 400 is returned.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: M
  bounded_context: imports
  dependencies: [S-004, S-001]
```

```yaml
story:
  id: S-052
  title: "CSV import parser — column mapping and row validation"
  description: >
    As a developer, I want a CSV parser service that handles column mapping
    and row validation so that CSV bank exports can be reliably ingested.
  acceptance_criteria:
    - GIVEN a CSV file WHEN parsed THEN the service auto-detects column
      positions for: date, amount, description, type (debit/credit).
    - GIVEN a CSV with missing required columns WHEN validation runs THEN
      the job status is set to REVIEW_REQUIRED with a mapping error message.
    - GIVEN a valid CSV WHEN GET /api/v1/imports/{id}/preview is called
      THEN the first 20 rows are returned as structured transaction previews.
    - GIVEN a row with an invalid date format WHEN parsed THEN that row is
      flagged with an error and skipped; the job does not fail entirely.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: L
  bounded_context: imports
  dependencies: [S-051]
```

```yaml
story:
  id: S-053
  title: "PDF statement parser — Indian bank layouts"
  description: >
    As a developer, I want a PDF parser that handles HDFC, ICICI, SBI, and
    Axis bank statement layouts so that users can import from common Indian
    banks.
  acceptance_criteria:
    - GIVEN an HDFC bank statement PDF WHEN parsed THEN transaction rows
      are extracted with date, description, debit/credit amounts, and balance.
    - GIVEN an ICICI or SBI statement PDF WHEN parsed THEN transactions are
      similarly extracted (each bank has its own layout adapter).
    - GIVEN a PDF with password protection WHEN uploaded THEN status is set
      to FAILED with error message "password-protected PDF not supported".
    - GIVEN a successfully parsed PDF WHEN GET /api/v1/imports/{id}/preview
      is called THEN the first 20 rows are returned as structured previews.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: L
  bounded_context: imports
  dependencies: [S-051]
  notes: Use Apache PDFBox or iText for PDF parsing.
```

```yaml
story:
  id: S-054
  title: "Import job async processor — duplicate detection and commit"
  description: >
    As a developer, I want an async Quartz job that processes import files,
    detects duplicates, and commits approved rows so that imports don't block
    the API thread.
  acceptance_criteria:
    - GIVEN a QUEUED import job WHEN the Quartz job runs THEN the job status
      transitions: QUEUED -> PROCESSING -> REVIEW_REQUIRED (if duplicates) or
      COMPLETED.
    - GIVEN duplicate detection WHEN transactions match on (date, amount,
      merchant_normalized) within 24 hours THEN they are flagged as DUPLICATE
      and held for user review.
    - GIVEN user approval via POST /api/v1/imports/{id}/commit WHEN called
      THEN approved rows are inserted into transactions, duplicates are skipped,
      and status is set to COMPLETED.
    - GIVEN a job failure WHEN it occurs THEN status is set to FAILED with
      error details in error_summary.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: L
  bounded_context: imports
  dependencies: [S-052, S-053]
```

```yaml
story:
  id: S-055
  title: "Import review UI — step-through wizard"
  description: >
    As a user, I want a step-through import wizard so that I can review
    mapped columns, resolve duplicates, assign categories, and confirm
    before committing.
  acceptance_criteria:
    - GIVEN the user uploads a file WHEN the wizard opens THEN step 1 shows
      the column mapping table with auto-detected assignments and allows
      manual correction.
    - GIVEN step 2 WHEN rendered THEN it shows duplicate candidates with
      checkboxes: keep, skip.
    - GIVEN step 3 WHEN rendered THEN uncategorized transactions show a
      category selector; bulk-assign option available.
    - GIVEN the final step WHEN the user clicks "Commit Import" THEN a
      confirmation shows total records to import and the user confirms.
    - GIVEN a commit failure WHEN it occurs THEN the wizard shows the error
      and allows retry without re-uploading.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: L
  bounded_context: imports
  dependencies: [S-054, S-012]
```

```yaml
story:
  id: S-056
  title: "Import history UI"
  description: >
    As a user, I want to see a list of past imports so that I can review
    historical imports and re-download original files.
  acceptance_criteria:
    - GIVEN the user navigates to /import WHEN the page loads THEN a list
      of import jobs is shown with: file name, date, format, records imported,
      status badge.
    - GIVEN a completed import WHEN the download icon is clicked THEN the
      original file is downloaded from MinIO.
    - GIVEN a FAILED import WHEN the row is expanded THEN the error summary
      is shown with actionable guidance.
    - GIVEN a REVIEW_REQUIRED import WHEN the row is clicked THEN the import
      wizard re-opens at the review step.
  phase: PHASE-002
  milestone: M2
  priority: P1
  complexity: M
  bounded_context: imports
  dependencies: [S-055]
```

---

### Analytics (Phase 2) Stories

```yaml
story:
  id: S-057
  title: "Cash flow forecasting API — 3-month projection"
  description: >
    As a developer, I want a forecasting endpoint that projects 3 months of
    income and expenses based on recurring patterns and averages so that the
    UI can display forward-looking cash flow.
  acceptance_criteria:
    - GIVEN GET /api/v1/analytics/forecast WHEN called THEN it returns 3
      monthly forecast objects each with: projected_income, projected_expense,
      projected_net, confidence (LOW/MEDIUM/HIGH).
    - GIVEN the forecast logic WHEN implemented THEN it uses: confirmed
      recurring transactions for baseline + 3-month average variable spend
      per category for variable components.
    - GIVEN fewer than 3 months of historical data WHEN forecast is called
      THEN confidence=LOW is returned with a data_insufficient note.
  phase: PHASE-002
  milestone: M2
  priority: P0
  complexity: M
  bounded_context: analytics
  dependencies: [S-023, S-027]
```

```yaml
story:
  id: S-058
  title: "Net worth trend API and chart"
  description: >
    As a user, I want to see my net worth trend over 12 months so that I
    can track wealth accumulation over time.
  acceptance_criteria:
    - GIVEN GET /api/v1/analytics/net-worth/trend WHEN called THEN it returns
      12 monthly data points each with: month, total_assets, total_liabilities,
      net_worth.
    - GIVEN the chart UI WHEN rendered THEN a line chart shows the net worth
      line with assets and liabilities as separate trend lines below.
    - GIVEN net worth data WHEN computing historical snapshots THEN the
      monthly snapshot is calculated as of the last day of each month.
  phase: PHASE-002
  milestone: M2
  priority: P1
  complexity: M
  bounded_context: analytics
  dependencies: [S-013]
```

```yaml
story:
  id: S-059
  title: "Spending heatmap — calendar heatmap chart"
  description: >
    As a user, I want a full-year calendar heatmap of daily spending so that
    I can spot high-spend days and seasonal patterns.
  acceptance_criteria:
    - GIVEN GET /api/v1/analytics/spending-heatmap?year=2026 WHEN called
      THEN it returns an array of {date, total_spend} for every day of the year.
    - GIVEN the heatmap UI WHEN rendered THEN a calendar grid shows intensity
      colors (light to dark) scaled by daily spend amount.
    - GIVEN a day cell WHEN hovered THEN a tooltip shows date and total spend.
    - GIVEN a day cell WHEN clicked THEN the user is navigated to the month
      view for that date.
  phase: PHASE-002
  milestone: M2
  priority: P2
  complexity: M
  bounded_context: analytics
  dependencies: [S-034]
```

---

### Compliance (Phase 2) Stories

```yaml
story:
  id: S-060
  title: "GDPR data export — async ZIP generation"
  description: >
    As a user, I want to export all my financial data so that I own my data
    and can exercise GDPR rights.
  acceptance_criteria:
    - GIVEN POST /api/v1/user/export WHEN called THEN an async job is queued
      and a job_id is returned.
    - GIVEN the job completes WHEN GET /api/v1/user/export/{id} is polled
      THEN a pre-signed MinIO download URL is returned.
    - GIVEN the ZIP file WHEN downloaded THEN it contains:
      transactions.csv, goals.json, investments.json, budgets.json, loans.json.
    - GIVEN the export WHEN the file is inspected THEN no passwords or OAuth2
      tokens are included.
  phase: PHASE-002
  milestone: M2
  priority: P1
  complexity: M
  bounded_context: auth
  dependencies: [S-043, S-037, S-029, S-047]
```

---

## PHASE-003 — AI Finance Assistant

---

### AI Infrastructure Stories

```yaml
story:
  id: S-061
  title: "Spring AI and Claude API integration — client setup"
  description: >
    As a developer, I want Spring AI wired to the Claude API with
    configuration for model selection and timeout so that all AI features
    have a working client.
  acceptance_criteria:
    - GIVEN the Spring AI client is configured WHEN a test prompt is sent
      THEN a valid response is received from the Claude API.
    - GIVEN the client WHEN API key is missing THEN the application starts
      but AI endpoints return 503 with graceful degradation message.
    - GIVEN an AI request WHEN the API takes > 10 seconds THEN the request
      times out and returns 504 with a retry suggestion.
    - GIVEN the AI client configuration WHEN reviewed THEN model, max_tokens,
      temperature, and timeout are externalized to application.yml.
  phase: PHASE-003
  milestone: M3
  priority: P0
  complexity: S
  bounded_context: ai-assistant
  dependencies: [S-002]
```

```yaml
story:
  id: S-062
  title: "Prompt registry — versioned prompt storage and retrieval"
  description: >
    As a developer, I want a prompt registry backed by a database table so
    that prompts are versioned, workspace-aware, and updatable without
    redeployment.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN ai_prompts
      has: id, prompt_key (VARCHAR unique), version (INT), template (TEXT),
      context_vars (JSON array of expected variable names), model_target,
      created_at, is_active (boolean).
    - GIVEN GET /api/v1/ai/prompts/{key} WHEN called THEN the latest active
      prompt for that key is returned.
    - GIVEN PUT /api/v1/ai/prompts/{key} WHEN called with a new template
      THEN a new version row is created (old version retained) and the new
      version becomes active.
    - GIVEN seed data WHEN the app starts THEN default prompts for:
      spending_insight, anomaly_explanation, budget_recommendation,
      health_score_summary are present.
  phase: PHASE-003
  milestone: M3
  priority: P0
  complexity: M
  bounded_context: ai-assistant
  dependencies: [S-061]
```

```yaml
story:
  id: S-063
  title: "AI insight card data model and caching"
  description: >
    As a developer, I want the ai_insights table and Redis caching layer
    for insight cards so that generated insights are stored and reused
    efficiently.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN ai_insights
      has: id, workspace_id, insight_type, content (TEXT), context_snapshot
      (JSON), generated_at, expires_at, is_dismissed (boolean).
    - GIVEN an insight is generated WHEN the same insight_type is requested
      within 1 hour THEN the cached version is returned from Redis without
      a new Claude API call.
    - GIVEN the cache TTL expires WHEN the insight is next requested THEN
      a fresh generation is triggered.
  phase: PHASE-003
  milestone: M3
  priority: P0
  complexity: S
  bounded_context: ai-assistant
  dependencies: [S-062]
```

---

### AI Feature Stories

```yaml
story:
  id: S-064
  title: "On-demand insight generation API — async with polling"
  description: >
    As a developer, I want an async insight generation endpoint so that
    AI generation does not block the API thread.
  acceptance_criteria:
    - GIVEN POST /api/v1/ai/insights WHEN called with insight_type THEN
      a job_id is returned immediately (202 Accepted).
    - GIVEN GET /api/v1/ai/insights/{job_id} WHEN polled THEN it returns
      status=PENDING, PROCESSING, or COMPLETED with the insight content.
    - GIVEN the insight is COMPLETED WHEN the content is inspected THEN
      it is a populated ai_insights record with non-empty content.
    - GIVEN the Claude API fails WHEN generation is attempted THEN status
      is set to FAILED and a human-readable fallback message is returned.
  phase: PHASE-003
  milestone: M3
  priority: P0
  complexity: M
  bounded_context: ai-assistant
  dependencies: [S-063]
```

```yaml
story:
  id: S-065
  title: "Spending anomaly detection — rule-seeded flagging"
  description: >
    As a developer, I want an anomaly detection service that flags unusual
    transactions so that AI insight cards can surface them.
  acceptance_criteria:
    - GIVEN transactions are processed WHEN a transaction amount is > 2×
      the category monthly average (3-month lookback) THEN it is flagged
      as an anomaly with confidence score.
    - GIVEN GET /api/v1/ai/anomalies WHEN called THEN flagged transactions
      from the last 30 days are returned.
    - GIVEN the anomaly detection job WHEN triggered (on import completion
      or on-demand) THEN it completes in under 5 seconds for 10k transactions.
    - GIVEN an anomaly WHEN an AI insight card is generated for it THEN
      the card includes the merchant name, flagged amount, and category average.
  phase: PHASE-003
  milestone: M3
  priority: P0
  complexity: M
  bounded_context: ai-assistant
  dependencies: [S-064, S-023]
```

```yaml
story:
  id: S-066
  title: "Budget recommendation insight card"
  description: >
    As a user, I want AI-generated budget recommendations so that I get
    actionable advice on over-budget categories.
  acceptance_criteria:
    - GIVEN the user triggers a budget insight WHEN the insight is generated
      THEN the AI prompt includes: 3 months of category aggregates, current
      month PVA data, goal required contributions.
    - GIVEN the insight is returned WHEN the content is reviewed THEN it
      names specific over-budget categories and suggests concrete reduction
      targets in INR.
    - GIVEN the budget is on track WHEN an insight is generated THEN the
      card acknowledges good adherence and suggests where surplus could be
      allocated.
  phase: PHASE-003
  milestone: M3
  priority: P0
  complexity: M
  bounded_context: ai-assistant
  dependencies: [S-064, S-030]
```

```yaml
story:
  id: S-067
  title: "Health score AI breakdown and recommendations insight card"
  description: >
    As a user, I want an AI-generated explanation of my health score so that
    I understand what's driving it and how to improve.
  acceptance_criteria:
    - GIVEN the user triggers the health score insight WHEN the insight is
      generated THEN the AI prompt includes: current score, component breakdown
      (savings rate score, debt ratio score, budget adherence score, goal
      progress score), and 3-month trend.
    - GIVEN the insight is returned WHEN the content is reviewed THEN it
      explains the biggest score driver (positive or negative) in plain
      language with 2–3 concrete improvement actions.
    - GIVEN the health score is in the Excellent band WHEN the insight is
      generated THEN the card celebrates the achievement and suggests
      next-level financial goals.
  phase: PHASE-003
  milestone: M3
  priority: P1
  complexity: M
  bounded_context: ai-assistant
  dependencies: [S-064, S-015]
```

```yaml
story:
  id: S-068
  title: "AI insight cards UI — dashboard integration and card display"
  description: >
    As a user, I want to see AI insight cards on the dashboard so that
    I can trigger and read AI-generated financial summaries.
  acceptance_criteria:
    - GIVEN the dashboard WHEN rendered THEN an "AI Insights" section shows
      the latest generated insight cards (up to 3).
    - GIVEN each insight card WHEN displayed THEN it shows: insight type
      badge, generated timestamp, insight content text, and a dismiss button.
    - GIVEN the "Refresh Insights" button WHEN clicked THEN a loading
      indicator shows while the async job runs, then new cards appear.
    - GIVEN an insight is dismissed WHEN is_dismissed is set THEN it
      disappears from the card list without reload.
    - GIVEN the AI service is unavailable WHEN insights are requested
      THEN a graceful "Insights temporarily unavailable" message shows —
      the dashboard does not break.
  phase: PHASE-003
  milestone: M3
  priority: P0
  complexity: M
  bounded_context: ai-assistant
  dependencies: [S-064, S-012]
```

---

## PHASE-004 — APOS Integrated Release

---

### Automation Stories

```yaml
story:
  id: S-069
  title: "Automation rules schema migration"
  description: >
    As a developer, I want the automation_rules table migration so that
    the rules engine has its database foundation.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN
      automation_rules has: id, workspace_id, name, trigger_field (ENUM:
      merchant, amount, description, type), condition (ENUM: contains,
      equals, greater_than, less_than, regex), condition_value, action
      (ENUM: assign_category, add_tag, flag), action_value, priority (INT),
      is_active, created_at.
    - GIVEN the table WHEN indexes are checked THEN (workspace_id, is_active)
      index exists.
  phase: PHASE-004
  milestone: M4
  priority: P0
  complexity: S
  bounded_context: automation
  dependencies: [S-004]
```

```yaml
story:
  id: S-070
  title: "Recurring rules engine — rule evaluation on transaction save"
  description: >
    As a developer, I want a rule evaluation service that applies matching
    automation rules at transaction creation time so that auto-categorization
    works without user intervention.
  acceptance_criteria:
    - GIVEN a transaction is created WHEN the rules engine runs THEN rules
      are evaluated in priority order and the first match is applied.
    - GIVEN a rule with trigger_field=merchant and condition=contains WHEN
      merchant_normalized contains the condition_value THEN the action is
      applied (e.g., category is set).
    - GIVEN no rule matches WHEN a transaction is created THEN the transaction
      is saved unchanged.
    - GIVEN a rule is applied WHEN the transaction is inspected THEN a
      rule_applied_id field records which rule fired.
  phase: PHASE-004
  milestone: M4
  priority: P0
  complexity: M
  bounded_context: automation
  dependencies: [S-069, S-019]
```

```yaml
story:
  id: S-071
  title: "Automation rules CRUD API and UI"
  description: >
    As a user, I want to create, edit, and manage automation rules so that
    my transactions are categorized automatically.
  acceptance_criteria:
    - GIVEN GET /api/v1/automation/rules WHEN called THEN all workspace
      rules are returned ordered by priority.
    - GIVEN POST /api/v1/automation/rules WHEN called with valid rule data
      THEN the rule is created and returned.
    - GIVEN the rules UI WHEN the user navigates to /automation/rules THEN
      the rule list is shown with toggle switches (enable/disable per rule).
    - GIVEN the "New Rule" form WHEN submitted THEN the rule is created and
      appears in the list immediately.
    - GIVEN a rule WHEN the user drags it THEN priority order is updated
      via PATCH /api/v1/automation/rules/reorder.
  phase: PHASE-004
  milestone: M4
  priority: P0
  complexity: L
  bounded_context: automation
  dependencies: [S-070, S-012]
```

```yaml
story:
  id: S-072
  title: "Automation workflow templates — preset templates UI"
  description: >
    As a user, I want preset automation templates I can activate so that
    common financial workflows are set up with one click.
  acceptance_criteria:
    - GIVEN the user navigates to /automation/templates WHEN the page loads
      THEN a template gallery shows preset templates: "Auto-categorize salary",
      "Flag transactions above ₹10,000", "Alert if monthly spend exceeds
      budget by 10%".
    - GIVEN the user clicks "Activate" on a template WHEN the action completes
      THEN a corresponding automation_rule is created with pre-filled values.
    - GIVEN the template requires a threshold value WHEN activated THEN an
      inline configuration form captures the parameter before creating the rule.
  phase: PHASE-004
  milestone: M4
  priority: P1
  complexity: M
  bounded_context: automation
  dependencies: [S-071]
```

---

### Scheduled Reports Stories

```yaml
story:
  id: S-073
  title: "Scheduled reports schema and Quartz job"
  description: >
    As a developer, I want the scheduled_reports table and a Quartz job
    that generates monthly summary reports so that users receive automated
    financial summaries.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN
      scheduled_reports has: id, workspace_id, report_type (MONTHLY_SUMMARY),
      schedule_cron, last_run_at, is_active, created_at.
    - GIVEN the Quartz job fires on the 1st of each month WHEN it runs
      THEN a report is generated for each active monthly schedule with:
      PVA summary, goal progress delta, net worth change, top 5 categories.
    - GIVEN a report is generated WHEN the user navigates to /reports THEN
      the new report appears in the list as downloadable.
  phase: PHASE-004
  milestone: M4
  priority: P1
  complexity: M
  bounded_context: automation
  dependencies: [S-030, S-039, S-058]
```

```yaml
story:
  id: S-074
  title: "Report generation service — PDF report builder"
  description: >
    As a developer, I want a report generation service that produces a PDF
    monthly summary so that users have a portable financial snapshot.
  acceptance_criteria:
    - GIVEN a report generation request WHEN processed THEN a PDF is produced
      with sections: net worth, PVA summary table, goal progress, spending
      breakdown by category.
    - GIVEN the PDF WHEN inspected THEN all monetary values are in INR
      formatting (₹ symbol, comma separators).
    - GIVEN the generated PDF WHEN stored THEN it is saved in MinIO with
      a pre-signed download URL returned.
  phase: PHASE-004
  milestone: M4
  priority: P1
  complexity: M
  bounded_context: automation
  dependencies: [S-073]
  notes: Use iText or OpenPDF for PDF generation.
```

---

### Conversational AI Stories

```yaml
story:
  id: S-075
  title: "Chat session schema and context assembly service"
  description: >
    As a developer, I want the chat_sessions and chat_messages schema and
    a context assembly service so that the AI chat has persistent history
    and workspace-aware context.
  acceptance_criteria:
    - GIVEN the migration runs WHEN the schema is inspected THEN chat_sessions
      has: id, workspace_id, created_at, last_message_at. chat_messages has:
      id, session_id, role (USER/ASSISTANT), content (TEXT), created_at.
    - GIVEN the context assembly service WHEN invoked THEN it produces a
      context block containing: last 90 days category aggregates, active
      goals summary, current month health score, outstanding debt total.
    - GIVEN the context block WHEN its size is measured THEN it is under
      8000 tokens to fit within model context window.
  phase: PHASE-004
  milestone: M4
  priority: P0
  complexity: M
  bounded_context: ai-assistant
  dependencies: [S-063]
```

```yaml
story:
  id: S-076
  title: "Conversational AI chat API — SSE streaming endpoint"
  description: >
    As a developer, I want a streaming chat endpoint using SSE so that AI
    responses appear progressively without blocking the user.
  acceptance_criteria:
    - GIVEN POST /api/v1/ai/chat WHEN called with a user message THEN a
      new or existing session is used, context is assembled, and the Claude
      API is called with streaming enabled.
    - GIVEN the SSE stream WHEN consumed THEN tokens are streamed as
      server-sent events with event type "token" and the full message as
      event type "done".
    - GIVEN the message is complete WHEN stored THEN both the user message
      and assistant response are persisted in chat_messages.
    - GIVEN the Claude API fails mid-stream WHEN the stream breaks THEN an
      error event is sent to the client and the partial message is marked
      as ERROR in the database.
  phase: PHASE-004
  milestone: M4
  priority: P0
  complexity: L
  bounded_context: ai-assistant
  dependencies: [S-075, S-064]
```

```yaml
story:
  id: S-077
  title: "Conversational AI chat UI — chat interface with streaming"
  description: >
    As a user, I want a chat interface where I can ask financial questions
    and see streamed AI responses so that I can converse naturally with
    my financial data.
  acceptance_criteria:
    - GIVEN the user navigates to /ai/chat WHEN the page loads THEN a chat
      interface renders with a message input, send button, and message history.
    - GIVEN the user sends a message WHEN the SSE stream starts THEN the
      assistant message bubble appears immediately and tokens render
      progressively as they arrive.
    - GIVEN the stream completes WHEN the message is fully rendered THEN
      the input field is re-enabled for the next message.
    - GIVEN a streaming error WHEN it occurs THEN an inline error message
      replaces the assistant bubble with a retry option.
    - GIVEN the session history WHEN the chat page loads THEN the last 20
      messages from the current session are pre-loaded.
  phase: PHASE-004
  milestone: M4
  priority: P0
  complexity: L
  bounded_context: ai-assistant
  dependencies: [S-076, S-012]
```

---

### Account Deletion Story

```yaml
story:
  id: S-078
  title: "Account deletion — GDPR right to erasure"
  description: >
    As a user, I want to delete my account and all associated data so that
    I can exercise my GDPR right to erasure.
  acceptance_criteria:
    - GIVEN the user initiates account deletion WHEN DELETE /api/v1/user
      is called THEN the workspace is soft-deleted and a 30-day grace period
      begins.
    - GIVEN the grace period expires WHEN the scheduled job runs THEN all
      PII is hard-deleted: user email, display_name, avatar_url, all
      financial records linked to the workspace.
    - GIVEN the user tries to log in during the grace period WHEN login is
      attempted THEN they see a "Your account is scheduled for deletion"
      message with a restore option.
    - GIVEN the user clicks restore WHEN within the grace period THEN the
      soft-delete is reversed and the account is fully restored.
  phase: PHASE-004
  milestone: M4
  priority: P1
  complexity: M
  bounded_context: auth
  dependencies: [S-009]
```

---

## Story Count Summary

| Phase | Stories | Priority Breakdown |
|-------|---------|-------------------|
| PHASE-001 Foundation MVP | S-001 to S-035 (35 stories) | P0: 25, P1: 8, P2: 2 |
| PHASE-002 Financial Core Beta | S-036 to S-060 (25 stories) | P0: 18, P1: 6, P2: 1 |
| PHASE-003 AI Finance Assistant | S-061 to S-068 (8 stories) | P0: 6, P1: 2 |
| PHASE-004 APOS Integrated Release | S-069 to S-078 (10 stories) | P0: 5, P1: 5 |
| **Total** | **78 stories** | |

---

## Bounded Context Coverage

| Context | Phase 1 | Phase 2 | Phase 3 | Phase 4 |
|---------|---------|---------|---------|---------|
| infrastructure | S-001–S-006 | — | — | — |
| auth | S-007–S-011 | S-060 | — | S-078 |
| analytics | S-012–S-017, S-034–S-035 | S-057–S-059 | — | — |
| transactions | S-018–S-027 | — | — | — |
| budgeting | S-028–S-033 | — | — | — |
| goals | — | S-036–S-041 | — | — |
| investments | — | S-042–S-045 | — | — |
| loans | — | S-046–S-050 | — | — |
| imports | — | S-051–S-056 | — | — |
| ai-assistant | — | — | S-061–S-068 | S-075–S-077 |
| automation | — | — | — | S-069–S-074 |

---

## Dependency Graph (Key Paths)

**Critical path — Phase 1**:
S-001 -> S-002 -> S-004 -> S-007 -> S-010 -> S-011 -> S-012 -> Dashboard widgets
S-004 -> S-018 -> S-019 -> S-020 -> S-021 -> S-024 -> S-025
S-018 -> S-028 -> S-029 -> S-030 -> S-031

**Critical path — Phase 2**:
S-004 -> S-036 -> S-037 -> S-038 -> S-039 -> S-040
S-004 -> S-042 -> S-043 -> S-044 -> S-045
S-004 -> S-046 -> S-047 -> S-048 -> S-049 -> S-050
S-001 -> S-051 -> S-052+S-053 -> S-054 -> S-055

**Critical path — Phase 3**:
S-002 -> S-061 -> S-062 -> S-063 -> S-064 -> S-065+S-066+S-067 -> S-068

**Critical path — Phase 4**:
S-004 -> S-069 -> S-070 -> S-071 -> S-072
S-063 -> S-075 -> S-076 -> S-077
