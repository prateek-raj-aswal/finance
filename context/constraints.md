# Constraints

<!-- 
  This file is injected into agent prompts via {{context.constraints}}.
  Constraints guide every agent's decisions — the planner scopes features around them,
  the architect designs within them, and the reviewer validates against them.
-->

# Timeline

| Milestone | Target Date | Hard/Soft Deadline | Notes |
|-----------|-------------|-------------------|-------|
| Foundation MVP | 2026-07-15 | Hard | Authentication, dashboard shell, transaction engine, budgeting, analytics widgets |
| Financial Core Beta | 2026-09-01 | Hard | Goals, portfolio tracking, liabilities, imports, forecasting |
| AI Finance Assistant | 2026-10-15 | Soft | AI insights, anomaly detection, recommendations, conversational assistant |
| APOS Integrated Release | 2026-12-01 | Hard | Agent workflows, automation routines, ecosystem integrations |

---

# Budget

| Category | Budget | Notes |
|----------|--------|-------|
| Cloud Infrastructure | $100-$150/month initially | Self-host friendly architecture preferred |
| Third-party Services | Minimal | Prefer OSS integrations and free-tier APIs |
| Team Size | Solo developer initially | Maintainable modular architecture required |
| AI/LLM Costs | $20-$50/month | Selective AI usage only where valuable |

---

# Performance Requirements

| Metric | Requirement | Priority |
|--------|-------------|----------|
| Dashboard Initial Load | < 2s | Must |
| Widget Render Time | < 100ms | Must |
| Transaction Query Response | < 300ms | Must |
| AI Insight Generation | < 5s | Should |
| Import Validation Time | < 30s for 10k records | Should |
| Chart Interaction Latency | < 100ms | Must |
| Search Response | < 500ms | Must |
| DB Query Time | < 50ms indexed reads | Must |
| Uptime SLA | 99.9% | Should |

---

# Scale Expectations

| Dimension | V1 (Launch) | V2 (6 months) | V3 (18 months) |
|-----------|------------|---------------|----------------|
| Users | 100 | 10K | 100K+ |
| Requests/day | 50K | 5M | 100M |
| Data volume | 10GB | 500GB | 20TB |
| Concurrent users | 50 | 5K | 50K |
| Financial records | 500K | 100M | 5B |

---

# Regulatory & Compliance

| Regulation | Applies? | Impact |
|-----------|----------|--------|
| GDPR | Yes | Export, deletion, consent handling |
| SOC 2 | Future | Audit logging and operational controls |
| PCI DSS | Partial Future | If payment integrations are added |
| CCPA | Yes | Privacy and user access requests |

---

## Data Residency
- **Required regions**: No hard restrictions initially
- **Cross-border transfer**: Allowed initially

---

## Data Retention
- **Financial data**: Retain until user deletion request
- **Logs**: 30 days hot storage, 1 year cold storage
- **Backups**: Daily backups retained for 30 days
- **Audit trails**: Immutable financial event history

---

# Security Constraints

| Constraint | Requirement |
|-----------|-------------|
| Authentication | OAuth 2.0 + JWT |
| Authorization | Role-aware workspace permissions |
| Encryption at rest | AES-256 |
| Encryption in transit | TLS 1.2 minimum |
| Secret management | Environment variables initially, Vault later |
| Dependency scanning | Trivy/Snyk during CI pipeline |
| Audit logging | Mandatory for financial mutations |
| PII Protection | Data masking support |

---

# Technical Constraints

## Must Use
- Spring Boot backend
- Next.js frontend
- PostgreSQL database
- Redis caching layer
- Dockerized deployment
- REST APIs
- Kafka-ready event-driven architecture
- Modular monolith architecture initially
- Responsive desktop-first UI

---

## Must Not Use
- No vendor lock-in
- No tightly coupled AI implementation
- No synchronous long-running operations on API threads
- No paid UI component libraries
- No premature microservices fragmentation

---

## Compatibility Requirements

- **Browsers**:
  - Chrome latest 2 versions
  - Firefox latest 2 versions
  - Edge latest 2 versions
  - Safari latest 2 versions

- **Mobile**:
  - Responsive web support mandatory
  - Native apps out of scope initially

- **Accessibility**:
  - WCAG 2.1 Level AA target

- **API Versioning**:
  - URL-based versioning (`/api/v1`)

---

# Organizational Constraints

| Constraint | Details |
|-----------|---------|
| Development Model | AI-assisted solo development |
| Deployment Strategy | Local-first + cloud-ready |
| Documentation | All modules must be documented |
| Observability | Structured logs and metrics mandatory |
| Testing | Critical financial logic must have automated coverage |

---

# Architectural Constraints

## Initial Architecture Style
- Modular monolith
- Clear bounded contexts
- Event-driven internal communication
- Future microservice extraction support

## Core Bounded Contexts
- auth
- transactions
- budgeting
- goals
- investments
- loans
- analytics
- ai-assistant
- imports

---

# AI Constraints

| Constraint | Requirement |
|-----------|-------------|
| AI Usage | Assistive, not autonomous initially |
| Prompt Management | Version-controlled prompts |
| AI Context | Workspace-aware persistent memory |
| LLM Failures | Must gracefully degrade |
| AI Latency | Non-blocking UI interactions |

---