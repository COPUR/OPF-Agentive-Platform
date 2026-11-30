# TOGAF 10 ADM Cycle Review — OPF-Agentive-Platform (V2 Public Baseline)

**Repository:** `COPUR/OPF-Agentive-Platform`  
**Review Date:** 2026-11-18  
**Methodology:** TOGAF 10 Architecture Development Method (ADM) + BDAT Traceability  
**Diagram Reference:** ![TOGAF ADM Cycle](diagrams/rendered/TOGAF_ADM_Cycle_v2.svg)

---

## 1. Executive Summary

`OPF-Agentive-Platform` (`v2`) is the initial multi-module prototype of the Agentive Open Finance (BaaS) platform translating incumbent core banking (`FinacleAdapter` / `FinOne`) into CBUAE Open Finance interfaces. While the codebase contains valuable multi-module structure (`cognitive-layer`, `ai-patterns`, `mediator-layer`, `anti-corruption-layer`, `identity-access/party-data-service`, `opf-nebras-java-sdk`, `opf-nebras-mcp-server`, Next.js + Vite frontends, and sandbox manifests), our ADM audit identified key target-vs-implementation gaps:

1. **Missing Root Aggregator & Toolchain Drift:** No root `pom.xml` existed previously, and module POMs targeted Java 17 while `docs/technology_architecture_v2.md` claimed Java 21 Virtual Threads. Root `pom.xml` is now added and all modules run on the **Java 26 JVM runtime** (Java 21 bytecode target under Spring Boot 3.2.x, ByteBuddy `1.17.5`, JaCoCo `0.8.15`).
2. **Mock Security & Missing Consent/IdP Controls:** Unlike V3/V4, `v2`'s `party-data-service` has zero OAuth2 resource-server tests or consent state machine persistence, and `Agent3Scoper` is a minimal regex scoper.
3. **Cognitive Runtime & Broken Docs Paths:** `OpenFinanceController` queries `fetchAccountsIntent` on an unstarted Temporal stub, `ai-patterns/src/main/resources/scrum-business.md` pointed to legacy `com/xbank/harness/...` classes, `UAECB` vs `CBUAE` naming alternated, and `docs/diagrams/nebras_sdk_class_v2.puml` listed a nonexistent `tokenService` field on `NebrasClient`.

---

## 2. Phase-by-Phase TOGAF ADM Assessment

| ADM Phase | BDAT Domain | Current V2 Baseline (Observed) | Gaps & Risks | Remediation / Backlog |
| :--- | :--- | :--- | :--- | :--- |
| **Preliminary Phase** | Governance / Tech | `docs/ai-native-pillars.md` (5 pillars), `docs/arb_document_v2.md`, `docs/cab_document_v2.md`, root `pom.xml` (added), `.gitignore` guardrails (added). | No CI workflow, no ADR registry directory, no `docs/diagrams/README.md` (now added). | `OPF2-EPIC-01` |
| **Phase A: Architecture Vision** | Strategy | [`README.md`](../README.md), [`business_context_and_regulations_v2.md`](business_context_and_regulations_v2.md), `C4_Context_v2.svg`, [`presentation_v2.md`](presentation_v2.md). | Narrative presented target Kong/kill-switch/Finacle capabilities as live; mixed `UAECB`/`CBUAE` naming. | `OPF2-EPIC-02` |
| **Phase B: Business Architecture** | Business | 5 `AgentFteRole` values (`AUTONOMOUS_INGESTION`, `TOPOLOGY_SYNTHESIS`, `COMPLIANCE_VALIDATION`, `STAKEHOLDER_SIGNOFF`, `CODE_AUDIT_TELEMETRY`), `ScrumCeremoniesWorkflow`, `FteCostOptimizer`. | `scrum-business.md` pointed to wrong Java package (`com/xbank/harness`). | `OPF2-EPIC-03` |
| **Phase C: Data Architecture** | Data | `MongoMemoryBank`, `SessionMemory`, `AgentFteData`, typed MongoDB documents (`ConsentDocument`, `TppApplicationDocument`, `PartyProfileDocument`), `PaymentCommandService` outbox, sandbox `init-embeddings.sh`. | No `pgvector` app adapter (`OPF2-US-006`) yet; SHA-256 PII reconstruction is target-state. | `OPF2-EPIC-04` |
| **Phase C: Application Architecture** | Application | 6 Java modules (hexagonal `FetchAccountsUseCase`, `ConsentManagementService`/`ConsentSecurityValidator`, `PaymentCommandService`, XXE-hardened `FinacleXmlMapper`, `NebrasTransportPort`/`DpopProofProviderPort`), 3 frontend apps (`frontend-x-bank-souq`, `presentation-layer/*`), `opf-nebras-mcp-server`, `opf-nebras-java-sdk`. | `opf-nebras-mcp-server` live gateway wiring and Next.js `ws://localhost:8080` config remain open (`OPF2-US-011`, `OPF2-US-012`). | `OPF2-EPIC-05` |
| **Phase D: Technology Architecture** | Technology | Root `pom.xml` + Java 26 JVM / Java 21 bytecode baseline (`ByteBuddy 1.17.5`, `JaCoCo 0.8.15`), `infrastructure/sandbox/`, `infrastructure/openshift/`, `infrastructure/terraform/main.tf`. | Terraform uses `aws_eks_*` named as `rosa_cluster`; OpenShift Kafka lacks Zookeeper/KRaft; sandbox credentials hardcoded; native Spring Boot `4.1.x` upgrade needed for `--release 26` bytecode. | `OPF2-EPIC-06` |
| **Phase E & F: Migration & Backlog** | Migration | Created [`BACKLOG.md`](../BACKLOG.md), [`TODO.md`](../TODO.md), [`gap_todo_v2.md`](gap_todo_v2.md). | Previously had no tracked backlog, gap report, or delivery wave prioritization (addressed in V3 -> V4). | `OPF2-EPIC-07` |
| **Phase G & H: Governance & Change** | Governance | `arb_document_v2.md`, `cab_document_v2.md`, `SkillEvolutionWorkflow`. | Lacks change-evidence CI script, JaCoCo enforcement thresholds, and ArchUnit boundary tests. | `OPF2-EPIC-08` |

---

## 3. Cross-References

- Product Backlog: [`BACKLOG.md`](../BACKLOG.md)
- Engineering TODOs: [`TODO.md`](../TODO.md)
- Gap To-Do List: [`docs/gap_todo_v2.md`](gap_todo_v2.md)
- Diagram Catalogue: [`docs/diagrams/README.md`](diagrams/README.md)
