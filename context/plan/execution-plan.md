# APOS Finance — Execution Plan

> Generated: 2026-05-19
> Total stories: 78 across 4 phases
> Execution model: AI agent sessions. Stories within each batch can run in parallel.
> Rule: A story enters a batch only when ALL its `depends_on` stories are done.

---

## Phase 1 — Foundation MVP
**Deadline: 2026-07-15 (Hard)**
**Stories: S-001 to S-035 (35 stories)**
**Estimated batches: 9**

---

### Batch 1 (Parallel) — No dependencies
Stories: **S-001, S-002, S-003**

| Story | Title |
|-------|-------|
| S-001 | Docker Compose development environment |
| S-002 | Spring Boot project scaffold with Gradle multi-module structure |
| S-003 | Next.js 14 frontend scaffold with Tailwind, Zustand, TanStack Query |

Unlocks: S-004, S-005, S-006

---

### Batch 2 (Parallel)
Stories: **S-004, S-005, S-006**
Depends on: Batch 1

| Story | Title | Depends on |
|-------|-------|-----------|
| S-004 | Flyway migration pipeline and base schema | S-002 |
| S-005 | GitHub Actions CI pipeline | S-002, S-003 |
| S-006 | OpenAPI documentation endpoint | S-002 |

Unlocks: S-007, S-018, S-022 (via S-018)

---

### Batch 3 (Parallel)
Stories: **S-007, S-018**
Depends on: Batch 2

| Story | Title | Depends on |
|-------|-------|-----------|
| S-007 | OAuth2 Google login backend — token issuance | S-004 |
| S-018 | Transaction and category schema migration | S-004 |

Unlocks: S-008, S-009, S-010, S-019, S-022, S-028

---

### Batch 4 (Parallel)
Stories: **S-008, S-009, S-010, S-019, S-022, S-028**
Depends on: Batch 3

| Story | Title | Depends on |
|-------|-------|-----------|
| S-008 | OAuth2 GitHub login backend | S-007 |
| S-009 | JWT refresh token rotation endpoint | S-007 |
| S-010 | Workspace auto-provisioning on first login | S-007 |
| S-019 | Transaction CRUD API — create, read, update, delete | S-018 |
| S-022 | Category management API | S-018 |
| S-028 | Budget plan schema migration | S-018 |

Unlocks: S-011, S-020, S-023 (via S-020), S-024 (partial), S-026 (partial), S-027, S-029 (partial)

---

### Batch 5 (Parallel)
Stories: **S-011, S-020, S-027, S-029**
Depends on: Batch 4

| Story | Title | Depends on |
|-------|-------|-----------|
| S-011 | Auth login page and OAuth2 redirect UI | S-007, S-008, S-003 |
| S-020 | Transaction list API — pagination, sort, filter | S-019 |
| S-027 | Recurring transaction detection background job | S-019 |
| S-029 | Budget plan CRUD API | S-028, S-022 |

Unlocks: S-012, S-021, S-023, S-030 (partial)

---

### Batch 6 (Parallel)
Stories: **S-012, S-021, S-023**
Depends on: Batch 5

| Story | Title | Depends on |
|-------|-------|-----------|
| S-012 | Dashboard shell layout — sidebar, header, route structure | S-011, S-003 |
| S-021 | Transaction full-text search API | S-020 |
| S-023 | Transaction aggregation API — summary by category, merchant, month | S-020 |

Unlocks: S-013, S-014, S-015, S-016, S-017, S-024, S-030, S-034, S-035

---

### Batch 7 (Parallel)
Stories: **S-013, S-014, S-015, S-016, S-017, S-024, S-030, S-034, S-035**
Depends on: Batch 6

| Story | Title | Depends on |
|-------|-------|-----------|
| S-013 | Net worth widget | S-012 |
| S-014 | Cash flow summary widget — income vs expense bar chart | S-012 |
| S-015 | Financial health score widget | S-012 |
| S-016 | Recent transactions and savings rate widgets | S-012 |
| S-017 | Budget adherence and goals progress widgets | S-012 |
| S-024 | Transaction list UI — TanStack Table with filters | S-020, S-021, S-012 |
| S-030 | Planned vs Actual API — budget vs spend comparison | S-029, S-023 |
| S-034 | Spending breakdown chart — by category and period | S-023, S-012 |
| S-035 | Income vs expense trend chart — 12-month bar chart | S-023, S-012 |

Unlocks: S-025, S-026, S-031

---

### Batch 8 (Parallel)
Stories: **S-025, S-026, S-031**
Depends on: Batch 7

| Story | Title | Depends on |
|-------|-------|-----------|
| S-025 | Manual transaction entry form | S-024, S-022 |
| S-026 | Transaction edit drawer and soft delete | S-024, S-019 |
| S-031 | Budget setup and PVA UI | S-030, S-012 |

