# Populi — development roadmap

This path orders work so **[core-features.md](./core-features.md)** lands **without sabotaging compatibility**. Earlier phases unlock data and APIs later systems need (awareness feeds decisions feeds building). Each phase lists **risk**, **redundancy knobs**, and **conflict avoidance**.

**Per-phase detail (todos, architecture, open decisions):** **[phases/README.md](./phases/README.md)** — start with [Phase A](./phases/phase-a.md) and [Phase B](./phases/phase-b.md).

Legend:

- **Depends on:** hard prerequisites inside Populi (not exhaustive of all code deps).
- **Compat:** coexistence stance vs common mods ([competitive landscape](./competitive-landscape.md)).

## At-a-glance: pillars → phases

| Core pillar ([core-features.md](./core-features.md)) | Primary roadmap phases |
|-------------------------------------------------------|-------------------------|
| Unique personality traits | **C**, consumes **D** stimuli |
| New professions | **F** (+ **B** unlock signals) |
| Place blocks / build structures | **G** (after **E** intent) |
| Complicated logic & decision abilities | **E** |
| Awareness of world + needs | **D** (+ **B** aggregate) |
| Understanding → scoped novelty | **E** (knowledge registry) |
| Optional: names / relationships / karma | **H** |

---

## Guiding priorities

| Priority | What it means |
|----------|----------------|
| **Spine before spectacle** | Persistence, configs, safe disable paths, profiling hooks — ugly but mandatory for “no crashes ever.” |
| **Read world before rewriting it** | Awareness & planning consume **signals** cheaply before villagers place blocks or spin new professions. |
| **Data before code** | Village tier, eras, professions, blueprints expressed in tags/datapacks so Materia and packs override without forks. |
| **Integrate or retreat** | If VillagersPlus/MCA/etc. owns a pillar, Populi attaches at the edges or turns off overlapping subsystems — see per-phase compat notes. |

---

## Phase A — Skeleton & coexistence gates

**Goals:** runnable mod artifact, subsystem toggles, detection hooks, zero gameplay promises beyond safe registration.

| Deliverable | Why first |
|-------------|-----------|
| Versioned Gradle/MDK entry (per `1.xx.x/` tree) | Establishes where code lives |
| Central **config**: master enable + per subsystem (traits, professions, builder, planner, karma, names…) | Foolproof installs for broken combos |
| **Mod presence probing** (optional reflection / API-free class checks): MCA, MineColonies, Guard Villagers, Easy Villagers, VillagersPlus / More-Villagers family, naming mods | Preconditions for auto-fallback modes |
| **Logging & guardrails**: try/catch around tick slices; degraded mode not crash | Aligns with “never crash” ethos |
| World/chunk-safe **registration** of capabilities/attachments stubs | Everything else hangs persistence here |

**Compat:** pure passive detection; document manual overrides when auto-detect lies.

**Depends on:** nothing.

---

## Phase B — Village & settlement bookkeeping

**Goals:** approximate “who is this village?” for era/size/demand WITHOUT yet inventing villagers that build.

| Deliverable | Unlocks core feature |
|-------------|---------------------|
| **Village aggregate** keyed by beds + POI clustering (reuse vanilla village logic where possible + backup heuristic) | New professions gated by advancement/size; collective “needs” |
| **Settlement stats**: rough population caps, workstation coverage, raid cooldown memory, crude resource stress proxies | Awareness & demand-based professions |
| **Forge events** emitting snapshot updates (tier changed, raid ended, famine proxy) | Packs/Materia can react externally |

**Growth & specialization (Populi overlays):** optional **`settlementEnvelope`** (+ population-scaled **`SiteFinder`**) and **district** stubs — **`settlement-footprint-and-roles.md`**.

**Compat:** MineColonies/MCA may define settlements differently — **config**: ignore Populi aggregate in colony chunks OR reduce to “ambient flavor only.”

**Depends on:** Phase A.

---

## Phase C — Personality & stimuli (critical: traits)

**Goals:** trait model that **everything downstream reads** — preferences, dislikes, style/color prefs, heterogeneous responses to stimuli.

| Deliverable | Notes |
|-------------|-------|
| Serializable trait blobs per villager (caps on size); archetypes datapack-expandable | Enums + scalar params; avoids unbounded strings on disk |
| Stimuli ingest: raid bells, starvation proxy, workstation loss, gossip hooks (stub acceptable) → **modifiers** queued for planner later | Personality without full AI overhaul |
| **Optional mood tracks** feeding weights (integrate suggestions doc) — can trail traits by a micro-release |

**Compat:** MCA present → **narrow mode**: traits only influence Populi-exclusive hooks (trade nudges?, schedule tint?) or disable if conflicts observed (config).

**Depends on:** Phase B (settlement events help define stimuli sources).

---

## Phase D — Awareness kernel (critical: awareness)

**Goals:** villagers gain **cheap, capped** snapshots of surroundings — not omniscience.

