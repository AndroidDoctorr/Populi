# Coexistence & debug testing checklist

Companion to [`compatibility.md`](./compatibility.md). Use while exercising **Phase A/B** scaffolding before wider modpack merges.

---

## Debug surfaces (already in the mod)

| Mechanism | Config / usage | What you learn |
|-----------|----------------|----------------|
| **`/populi coexistence`** | Permission **2** (creative / op on dedicated) | Raw `ModList` booleans vs **compatOverrides-masked** view + subsystem flags live. |
| **`/populi bookkeeping`** | Permission **2** | **Master** / **settlementBookkeeping** / heartbeat + discovery knobs / **`settlementDiscoveryLogSettlementRows`** / parsed exclusion rects + extra POI ids / masked coexistence / **SavedData row counts**, envelopes + **`EnvSrvPoi`**, **heuristic era histogram**, **district partition id slot totals** — see **`SettlementRecord`**. |
| **`settlementCadenceHeartbeatTicks`** | `world/serverconfig/populi-server.toml` | If **> 0**, server logs **`Settlement bookkeeping heartbeat … settlements=N`** every N overworld **gametime** ticks. **0** (default) = no periodic line. |
| **`settlementDiscoveryIntervalTicks`** | `world/serverconfig/populi-server.toml` | If **> 0**, runs clustering every N overworld **gametime** ticks while bookkeeping is active (**default `600`**). **0** = periodic discovery disabled. |
| **`settlementClusterHorizontalRadiusBlocks`** | `world/serverconfig/populi-server.toml` | **XZ** linkage radius used by clustering (**default `48`**). |
| **`settlementClusteringMaxVillagers`** | `world/serverconfig/populi-server.toml` | Skips clustering + throttled WARN if **loaded overworld villagers** exceed cap (**default `384`**). |
| Forge **`SettlementPopulationChangedEvent`** / **`SettlementSnapshotsRefreshedEvent`** | bookkeeping + **`settlementDiscoveryIntervalTicks > 0`** | Addon **GAME bus** feeds (population shifts vs full map) — **`settlement-events.md`**. |
| **`logCompactCoexistenceOnServerStart`** | `config/populi-common.toml` (**default ON**) | Prints **compact** raw/effective coexistence lines + **`compatOverrides active:`** whenever a server spins up. Flip **false** for silent installs. |
| **`debugDumpModEnvironmentOnStartup`** | `populi-common.toml` | Adds **pseudo-table** listing every probed co-mod during **commonSetup** **and** `ServerStarting` (noisy — keep false unless bisecting). |

**Tip:** For deep dives temporarily set **`debugDumpModEnvironmentOnStartup=true`** — expect multi-line RAW/MASKED tables in both common setup and server start logs.

## Contrasting installs (toggle these mods deliberately)

Goal: `/populi coexistence` booleans flip **without** rewriting Populi. Start **Populi-only**, capture log, then add one mod at a time.