Unlocks: S-032, S-033

---

### Batch 9 (Parallel)
Stories: **S-032, S-033**
Depends on: Batch 8

| Story | Title | Depends on |
|-------|-------|-----------|
| S-032 | Month view calendar UI | S-031 |
| S-033 | Budget analytics — historical adherence chart | S-031 |

Unlocks: Phase 2 begins

---

## Phase 2 — Financial Core Beta
**Deadline: 2026-09-01 (Hard)**
**Stories: S-036 to S-060 (25 stories)**
**Estimated batches: 7**
**Note:** All Phase 1 stories (S-001–S-035) are complete. S-004, S-001, S-012, S-013, S-023, S-027, S-029, S-030, S-034 are prerequisites carried from Phase 1.

---

### Batch 1 (Parallel)
Stories: **S-036, S-042, S-046, S-051, S-057, S-058, S-059**
Depends on: Phase 1 complete

| Story | Title | Depends on |
|-------|-------|-----------|
| S-036 | Goals schema migration | S-004 |
| S-042 | Investment holdings schema migration | S-004 |
| S-046 | Loans schema migration | S-004 |
| S-051 | Import infrastructure — MinIO bucket, upload API, job schema | S-004, S-001 |
| S-057 | Cash flow forecasting API — 3-month projection | S-023, S-027 |
| S-058 | Net worth trend API and chart | S-013 |
| S-059 | Spending heatmap — calendar heatmap chart | S-034 |

Unlocks: S-037, S-043, S-047, S-052, S-053

---

### Batch 2 (Parallel)
Stories: **S-037, S-043, S-047, S-052, S-053**
Depends on: Batch 1

| Story | Title | Depends on |
|-------|-------|-----------|
| S-037 | Goals CRUD API | S-036 |
| S-043 | Investment holdings CRUD API | S-042 |
| S-047 | Loans CRUD API | S-046 |
| S-052 | CSV import parser — column mapping and row validation | S-051 |
| S-053 | PDF statement parser — Indian bank layouts | S-051 |

Unlocks: S-038, S-044, S-048, S-054, S-060 (partial)

---

### Batch 3 (Parallel)
Stories: **S-038, S-044, S-048, S-054, S-060**
Depends on: Batch 2

| Story | Title | Depends on |
|-------|-------|-----------|
| S-038 | Goal contributions API and progress calculation | S-037 |
| S-044 | Portfolio summary and analytics API | S-043 |
| S-048 | Loan amortization schedule API | S-047 |
| S-054 | Import job async processor — duplicate detection and commit | S-052, S-053 |
| S-060 | GDPR data export — async ZIP generation | S-043, S-037, S-029, S-047 |

Unlocks: S-039, S-045, S-049, S-055

---

### Batch 4 (Parallel)
Stories: **S-039, S-045, S-049, S-055**
Depends on: Batch 3

| Story | Title | Depends on |
|-------|-------|-----------|
| S-039 | Goal forecasting — projected completion date | S-038 |
| S-045 | Portfolio UI — summary cards, holdings table, allocation chart | S-044, S-012 |
| S-049 | Debt payoff projection — prepayment simulation API | S-048 |
| S-055 | Import review UI — step-through wizard | S-054, S-012 |

Unlocks: S-040, S-050

---

### Batch 5 (Parallel)
Stories: **S-040, S-050**
Depends on: Batch 4

| Story | Title | Depends on |
|-------|-------|-----------|
| S-040 | Goals UI — list, create, detail, progress view | S-039, S-012 |
| S-050 | Loans UI — liabilities dashboard and EMI schedule | S-049, S-012 |

Unlocks: S-041, S-056

---

### Batch 6 (Parallel)
Stories: **S-041, S-056**
Depends on: Batch 5

| Story | Title | Depends on |
|-------|-------|-----------|
| S-041 | Goals alignment view — savings allocation gap analysis | S-040 |
| S-056 | Import history UI | S-055 |

Unlocks: Phase 3 begins

---

## Phase 3 — AI Finance Assistant
**Deadline: 2026-10-15 (Soft)**
**Stories: S-061 to S-068 (8 stories)**
**Estimated batches: 5**
**Note:** All Phase 2 stories are complete. S-002, S-012, S-015, S-023, S-030 are prerequisites carried from earlier phases.

---

### Batch 1 (Sequential entry point)
Stories: **S-061**
Depends on: Phase 2 complete

| Story | Title | Depends on |
|-------|-------|-----------|
| S-061 | Spring AI and Claude API integration — client setup | S-002 |

Unlocks: S-062

---

### Batch 2
Stories: **S-062**
Depends on: Batch 1

