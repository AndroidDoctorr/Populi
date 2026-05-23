# Competitive landscape — villager / village / NPC-adjacent mods

Short survey of Minecraft Java mods that overlap with **Populi**’s direction (richer villagers, village life, society-ish systems, expansion, roles). Use this to **avoid accidental duplication**, **pick integration partners**, or **decide to contribute upstream** instead of reinventing.

**Reality check:** loader (Forge vs Fabric), mappings, and maintenance change quickly. Treat every row as a **starting point** and re-verify on [CurseForge](https://www.curseforge.com/minecraft/mc-mods) / [Modrinth](https://modrinth.com/mods) / the project’s GitHub before you lock design.

**Last reviewed (doc author):** 2026-05-14

**Planning linkage:** authoritative feature pillars — [core-features.md](./core-features.md); phased approach to coexistence/redundancy — [roadmap.md](./roadmap.md).

---

## How to read this

| Column idea | Why it matters |
|-------------|----------------|
| **Primary hook** | What player fantasy it sells (life sim, colony, trades, automation, worldgen). |
| **Populi overlap** | Where your ideas might collide or feel redundant. |
| **Compat mindset** | Whether it usually *augments* vanilla villagers vs *replaces* them (replacement = higher integration cost). |
| **Source** | Whether you can study or contribute code; license affects reuse (GPL vs MIT). |

---

## Tier A — “Same aisle” as Populi (social / identity / heavy villager fantasy)

### [MCA Reborn (Minecraft Comes Alive Reborn)](https://www.curseforge.com/minecraft/mc-mods/minecraft-comes-alive-reborn) · [Modrinth](https://modrinth.com/mod/minecraft-comes-alive-reborn)

- **Hook:** Humanoid villagers, dialogue, relationships, marriage/family, genetics-style flavor; strong **life-sim** framing.
- **Loader:** Forge / NeoForge / Fabric / Quilt (via Architectury-style stack — confirm per file).
- **Overlap:** High for **personality, romance, social progression**; many players already have this as *the* villager overhaul.
- **Compat:** Replaces the villager *experience* heavily; combining with another deep villager brain mod can be messy. Plan explicit “Populi off when MCA present” or narrow non-overlapping layers if you support coexistence.
- **Source:** [Luke100000/minecraft-comes-alive](https://github.com/Luke100000/minecraft-comes-alive) — **GPL-3.0** (copyleft: study yes, reuse rules are strict).

**Populi angle:** If you stay **vanilla-body villagers** + **simulation-light** + **Materia-forward economy hooks**, you are already differentiated from MCA’s replacement fantasy.

---

## Tier B — Settlement / colony sims (building, jobs, supply chains)

These often answer “villagers should build and run a town” **better than a villager-AI patch** because they own placement rules, jobs, and pathing budgets.

### [MineColonies](https://www.curseforge.com/minecraft/mc-mods/minecolonies) · [GitHub](https://github.com/ldtteam/minecolonies)

- **Hook:** Player-founded colonies, worker AI, requests, raids, full **town sim** loop.
- **Overlap:** Very high for **construction, roles, planning, productivity**; different entity stack than vanilla villages.
- **Compat:** Different problem domain; less “go for a walk in a vanilla village” and more “manage a colony.” Packs often pick MineColonies *or* heavy vanilla-village overhauls to limit confusion.
- **Source:** **GPL-3.0**; mature codebase; **[CLA](https://github.com/ldtteam/minecolonies/blob/main/CLA.md)** for contributors.

### [Millénaire](https://www.curseforge.com/minecraft/mc-mods/millenaire) · [Wiki](https://millenaire.wiki.gg/)

- **Hook:** Independent **NPC villages** with culture-themed buildings, villagers that grow settlements, lore/items.
- **Overlap:** Historic “village builds itself over time” — close to Populi expansion dreams, usually as **external** villages rather than patching vanilla villagers.
- **Maintenance:** Traditionally strongest on older lines; verify what you target (packs still ship it where supported).
- **Source:** Community mirror e.g. [MoonCutter2B/Millenaire](https://github.com/MoonCutter2B/Millenaire) — confirm license tree before copying.

### [TekTopia](https://www.curseforge.com/minecraft/mc-mods/tektopia) (+ community forks such as TekTopia-related community projects)

- **Hook:** Deep needs/skills/architect miners/farmers — **spiritual predecessor** many people remember when you say “smart villagers.”
- **Overlap:** High conceptually for **skills, happiness, professions**; mostly **1.12.2** era — design reference more than direct competitor on modern Forge unless forks move forward.
- **Source:** Community discussion / issue repos exist; treat as **research** first.

---

## Tier C — Professions, trades, workstations (horizontal content, lighter AI)

### [VillagersPlus (Forge/NeoForge)](https://www.curseforge.com/minecraft/mc-mods/villagersplus-forge) · [GitHub](https://github.com/finallion/VillagersPlus) · [Modrinth](https://modrinth.com/mod/villagersplus)

- **Hook:** New professions (horticulturist, oceanographer, alchemist, occultist), stations, datapack trade hooks.
- **Overlap:** Medium — **roles** without deep social simulation. Great **compatibility target** (tag trades / shared workstations).
- **Source:** GitHub available — check repo `LICENSE` before reuse.

### [More Villagers: Re-employed](https://www.curseforge.com/minecraft/mc-mods/more-villagers-re-employed) (example of the “More Villagers” family on modern loaders)

- **Hook:** Extra villager jobs and blocks; common in kitchens/progression packs.
- **Overlap:** Low for emotions; medium for **profession/role** space.
- **Compat:** Usually friendly if Populi doesn’t hard-code profession enums.

---

## Tier D — Security, combat, “village as base”

### [Guard Villagers](https://www.curseforge.com/minecraft/mc-mods/guard-villagers)

- **Hook:** Village guards vs illagers; **combat AI** and protection.
- **Overlap:** Low for romance; medium for **social tension** (raids, trust) if Populi models moods off violence.
- **Compat:** Often pairs well; watch double-patching pathfinding or entity goals.

### [Villager Recruits](https://www.curseforge.com/minecraft/mc-mods/recruits) · [GitHub](https://github.com/talhanation/recruits)

- **Hook:** Hire/command villagers as units — **utility + combat**, not village sociology.
- **Overlap:** “They feel like people” vs “they feel like soldiers.” Different core loop.
- **Compat:** Possible; verify goal conflicts on hired entities.

---

## Tier E — QoL & automation (same mob, opposite philosophy)

### [Easy Villagers](https://www.curseforge.com/minecraft/mc-mods/easy-villagers) · [GitHub](https://github.com/henkelmax/easy-villagers)

- **Hook:** Pick up villagers, auto-trade blocks, breeders, iron farm blocks — **industrializes** villagers.
- **Overlap:** Low on *flavor*; **high** on “you are now optimizing NPCs as items.” Some players love it; some see it as anti-immersion.
- **Compat:** Technically often fine; **design** tension if Populi tries to make villagers feel “alive” while other mods box them into blocks.

### [Liberty’s Villagers](https://www.curseforge.com/minecraft/mc-mods/libertys-villagers)

- **Hook:** Management / QoL around villagers (details vary by version).
- **Overlap:** Usually **low** for Populi’s emotional systems; check for GUI or AI patches.

### [Villager Names](https://www.curseforge.com/minecraft/mc-mods/villager-names) · [GitHub](https://github.com/Serilum/Villager-Names)

- **Hook:** Names + trade UI hints — **identity without simulation**.
- **Overlap:** If Populi adds names, you either integrate, supersede, or disable one path in config.

---

## Tier F — Village *worldgen* and structure flavor (not AI, but player perception)

These change how villages *look* and *spawn*; they pair with Populi more than they replace it.

- **[ChoiceTheorem’s Overhauled Village](https://www.curseforge.com/minecraft/mc-mods/choicetheorems-overhauled-village)** — widespread village structure overhaul; multi-loader.
- **[Better Villages](https://www.curseforge.com/minecraft/mc-mods/better-village-forge)** (and loader-specific ports) — structure polish.
- **“Villages Revamped”**-style packs — search current exact project name for your MC version; many structure mods rename between eras.

**Populi angle:** Great **art direction synergy** if Populi later adds “blueprint growth” that must match structure palettes.

---

## Tier G — Related but not “villager brain” mods (still pack-relevant)

- **[Friends&Foes](https://www.curseforge.com/minecraft/mc-mods/friends-and-foes-forge)** — mostly **new mobs + structures**; includes some villager-adjacent content (e.g. beekeeper-adjacent pieces on some versions). Good **coexistence** candidate; light overlap unless you specialize in bee economy.
- **Repurposed / structure / biome suites** — can increase village traffic and raid pressure; informs **event→mood** design.

---

## Open-source & contribution snapshot

| Project | Useful if you want to… |
|---------|-------------------------|
| [MCA Reborn upstream](https://github.com/Luke100000/minecraft-comes-alive) | Study dialogs/relationship UX; contribute features **there** instead of cloning. GPL-3.0. |
| [MineColonies](https://github.com/ldtteam/minecolonies) | Study job systems, inventories, raid loops. GPL-3.0 + CLA. |
| [Villager Recruits](https://github.com/talhanation/recruits) | Study hire/command patterns; verify license before borrowing. |
| [VillagersPlus](https://github.com/finallion/VillagersPlus) | Study profession + datapack trades. |

If your goal is “ship MIT-friendly Populi beside MIT Materia,” **GPL codebase reuse is not casual** — still read upstream, contribute patches, or reimplement concepts cleanly.

---

## Where Populi can still plausibly *own* a niche

Exact positioning is yours, but comparatively **underserved** combinations often look like:

1. **Vanilla villagers stay vanilla** — no full humanoid replacement — but gain **lightweight internal state** (moods, relationships, rumors) that **modulates** Brain behaviors and trades.
2. **Modpack-forward hooks** — tags, datapacks, optional Materia wants, configs that **degrade gracefully** next to Easy Villagers / MCA / MineColonies.
3. **Slow village growth** that is **structure-mod aware** and **permission-safe** (hard, but distinct from MineColonies’ colony contract).
4. **“Illusion of planning”** via staged tasks rather than full economy simulation — fewer mods do this *without* becoming a colony RTS.

If you discover a combo of existing mods already hits your exact targets on your target MC version, **that’s a win** — you can narrow Populi to the gap (e.g. only rumors + moods + Materia integration) or archive the idea.

---

## Next research steps (checklist)

- [ ] For each **target MC + loader** (e.g. 1.20.1 Forge), install **2–3** closest competitors and take notes: tick cost, save size, village edge cases, mod menu configs.
- [ ] Search GitHub issues for keywords: `Villager`, `Brain`, `memory`, `Mixin`, `MCA`, `minecolonies` on your shortlist.
- [ ] Decide **coexistence policy:** hard incompatibility list vs soft “feature auto-disable when mod X present.”
- [ ] If contribution path: read **license + CLA**, open a **small** upstream PR before building a parallel system.

---

## See also

- Populi planning hub: [README.md](./README.md)
- Pillars list: [core-features.md](./core-features.md)
- Delivery path & conflict playbook: [roadmap.md](./roadmap.md)
- Materia (optional synergy): [GitHub](https://github.com/AndroidDoctorr/Materia) · local [materia.txt](../reference/materia.txt)