| Deliverable | Notes |
|-------------|-------|
| Scheduled sensors: nearby hostile mobs, crop/stock heuristic, nearby villagers IDs, workstation availability | Mapped into Brain-compatible memories later |
| **Settlement needs** aggregator feeding shared blackboard (food stress, housing gap proxy, defense gap proxy) | Drives professions + construction demand |
| Configurable budgets: scans/tick caps, radial limits, LOD by simulation distance | Performance cornerstone |

**Compat:** heavy mob mods ⇒ reduce scan frequency automatically when tick time spikes (adaptive budgeting).

**Depends on:** Phases B–C.

---

## Phase E — Decision stack & “understanding” (critical: logic, abilities)

**Goals:** deterministic **policy** — personality + awareness → chosen actions — before novel structures.

| Deliverable | Notes |
|-------------|-------|
| **Rule-based planner / priority queue** refreshing on daytime boundaries or stimuli | Implements “complicated logic”; debuggable (`/populi inspect` roadmap item in suggestions) |
| **Ability registry**: compose vanilla-adjacent actions (gather-to-chest prototype, socialize stub, relocate job seek) gated by prerequisites | Builds “novel behavior” safely |
| **Knowledge registry** (“understanding tiers”): datapack unlocks blueprint families, workstations, rituals only after village thresholds | Bridges “novelty” without freeform ML |

**Compat:** avoids replacing vanilla MerchantOffers wholesale — only injects deltas when policy says so — keeps VillagersPlus/More villagers stable.

**Depends on:** Phases C–D.

---

## Phase F — Conditional professions & trades (critical: new professions)

**Goals:** professions appear when era + demand satisfy data rules; balanced trades.

| Deliverable | Notes |
|-------------|-------|
| Datapack **profession definitions**: unlock conditions referencing village tier/tags + item demand tags | Fits Materia item tags cleanly |
| Optional new workstations + POCIs registered only if no conflicting mod occupies namespace (namespaced IDs) | Reduces ID collisions |
| Trade injection via sanctioned Forge events — **fallback** disables Populi-added trades if another mod asserts exclusive control |

**Compat:** VillagersPlus / More Villagers — **additive only** mode default; documented tag sharing (`#populi:eras/bronze` ↔ Materia eras future).

**Depends on:** Phases B & E primarily.

---

## Phase G — Construction pilot (critical: place blocks / structures)

**Goals:** villagers execute **validated** placements — blueprint + placement search + quotas.

| Deliverable | Notes |
|-------------|-------|
| Blueprint engine (snap-to-grid / village parcel), fake-player placement respecting claims | Hardest compat surface |
| Path: survey site → staged material gathering (may be abstracted initially) → build steps with rollback | Ties traits + settlement needs |
| Hard limits: builds/day, max footprint, biome allowlists, gamerules | Perf + anti-grief |
| Novel structures path: procedural assembly **within** rule grammar before “anything goes” voxel painting | Risk isolation |

**Compat:** Claims / FTB Chunks / MineColonies — **auto-suppress builder** where detected OR require explicit gamerule enabling; CTOV/other structure mods → prefer expansion **pads** aligning to roads/plazas configs.

**Depends on:** Phases D–F (needs + professions supply intent & materials rationale).

**Design note:** phased autonomy + procedural variety backlog — [`docs/autonomous-building.md`](./autonomous-building.md).

---

## Phase H — Optional overlap layer ([core-features § Optional](./core-features.md))

Roll out only after vanilla-target experience is coherent:

| Feature | Approach |
|---------|----------|
| **Names** | Detect naming mods → skip defaults; thin fallback naming for bare packs |
| **Relationships** | If MCA dominates → disable deep graph; otherwise bounded opinions from Phase C gossip paths |
| **Karma/reputation** | scalar influencing planner priorities + marginal trade deltas; integrates cautiously with vanilla reputation |

---

## Minimal viable release ladders (milestones packs can ship)

Rough sequence for early public jars (names negotiable):

1. **A–B spine** internal only.
2. **Populi-lite public:** Phase C (+ partial D sensors) — personalities & reactions, no builder.
3. **Populi-builder beta:** Adds G pilot behind default-off config OR strict gamerule (`populiBuildersNeedPermission=true` style).
4. **Populi-full:** Phase F matured + hardened G + selective H toggles.

Each jump requires expanded **automated-ish test checklist** rows in future `compatibility.md`.

---

## Redundancy & override policy (explicit)

When Populi overlaps feature X from mod Y:

1. Default **additive / complementary** posture.
2. If logical double-count (two relationship systems etc.) → **auto-disable** lesser Populi layer or demand config flag — document matrix in `compatibility.md` once established.
3. If Populi objectively implements incompatible replacement (avoid) unless opt-in gamerule declares override — **crashless first**, behavior second.

Keep this synced when core feature wording changes ([core-features.md](./core-features.md)).

---

## See also

- [README.md](./README.md) — technical touchpoints & feasibility table
- [suggestions.md](./suggestions.md) — flourishes & differentiated ideas queued after spine
- [competitive-landscape.md](./competitive-landscape.md) — who owns which fantasy today
