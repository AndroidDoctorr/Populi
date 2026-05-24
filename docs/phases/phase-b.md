# Phase B — Village & settlement bookkeeping

**Roadmap summary:** identify **who counts as “a village”** for Populi, compute **cheap aggregate stats**, persist them safely, emit **Forge events** for downstream systems (traits, professions, builder).

**Depends on:** [Phase A](./phase-a.md) (attachments/config/detection scaffolding).  
**Feeds:** conditional professions (F), settlement needs scoring (D), construction targeting (G), optional karma (H).

---

## Progress (engineering)

| Item | Status |
|------|--------|
| `SavedData` + overworld registration (`populi_settlements_v0`) when **master** + **`subsystems.settlementBookkeeping`** | **Done** |
| Persisted **`SettlementRecord`** map (NBT `Fmt` + `Settlements` list) + **`DATA_FORMAT_VERSION`** | **Done** |
| Villager capability **`SettlementId`** UUID round-trip (NBT `SettlementId`) | **Done** |
| **`/populi bookkeeping`** command (ops, perm **2**) + discovery knobs in report + optional **`settlementCadenceHeartbeatTicks`** heartbeat | **Done** — report also prints **envelope** row counts (**hull persisted** vs **`EnvSrvPoi`**), **heuristic `settlementEra` histogram**, **district partition id slot totals** (`districtPartitionIds`, currently zero until planners populate **`DistN`**). |
| Overworld discovery (union-find → **`SettlementRecord`** + **`replaceAll`**) + **`SettlementSnapshotsRefreshedEvent`** | **Done** v0 — each scanned villager’s capability **`SettlementId`** is synced (cleared when no mapping applies). |
| Population delta event **`SettlementPopulationChangedEvent`** (before snapshot event when non-empty) | **Done** |
| MineColonies coexistence (**`settlementDiscoverySkipWhenMinecoloniesPresent`**, honours **`compatOverrides`**) | **Done** v1 — villagers **inside colony borders** defer (reflect `IColony#isCoordInColony`; **no classpath dep**); vanilla clusters **outside** claims still populate SavedData/events. |
| **POI-lite** **`bedCount` / workstation counts** (**`settlementPoiSurvey*`** knobs, pooled POI-touch budget each pass; **1.18.2** uses **`ForgeRegistries.POI_TYPES`**) | **Done** v0 (vanilla job POI IDs only — modded workstations may under-count). |
| **`settlementDiscoveryExclusionZones`** (XZ rects) + **`settlementPoiSurveyExtraWorkstationPois`** (registry ids) + **`SettlementHorizontalClusterPlanner`** unit tests (**`1.20.1`**) | **Done** |
| **`settlementEnvelope`** axis-aligned hull from clustered villagers + **`settlementEnvelopePadding*`** (persisted **`SettlementEnvelope`** on **`SettlementRecord`**) | **Done** v1 — padded villager-feet hull **∪** axis-aligned hull of **counted** HOME / vanilla (and extra-id) workstation POI **block positions** inside the POI survey Chebyshev footprint when **`settlementPoiSurveyEnabled`** runs with budget (**else** villager-only). |
| **`settlementEra`** heuristic demographic ladder (**`SettlementEra`**, NBT **`Era`**) recomputed each discovery via **`SettlementEraHeuristic`** (datapack ladder later — see § *Settlement era* below). | **Done** v0 Java-only. |
| **`districtPartitionIds`** persisted subgraph stub (**`DistN`** UUID list — discovery clones prior ids; planners fill later). | **Done** v0 (always empty rows today). |
| **`settlementDiscoveryLogSettlementRows`** — optional **INFO** **`[Populi] settlement snapshot`** per row each discovery (**`latest.log`** friendly for pack QA). | **Done**. |

**Discovery config** (server `populi-server.toml`): **`settlementDiscoveryIntervalTicks`**, clustering **radius**, **overload cap**, **`settlementDiscoveryExclusionZones`**, coexistence **`settlementDiscoverySkipWhenMinecoloniesPresent`**, **`settlementEnvelopePaddingHorizontalBlocks`** / **`settlementEnvelopePaddingVerticalBlocks`**; **`settlementDiscoveryLogSettlementRows`**; POI survey **`settlementPoiSurveyEnabled`**, **`settlementPoiSurveyHorizontalBlockRadius`**, **`settlementPoiSurveyMaxPoiTouchesPerDiscovery`**, **`settlementPoiSurveyExtraWorkstationPois`**.

_Set default `settlementBookkeeping` is **false** — turn **`subsystems.settlementBookkeeping=true`** in **`world/serverconfig/populi-server.toml`** (restart). Confirm **`Settlement SavedData ready … settlements=0`** and run **`/populi bookkeeping`** (shows discovery knobs). Periodic clustering runs every **`settlementDiscoveryIntervalTicks`** overworld ticks when **> 0**. Set **`settlementCadenceHeartbeatTicks`** (e.g. `600`) briefly if you want extra INFO heartbeat lines._

