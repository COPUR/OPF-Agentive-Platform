# TODO Checklist — OPF-Agentive-Platform (V2)

**Backlog:** [BACKLOG.md](BACKLOG.md) | **TOGAF ADM Review:** [docs/togaf_adm_cycle_review_v2.md](docs/togaf_adm_cycle_review_v2.md) | **Gap List:** [docs/gap_todo_v2.md](docs/gap_todo_v2.md)

## P0 — Build Baseline, Guardrails & Security Boundary
- [x] Create root aggregator `pom.xml` (`cognitive-layer`, `ai-patterns`, `mediator-layer`, `anti-corruption-layer`, `identity-access/party-data-service`, `opf-nebras-java-sdk`).
- [x] Configure all 6 modules for Java 26 JVM runtime (`21` bytecode target), ByteBuddy `1.17.5`, and JaCoCo `0.8.15`.
- [x] Append compile/runtime artifact guardrails to `.gitignore` and add `opf-nebras-mcp-server/.gitignore`.
- [ ] Introduce `FetchAccountsUseCase` & `OpenFinanceWorkflowPort` so `OpenFinanceController` no longer queries an unstarted workflow stub (`OPF2-US-008`).
- [ ] Implement Spring Security OAuth2 resource-server validation, scope checks, and DPoP verification in `party-data-service` (`OPF2-US-009`).

## P1 — Data Model, Mediator/ACL & Portal Integration
- [ ] Replace `MongoRepository<Object, String>` with typed documents for Consent, TPP admission, and Party data (`OPF2-US-005`).
- [ ] Implement real PII masking/tokenization port (`OPF2-US-007`) and `pgvector` semantic-cache adapter (`OPF2-US-006`).
- [ ] Implement transactional outbox in `mediator-layer` and replace `FinacleAdapter` placeholder string return (`OPF2-US-010`).
- [ ] Configure environment-driven WebSocket URLs and unify React/Vite vs Next.js portal routes (`OPF2-US-011`).
- [ ] Wire `opf-nebras-java-sdk` and `opf-nebras-mcp-server` to real HTTP transport (`OPF2-US-012`).

## P2 — Documentation, Diagrams & Infrastructure Hardening
- [x] Fix broken `com/xbank/harness/...` paths in `ai-patterns/src/main/resources/scrum-business.md` (`OPF2-US-004`).
- [x] Fix `docs/diagrams/nebras_sdk_class_v2.puml` to match `NebrasClient.java`, add `docs/diagrams/README.md`, and add `docs/diagrams/togaf_adm_cycle_v2.puml` (`OPF2-US-016`).
- [x] Clarify Implemented vs Target-State boundaries across `docs/*_v2.md` and `README.md` (`OPF2-US-003`).
- [ ] Fix EKS-vs-ROSA naming in `infrastructure/terraform/main.tf`, Kafka Zookeeper/KRaft in `infrastructure/openshift/`, and sandbox secret injection (`OPF2-US-013`, `OPF2-US-014`).
- [ ] Upgrade Spring Boot `3.2.x` -> `4.1.x` for native `--release 26` classfiles (`OPF2-US-015`).
