# Autonomous, varied NPC construction — design stance

Populi aims for villagers (or delegated builders) who **pick what to construct** from **settlement pressures** and **local materials**, with **variation** that does not boil down to “roll one of five NBT templates.” Other mods emphasize **blueprint libraries** and sometimes **player-supplied resources**; this note captures a **different emphasis**—autonomy and procedural variety—and how to reach it **incrementally** without betting the mod on ML.

**Related roadmap:** Phase G ([`phases/phase-g.md`](./phases/phase-g.md)); inputs from settlement bookkeeping (**B**), needs / blackboard (**D**), planner (**E**), professions (**F**); optional **era / tech tier** gating in Phase B (“Settlement era & technology tier”).

---

## What we’re trying to prove

1. Builds feel **purposeful**: tied to deficits (housing, production, defense, aesthetics if we add stimuli) rather than décor spam.
2. Silhouettes and materials feel **distinct run-to-run** and **distinct village-to-village** without maintaining hundreds of handcrafted files.
3. Placement is **socially acceptable**: claims, footprints, rollback, multiplayer stability—**harder than “looks cool”**.

---

## What is **not** required for v1 / MVP

- **Infinite novelty**—every schematic unique forever.
- **LLMs or neural nets** deciding block-level layout in realtime inside the Forge mod.
- **Player-sized models** bundled in the JAR—the mod should stay **code-forward** and small enough to reason about.

---

## Rules + controlled randomness are enough for a serious first version

The difficult parts are almost always:

| Problem | Typical approach |
|--------|-------------------|
| **Valid placement** | Footing checks, envelopes, bounding boxes, respect for fluids/caves/light, staged placement |
| **Permission / coexistence** | Fake player APIs, MineColonies/claims suppression (already on Phase G radar) |
| **Progress & rollback** | Transaction log, kill switch gamerule |

**“Creativity”** can be staged as composition, not invention:

| Layer | Role | Example |
|-------|------|--------|
| **Parameterized families** | One logical building, many footprints | Roof variant × wing optional × storey count snapped to grid |
| **Material palette resolver** | “Local aesthetic” cheaply | Prefer dominant logs/planks/stone discovered in capped scan radius + fallbacks |
| **Needs-driven queue** | “Why now?” | Hunger pressure → bakery adjunct archetype scoring higher; unemployed + station gap → workstation-adjacent huts |
| **Modular kits** (later) | Corners/walls/roof segments snap together | Analogous mindset to vanilla **jigsaw** / connector rules |
| **Tiling solvers** (optional stretch-in-code) | Façades / fences | Rule-based tiling (including WFC-style) with **explicit** forbidden patterns—not black-box ML |

This matches the Phase G starter direction: **versioned blueprint grammar**, **rule-based procedural variants**, then tighter integration with settlement snapshots.

---

## Problem backlog (**solve one at a time**)

Treat these as sequential spikes; skipping “valid footprint” for “fancy roof variety” wastes time.

1. **Safety & authority** — one creative-mode spike placing a trivial template through a single choke point (`BuildExecutor`); fake player id; rollback on failure.
2. **Site search v0** — score flat-ish surfaces within village radius / settlement record; deterministic seed for tie-breakers.
3. **One parameterized archetype** — e.g. “single-room shelter” with width/depth multipliers + palette strip; RNG only after constraints satisfied.
4. **Needs hook** — read **one scalar** from future `SettlementRecord` / awareness (population vs beds stub is fine) → adjust **priority** only (not geometry at first).
5. **Staging & performance** — N blocks/tick budgets; multiplayer lock story.
6. **Second archetype family** — different envelope (L-shape stub) showing composition reuse—not new placement code.
7. **Era / tier gates** — which families unlock at which datapack-backed tier ([`phase-b.md`](./phases/phase-b.md)).

Later items (kits, tiling, asymmetric generators) attach **after** the pipeline is trustworthy.

---

## MVP vs ultimate stretch — expectations

| Tier | Aim |
|------|-----|
| **MVP / pilot** | Few families × numeric knobs × palette resolver × **one** credible need signal + RNG seed; visibly different villages without huge asset packs |
| **Mid** | Modular kits + richer site scorer + economics (abstract material ledger first) |
| **Ultimate moonshot** | Learned novelty / style transfer / LLM—“architect buddies”—**explicitly optional** and likely **offline** or **outside the mod**, not blocking core releases |

Bundling runnable models “under ~100 MB” is **technically plausible** but **rarely the best ROI** here: inference glue, nondeterminism, platform builds, SMP trust, debuggability—and **spatial validity** still needs the same deterministic checks. Prefer **explainable rule failures** (“no valid footing”) over opaque net outputs.

---

## Documentation habit

When a spike completes, capture **what rule failed** when a build aborts (log line + gamerule)—that table becomes the UX contract for admins.

---

## Changelog cue

_Update this paragraph when sequencing changes materially:_ first documented **2026-05-19**, aligned Phase G “rule-based procedural variants” with an explicit phased backlog.
