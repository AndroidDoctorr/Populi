# Phase A — Skeleton & coexistence gates

**Roadmap summary:** runnable mod, subsystem toggles, optional-mod detection, defensive execution, and **empty-but-real** registration hooks for attaching data to villagers later.

**Depends on:** nothing.  
**Feeds:** all later phases (especially B persistence and C+ entity state).

## Status (2026-05-15)

Phase A is **functionally in place** for all supported MDK lines: `compileJava` verified for **`1.18.2`**, **`1.19.2`**, **`1.20.1`**, **`1.21.1`** (the latter still needs **JDK 21** + Forge userdev resolution for `runClient`). Remaining Phase A work is **validation** (manual `runClient` / dedicated server smoke, confirm foreign `mod_id`s in [`compatibility.md`](../compatibility.md)) and any polish you want before locking “Phase A signed off.”

Phase B **primer**: empty `PopuliSettlementData` + registration when `subsystems.settlementBookkeeping=true` — see [`phase-b.md`](./phase-b.md) **Progress**.

---

## Objectives (what “done” means)

1. Players can load the game with Populi installed and see **no gameplay changes** from Populi yet (aside from optional debug logging) — **no crashes** from Populi code paths.
2. Operators have config to enable/disable future subsystems (**`populi-common.toml`** + **`populi-server.toml`**).
3. Code answers which coexistence mods are loaded: **raw classpath** (`rawFromModList`) vs **masked** server view (`maskedForServer` + `compatOverrides`).
4. **Capability** attaches empty **`IPopuliVillagerData`** on **`Villager`** entities.
5. Server paths use **`SafeExecutor`** boundaries.

---

## Where logic lives (repository & packages)

Align with your repo layout: **one Gradle project per Minecraft line** under `1.18.2/`, `1.19.2/`, etc. Shared constants (mod id, config keys) can live in:

- `shared/src/main/resources/` for `pack.mcmeta`, `META-INF/mods.toml` fragments, lang keys (if you introduce a tiny shared module later), **or**
- duplicated minimal `PopuliConstants.java` per version until/unless you extract a `populi-common` module.

**Suggested package map (per version project):** rename `com.yourname.populi` however you like; keep layers consistent.

| Layer | Package (suggested) | Responsibility |
|-------|---------------------|----------------|
| Entry | `…populi.Populi` | `@Mod` bootstrap, bus subscribe, version logging |
| Config | `…populi.config.PopuliConfig` | ForgeConfigSpec; baked values; reload notes |
| Coexistence | `…populi.compat.ModEnvironment` | Loaded-mod snapshot; feature flags derived from config + detection |
| Registration | `…populi.setup.ModRegistry` | DeferredRegister placeholders only if needed in A; else empty |
| Attachments | `…populi.api.attach` | Interfaces only: `IPopuliVillagerHooks` stub |
| Implementation | `…populi.attach.PopuliAttachmentRegistrar` | Forge capability / attachment **registration** calls (no payload yet) |
| Safe execution | `…populi.runtime.SafeExecutors` | `runTickPhase(name, Runnable)` with catch+log+metrics hook |

**Rule:** game rules (AI, building) never live in Phase A — only **pipes and guardrails**.

**When copying Java from `1.20.1` into other lines:** treat these as **intentional forks** (do not overwrite blindly):

| File(s) | Reason |
|---------|--------|
| `populi/PopuliCommands.java` | `CommandSourceStack#sendSuccess` differs: **1.19** passes `Component.literal(…)` (no `Supplier`); **1.18** uses `new TextComponent(…)`; **1.20+** uses `() -> Component.literal(…)`. |
| `…/settlement/PopuliSettlementData.java`, `…/settlement/PopuliSettlementSupport.java`, `…/capability/PopuliVillagerCapabilityProvider.java` | **1.21+** uses `HolderLookup.Provider`, `SavedData.Factory`, and provider-aware capability NBT; older lines keep the pre-1.21 signatures. |

---

## Where data lives (Phase A-specific)

| Data | Location | Notes |
|------|----------|--------|
| Subsystem toggles, detection overrides | **Server** config file (Forge dedicated-server + singleplayer host) | Decide: `world/serverconfig/populi-server.toml` vs global `config/populi-common.toml` — see **Decisions** |
| Client-only UI preview toggles (later) | Split client config when you add visuals | Not required in A unless you want placeholders |
| Persisted world data | **None with default configs** | Optional B primer: empty `SavedData` when `subsystems.settlementBookkeeping=true`. |
| Runtime cache | **In-memory only** | e.g. immutable `ModEnvironmentSnapshot` built once at `CommonSetup` |