---

## Settlement era & technology tier (future art + gating)

Populi will need a **datapack-driven notion of how advanced** a settlement is so we can steer **texture variants**, **profession unlock tables**, and **blueprint libraries** without hard-wiring specific mods in Java.

### Design goals

- **Landing now:** `SettlementRecord.era()` + **`SettlementEraHeuristic`** give a deterministic Populi-only ladder (population / beds / workstations) so **`latest.log`** and **`/populi bookkeeping`** show movement ahead of datapack definitions.
- Store an **`era` / `techTier` field** on each `SettlementRecord`, recomputed on a throttled schedule.
- Keep definitions in **`data/populi/`** datapacks where possible so packs (**including Materia**) can extend eras with tags/recipes/advancements.
- Start from **cheap, noisy heuristics** — polish weights after playtesting.

### Heuristic brainstorm *(aspirational — awareness / datapack era work; basic scoring today is `SettlementEraHeuristic`)*

| Signal family | Examples | Notes |
|---------------|----------|-------|
| Worksite mix | blast furnaces vs stone furnaces, smithing tables, brewing stands | POI / block scan capped per tick. |
| Stockpile scanners | prevalence of metals, redstone, rails, bookshelves | Awareness phase hooks; exponential moving averages to tame spikes. |
| Dimension / structure milestones | Nether/End commodities, beacon placement | Useful for fantasy “ages” packs. |
| Optional cross-mod tags | `#forge:ingots/bronze`, modded circuit boards via optional compat stubs | Raises tier only when those mods exist. |

Lock an initial ladder (e.g. `PREHISTORIC → ANCIENT → IRON → MODERN → INDUSTRIAL`) when **Phase B** stats + **Phase D** awareness land; wire render/profession consumers in **Phase C/F** after data stabilizes.

### Autonomous construction (intent — Phase G feeder)

Settlement records and-era knobs exist partly so a **later builder** can choose *what* villagers prioritize and which **blueprint families** unlock—young clusters vs industrial towns should not pull from the same static list.

- **Design doc:** [Autonomous building — phased PCG stance](../autonomous-building.md): rules-first variation, backlog of problems to solve in order, MVP vs moonshot on ML/embeddings.

Do **Phase B bookkeeping first**; do not block clustering on procedural architecture research.

**Settlement footprint & population-driven growth:** vanilla **Java** “village shape” is **POI/subchunk-driven**, not a fixed **±32 m** radius (often confused with Bedrock boundaries). Populi nevertheless wants **settlements that grow with population**, optional **district** subgraphs for planner/load, and linkage to specialization — see **[`settlement-footprint-and-roles.md`](../settlement-footprint-and-roles.md)**.

---

## Objectives

1. Each relevant `Village`/`ServerLevel` region gains a stable **Populi settlement record** renewed on a bounded schedule.
2. Records expose scalars downstream needs: approximate **population**, **workstations**, **beds**, **raid memory**, rudimentary **resource stress proxies** (initially stubs / zero).
3. Other mods + Populi internals react via **`event bus`**, not brittle polling across packages.
4. Coexistence: **suppress or downgrade** bookkeeping where MineColonies/MCA/other mods already own settlement authority — config + detection from Phase A.

---

## Where logic lives

| Concern | Suggested placement | Notes |
|---------|---------------------|-------|
| Discovery | `…populi.settlement.DiscoveryCoordinator` | Subscribes to server tick OR villager spawn/poi events |
| Aggregation | `…populi.settlement.SettlementAggregator` | Pure-ish functions transforming raw counters → snapshot DTO |
| Persistence | `…populi.settlement.PopuliSettlementData` | Implements Forge `SavedData` (names vary slightly by MC; concept identical) keyed per dimension overworld-first |
| Index | `…populi.settlement.SettlementIndex` | Maps vanilla village identifiers / UUID / chunk section keys → settlement id |
| Events | `…populi.api.event` | Forge events documented for consumers |
| Compat shields | `…populi.settlement.compat.*` | Optional chunk predicates (MineColonies colony claims) |

Keep **discovery** configurable: early versions can scan vanilla `PoiManager`/`Village` APIs (exact class names differ 1.18→1.21) — encapsulate MC-version-specific code behind `SettlementDiscoveryMc121`, `SettlementDiscoveryMc1201`, factories selected by Gradle source set or simple `if` by version constants.

---

## Where data lives

| Store | Contents | Persistence |
|-------|----------|-------------|
| `PopuliSettlementData` (SavedData) | Map `UUID settlementId → SettlementRecord` | Disk via level save |
| Attachment on `Villager` (started A) | `settlementId` pointer + timestamps | Serialized with entity chunk data |
| Config | regeneration interval ms, max scanned villagers/tick | `serverconfig` |
| Scratch | ephemeral pathfinding caches | cleared each tick slice |