| Story | Title | Depends on |
|-------|-------|-----------|
| S-062 | Prompt registry — versioned prompt storage and retrieval | S-061 |

Unlocks: S-063

---

### Batch 3
Stories: **S-063**
Depends on: Batch 2

| Story | Title | Depends on |
|-------|-------|-----------|
| S-063 | AI insight card data model and caching | S-062 |

Unlocks: S-064

---

### Batch 4
Stories: **S-064**
Depends on: Batch 3

| Story | Title | Depends on |
|-------|-------|-----------|
| S-064 | On-demand insight generation API — async with polling | S-063 |

Unlocks: S-065, S-066, S-067, S-068

---

### Batch 5 (Parallel)
Stories: **S-065, S-066, S-067, S-068**
Depends on: Batch 4

| Story | Title | Depends on |
|-------|-------|-----------|
| S-065 | Spending anomaly detection — rule-seeded flagging | S-064, S-023 |
| S-066 | Budget recommendation insight card | S-064, S-030 |
| S-067 | Health score AI breakdown and recommendations insight card | S-064, S-015 |
| S-068 | AI insight cards UI — dashboard integration and card display | S-064, S-012 |

Unlocks: Phase 4 begins

---

## Phase 4 — APOS Integrated Release
**Deadline: 2026-12-01 (Hard)**
**Stories: S-069 to S-078 (10 stories)**
**Estimated batches: 4**
**Note:** All Phase 3 stories are complete. S-004, S-009, S-012, S-019, S-030, S-039, S-058, S-063, S-064 are prerequisites carried from earlier phases.

---

### Batch 1 (Parallel)
Stories: **S-069, S-073, S-075, S-078**
Depends on: Phase 3 complete

| Story | Title | Depends on |
|-------|-------|-----------|
| S-069 | Automation rules schema migration | S-004 |
| S-073 | Scheduled reports schema and Quartz job | S-030, S-039, S-058 |
| S-075 | Chat session schema and context assembly service | S-063 |
| S-078 | Account deletion — GDPR right to erasure | S-009 |

Unlocks: S-070, S-074, S-076

---

### Batch 2 (Parallel)
Stories: **S-070, S-074, S-076**
Depends on: Batch 1

| Story | Title | Depends on |
|-------|-------|-----------|
| S-070 | Recurring rules engine — rule evaluation on transaction save | S-069, S-019 |
| S-074 | Report generation service — PDF report builder | S-073 |
| S-076 | Conversational AI chat API — SSE streaming endpoint | S-075, S-064 |

Unlocks: S-071, S-077

---

### Batch 3 (Parallel)
Stories: **S-071, S-077**
Depends on: Batch 2

| Story | Title | Depends on |
|-------|-------|-----------|
| S-071 | Automation rules CRUD API and UI | S-070, S-012 |
| S-077 | Conversational AI chat UI — chat interface with streaming | S-076, S-012 |

Unlocks: S-072

---

### Batch 4
Stories: **S-072**
Depends on: Batch 3

| Story | Title | Depends on |
|-------|-------|-----------|
| S-072 | Automation workflow templates — preset templates UI | S-071 |

---

## Summary

| Phase | Batches | Stories | Max Parallel in One Batch |
|-------|---------|---------|--------------------------|
| Phase 1 — Foundation MVP | 9 | 35 | 9 (Batch 7) |
| Phase 2 — Financial Core Beta | 6 | 25 | 7 (Batch 1) |
| Phase 3 — AI Finance Assistant | 5 | 8 | 4 (Batch 5) |
| Phase 4 — APOS Integrated Release | 4 | 10 | 4 (Batch 1) |
| **Total** | **24** | **78** | |

## Critical Path (Longest Sequential Chain)

The minimum number of sequential steps required end-to-end, ignoring parallelism:

```
S-001/S-002/S-003
  -> S-004
  -> S-007
  -> S-008
  -> S-011
  -> S-012
  [Phase 1 unlocks Phase 2 infra via S-004]
  -> S-018 -> S-019 -> S-020 -> S-021/S-023
  -> S-024 -> S-025/S-026
  -> S-030 -> S-031 -> S-032/S-033
  [Phase 2]
  -> S-036 -> S-037 -> S-038 -> S-039 -> S-040 -> S-041
  [Phase 3]
  -> S-061 -> S-062 -> S-063 -> S-064 -> S-065/S-066/S-067/S-068
  [Phase 4]
  -> S-069/S-075 -> S-070/S-076 -> S-071/S-077 -> S-072
```

Total critical-path length: **24 sequential steps** (24 batches across all phases).
Stories that do not fall on the critical path can be parallelized and will not extend the overall timeline if completed within their batch window.