| Mod family | Typical `KnownForeignModIds` probe | Purpose |
|-------------|----------------------------------|---------|
| [Minecraft Comes Alive Reborn](https://www.curseforge.com/minecraft/mc-mods/minecraft-comes-alive-reborn) | `mca` | Verify MCA line lights up — later decide narrow-mode behaviour. |
| [MineColonies](https://www.curseforge.com/minecraft/mc-mods/minecolonies) | `minecolonies` | Big settlement authority collisions — practise using **compatOverrides** if auto-detect mismatches packs. |
| [Easy Villagers](https://www.curseforge.com/minecraft/mc-mods/easy-villagers) | `easy_villagers` | Confirms detector spots automation stacks that change villager metaphysics. |
| [Guard Villagers](https://www.curseforge.com/minecraft/mc-mods/guard-villagers) | verify jar (`guardvillagers` etc.) | Military AI overlap experiments. |
| [VillagersPlus](https://www.curseforge.com/minecraft/mc-mods/villagersplus-forge) | verify | Profession surface expansion synergy. |
| [More Villagers](https://www.curseforge.com/minecraft/mc-mods/more-villagers-re-employed) clan | verify | Same as above — exercise **addons** pathway. |
| [Villager Names](https://www.curseforge.com/minecraft/mc-mods/villager-names) (+ Collective) | `villagernames` | Optional naming compat later — prove probe toggles **true**. |

Whenever a row reads **wrong**, open the offending jar → `META-INF/mods.toml` → note the real **`modId`** and patch [`KnownForeignModIds`](../1.20.1/src/main/java/com/androiddoctorr/populi/compat/KnownForeignModIds.java) + [`compatibility.md`](./compatibility.md).

---

## Exercising `compatOverrides`

1. Install e.g. **MineColonies** → confirm `minecolonies=true` in logs/command.
2. Set **`compatOverrides.assumeMinecoloniesAbsent=true`** in `world/serverconfig/populi-server.toml` *(or recreate world after edits)* → restart.
3. Expect **effective** line still shows **`minecolonies=false`** even though classpath true; **`compatOverrides active:`** mentions `minecolonies`.

---

## Phase B scaffold smoke (`SavedData` + commands)

1. Enable **`masterEnabled`** (default ON) **and** **`subsystems.settlementBookkeeping=true`** in **`world/serverconfig/populi-server.toml`** (restart).
2. **`latest.log`** should show **`Settlement SavedData ready (populi_settlements_v0) settlements=0`** (or higher after clustering exists).
3. In-game (op / perm **2**): **`/populi bookkeeping`** — confirms flags, **masked** coexistence compact line, POI survey + MineColonies **claim-deferral** knob, exclusion / extra POI counts, and row counts.
4. Optional discovery smoke: verify **`settlementDiscoveryIntervalTicks > 0`** (default) → **`/populi bookkeeping`** row counts should move when villagers load; **`settlementDiscoveryIntervalTicks=0`** freezes scanner-driven updates while bookkeeping stays on disk.
5. **POI-lite:** **`settlementPoiSurveyEnabled=true`** recomputes **bed/job-site** ints from Mojang slabs (**vanilla** job POI types plus anything listed in **`settlementPoiSurveyExtraWorkstationPois`** — registry ids such as **`mymod:bench`**). **`settlementPoiSurveyMaxPoiTouchesPerDiscovery`** clamps worst-case churn. The **same** pass also builds a **no-padding** POI bbox for **`settlementEnvelope`** and **unions** it with the padded villager-feet hull (if the survey does not run or exhausts budget first, the envelope stays villager-only).
6. **Exclusion rectangles:** **`settlementDiscoveryExclusionZones`** accepts string list entries **`minX,minZ,maxX,maxZ`** — villagers standing inside skip clustering (**`SettlementId`** cleared on sync until they leave).
7. **MineColonies:** with **`minecolonies=true`** on the masked line and **`settlementDiscoverySkipWhenMinecoloniesPresent=true`** (default), villagers **inside** colony borders are omitted from clustering (SavedData/sync still advances for everyone else each tick interval). **`compatOverrides.assumeMinecoloniesAbsent`** pretends MineColonies absent for logs/commands — it also disables this deferral. Set **`settlementDiscoverySkipWhenMinecoloniesPresent=false`** only if Populi **must** track colonists (**double authority** risk).
8. **`settlementEnvelope`:** **`/populi bookkeeping`** prints **`settlementEnvelopePadding*`** values; clustered villagers imply each **`SettlementRecord`** persists **`Envelope{Min,Max}`**. With POI survey on, extents **grow** toward beds/worksites actually counted (**legacy** rows load **`hasEnvelope()==false`** until rediscovered/persisted).
9. Optional: set **`settlementCadenceHeartbeatTicks`** to e.g. **`600`** → watch for INFO heartbeat lines; set back to **`0`** when done.
10. **`settlementDiscoveryLogSettlementRows`** (default **false**): set **true** in **`populi-server.toml`** to emit one **`[Populi] settlement snapshot …`** INFO line per settlement row every discovery (shows **era**, centroid, counts, envelope corners, district-slot count) — disable after validation.

- Vanilla **`/reload`** only retriggers datapack loaders — it **does not** substitute for restarting when you tweak **`world/serverconfig/populi-server.toml`**. Prefer **restart the integrated server** (quit world / reopen) **or reconnect** dedicated clients until you confirm Forge is hot-reloading that spec on your branch.
- Populi attaches **`SettlementRecord`** bookkeeping to **`populi_settlements_v0` SavedData** on the overworld; it persists with **`/save-all` / autosave** alongside the dimension folder. Breaking the world cleanly is the correctness oracle — do not assume `/reload` re-runs clustering.

---

Append findings to [`compatibility.md`](./compatibility.md) grid when you settle on stable Forge/Minecraft lines.