### `SettlementRecord` fields (starting schema — evolve)

Freeze minimal columns now; extras later.

| Field | Purpose | Phase B fidelity |
|-------|---------|-------------------|
| `id` UUID | Canonical key | required |
| `center` BlockPos approximate | Debugging + events | recommended |
| `populationEstimate` int | Beds / villagers heuristic | required |
| `workstationKinds` multiset / counts | Professions groundwork | lite |
| `bedCount` | Housing gap proxies later | lite |
| `settlementEra` enum (`Era` NBT) | Debug + future art gating scaffold | **Phase B v0** heuristic only |
| `districtPartitionIds` list (`DistN` nodes) | Planner batching hooks | **stub** (persisted empty lists) |
| `lastRaidGameTime` long | morale/stimuli later | stub ok |
| `tier` enum/int | Materia-aligned era knob | stub constant `UNKNOWN` |

---

## Settlement identity — decisions to settle early

Vanilla organizes POI/village mechanics internally; mods patch differently.

| Approach | Pros | Cons |
|---------|------|------|
| **A. Leverage vanilla village sections** closest to Mojang clustering | Matches player intuition | brittle across mods altering villages |
| **B. Radius graph from villagers sharing beds/job sites** | Works if vanilla data accessible | Requires careful merge/split logic |
| **C. Hybrid** — start villagers → propose cluster → reconcile with vanilla id | smoother UX | more engineering |

Pick **Hybrid** tentative for design; implement incremental: start **B-lite** scanning loaded chunks around players for villager groups until vanilla ids accessible.

---

## Event surface

Forge events on **`MinecraftForge.EVENT_BUS` (GAME)**, logical server thread, **after** `SavedData.replaceAll`:

| Event | Payload highlights | When |
|-------|---------------------|------|
| **`SettlementSnapshotsRefreshedEvent`** | Immutable **`Map<UUID, SettlementRecord>`** (current aggregates) | Every successful discovery cycle |
| **`SettlementPopulationChangedEvent`** | Immutable list of **`Shift(settlementId, populationBefore, populationAfter)`** | Only if some **`populationEstimate`** changed vs pre-pass snapshot (**`after == 0`** means row dropped) |

_(See also **`docs/settlement-events.md`** for addon listener sketch.)_

**Future / backlog:** raid context, tier / era deltas, gated “spam-reduced” threshold options.

Consumers (later phases): personality stimuli (C/D), professions (F), builder quotas (G).

---

## Discovery loop (pseudo schedule)

Bounded work per tick to avoid spikes:

```
every N ticks OR on villager-added-to-world trigger:
    gather candidates (villagers in loaded chunks respecting view dist)
    batch into clusters (union-find up to seat cap?)
    reconcile cluster ids stable across merges/splits using uuid strategy
    update SavedData snapshots diff -> fire events when thresholds exceeded
```

**Important:** Maintain **budget** knobs in config (`maxVillagersScannedPerTick`, `discoveryIntervalTicks`).

---

## Coexistence hooks

Extend Phase A `ModEnvironment` usage:

| Foreign system | Shield strategy |
|----------------|----------------|
| MineColonies | Chunk predicate from optional soft API / heuristic “colony bounding box markers” fallback: manual dimension+region exclusions |
| MCA | If villagers replaced by MCA entities → skip clustering on classes not instanceof vanilla `Villager` unless compat path defined |
| Mass mob mods | ensure discovery ignores non-vanilla NPC subclasses when configured |

Expose config: `ambientModeForeignColonyChunks=true` reduces Populi bookkeeping to noop but keeps logging.

---

## Steps to execute (ordered)

1. Finalize **`SettlementRecord` schema v0** (+ codec/serialize path for Forge version — NBT or `CODEC`).
2. Implement **`PopuliSettlementData` SavedData** registration on `LevelEvent.Load`/`ServerStarting` per dimension policy (probably overworld-only initially — **decision**).
3. Implement clustering prototype on **creative flat test**: spawn villagers + beds artificially; validate stable ids across reload.
4. Wire **heartbeat scan** respecting budgets + `SafeExecutors` from Phase A.
5. ✅ Fire **`SettlementPopulationChangedEvent`** when any **`populationEstimate`** changes vs pre-pass **`SavedData`** (v0 — no separate threshold knob yet).
6. Persist **attachments** assigning `settlementId` to villagers touched (lazy attach on scan).
7. Logging: structured debug lines include settlement id truncated + coords.
8. Write **manual test playbook** Markdown snippet at bottom (`## QA script`).

---

## Decisions to make (blocking)

