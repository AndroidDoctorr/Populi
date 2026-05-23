# Phase G — Construction pilot

**Roadmap summary:** validated **blueprints**, placement search respecting claims, quotas, rollback — highest external conflict risk.

**Design alignment:** [Autonomous building — phased PCG stance](../autonomous-building.md) (rules-first variety, backlog “solve one issue at a time”; ML/embeddings explicitly non-MVP).

**Depends on:** [D](./phase-d.md), [E](./phase-e.md), [F](./phase-f.md) baseline; traits influence style later.  
**Feeds:** core feature “villagers build.”

---

## Objectives

- **`SiteFinder`** distances should derive from **`settlementEnvelope`** (**Phase B**), scaling with settlement size / population bands — see [`settlement-footprint-and-roles.md`](../settlement-footprint-and-roles.md); do not assume Bedrock-style ±32 m on Java.
- Material pipeline (abstract early) + staged placement with **fake player** respecting permissions where APIs exist.
- Blueprint grammar versioned; **rule-based procedural variants before freeform** (see [`autonomous-building.md`](../autonomous-building.md) for phased composition strategy).
- Hard caps: per-day builds, footprint, verticality, biome allowlist.

---

## Where logic lives

| Piece | Role |
|-------|------|
| `BlueprintRegistry` | loads structure templates / rule scripts |
| `SiteFinder` | scoring candidate plots |
| `BuildExecutor` | transactional placement + rollback |
| `ClaimsIntegrations` | FTB Chunks, etc. optional bridges |

---

## Where data lives

- Datapack blueprints `data/populi/structures/…` (format TBD: NBT snbt vs custom JSON grid)
- Settlement fields tracking `ongoingProject` id + state machine

---

## Decisions pending

Fake player identity; rollback granularity; griefing policy PvP servers; multiplayer locking; CTOV alignment pads; default **off** until stable flag strategy.

---

## Starter todos

- [ ] Spike: single 5×5 hut template in creative flat with creative-only permission bypass.
- [ ] Integrate `BuildExecutor` with `SafeExecutors` + transaction log.
- [ ] Add global emergency kill switch gamerule.
- [ ] Spark profile before any public release candidate.

---

## Done when

No placement without passing claims check (or explicit server op override documented); failed build restores prior blocks; TPS regression documented & within agreed budget.
