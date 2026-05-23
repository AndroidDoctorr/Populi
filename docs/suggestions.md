# Populi — feature suggestions & backlog shape

Companion docs: authoritative pillars in **[core-features.md](./core-features.md)**, phased delivery & conflict avoidance in **[roadmap.md](./roadmap.md)**. This page keeps **engineering must-haves** plus **orbit** ideas grouped by role: foundations, coexistence with other mods, differentiation, and “fun that still fits Populi.”

**Design anchors (carry through every bullet):**

- Vanilla villagers remain *recognizable* as villagers unless a feature flag says otherwise; avoid duplicating MCA’s wholesale replacement fantasy by accident.
- **Server-authoritative simulation**, predictable tick cost, **configs that turn subsystems off** for packs.
- Prefer **events + tags + datapacks** over hard-coded item lists so Materia ([repo](https://github.com/AndroidDoctorr/Materia)) and strangers’ mods can opt in softly.

---

## Traceability — earlier brainstorming ↔ current pillars

[core-features.md](./core-features.md) is now the authoritative list of critical (and optional) player-facing pillars. Earlier chat themes map onto it like this (for historians reading this file):

| Earlier brainstorm themes | Lives in core-features / roadmap |
|---------------------------|----------------------------------|
| Quirks, moods, differentiated responses | **Traits** pillar + roadmap Phase **C–E** (+ optional moods) |
| Productivity + village expansion + building | **Construction** pillar + roadmap Phase **G** (after needs/professions) |
| Relationships, festivities, gossip | Mostly **Phase H optional** coexistence (+ flourishes §d); defer if MCA dominates |
| Planning / “future-ish” intention | Planner + knowledge registry roadmap **Phase E**, not unstructured prediction |
| Professions / social roles (“mayor”) | **New professions** pillar + roadmap **Phase F**; roles as overlays/tags |
| Visual variety (height, skin tones) | Not in critical core-features list — stash as **stretch render pack** toggle (compat minefield; see README feasibility row) |

---

## (a) Critical — ship without these and Populi reads as “yet another tweaks mod”

These are foundational for coherence, multiplayer safety, and long-term maintenance—not optional polish.

| Suggestion | Why critical |
|------------|----------------|
| **Persistent identity package** stable across reloads (UUID-aligned store, chunked caps) | Relationships/moods implode without disciplined save/sync. |
| **Subsystem configs + “compat mode” auto-detect** (e.g. detect MCA/MineColonies names if feasible, else manual list) | Packs demand predictable behavior; avoids reputation damage from mystery conflicts. |
| **Performance budget** docs + hard caps (`max relations per village`, gossip fan-out, building attempts per ingame day) | Large modpack villages will stress vanilla pathing already. |
| **Observable causality HUD-light** (`/populi inspect`, Jade-style optional, subtitles, particles) | Players must *see why* moods shift or Populi feels like RNG noise—debuggable = trustable. |
| **Failure recovery** behaviors (timeouts, unblock stuck goals, rollback half-built structures cleanly) | “Smart” AI that freezes is worse than dumb vanilla. |
| **Forge event surface** (“VillagerMoodChanged”, “GossipCreated”, role assigned, blueprint complete) | Third-party Materia-crossover orpack scripts without hard deps. |

---

## (b) Complementary — coexist with MCA, MineColonies, VillagersPlus, Guard Villagers, Easy Villagers, structure overhauls

Goal: Populi strengthens **vanilla-ish** village fantasy *alongside* heavy hitters—not winner-take-all.

| Suggestion | Complement angle |
|------------|------------------|
| **Tag-driven “wants” & feast items** `#populi:feast_foods`, `#populi:comfort_blocks` datapackable | Materia/other kitchen mods donate content without classpath coupling. |
| **Blueprint growth that respects territory** — skip or snap to Roads/CTOV footprints when present | Plays nicely with [ChoiceTheorem’s Overhauled Village](https://www.curseforge.com/minecraft/mc-mods/choicetheorems-overhauled-village)-style mods. |
| **Role overlays** (“mayor”) that **inject schedules** rather than overwrite entities | MCA replacement entities may ignore vanilla Brain—detect & no-op overlays or configurable entity class allowlist. |
| **Profession extensions via datapack** mirroring VillagersPlus/More Villagers patterns | Extend duties & trades indirectly with shared workstation tags instead of enums. |
| **Guard synergy hooks** Raise village “alert mood” after raids; Guards get tiny buff/debuff from morale—optional handshake with Guard Villagers if events fire. |
| **Anti-automation ethic switch** Tone down relational depth when Easy Villagers “blockified” villagers detected—or config to ignore boxed villagers entirely. |

---

## (c) Unique — reasons a curated pack picks Populi instead of stacking three partial mods

Combination targets the white space between **MCA’s life-sim replacement**, **MineColonies’ RTS loop**, and **pure trade expanders.**

| Differentiator pitch | Outline |
|----------------------|---------|
| **“Soft psychology” layer on canonical villagers** | Moods + gossip + quirks modulate *existing schedules* rather than spawning a parallel NPC species. |
| **Rumor graph with fog-of-war** | Villagers (and eventually player) uncover info imperfectly—instant global knowledge cheats immersion. |
| **Intent-led micro-stories** | Short multi-step vignettes assembled from primitives (“stockpile fest → music → rested mood tomorrow”) seeded by datapack **arcs**. |
| **Political scaffolding without SimCity** | Lightweight council votes / petitions reallocating village *priority* (defense vs growth vs merrymaking) tied to tracked reputation. |
| **Materia-native cultural beats** Optional instrument tempo sync / feast hooks—few mods bridge **tone-deaf economy** × **ambient society** deliberately. |

---

## (d) Fun & compatible flourishes — high joy / lower risk when scoped

Scoped = cooldowns + rarity + opt-in gamerules.

| Idea | Fit & guardrails |
|------|-------------------|
| **Festivals calendar** Blood moon skip work, lanterns, choral particles; heavy audio opt-in gamerule | Avoid **constant** parties—use rarity + biome tags. |
| **Music circles** Borrow Materia rhythms if API exists else vanilla note-blocks + marching formation | Respect sound category volume / Dynamic Surroundings users. |
| **Petty rivalry mini-arcs** Competing flea-market stalls flipping preferred trades for a week | Ends automatically; reversible via gossip. |
| **Micro-quests surfaced as rumors** Deliver tag-based items for mood buffs—not quest UI dependency | Works with EMI/JEI “what’s tagged” workflows. |
| **Migration trails** Lone villager pings bed shortage → sleeps rough mood until housing blueprint completes | Seeds growth narrative without RTS UI. |
| **Photo-safe cosmetics** Overlay hats/capes from achievement-style village rep—no height changes until compat cleared | Helps streamers/readability. |

---

## Phased delivery pointer

Incremental ordering, public release ladders (**lite → builder beta → full**), subsystem toggles, and per-mod coexistence knobs now live centrally in **[roadmap.md](./roadmap.md)**. Update there when sequencing changes.

---

## Out of scope (until proven otherwise)

Record these to prevent scope creep creeping into MCP territory.

| Temptation | Why park it |
|------------|---------------|
| Full natural-language dialogue reliant on remote LLMs | Operational + privacy baggage; orthogonal to ticking sim. |
| Total economy replacement | Fragile versus every villager-trade injector mod. |
| Humanoid replacement models by default | That’s MCA’s wheelhouse; forks dilute Populi positioning. |

---

## Next authoring steps

- [ ] Tag each pillar in [core-features.md](./core-features.md) with MVP / Stretch once first playable slice exists (likely post roadmap **lite** milestone).
- [ ] After prototypes, reconcile with empirical conflict rows (future `compatibility.md`; current checklist lives in competitive doc + roadmap redundancy policy).
- [ ] When Materia exposes stable hooks (instrument API / item tags manifest), hyperlink concrete tag names here.

*Iterate freely—rename sections once code reality teaches better buckets.*
