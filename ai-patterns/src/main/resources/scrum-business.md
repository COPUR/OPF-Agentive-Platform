# OPF Agentive SDLC And Scrum Mapping (V2)

This resource maps business intake, scrum execution, and architecture governance to actual classes under `com.xbank.opf.patterns` in `OPF-Agentive-Platform`.

## Business Intake And Backlog Mapping

| Business Activity | OPF V2 Component | Notes |
|---|---|---|
| Agent-FTE coordination & routing | `com.xbank.opf.patterns.fte.FteHarnessCoordinator` | Central coordinator dispatching prompts to roles defined in `AgentFteRole`. |
| SDLC architecture workflow | `com.xbank.opf.patterns.fte.workflow.SdlcArchitectureWorkflowImpl` | Coordinates durable Temporal activity execution (`SdlcArchitectureActivitiesImpl`). |
| Scrum ceremonies automation | `com.xbank.opf.patterns.fte.scrum.workflow.ScrumCeremoniesWorkflowImpl` | Automates standup/refinement ceremonies via `ScrumCeremoniesActivitiesImpl`. |
| Skill evolution loop | `com.xbank.opf.patterns.evolution.SkillEvolutionWorkflowImpl` | Tracks skill progression through `EvolutionActivitiesImpl`. |
| Agent token budget enforcement | `com.xbank.opf.patterns.fte.economics.FteCostOptimizer` | Validates token budgets and throws `InsufficientFteBudgetException` when exceeded. |
| Autonomous Open Finance ingestion | `com.xbank.opf.patterns.fte.integration.adapter.in.AgentIngestionKafkaListener` | Consumes Kafka events and dispatches `AUTONOMOUS_INGESTION`. |
| Model-agnostic harness & memory | `com.xbank.opf.patterns.harness.ModelAgnosticHarness` | Persists conversation history via `MongoMemoryBank` (`MemoryBank`). |

## Scrum And Governance Cycle

| Ceremony / ADM Alignment | V2 Role Focus | Output |
|---|---|---|
| Sprint Planning (ADM A–D) | `TOPOLOGY_SYNTHESIS`, `AgentFteWebSocketHandler` | Interactive scoping and session initialization (`FteOnboardingService`). |
| Daily Standup (ADM G) | `COMPLIANCE_VALIDATION`, `FteCostOptimizer` | Budget/token alerts and guardrail checks (`InsufficientFteBudgetException`). |
| Sprint Review (ADM E–F) | `STAKEHOLDER_SIGNOFF`, `FteScrumController` | HITL review and outbound GitHub/Jira WebClient notifications (`WebClientGithubAdapter`, `WebClientJiraAdapter`). |
| Retrospective (ADM H) | `CODE_AUDIT_TELEMETRY`, `SkillEvolutionWorkflowImpl` | Mastery updates and session telemetry in `AgentFteData`. |
