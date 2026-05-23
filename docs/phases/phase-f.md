# Phase F — Conditional professions & trades

**Roadmap summary:** **datapack-driven** professions (or overlays) unlocking from settlement tier/demand signals; additive trades respecting other mods.

**Role hierarchy / specialization:** as settlement size and **`knowledge` tiers rise, split broad historical roles into specialists** (e.g. medicinal → herbalist vs clergy-aligned healer) via datapack chaining — see **[`settlement-footprint-and-roles.md`](../settlement-footprint-and-roles.md)**.

**Depends on:** [B](./phase-b.md), [E](./phase-e.md) primarily; awareness helps demand scoring.  
**Feeds:** construction material flows (G), Materia-era gating hooks.

---

## Objectives

- Register new workstations/professions only when namespace free and config allows additive mode.
- Trade injection via sanctioned Forge pipelines; rollback if exclusive control detected elsewhere.
- Conditions reference **tags** (`#materia:…`, `#forge:…`, Populi eras) rather than classpath.

---

## Where logic lives

| Piece | Role |
|-------|------|
| `ProfessionDefinitionLoader` | reads datapack JSON |
| `ProfessionUnlockWatcher` | reacts to settlement/knowledge events |
| `TradeInjectionService` | merges offers, handles conflicts |
| `CompatAdapters` | VillagersPlus/More Villagers detection paths |

---

## Where data lives

- Datapacks under `data/populi/professions/…`
- Optional shared tags in `shared/` resources replicated per version project

---

## Decisions pending

Whether to add **net-new** villager professions vs **logical roles** only; merchant balance philosophy; emerald economy interplay; villager leveling interactions.

---

## Starter todos

- [ ] Schema draft for profession JSON + example files.
- [ ] Unlock predicates keyed by **`populationEstimate` / beds** (optional **district** ids on `SettlementRecord`) — [**`settlement-footprint-and-roles.md`**](../settlement-footprint-and-roles.md).
- [ ] Knowledge-gated profession variants / lineage (`inheritsFrom` / role tags) for specialization splits at larger settlements.
- [ ] Hook village refresh event to enqueue profession reevaluation.
- [ ] Telemetry logging: professions added/skipped reasons.
- [ ] Compatibility matrix rows for trade injectors (`docs/compatibility.md`).

---

## Done when

Reloading datapacks adjusts future unlocks without corrupting trades; disabling subsystem removes injected offers cleanly after restart cycle (document if instant removal impossible).
