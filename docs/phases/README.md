# Phase documents (Populi)

Per-phase breakdowns for turning [roadmap.md](../roadmap.md) into **concrete todos**.

| Phase | Topic | Detail level |
|-------|--------|----------------|
| [A — Skeleton](./phase-a.md) | Config, detection, capability shim, coexistence probing | Implemented — finish **manual smoke + `compat` jar ids + 1.21 env** |
| [B — Settlement bookkeeping](./phase-b.md) | Village aggregates, stats, events | **Deep** — `SavedData` + clustering + **`SettlementSnapshotsRefreshed`**, **`SettlementPopulationChanged`**, MineColonies **colony-border** clustering deferral, capped POI bed/work probes |
| [C — Personality](./phase-c.md) | Traits, stimuli, moods | Outline + early decisions |
| [D — Awareness](./phase-d.md) | Sensors, budgets, blackboard | Outline |
| [E — Planner](./phase-e.md) | Rules, abilities, knowledge tiers | Outline |
| [F — Professions](./phase-f.md) | Conditional jobs, trades | Outline |
| [G — Construction](./phase-g.md) | Blueprints, placement, claims | Outline + **[autonomous building design](../autonomous-building.md)** (PCG / phased backlog) |
| [H — Optional coexistence](./phase-h.md) | Names, relationships, karma | Outline |

**Convention:** each phase doc has **Objectives**, **Architecture (where logic/data lives)**, **Decisions to lock**, **Concrete todos** (checkboxes), and **Done when** criteria. Flesh out later phases as you work through A–B — you can paste design choices (trait lists, like/dislike rules) into the relevant phase file.

**Cross-cutting — settlement geography & specialization:** [`settlement-footprint-and-roles.md`](../settlement-footprint-and-roles.md) (Java vanilla “logical village,” Populi **`settlementEnvelope`**, districts, population-linked unlocks).
