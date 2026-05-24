# Populi — planning notes

NPC / villager augmentation mod (“a couple tiny steps toward feeling less like an NPC”). This folder is for design and implementation planning before (and alongside) code in the versioned Forge projects.

**Related work — Materia:** source and issues live on GitHub ([AndroidDoctorr/Materia](https://github.com/AndroidDoctorr/Materia)); a short local synopsis is in [reference/materia.txt](../reference/materia.txt). Materia is MIT-licensed, multi-version Forge layout (`1.18.2` … `1.21.1`), with deeper docs under `documentation/` in that repo ([entry README](https://github.com/AndroidDoctorr/Materia/blob/main/documentation/README.md)). Populi should *layer on* villagers and settlements without rewriting core progression; aim for synergy (e.g. village wants for Materia-tagged items, feast/music hooks) rather than hard dependencies unless you deliberately add optional compat jars or `@Mod.Dependency` stubs.

**Similar mods & niche:** see [competitive-landscape.md](./competitive-landscape.md) for MCA Reborn, MineColonies, profession packs, automation mods, and how they overlap with Populi.

**Authoritative critical feature list:** [core-features.md](./core-features.md) — personality, professions, construction, richer logic & awareness — plus optional coexistence fillers (names, relationships, karma).

**Implementation order & compatibility pathway:** [roadmap.md](./roadmap.md).

**Phase-by-phase execution notes:** [phases/README.md](./phases/README.md) (deep dives for **A** & **B**, outlines for later letters).

**Supporting ideas:** [suggestions.md](./suggestions.md) — engineering must-haves, complementary hooks, differentiation, fun flourishes that orbit the core list.

**Long-horizon building direction:** [autonomous-building.md](./autonomous-building.md) — autonomous / varied constructions via rules-first PCG, phased backlog (“one problem at a time”), MVP vs stretch; ML/embeddings intentionally non-MVP.

**Settlement footprint, growth with population & role specialization:** [settlement-footprint-and-roles.md](./settlement-footprint-and-roles.md) — Java vs Bedrock village geometry, **`settlementEnvelope`**, optional **district** nodes, profession hierarchy hooks (**B/E/F/G**).

---

## Vision (stub — fill as decisions land)

- **What players should notice:** villagers feel distinct, reactive, cooperative, and a bit purposeful; settlements change slowly over time; interactions read as relationships, not only trades.
- **What we explicitly avoid:** turning villagers into fragile simulation toys that spam chat, break farms, or require constant babysitting unless the player opts in.
- **Modpack stance:** sane defaults; config to disable noisy or expensive systems; hooks/events for packs and companion mods where possible.

---

## Repository layout (suggested direction)

| Area | Purpose |
|------|---------|
| `1.18.2/` … `1.21.1/` | Forge MDK clones — version-specific bytecode and mappings |
| `shared/` | Assets, datapack stubs, textures, translation keys, optionally *small* behavioral tables |
| `docs/` | Planning, rationales, compatibility notes |
| `reference/` | Notes, Materia overview ([txt](../reference/materia.txt)), cheat-sheets; canonical Materia docs on [GitHub](https://github.com/AndroidDoctorr/Materia) |

**Code organization (each Minecraft version):** keep villager-facing logic behind small interfaces (“relationship store”, “mood decay”, “build queue”) implemented with version-specific Mojang hooks. Duplicate thin glue between versions only when mappings force it.

---

## Where Minecraft / Forge touches villager behavior (high level)

Use this as a map of “what kinds of patches you’ll be writing.” Exact class names vary by Forge/Minecraft version; verify in MDK sources + mappings for each branch.

### Identity, persistence, and sync

- **Entity data:** NBT serialization, ticking entities, unload/reload correctness.
- **Server authority:** all non-cosmetic state should live server-side and sync to clients as needed (e.g. custom packets or entity data accessors, depending on Forge version).
- **Capabilities / attachments:** prefer Forge-supported patterns for attaching extra data to `Villager` (or analogous entity) rather than stuffing everything into vanilla tags alone.

### “Brain” AI (modern villagers)

- Villagers typically use Mojang’s **Brain** pipeline: schedules, behaviors, sensors, memory modules (names differ by version).
- **Feasibility sweet spot:** new **memories**, **weighted behaviors**, and **gates** (“only if mood X and job site Y”) composing with vanilla beats replacing the whole Brain.
- **Nightmare tier:** ripping out vanilla economy/trading and reimplementing it from scratch without breaking other mods.

### Pathfinding, jobs, and world interaction

- **Job sites / POI:** hook when claiming workstations, restocking, work hours.
- **Block/world changes:** anything that *places* blocks must respect protection, performance, and modded blocks (fake players, permissions, chunk load).
- **Mob interaction:** social actions are often custom “go to entity / play animation / apply effect” behaviors + cooldowns.

### Trading and professions

- `MerchantOffers` / trade tables: extend carefully; other mods may inject trades or mutate villagers.
- **Roles** (mayor, etc.): can be logical tags + UI or chat flavor without a vanilla profession slot, *or* a custom profession layered on vanilla job system — decide per feature for compatibility.

### Rendering (appearance differentiation)

- **Height / proportions:** renderer layers, optional mixins — high compatibility risk if done globally; isolate and test against Fresh Animations-style packs.
- **Skin / tint:** armor layers, overlays, entity textures resolved from your data tables — safer than rewriting base models wholesale.

---

## Feature ideas → feasibility sketch

Release ordering and dependency chain follow **[roadmap.md](./roadmap.md)** relative to pillars in **[core-features.md](./core-features.md)**. The table below is only a coarse difficulty compass.

Rough ordering within the table: easier / safer concepts first, harder / riskier later. All are doable with discipline; “nightmare” means *compatibility*, *performance*, or *maintenance*, not theoretical impossibility.

| Idea | Rough difficulty | Notes |
|------|------------------|--------|
| **Personality quirks & moods** | **Easier** | Internal state machines + modifiers to existing behavior weights/gates; show via particles, subtitles, workstation bias, occasional dialog lines. Persist compactly (enums + scalars). |
| **Relationships (friends / grudges / romance-ish)** | **Medium** | Graph of opinions + timestamps + caps; drives greetings, gifting bias, avoidance, Feast AI. Needs clear rules so it doesn’t become O(N²) in large villages. |
| **Planning / futurity (illusion)** | **Medium–hard** | “Plans” can be staged queues (gather → craft → stash → socialize) refreshed on schedule; reads as intention without prediction. Pure LLM-less design is preferable for reliability. |
| **Extra professions / roles** | **Medium** | Tag-based roles layered on villagers avoid fighting vanilla profession enums; optionally tie to datapack-defined duties. |
| **Social/music/party behaviors** | **Medium** | Reuse pacing from Materia instruments if exposed; otherwise schedule note-block /sound events + group gather behavior. Coordinate with multiplayer lag. |
| **Village grows / villagers build** | **Hard / modpack‑sensitive** | Must use controlled blueprints, block rules, quotas, chunk checks, permission APIs (if present). Alternate: modular “kits” snapped to paths, vanilla-style puzzle pieces vs freeform building. |
| **Appearance variety (height/skin)** | **Hard (compat)** | Every render change is a cross-mod test matrix; ship toggles and fallbacks. |

**Additional suggestions (Populi-flavored):**

- **Routines that fail gracefully:** if a build site is griefed, fall back to repair or abandon — avoids stuck villagers.
- **Information economy:** rumor propagation (cheap) beats global omniscience; pairs with moods and friendships.
- **Village council / petitions:** lightweight vote tallies among tagged roles → changes schedule or build priority — “politics” without full simulation.
- **Migration hooks:** optional affinity for nearby Materia workstations or crops (no hard requirement).

---

## LLMs inside a Minecraft mod?

**Possible, but treat as optional and opt‑in.**

| Approach | Practicality | Typical needs |
|----------|----------------|---------------|
| **Remote API (player key)** | Works | User pastes API key into mod config file; outbound HTTPS from game process. Clear privacy/terms UI; failures are common (offline, quotas, censorship). Strongly discourage shipping *your* key in the jar. |
| **Local small model bundled** | Possible but heavy | JNI to `llama.cpp`, ONNX Runtime, etc. Huge native binaries, GPU/CPU variance, threading next to Minecraft tick loop = pain. Fits “interesting experiment” better than default path for most players. |
| **Hybrid** | Recommended if you LLM at all | Rule planner most of the time; optional “flavor prose” line from tiny local model occasionally, or offline template expansion (no NN). |

**Free tiers:** occasionally exist for hobbyists but change often; unreliable for mods you ship. Prefer **offline template + grammar** systems for dialog and rationale text.

**If you proceed with APIs:** config flag off by default, rate limits, clear “this sends text to a third party” consent, and **never** block core gameplay on LLM success.

---

## Compatibility & collaboration checklist (draft)

- [ ] Document which mixins/renderer patches exist; provide disable flags.
- [ ] Prefer events and optional soft dependencies (`@Mod.EventBusSubscriber`, capability queries) over hard-coded class hacks.
- [ ] Materia: optional compat module or tag-driven wants (`#populi:villagers_seek_materia_foods` style placeholder).
- [ ] Stress-test with common villager tweaks (mods that retexture, replace AI, add guards).

---

## Roadmap

Phased milestones, dependency order, coexistence posture, and public “lite/beta/full” ladders live in **[roadmap.md](./roadmap.md)**. Update that file first; skim the feasibility sketch below only for engineering difficulty hints.

---

## Documentation index

| File | Purpose |
|------|---------|
| `core-features.md` | Authoritative critical (and optional) player-facing pillars |
| `roadmap.md` | Phase ordering, milestones, redundancy & conflict handling |
| `phases/` | Per-phase todos, data placement, decisions (see `phases/README.md`) |
| `competitive-landscape.md` | Comparable mods, overlap, licenses, niche checklist |
| `testing-coexistence.md` | Debug flags, `/populi coexistence`, contrast-mod suggestions |
| `settlement-events.md` | Forge GAME bus addon listeners (**`SettlementSnapshotsRefreshed`**, **`SettlementPopulationChanged`**) |
| `suggestions.md` | Engineering + differentiated + fun backlog around the core |
| `architecture.md` | Class diagrams / packet layout / data schemas |
| `compatibility.md` | Coexistence mod ids, server config overrides, manual test matrix stub |
| `datapacks.md` | Tags, professions, blueprint registration |
| `materia-integration.md` | Concrete crossover hooks |

---

## Open questions

- Target minimum Forge versions per MC line and whether NeoForge splits matter for this repo.
- Single-player vs dedicated server parity requirements.
- Localization scope (crowdin vs DIY).
- How much “economy rewriting” Populi owns vs integrates with villagers’ mods.

---

*Placeholder README created for iterative planning — edit ruthlessly as implementation teaches you what sticks.*
