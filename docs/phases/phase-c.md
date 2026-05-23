# Phase C — Personality & stimuli

**Roadmap summary:** per-villager **trait payloads** plus **inputs** from the world/settlement so responses differ in a repeatable, debuggable way (feeds planners in E).

**Depends on:** [A](./phase-a.md), [B](./phase-b.md) (settlements emit context; attachments exist).  
**Feeds:** planner weights (E), awareness interpretation (D), optional relationship layer (H).

---

## Objectives

- Persist a **compact trait blob** per villager (preferences, likes/dislikes, style/color knobs, response curves).
- Ingest **stimuli** (raid echoes, starvation proxy, workstation loss stub) producing **modifiers** with TTL (time-to-live).
- Optional **mood tracks** decaying toward baseline unless reinforced.

---

## Where logic lives (sketch)

| Piece | Placeholder package |
|-------|---------------------|
| Trait model & serialization | `…populi.personality.TraitBundle` + codecs |
| Assignment on spawn / join | `…populi.personality.TraitAssigner` (datapack-driven archetypes later) |
| Stimulus bus | `…populi.personality.StimulusIngest` subscribed to settlement + combat events |
| Modifier stack | `…populi.personality.ActiveModifiers` on attachment |

---

## Where data lives

- **Primary:** continues on the **villager attachment** from Phase A (NBT or attachment sync policy TBD).
- **Datapacks (later in C or C.1):** archetype tables (`data/populi/personality/archetypes/*.json`) — decide schema after first manual enum version.
- **Config:** max modifiers per villager, decay half-life defaults, debug inspect toggle.

---

## Decisions to lock (you + design pass)

| Topic | Notes |
|-------|--------|
| Trait vocabulary | Enumerate allowed axes (e.g. sociability, risk, craft pride) vs freeform tags |
| Like/dislike representation | Item tags vs categories vs both; how strong is a “dislike” numerically |
| Color/style meaning | Cosmetic only first vs slight trade bias |
| MCA coexistence | Narrow mode: traits apply only to Populi-specific actions |
| Sync to client | How much is needed for rendering particles/nametags later |

---

## Starter todos

- [ ] Freeze `TraitBundle` v0 fields + max serialized bytes budget.
- [ ] Implement spawn hook: assign default archetype; store RNG seed per villager for reproducible variance (optional).
- [ ] Subscribe to Phase B settlement events → translate into modifiers (stub values).
- [ ] Implement decay tick (low frequency, budgeted).
- [ ] CLI/debug: `/populi inspect villager <uuid>` dumps traits + modifiers (parity with roadmap debug story).
- [ ] Write design notes subsection **Traits catalog** once you finalize lists with the author.

---

## Done when (v1 of phase)

Inspect shows stable traits across restart; stimuli create visible modifier changes in debug output; disabling subsystem via config skips decay tick.