---

## Boot & tick flow (mental model)

```mermaid
flowchart LR
  subgraph boot [Common setup]
    ModEntry[Mod ctor / FMLCommonSetup]
    ConfigLoad[Load config]
    Detect[Build ModEnvironment snapshot]
    Register[Register attachment types empty]
  end
  subgraph server [Dedicated / integrated server]
    ServerStart[ServerStarting]
    Tick[Server tick low frequency optional]
  end
  ModEntry --> ConfigLoad --> Detect --> Register
  Register --> ServerStart
  ServerStart --> Tick
  Tick -->|"try/catch"| LogOrNoop[Log and continue]
```

Phase A may **skip** ticking entirely; if you add a tick hook now, keep it empty and timed to e.g. every 20s for a heartbeat log gated behind debug config.

---

## Steps to execute (recommended order)

1. **Establish mod identity** — `mods.toml`: mod id (`populi`), display name, authors, Forge version ranges, dependency block (none beyond Forge in A).
2. **Central logging helper** — one place for `POPULI` marker + log level + opt-in verbose flag.
3. **Config scaffolding** — define categories: `master`, subsystems `{ traits, professions, builder, planner, awareness, coexistenceOverrides }`, `debug`.
4. **Mod environment snapshot** — on `FMLCommonSetupEvent` or first server tick (pick one documented place), capture:
   - `ModList.get().isLoaded("some_modid")` for each target coexistence mod.
   - Store **immutable** record (`record`/`data class`/POJO) referenced read-only thereafter until restart (simplest mental model).
5. **Manual override booleans** in config:** e.g. `forceTreatAsMineColoniesAbsent = false` — escape hatch when auto-detect lies.
6. **Attachment registration (empty)** — register the Forge mechanism your target MC version uses for extra entity state on `Villager` without writing NBT payloads yet — **confirm API for 1.18.2 vs 1.21.1**.
7. **Defensive executor** — any future ticking goes through `SafeExecutors`; in A stub with unit-style test harness only if desired.
8. **Documentation strings** — config comments explain coexistence knobs; link to forthcoming `compat` matrix (`docs/compatibility.md` placeholder okay).

---

## Decisions to make (blocking)

| Decision | Options | Recommendation / tradeoff |
|----------|---------|---------------------------|
| Config placement | Common vs dedicated-server-only files | Prefer **split**: client cosmetic later vs **server authoritative** gameplay toggles (`serverconfig`) early so LAN hosts behave consistently |
| When to probe mods | Common setup vs Server start | Common setup suffices if ** classpath-only deps** absent; repeat or extend if dynamic loader mods appear (rare) |
| Mod IDs dictionary | Maintain hardcoded ids vs datapack/registry | Phase A:** hardcoded** map in one source file (`KNOWN_MOD_IDS.md` table mirrored in Java comments) updated when testing |
| Logging policy | Spam vs mute | Default INFO quiet; gate detection dump behind `debug.dumpEnvironmentOnStartup` |
| Multi-version strategy | Duplicate Phase A glue vs shared module | Pragmatic: duplicate tiny bootstrap per folder until friction forces extraction |

Record resolved choices at the bottom of this file (`## Resolved decisions`) with dates.

---

## Mod IDs to verify by hand when implementing

Maintain a canonical list — **curse pages / jars lie sometimes**. Confirm from each mod’s `mods.toml` inside the downloadable jar:

| Friendly name | Mod ID (placeholder — verify!) |
|-----------------|-------------------------------|
| MCA Reborn | *(verify)* |
| MineColonies | `minecolonies` typical |
| Guard Villagers | *(verify)* |
| Easy Villagers | *(verify)* |
| VillagersPlus | *(verify)* |
| More Villagers (family) | *(verify)* |
| Villager Names (Serilum) | often `villagernames` + `collective` dep |

---

## Concrete todos (Phase A)

Use your issue tracker or copy into GitHub Projects.

### Bootstrap

- [x] Forge MDK present per MC line — Java under `com.androiddoctorr.populi` (maintain parity across folders).
- [x] `mods.toml` + Gradle templates + `gradle.properties` (`populi`).
- [x] `Populi` main mod class wires bus + configs + `ServerStarting` hook.

### Config

- [x] **`PopuliServerConfig`** (`serverconfig`): `masterEnabled` default ON; **subsystem** gates default OFF; **`compatOverrides.*`** masks.
- [x] **`PopuliCommonConfig`**: **`debugDumpModEnvironmentOnStartup`**, **`verboseLogging`** (`config/populi-common.toml`).
- [x] **ModConfig handlers** bail unless `event.getConfig().getSpec()` matches — safe reload MIX.

