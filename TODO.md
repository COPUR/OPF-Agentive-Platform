# TODO Checklist — OPF-Agentive-Platform (V2)

**Backlog:** [BACKLOG.md](BACKLOG.md) | **TOGAF ADM Review:** [docs/togaf_adm_cycle_review_v2.md](docs/togaf_adm_cycle_review_v2.md) | **Gap List:** [docs/gap_todo_v2.md](docs/gap_todo_v2.md)

## P0 — Build Baseline, Guardrails & Security Boundary
- [x] Create root aggregator `pom.xml` (`cognitive-layer`, `ai-patterns`, `mediator-layer`, `anti-corruption-layer`, `identity-access/party-data-service`, `opf-nebras-java-sdk`).
- [x] Configure all 6 modules for Java 26 JVM runtime (`21` bytecode target), ByteBuddy `1.17.5`, and JaCoCo `0.8.15`.
- [x] Append compile/runtime artifact guardrails to `.gitignore` and add `opf-nebras-mcp-server/.gitignore`.
- [x] Introduce `FetchAccountsUseCase` & `OpenFinanceWorkflowPort` so `OpenFinanceController` no longer queries an unstarted workflow stub (`OPF2-US-008`).
- [x] Implement Spring Security OAuth2 resource-server validation, scope checks, consent state transitions, and DPoP verification in `party-data-service` (`OPF2-US-009`).

## P1 — Data Model, Mediator/ACL & Portal Integration
- [x] Replace `MongoRepository<Object, String>` with typed documents (`ConsentDocument`, `TppApplicationDocument`, `PartyProfileDocument`) (`OPF2-US-005`).
- [x] Implement real PII masking/tokenization port (`DataSanitizerPort` + extended `Agent3Scoper`) (`OPF2-US-007`).
- [ ] Implement `pgvector` semantic-cache adapter (`OPF2-US-006`).
- [x] Implement transactional outbox (`PaymentCommand`, `OutboxEvent`, `PaymentCommandService`) in `mediator-layer` and replace `FinacleAdapter` placeholder string return with typed `CoreBankingRequest`/`CoreBankingResponse` + XML mapper (`OPF2-US-010`).
- [ ] Configure environment-driven WebSocket URLs and unify React/Vite vs Next.js portal routes (`OPF2-US-011`).
- [x] Wire `opf-nebras-java-sdk` to injectable `NebrasTransportPort` (`HttpNebrasTransportAdapter`) and `DpopProofProviderPort` (`OPF2-US-012`).
- [ ] Wire `opf-nebras-mcp-server` to live backend gateway calls (`OPF2-US-012` MCP follow-up).

## P2 — Documentation, Diagrams & Infrastructure Hardening
- [x] Fix broken `com/xbank/harness/...` paths in `ai-patterns/src/main/resources/scrum-business.md` (`OPF2-US-004`).
- [x] Fix `docs/diagrams/nebras_sdk_class_v2.puml` to match `NebrasClient.java`, add `docs/diagrams/README.md`, and add `docs/diagrams/togaf_adm_cycle_v2.puml` (`OPF2-US-016`).
- [x] Clarify Implemented vs Target-State boundaries across `docs/*_v2.md` and `README.md` (`OPF2-US-003`).
- [ ] Fix EKS-vs-ROSA naming in `infrastructure/terraform/main.tf`, Kafka Zookeeper/KRaft in `infrastructure/openshift/`, and sandbox secret injection (`OPF2-US-013`, `OPF2-US-014`).
- [ ] Upgrade Spring Boot `3.2.x` -> `4.1.x` for native `--release 26` classfiles (`OPF2-US-015`).
