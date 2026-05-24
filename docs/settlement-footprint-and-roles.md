# Settlement footprint, growth, and specialization

How **vanilla** defines “the village,” how that differs across editions (and why the number **32** shows up elsewhere), where **Populi** already touches this in phase docs — and concrete extensions: **growth with population**, **districts/neighborhoods**, and **profession / role hierarchies**.

---

## Vanilla memory check: Java vs Bedrock

| Topic | Java Edition (Forge targets) | Bedrock Edition (different rules) |
|--------|-------------------------------|--------------------------------------|
| “Center” + fixed horizontal radius | **No** single canonical “radius from well” definition like a circle. Logical villages hinge on **chunk sections (“subchunks”)** that contain a **claimed bed, bell, or job-site POI**. Those sections (+ neighbors in a **3×3×3 cube** around them) feed **raids**, **zombie siege**, parts of AI. A **17×17×17** section neighborhood defines finer **proximity** for some behaviors. ([Village mechanics](https://minecraft.wiki/w/Village_mechanics)) | Uses an explicit **bounding box** model: typically **±32 horizontal / ±12 vertical** from the **first claimed bed pillow** when forming the initial village; **extra expansion slab** outward for new POIs; separate-village spacing uses large horizontal gaps (often cited **~97+** blocks for two minimal one-bed villages). See same wiki § Bedrock. |
| Well | World-generation flavor; **not** the authoritative Java “logical village center.” The **gathering site** for mingling comes from **claimed bells** — can be plural; villagers remember theirs. |

**Takeaway:** do not hard-code Populi geometry to Bedrock’s 32 m intuition on Java. Prefer **reading POIs / clustering** already described in [**Phase B**](./phases/phase-b.md) (vanilla-aligned hybrid discovery).

---

## Is vanilla “keeping villages small”? Pathfinding?

Modern Java villagers use **Brains**, **memory**, and **globally indexed POIs** (`PoiManager`), not constant “simulate whole town.” Larger POI footprints mean **more valid targets** and occasional **failures-to-reach-bed** causing relinks — Mojang biases generation toward compact hamlets.

So “small villages” reflect **generation + pacing + fewer failure modes**, not a single **`MAX_VILLAGE_RADIUS = 32`** constant on Java Forge. Expansion does add **computational noise** (path attempts, siege/raid bookkeeping), hence **districts** as Populi-internal structure (below) reduce “everyone fights over one planner tick.”

Vanilla breeding does **not** resize a geometric “population cap”: it succeeds when parents can reach an **unclaimed bed**. More beds “out there” ⇒ more villagers if food supply exists — villages **already sprawl mechanically** via player builds; logical Java village **shape** is POI-derived, not a smooth growing circle.

---

## What phases already imply (no dedicated “village size” phase yet)

| Idea | Already in phases? | Notes |
|------|--------------------|-------|
| **Who is one settlement?** clustering / SavedData | **B** (`SettlementRecord`, merge/split, configurable scan radius — QA mentions **>**32 blocks split test as *heuristic*, not Mojang gospel) | Tune `clusteringRadius`/merge policy; document vs vanilla POIs. |
| **Population / beds / workstations counts** | **B** roadmap + `SettlementRecord` schema stubs | Feed **growth** and **housing gap** proxies. |
| **Era / tech tier (“how advanced”)** | **B** § settlement era (**`SettlementEraHeuristic`**) | Unlocks blueprint/profession *libraries*, not footprint alone — **today** surfaced in logs / bookkeeping / **`settlementDiscoveryLogSettlementRows`**. |
| **Needs-driven construction** | **D** sensors + **autonomous-building** backlog + **G** | Site search “within settlement radius” is **policy we choose** (`PopuliSettlement`/config), not vanilla’s raid cube. |
| **Datapack professions / unlock conditions** | **F** | Extensible for **tier + demand** thresholds. |
| **Knowledge tiers / gated abilities** | **E** (“understanding”; knowledge registry) | Natural home for **“split barber-surgeon lineage”** as unlock trees. |
| **Explicit geographic growth envelope** (“village grows with population”) | **Not yet** as first-class todos | Add **below** as B/D/G cross-cutting backlog. |
| **District / neighborhood subgraph** | **Not named** yet | Fits **B** index + optional **planner partitioning** (**E**) to cap work per slice. |

---

## Populi design direction: layered “size”

1. **`logicalVanillaProximity`** — optional telemetry from POI section sets (heavy; version-specific accessors). Mostly for **compat/raids coexistence explanations**, not day-one planner sizing.
2. **`settlementEnvelope`** — Populi-owned: convex hull / **axis-aligned box** around known beds/job sites (+ padding), recomputed from **B** aggregators. Used for site search (**G**) and narrative “town limits.”  
   - Grow envelope when **new POI claims occur** beyond current bounds *or* when **population_estimate** crosses thresholds (**config datapack**) so **planned districts** activate before cramming beds into one nucleus.
3. **`districtNodes`** *(optional refinement)* — partition subdivisions of the envelope (Voronoi from fixed seeds, clustering on bed centroids, or manual “district id” datapack overlays). Helps:
   - **Planner batching**: one slice per district per tick.
   - **Specialization fluff**: market quarter vs pastures without one global blob.
   - **Construction quotas**: max concurrent sites per district.

This keeps **districts entirely in Populi** if vanilla Java geometry stays opaque — we never need Mojang to “allow bigger villages”; we overlay **settlements** that track growth.

---

## Profession hierarchy & historical role splitting

**Phase F** is the right backbone: datapack **`ProfessionDefinition`** (or overlays) keyed by **`settlementTier`**, **`populationBands`**, **`era`**, **`demandSignals`**, **`knowledgeUnlocked`** (**E**).

Illustrative pattern (design only):

- **One logical “medic” archetype**, multiple datapack variants: **`herbalist`**, **`clergy_healer`**, **`surgeon_apprentice`** — unlocked when tier ≥ X AND bed count ≥ Y AND `hasTag(#populi:knowledge/advanced_anatomy)`. Mirrors barber-surgeon ⇒ surgeon split **without extra vanilla profession slots**: **logical role tag** OR **replacement trade sets** gated by thresholds if new POIs collide with other mods.

**Starter todos** to add later in **Phase F**:

- Schema for **`inheritsFrom`** / **`replacesDemandFor`** edges (weighted merge for planner).
- Optional **`districtPreference`** (“works in MARKET quadrant”) purely for behavioral flavor + build targeting.

---

## Suggested phased backlog snippets (paste into phases when executing)

### Phase B (append to concrete todos — design agreed)

- [x] Define **`settlementEnvelope`** v0 — villager-feet hull ± padding; **v1** — union hull of surveyed bed/workstation POI block positions (**same slab pass as POI-lite counts**) + datapack-era weights still backlog.
- [x] Stub **`districtPartitionIds`** on `SettlementRecord` — persisted **`DistN`** UUID list (empty until planner writes nodes).
- [ ] Doc link: **`settlement-footprint-and-roles.md`** (this file) from QA script when tuning split distances.

### Phase E

- [ ] Partition planner eligible villagers by **`districtId`** optional field before scoring abilities (budget path).

### Phase F

- [ ] **`populationBand` / `minBeds` unlock predicates** on professions.
- [ ] **`knowledge prerequisite`** chaining for specialization splits (medic line example).

### Phase G

- [ ] **`SiteFinder` max distance** from **`settlementEnvelope` centroid** scales with **`sqrt(pop)` or stepped bands** — never trust Bedrock-32 blindly on Java.

---

## Changelog

- **2026-05-19** — Initial write: Java vs Bedrock clarification, phased alignment, districts + role hierarchy pointers.
- **2026-05-19** — Phase B **`settlementEnvelope`** v1: when POI survey runs, persisted envelope **unions** villager hull with extents of counted HOME/workstation **`PoiRecord`** positions (Chebyshev survey radius — same pass as **`bedCount` / `workstationCount`**).
