# Populi — core features (authoritative list)

Features we want **eventually**. Where another mod already dominates a pillar, Populi should **prefer compatibility**: build on it, degrade gracefully when absent, and **never intentionally crash**. Use **fallbacks, detection, configs,** and subsystem toggles so packs stay stable.

Implementation order and compatibility strategy live in **[roadmap.md](./roadmap.md)**. Supporting ideas live in **[suggestions.md](./suggestions.md)**.

---

## Principles (carry everywhere)

| Principle | Meaning |
|-----------|---------|
| **No mandated conflicts** | If MCA / MineColonies / VillagersPlus / naming mods are present, Populi subsets or disables overlapping layers rather than wrestling for the same entity. |
| **Datapacks & tags first** | Professions, blueprints, and “advancement eras” resolve through data where possible — matches Materia-era thinking without hard classpath coupling ([Materia](https://github.com/AndroidDoctorr/Materia)). |
| **Observe, then extend** | “Awareness” and “novel behavior” arrive as measured sensors + planners; avoid shipping a flaky giant brain on day one. |

---

## Critical features

### Unique personality traits

- Preferences, favorites, dislikes, etc.
- Style and color preferences
- Differences in responses to stimuli

### New professions

- Era-appropriate per the settlement's advancement and size
- Realistic(ish)
- Conditional and demand-based
- Balanced

### Ability to place blocks and build structures

- Based on personal traits and the settlement's needs due to demand and its size
- After looking for an appropriate location
- Specific set of structures, or a specific set of rules → novel structures (scoped, validated blueprints—not freeform griefing sim)

### More complicated logic behind decision-making

### More complicated decision-making abilities

### "Awareness" of resources, mobs, each other, personal needs, and the settlement's needs

### "Understanding" of mechanics and features — so villagers can develop **scoped** novel behaviors, structures, etc.

Interpretation for implementation (without changing intent): novel means **composed from datapack/registry primitives** — new behavior **types** gated by unlocking knowledge for that village tier — not unstructured free learning or mandatory LLMs.

---

## Optional — fills gaps when coexistence mods are absent

When another mod supplies the same fantasy well, Populi steps back via config/auto-detect:

- **Names** — defer to mods like Villager Names (Serilum) when loaded; lightweight fallback naming only when nothing else provides identity.
- **Relationships** — defer to MCA-style layers when dominant; optionally provide a bounded opinion model for vanilla-only packs (see roadmap).
- **Karma / reputation** — optional scalar influencing trades, hostility, blueprint priority; configurable overlap with vanilla gossip/reputation mods.

Cross-mod inventory: [competitive-landscape.md](./competitive-landscape.md).
