# Phase D — Awareness kernel

**Roadmap summary:** villagers maintain **cheap, capped snapshots** about nearby threats, stocks, workstations, peers — feeding needs scores without omniscience.

**Depends on:** [B](./phase-b.md) (needs aggregation hooks), [C](./phase-c.md) (interpretation weights optional).  
**Feeds:** planner (E), profession demand signals (F), construction urgency (G).

---

## Objectives

- Periodic **sensor passes** populate a `Blackboard` structure on attachment or ephemeral cache with strict budgets.
- Feed **settlement needs** aggregator shared per settlement id (food stress, housing gap proxy, defense gap).
- Adaptive throttling if tick cost spikes (optional but plan hooks now).

---

## Where logic lives

| Piece | Role |
|-------|------|
| `SensorScheduler` | round-robin villagers eligible for scan |
| `MobThreatSensor` | hostile class filters + distance |
| `StockHeuristicSensor` | chest / composter / farm block proxies (start crude) |
| `PeerSensor` | other villager ids + rough roles |
| `SettlementNeedsAggregator` | merges villager blackboards → `SettlementNeedsSnapshot` |

---

## Where data lives

- Short-TTL fields on villager attachment (don’t snapshot entire inventories).
- `PopuliSettlementData` extension or companion SavedData record for aggregated needs — **decide single vs split file**.
- Config: radius, entities scanned cap, blacklist dimensions.

---

## Decisions pending

Sensor truth vs performance trade curve; cheating prevention (players hiding items) — acceptable approximations; modded storage detection (capabilities) scope.

---

## Starter todos

- [ ] Define `Blackboard` DTO + versioning.
- [ ] Implement scheduler with fair queuing across chunks.
- [ ] Add profiling counter optional (`/spark` compatibility mention in docs later).
- [ ] Emit `SettlementNeedsUpdatedEvent` with diffs suppressed by epsilon thresholds.
- [ ] Document failure matrix: unloaded chunks, modded invisible mobs.

---

## Done when

Blackboard updates are bounded; disabling awareness via config removes sensor CPU in profiling; no chunk loading abuse (document if scanning forces loads — default must **not**).
