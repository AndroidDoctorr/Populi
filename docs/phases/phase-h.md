# Phase H — Optional coexistence layer

**Roadmap summary:** **names, relationships, karma/reputation** only where other mods don’t already own the fantasy — strict auto-disable + manual overrides.

**Depends on:** stable core loop (through **E** minimum; **G** optional before starting broad social overlap).  
**Feeds:** player-facing narrative depth without mandating conflicts.

---

## Objectives

- Detect naming mods → Populi naming noop / thin fallback.
- Bounded opinion graph OR disable when MCA relationship layer active.
- Karma scalar influences planner priorities & slight trade multipliers — never hard-require.

---

## Where logic lives

| Piece | Role |
|-------|------|
| `CoexistencePolicy` extensions | unify detection outcomes |
| `NamesService` optional | assigns only if permitted |
| `OpinionGraphService` optional | capped edges, decay |
| `KarmaService` optional | aggregates player deeds signals |

---

## Where data lives

- Mostly player-associated SavedData attachments; beware GDPR irrelevant but server backup size — cap history length.
- Config: maximal edges, decay half-life per dimension policy.

---

## Decisions pending

Ethical/UI transparency (show karma?); multiplayer fairness; PvP exploit surfaces; reconciliation with vanilla reputation numbers.

---

## Starter todos

- [ ] Formalize detection table with manual overrides (inherit Phase A map).
- [ ] Implement feature gating tests: pack with Serilum names only / pack with MCA only / both.
- [ ] Document “social battery” concept if limiting chat or particles.

---

## Done when

No duplicate naming layers; no double relationship math without opt-in; subsystem off by default in high-conflict packs via recommended preset file (future).
