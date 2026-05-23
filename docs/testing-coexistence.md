# Coexistence & debug testing checklist

Companion to [`compatibility.md`](./compatibility.md). Use while exercising **Phase A/B** scaffolding before wider modpack merges.

---

## Debug surfaces (already in the mod)

| Mechanism | Config / usage | What you learn |
|-----------|----------------|----------------|
| **`/populi coexistence`** | Permission **2** (creative / op on dedicated) | Raw `ModList` booleans vs **compatOverrides-masked** view + subsystem flags live. |
| **`/populi bookkeeping`** | Permission **2** | **Master** / **settlementBookkeeping** / **cadence** / masked coexistence **compact** line / **settlement row count** (0 until clustering writes rows). |
| **`settlementCadenceHeartbeatTicks`** | `world/serverconfig/populi-server.toml` | If **> 0**, server logs **`Settlement bookkeeping heartbeat … settlements=N`** every N overworld **gametime** ticks. **0** (default) = no periodic line. |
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
3. In-game (op / perm **2**): **`/populi bookkeeping`** — confirms flags, **masked** coexistence compact line, and row count.
4. Optional: set **`settlementCadenceHeartbeatTicks`** to e.g. **`600`** → watch for INFO heartbeat lines; set back to **`0`** when done.

Append findings to [`compatibility.md`](./compatibility.md) grid when you settle on stable Forge/Minecraft lines.
