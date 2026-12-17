# OPF-Agentive-Platform (V2) Gap To-Do List

Synchronized with [`BACKLOG.md`](../BACKLOG.md), [`TODO.md`](../TODO.md), and [`docs/togaf_adm_cycle_review_v2.md`](togaf_adm_cycle_review_v2.md).

## P0 — Build Baseline, Runtime Wiring & Security
- [x] Add root aggregator `pom.xml` covering all 6 Java modules.
- [x] Align Java modules on Java 26 JVM runtime (Java 21 bytecode target), ByteBuddy `1.17.5`, and JaCoCo `0.8.15`.
- [x] Add comprehensive compile/runtime artifact guardrails to `.gitignore` and `opf-nebras-mcp-server/.gitignore`.
- [x] Replace `OpenFinanceController`'s unstarted Temporal workflow query with a hexagonal `FetchAccountsUseCase` -> `OpenFinanceWorkflowPort` boundary.
- [x] Add OAuth2/OIDC JWT resource-server security, scope enforcement, consent state transitions, and DPoP verification in `identity-access/party-data-service`.
- [x] Consolidate `Agent3Scoper` into a tested PII sanitization and reconstruction port (`DataSanitizerPort`).

## P1 — Domain Persistence, Contracts & Frontend Alignment
- [ ] Publish versioned OpenAPI 3.1 contract covering AISP, Consent, and TPP admission routes.
- [x] Replace untyped `MongoRepository<Object, String>` with typed Consent, TPP, and Party domain entities/repositories.
- [x] Implement mediator transactional outbox and typed BaaS ACL adapters instead of placeholder `FinacleAdapter` strings.
- [x] Add injectable `NebrasTransportPort` and `DpopProofProviderPort` to `opf-nebras-java-sdk` (keeping 2-arg sandbox compatibility).
- [ ] Wire `opf-nebras-mcp-server` to live backend gateway endpoints.
- [ ] Externalize `ws://localhost:8080/ws/agent-fte` in `presentation-layer/*` and align portal ownership between Vite and Next.js shells.

## P2 — Governance, Infrastructure Parity & Toolchain Evolution
- [x] Fix `ai-patterns/src/main/resources/scrum-business.md` and `docs/diagrams/nebras_sdk_class_v2.puml` drift.
- [x] Add `docs/diagrams/README.md` and TOGAF ADM Cycle diagram/review.
- [ ] Fix OpenShift Kafka/Zookeeper vs KRaft topology and externalize sandbox secrets.
- [ ] Upgrade Spring Boot `3.2.x` -> `4.1.x` for native `--release 26` bytecode compatibility.
- [x] Close `OPF-78` (V1 slice, Dependabot `#115` / `#116`): exact-pin `minimatch@11.0.13` (`GHSA-3924-r96c-gp9w`) in `presentation-layer/developer-portal` and `presentation-layer/internal-hitl-dashboard`, regenerate lockfiles, and raise `scripts/test_portal_lockfile_sync.py` floor to `(11, 0, 13)`.