| Topic | Choices | Notes |
|-------|---------|-------|
| Dimension scope | Overworld-only vs all | Phantom villages in Nether? probably off by default |
| Merge/split policy | greedy vs sticky uuid | merges surprise players if wrong |
| Persistence cadre | SavedData vs chunk-only ephemeral | ephemeral loses offline simulation — unacceptable if builder later depends |
| Threshold events | hysteresis prevents oscillation — set `POP_DELTA_MIN = 1` etc |
| MCA entity policy | blacklist classes | configurable list of fully-qualified classnames |

---

## Concrete todos (Phase B)

### Data & persistence

- [x] Scaffold **`PopuliSettlementData`** SavedData (+ `bootstrap` wiring behind config flags).
- [x] **`SettlementRecord` map + NBT serialization** (`Fmt`, `Settlements[]`) inside `PopuliSettlementData`.
- [x] Villager capability **`SettlementId`** (nullable UUID, NBT round-trip) — discovery/clustering assigns later.

### Algorithms

- [x] Implement clustering **v0** union-find constrained by **`settlementClusterHorizontalRadiusBlocks`** (overworld-loaded villagers).
- [x] Implement stabilization: deterministic primary key (**lexicographically smallest villager UUID** in cluster).

### Scheduling

- [x] Configurable **`settlementDiscoveryIntervalTicks`** (**0** = off) **+ overload cap** (**`settlementClusteringMaxVillagers`**).
- [ ] Adaptive slowdown if avg tick slice > threshold (optional enhancement).

### Growth envelope & districts _(design: [`settlement-footprint-and-roles.md`](../settlement-footprint-and-roles.md))_

- [x] **`settlementEnvelope`** axis-aligned recomputation — **v1:** padded **villager feet** ∪ (when POI survey runs) **bounding box** of POI-record positions counted as beds/workstations inside survey radius (**optional NBT `Envelope{Min,Max}`** — legacy rows tolerant); datapack-era weighting ↔ **`populationEstimate`** still optional.
- [x] Stub **`districtPartitions`** — persisted UUID list **`districtPartitionIds`** (**`DistN`**) carried across discovery; planners populate later (**E/G**).

### Events

- [x] Define + document **`SettlementSnapshotsRefreshedEvent`** (**GAME** bus — current snapshot map is **immutable copy** passed to subscribers).
- [x] Define **`SettlementPopulationChangedEvent`** (**GAME** bus — immutable shift list before **`SettlementSnapshotsRefreshedEvent`** when non-empty).
- [x] Example listener sketch: **`docs/settlement-events.md`**.

### Coexistence

- [x] **`settlementDiscoverySkipWhenMinecoloniesPresent`** — while MineColonies reads **present** on the masked line ( **`compatOverrides.assumeMinecoloniesAbsent`**), villagers **inside** MineColonies colony borders are excluded from Populi clustering (reflective **`isCoordInColony`** probe); outsiders still discover normally.
- [x] Configurable **overworld exclusion rectangles** (**`settlementDiscoveryExclusionZones`**) — villagers inside never join clusters; pointers cleared on sync pass.
- [x] Pure-Java **JUnit** coverage for horizontal clustering (**`SettlementHorizontalClusterPlanner`**, `1.20.1` test source set).

### QA

- [x] **SavedData / configs vs `/reload`:** see **`testing-coexistence.md`** (**`reload` datapacks rarely re-read `populi-server.toml`** — restart integrated server world or reconnect after serverconfig edits unless your Forge distro hot-reloads that file).

---

## Done when

- [ ] `/save-all` retains settlement map; restart restores identical ids given same villagers.
- [ ] Moving villagers between synthetic clusters merges/splits with logged explanation at debug level.
- [ ] Population change event firing is not chat-spam noisy (verified with logging counts).
- [ ] Turning `settlementSimulationEnabled=false` removes scan load (measurable via Spark optional later).

---

## QA script (minimal)

1. Flat world creative: place 6 beds clustered; summon 6 villagers → expect **one** settlement id logged.
2. Break half beds drag villagers >32 blocks apart → verify split into two ids.
3. Restart server binary → IDs stable (sticky merge rules validate).
4. Install MineColonies: **`settlementDiscoverySkipWhenMinecoloniesPresent`** (default **true**) keeps Populi settlement rows off **colonists standing inside colony claims**; villagers **outside** those borders still merge into Populi **`SettlementRecord`** rows. **`verboseLogging`** adds periodic discovery INFO including **`mineColoniesClaimDeferrals`** counts.

---

## Handoff notes

Phase C attaches **trait blobs** keyed off same villagers + may consume `SettlementRaidContextEvent`-style stimuli. Ensure events carry enough context without heavyweight world queries.

---

## Resolved decisions

_(None yet — add dated bullets as you lock clustering & dimension scope choices.)_