### Detection

- [x] **`ModEnvironmentSnapshot.rawFromModList()`** — classpath probe (logged from common setup when debug toggled).
- [x] **`ModEnvironmentSnapshot.maskedForServer()`** — honours server overrides at `ServerStarting`.
- [ ] Optional semver probing — backlog.

### Registration / API surface

- [x] **Capability shim** attaches empty **`PopuliVillagerData`** to **`Villager`** via **`PopuliVillagerCapabilityProvider`**.

### Safety

- [x] **`SafeExecutor`** with log-once semantics (no mixin layer in Phase A).

### Documentation & validation

- [x] Root [**`README.md`**](../../README.md) + **`docs/compatibility.md`** + **[`docs/testing-coexistence.md`](../testing-coexistence.md)** scaffolding.
- [ ] Manual **client + dedicated** smoke tests on your workstation; jot results in **`docs/compatibility.md`** matrix.
- [ ] **`1.21.1`** `compileJava` after Forge userdev/JDK fixes.

### Deferred polish

- [ ] Route routine logs through a tiny helper that honours **`verboseLogging`** consistently.

---

## Done when (acceptance checklist)

- [ ] Clean client launch (no Populi mixins registered — Phase A expectation).
- [ ] Dedicated server log shows **no Populi crash**; optional env dump when debug flag set.
- [x] `masterEnabled=false` short-circuits startup branch (no settlement bootstrap; future tick work must also respect this).
- [ ] Toggle **`debugDumpModEnvironmentOnStartup`** and confirm raw vs masked logs with/without `compatOverrides`.
- [x] Default install path leaves **no settlement `SavedData`** file (subsystem off). Enabling **`settlementBookkeeping`** creates empty scaffold only — still safe.

---

## Handoff to Phase B

Phase B assumes:

- Reliable **server-side attachment** hooks exist on villager entities (even empty).
- **Config** expresses whether settlement simulation should run near foreign colony systems (prep boolean even if unused).
- **Stable mod id probing** informs later auto-disable behaviors.

---

## Resolved decisions

- **2026-05-15 — Config split:** gameplay + compat overrides → **`PopuliServerConfig`** (`world/serverconfig/populi-server.toml`); diagnostics → **`PopuliCommonConfig`** (`config/populi-common.toml`). Reload guarded via **`event.getConfig().getSpec()`** checks so files don’t clobber each other.
- **2026-05-15 — Coexistence probing:** **`rawFromModList()`** for classpath truth (common-setup log); **`maskedForServer()`** applies **`compatOverrides`** on `ServerStarting`.
- **2026-05-15 — Phase B primer:** empty **`PopuliSettlementData`** registers only when **both** `masterEnabled` **and** `subsystems.settlementBookkeeping` are true — default installs avoid extra `SavedData`.

_(Append more dated bullets as API / packaging decisions land.)_

---

## Implementation notes (repo)

Phase A is wired in each Forge MDK folder (`1.18.2`, `1.19.2`, `1.20.1`, `1.21.1`) under package `com.androiddoctorr.populi`.

| Area | Location |
|------|----------|
| Mod entry | `Populi.java` — no-arg `@Mod` ctor, `ModLoadingContext.get().registerConfig` for common + server specs |
| Config | `PopuliCommonConfig` (`config/populi-common.toml`), `PopuliServerConfig` (`world/serverconfig/populi-server.toml`) |
| Coexistence snapshot | `compat.ModEnvironmentSnapshot` — `rawFromModList()` vs `maskedForServer()`, `toCompactLine()` / `toMultilineAscii()` |
| Capability | `capability.*` — attaches empty `IPopuliVillagerData` to `Villager` |
| Commands | `PopuliCommands` — **`/populi coexistence`** (permission level 2) |
| Safety | `SafeExecutor` |
| Phase B primer | `settlement.PopuliSettlementData` + `PopuliSettlementSupport.bootstrap` (gated) |
| Debug logging | `PopuliCommonConfig.logCompactCoexistenceOnServerStart` (default **true**), `debugDumpModEnvironmentOnStartup` (default false) |

**Compile check:** `1.18.2`, `1.19.2`, `1.20.1` — `gradlew compileJava` OK here. **`1.21.1`** still needs resolvable Forge userdev + **JDK 21** on your machine (see Forge downloads + Gradle cache refresh).