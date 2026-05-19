# APOS Finance — Kanban Board

**Last Updated**: 2026-05-19
**Total Stories**: 78

## Status Legend
- `todo` — not started
- `in_progress` — agent currently working on it
- `done` — completed and reviewed
- `blocked` — waiting on dependency

---

## Todo

| Story ID | Title | Phase | Milestone | Complexity | Depends On |
|----------|-------|-------|-----------|------------|------------|
| S-008 | OAuth2 GitHub login backend | PHASE-001 | M1 | S | [S-007] |
| S-009 | JWT refresh token rotation endpoint | PHASE-001 | M1 | M | [S-007] |
| S-010 | Workspace auto-provisioning on first login | PHASE-001 | M1 | S | [S-007] |
| S-011 | Auth login page and OAuth2 redirect UI | PHASE-001 | M1 | M | [S-007, S-008, S-003] |
| S-012 | Dashboard shell layout — sidebar, header, route structure | PHASE-001 | M1 | M | [S-011, S-003] |
| S-013 | Net worth widget | PHASE-001 | M1 | M | [S-012] |
| S-014 | Cash flow summary widget — income vs expense bar chart | PHASE-001 | M1 | M | [S-012] |
| S-015 | Financial health score widget | PHASE-001 | M1 | M | [S-012] |
| S-016 | Recent transactions and savings rate widgets | PHASE-001 | M1 | M | [S-012] |
| S-017 | Budget adherence and goals progress widgets | PHASE-001 | M1 | M | [S-012] |
| S-018 | Transaction and category schema migration | PHASE-001 | M1 | S | [S-004] |
| S-019 | Transaction CRUD API — create, read, update, delete | PHASE-001 | M1 | M | [S-018] |
| S-020 | Transaction list API — pagination, sort, filter | PHASE-001 | M1 | M | [S-019] |
| S-021 | Transaction full-text search API | PHASE-001 | M1 | S | [S-020] |
| S-022 | Category management API | PHASE-001 | M1 | S | [S-018] |
| S-023 | Transaction aggregation API — summary by category, merchant, month | PHASE-001 | M1 | M | [S-020] |
| S-024 | Transaction list UI — TanStack Table with filters | PHASE-001 | M1 | L | [S-020, S-021, S-012] |
| S-025 | Manual transaction entry form | PHASE-001 | M1 | M | [S-024, S-022] |
| S-026 | Transaction edit drawer and soft delete | PHASE-001 | M1 | S | [S-024, S-019] |
| S-027 | Recurring transaction detection background job | PHASE-001 | M1 | M | [S-019] |
| S-028 | Budget plan schema migration | PHASE-001 | M1 | S | [S-018] |
| S-029 | Budget plan CRUD API | PHASE-001 | M1 | M | [S-028, S-022] |
| S-030 | Planned vs Actual API — budget vs spend comparison | PHASE-001 | M1 | M | [S-029, S-023] |
| S-031 | Budget setup and PVA UI | PHASE-001 | M1 | L | [S-030, S-012] |
| S-032 | Month view calendar UI | PHASE-001 | M1 | M | [S-031] |
| S-033 | Budget analytics — historical adherence chart | PHASE-001 | M1 | S | [S-031] |
| S-034 | Spending breakdown chart — by category and period | PHASE-001 | M1 | M | [S-023, S-012] |
| S-035 | Income vs expense trend chart — 12-month bar chart | PHASE-001 | M1 | S | [S-023, S-012] |
| S-036 | Goals schema migration | PHASE-002 | M2 | S | [S-004] |
| S-037 | Goals CRUD API | PHASE-002 | M2 | M | [S-036] |
| S-038 | Goal contributions API and progress calculation | PHASE-002 | M2 | M | [S-037] |
| S-039 | Goal forecasting — projected completion date | PHASE-002 | M2 | S | [S-038] |
| S-040 | Goals UI — list, create, detail, progress view | PHASE-002 | M2 | L | [S-039, S-012] |
| S-041 | Goals alignment view — savings allocation gap analysis | PHASE-002 | M2 | M | [S-040] |
| S-042 | Investment holdings schema migration | PHASE-002 | M2 | S | [S-004] |
| S-043 | Investment holdings CRUD API | PHASE-002 | M2 | M | [S-042] |
| S-044 | Portfolio summary and analytics API | PHASE-002 | M2 | M | [S-043] |
| S-045 | Portfolio UI — summary cards, holdings table, allocation chart | PHASE-002 | M2 | L | [S-044, S-012] |
| S-046 | Loans schema migration | PHASE-002 | M2 | S | [S-004] |
| S-047 | Loans CRUD API | PHASE-002 | M2 | M | [S-046] |
| S-048 | Loan amortization schedule API | PHASE-002 | M2 | M | [S-047] |
| S-049 | Debt payoff projection — prepayment simulation API | PHASE-002 | M2 | S | [S-048] |
| S-050 | Loans UI — liabilities dashboard and EMI schedule | PHASE-002 | M2 | L | [S-049, S-012] |
| S-051 | Import infrastructure — MinIO bucket, upload API, job schema | PHASE-002 | M2 | M | [S-004, S-001] |
| S-052 | CSV import parser — column mapping and row validation | PHASE-002 | M2 | L | [S-051] |
| S-053 | PDF statement parser — Indian bank layouts | PHASE-002 | M2 | L | [S-051] |
| S-054 | Import job async processor — duplicate detection and commit | PHASE-002 | M2 | L | [S-052, S-053] |
| S-055 | Import review UI — step-through wizard | PHASE-002 | M2 | L | [S-054, S-012] |
| S-056 | Import history UI | PHASE-002 | M2 | M | [S-055] |
| S-057 | Cash flow forecasting API — 3-month projection | PHASE-002 | M2 | M | [S-023, S-027] |
| S-058 | Net worth trend API and chart | PHASE-002 | M2 | M | [S-013] |
| S-059 | Spending heatmap — calendar heatmap chart | PHASE-002 | M2 | M | [S-034] |
| S-060 | GDPR data export — async ZIP generation | PHASE-002 | M2 | M | [S-043, S-037, S-029, S-047] |
| S-061 | Spring AI and Claude API integration — client setup | PHASE-003 | M3 | S | [S-002] |
| S-062 | Prompt registry — versioned prompt storage and retrieval | PHASE-003 | M3 | M | [S-061] |
| S-063 | AI insight card data model and caching | PHASE-003 | M3 | S | [S-062] |
| S-064 | On-demand insight generation API — async with polling | PHASE-003 | M3 | M | [S-063] |
| S-065 | Spending anomaly detection — rule-seeded flagging | PHASE-003 | M3 | M | [S-064, S-023] |
| S-066 | Budget recommendation insight card | PHASE-003 | M3 | M | [S-064, S-030] |
| S-067 | Health score AI breakdown and recommendations insight card | PHASE-003 | M3 | M | [S-064, S-015] |
| S-068 | AI insight cards UI — dashboard integration and card display | PHASE-003 | M3 | M | [S-064, S-012] |
| S-069 | Automation rules schema migration | PHASE-004 | M4 | S | [S-004] |
| S-070 | Recurring rules engine — rule evaluation on transaction save | PHASE-004 | M4 | M | [S-069, S-019] |
| S-071 | Automation rules CRUD API and UI | PHASE-004 | M4 | L | [S-070, S-012] |
| S-072 | Automation workflow templates — preset templates UI | PHASE-004 | M4 | M | [S-071] |
| S-073 | Scheduled reports schema and Quartz job | PHASE-004 | M4 | M | [S-030, S-039, S-058] |
| S-074 | Report generation service — PDF report builder | PHASE-004 | M4 | M | [S-073] |
| S-075 | Chat session schema and context assembly service | PHASE-004 | M4 | M | [S-063] |
| S-076 | Conversational AI chat API — SSE streaming endpoint | PHASE-004 | M4 | L | [S-075, S-064] |
| S-077 | Conversational AI chat UI — chat interface with streaming | PHASE-004 | M4 | L | [S-076, S-012] |
| S-078 | Account deletion — GDPR right to erasure | PHASE-004 | M4 | M | [S-009] |

## In Progress

| Story ID | Title | Phase | Milestone | Complexity | Started |
|----------|-------|-------|-----------|------------|---------|
| S-007 | OAuth2 Google login backend — token issuance | PHASE-001 | M1 | M | 2026-05-19 |

## Done

| Story ID | Title | Phase | Milestone | Completed |
|----------|-------|-------|-----------|-----------|
| S-001 | Docker Compose development environment | PHASE-001 | M1 | 2026-05-19 |
| S-002 | Spring Boot project scaffold with Gradle multi-module structure | PHASE-001 | M1 | 2026-05-19 |
| S-003 | Next.js 14 frontend scaffold with Tailwind, Zustand, TanStack Query | PHASE-001 | M1 | 2026-05-19 |
| S-004 | Flyway migration pipeline and base schema | PHASE-001 | M1 | 2026-05-19 |
| S-005 | GitHub Actions CI pipeline | PHASE-001 | M1 | 2026-05-19 |
| S-006 | OpenAPI documentation endpoint | PHASE-001 | M1 | 2026-05-19 |

## Blocked

| Story ID | Title | Reason | Blocking Stories |
|----------|-------|--------|-----------------|
