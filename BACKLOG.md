# Product Backlog — OPF-Agentive-Platform (V2 Baseline)

**TOGAF ADM Audit:** [TOGAF 10 ADM Cycle Review](docs/togaf_adm_cycle_review_v2.md)  
**Engineering Checklist:** [TODO.md](TODO.md) | **Gap List:** [docs/gap_todo_v2.md](docs/gap_todo_v2.md)

---

## Epics by TOGAF ADM Phase

| Epic ID | TOGAF ADM Phase | Priority | Status | Title |
| :--- | :--- | :--- | :--- | :--- |
| `OPF2-EPIC-01` | Preliminary Phase | P0 | `DONE` | Root Maven Aggregator, Java 26 JVM Alignment & Artifact Guardrails |
| `OPF2-EPIC-02` | Phase A: Architecture Vision | P1 | `IN_PROGRESS` | Clarify Implemented vs Target-State Docs & Standardize CBUAE Naming |
| `OPF2-EPIC-03` | Phase B: Business Architecture | P1 | `IN_PROGRESS` | Agent-FTE Scrum Mapping & Consent / TPP Admission Business Flows |
| `OPF2-EPIC-04` | Phase C: Data Architecture | P1 | `IN_PROGRESS` | Typed MongoDB Documents, `pgvector` Adapter & Outbox Tables |
| `OPF2-EPIC-05` | Phase C: Application Architecture | P0 | `IN_PROGRESS` | Hexagonal Ports (`FetchAccountsUseCase`), JWT Security & Real ACL/MCP/SDK |
| `OPF2-EPIC-06` | Phase D: Technology Architecture | P2 | `READY` | OpenShift/Terraform Reconciliation, Secrets & Spring Boot `4.1.x` Upgrade |
| `OPF2-EPIC-07` | Phase E & F: Migration Planning | P1 | `DONE` | Evolutionary Roadmap to V3 Security Hardening & V4 BaaS / Sandwich Architecture |
| `OPF2-EPIC-08` | Phase G & H: Governance & Change | P2 | `READY` | Diagram Catalogue, Change-Evidence CI & ADR Registry |

---

## Prioritized User Stories

### Preliminary & Phase A (`OPF2-EPIC-01`, `OPF2-EPIC-02`)
- **`OPF2-US-001`** *(P0 | `DONE`)*: Add root aggregator `pom.xml` across all 6 Java modules and standardize Java 21 bytecode for Java 26 JVM runtime with ByteBuddy `1.17.5` and JaCoCo `0.8.15`.
- **`OPF2-US-002`** *(P0 | `DONE`)*: Apply `.gitignore` compile/runtime artifact guardrails at root and `opf-nebras-mcp-server/`.
- **`OPF2-US-003`** *(P1 | `DONE`)*: Update `README.md` and `docs/*_v2.md` to separate implemented prototype slices from target-state infrastructure and standardize CBUAE terminology.

### Phase B & Phase C — Business & Data (`OPF2-EPIC-03`, `OPF2-EPIC-04`)
- **`OPF2-US-004`** *(P1 | `DONE`)*: Reconcile `ai-patterns/src/main/resources/scrum-business.md` with actual `com/xbank/opf/patterns/...` classes.
- **`OPF2-US-005`** *(P1 | `DONE`)*: Replace `MongoRepository<Object, String>` in `identity-access/party-data-service` with typed `ConsentDocument`, `TppApplicationDocument`, and `PartyProfileDocument` documents and repositories.
- **`OPF2-US-006`** *(P1 | `READY`)*: Implement a `SemanticCacheGate` / `pgvector` repository adapter replacing sandbox-only SQL/shell mocks.
- **`OPF2-US-007`** *(P1 | `DONE`)*: Add PII scrubbing, tokenization, and deterministic reconstruction outside prompt context (`Agent3Scoper` -> `DataSanitizerPort`).

### Phase C — Application (`OPF2-EPIC-05`)
- **`OPF2-US-008`** *(P0 | `DONE`)*: Refactor `OpenFinanceController` to invoke a hexagonal `FetchAccountsUseCase` -> `FetchAccountsService` -> `OpenFinanceWorkflowPort` (`LocalOpenFinanceWorkflowAdapter` / `TemporalOpenFinanceWorkflowAdapter`) rather than querying an unstarted Temporal stub.
- **`OPF2-US-009`** *(P0 | `DONE`)*: Add stateless Spring Security OAuth2 JWT resource-server config, `ConsentSecurityValidator` (scope & DPoP checks), `ConsentManagementService` state transitions, and unit/controller tests in `party-data-service`.
- **`OPF2-US-010`** *(P1 | `DONE`)*: Implement transactional outbox persistence/publish (`PaymentCommand`, `OutboxEvent`, `PaymentCommandService`) in `mediator-layer` and typed `CoreBankingRequest`/`CoreBankingResponse` + XXE-hardened `FinacleXmlMapper` in `anti-corruption-layer`.
- **`OPF2-US-011`** *(P1 | `READY`)*: Replace hardcoded `ws://localhost:8080` in `presentation-layer/*` and align `frontend-x-bank-souq` onboarding with backend endpoints.
- **`OPF2-US-012`** *(P1 | `DONE` — Java SDK ports; MCP server live gateway follow-up open)*: Wire `opf-nebras-java-sdk` with injectable `NebrasTransportPort` (`HttpNebrasTransportAdapter` / `LocalNebrasTransportAdapter`) and `DpopProofProviderPort` while keeping backwards-compatible 2-arg `NebrasClient`.

### Phase D, E, F, G, H (`OPF2-EPIC-06`, `OPF2-EPIC-07`, `OPF2-EPIC-08`)
- **`OPF2-US-013`** *(P2 | `READY`)*: Resolve EKS-vs-ROSA naming in `infrastructure/terraform/main.tf` and add Zookeeper/KRaft parity to `infrastructure/openshift/03-temporal-kafka.yaml`.
- **`OPF2-US-014`** *(P2 | `READY`)*: Replace hardcoded sandbox credentials with Kubernetes Secrets and `.env.example`.
- **`OPF2-US-015`** *(P2 | `READY`)*: Upgrade Spring Boot `3.2.x` -> `4.1.x` so all modules compile directly with `--release 26`.
- **`OPF2-US-016`** *(P1 | `DONE`)*: Reconcile `docs/diagrams/nebras_sdk_class_v2.puml` with `NebrasClient.java`, add `docs/diagrams/README.md`, and publish [`docs/diagrams/togaf_adm_cycle_v2.puml`](docs/diagrams/togaf_adm_cycle_v2.puml) ([rendered SVG](docs/diagrams/rendered/TOGAF_ADM_Cycle_v2.svg)).
- **`OPF2-US-017`** *(P2 | `READY`)*: Add GitHub Actions CI workflow enforcing Maven tests, frontend builds, PlantUML renders, and ADR governance.
