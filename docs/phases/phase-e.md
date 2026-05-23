# Phase E — Decision stack & “understanding”

**Roadmap summary:** deterministic **policy** selects actions from traits + awareness + settlement state; **knowledge registry** gates what’s allowed to be “novel.”

**Depends on:** [C](./phase-c.md), [D](./phase-d.md).  
**Feeds:** professions behavior (F), construction intents (G).

---

## Objectives

- Optional **district-scoped budgeting**: partition eligible villagers or ability candidates by **`districtId`** when **Phase B** adds partitions — see [`settlement-footprint-and-roles.md`](../settlement-footprint-and-roles.md).
- Planner tick (likely day-boundary or low-rate) selects from **ability queue** candidates.
- **Abilities** are small composable verbs (gather stub, socialize stub, wander job site) with precondition checks.
- **Knowledge tiers** datapack-unlock new abilities/blueprints instead of ML.

---

## Where logic lives

| Piece | Role |
|-------|------|
| `PlannerEngine` | rule evaluation order, logging explain path |
| `AbilityRegistry` | register abilities + metadata |
| `AbilityContext` | read-only snapshot of world + blackboard + traits |
| `KnowledgeGraph` | settlement + global unlock tables |

---

## Where data lives

- Datapacks: `data/populi/planner/policies/*.json`, `data/populi/knowledge/*.json` (names TBD).
- Runtime caches per settlement tier progression.
- Config: verbosity of planner traces, safeguards aborting abusive loops.

---

## Decisions pending

Planner frequency; conflict resolution when multiple villagers choose same workstation; interaction with vanilla job claiming; debugging UX (`explain last decision`).

---

## Starter todos

- [ ] Implement registry + noop `IdleAbility`.
- [ ] Implement policy JSON loader with schema validation (custom or manual).
- [ ] Wire logging levels + rolling circular buffer for `/populi explain`.
- [ ] Golden tests: fixture blackboard → expected ability choice.

---

## Done when

Planner never throws uncaught; misconfiguration falls back to idle; knowledge locks demonstrably gate abilities in test world.
