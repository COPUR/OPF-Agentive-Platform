# Diagram Catalogue (V2)

The PlantUML sources in this directory are the editable source of truth. Rendered SVGs are stored under `docs/diagrams/rendered/` for Markdown references alongside compatibility SVGs at `docs/diagrams/`.

## Regeneration

```bash
plantuml -tsvg -o rendered docs/diagrams/*.puml
plantuml -tsvg docs/diagrams/*.puml
```

## Current V2 Diagrams

| Source | Rendered SVG | Purpose |
|---|---|---|
| `togaf_adm_cycle_v2.puml` | `rendered/TOGAF_ADM_Cycle_v2.svg` | TOGAF 10 ADM Preliminary and Phases A–H architecture & remediation view for V2. |
| `c4_context_v2.puml` | `rendered/C4_Context_v2.svg` | System context across TPPs, analysts, customers, CBUAE events, and target external systems. |
| `c4_container_v2.puml` | `rendered/C4_Container_v2.svg` | Container-level layout across portals, Kong target, cognitive, identity, mediator, and ACL. |
| `c4_component_v2.puml` | `rendered/C4_Component_v2.svg` | Component view of the Agent-FTE coordinator, economics, harness, and WebClient ports. |
| `ai_cognitive_architecture_v2.puml` | `rendered/AI_Cognitive_Architecture_v2.svg` | Cognitive layer, Agent-FTE workflows, economics, and memory architecture. |
| `sequence_diagram_v2.puml` | `rendered/Sequence_Diagram_v2.svg` | Target account/limits request sequence through gateway, cognitive, mediator, and Finacle. |
| `state_machine_v2.puml` | `rendered/State_Machine_v2.svg` | Saga compensation state machine. |
| `tpp_admission_sequence_v2.puml` | `rendered/TPP_Admission_Sequence_v2.svg` | TPP admission and HITL override Temporal sequence. |
| `developer_portal_architecture_v2.puml` | `rendered/Developer_Portal_Architecture_v2.svg` | React developer portal runtime flow. |
| `deployment_sandbox_v2.puml` | `rendered/Deployment_Sandbox_v2.svg` | Local OpenShift/Kuma sandbox topology. |
| `event_ingestion_sequence_v2.puml` | `rendered/Event_Ingestion_Sequence_v2.svg` | Kafka autonomous ingestion sequence. |
| `agent_identity_sequence_v2.puml` | `rendered/Agent_Identity_Sequence_v2.svg` | Agent identity lookup and secret resolution flow. |
| `mcp_nebras_sequence_v2.puml` | `rendered/MCP_Nebras_Sequence_v2.svg` | Nebras MCP tool discovery and invocation sequence. |
| `nebras_sdk_class_v2.puml` | `rendered/Nebras_SDK_Class_Diagram_v2.svg` | Nebras Java SDK current class model (aligned with `NebrasClient.java`). |
| `nebras_sdk_sequence_v2.puml` | `rendered/Nebras_SDK_Sequence_Diagram_v2.svg` | Nebras Java SDK runtime sequence. |
