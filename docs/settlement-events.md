# Populi settlement events (Forge GAME bus)

Audience: modpack authors and addons listening for **cheap settlement signals** without polling `SavedData`.

All events listed here fire on **`MinecraftForge.EVENT_BUS`** (Forge **GAME** bus) on the **logical server**.

---

## `SettlementSnapshotsRefreshedEvent`

- **When:** After every overworld discovery pass completes (persisted **`PopuliSettlementData`** already updated).
- **Payload:** Immutable **`Map<UUID, SettlementRecord>`** — current aggregates for that cycle (population, lite POI counts, centroid, heuristic **`settlementEra`**, optional **`districtPartitionIds`**, **`settlementEnvelope`** when present, **`envelopeIncludesSurveyedPois`** / **`EnvSrvPoi`** semantics when POI survey counted infrastructure).
- **Use when:** You need beds/workstations/population tiers for **all** rows at once (e.g. HUD or analytics).

See: `com.androiddoctorr.populi.api.event.SettlementSnapshotsRefreshedEvent`.

---

## `SettlementPopulationChangedEvent`

- **When:** Same tick as snapshot refresh, but **only if** at least one settlement’s **`populationEstimate`** changed vs the persisted table **before** that pass (includes **new** rows, **removals**, and **in-place** deltas).
- **Payload:** Immutable list of **`Shift`** records: **`settlementId`**, **`populationBefore`**, **`populationAfter`**.
  - **`populationBefore == 0`** — row did not exist last save.
  - **`populationAfter == 0`** — row dropped this cycle (no cluster for that stable id this pass).

**Ordering:** When both fire, **`SettlementPopulationChangedEvent`** runs **before** **`SettlementSnapshotsRefreshedEvent`**.

**Infrastructure-only tweaks:** Beds / workstation ints can change **without** a **`populationEstimate`** swing — **`SettlementPopulationChangedEvent` will not fire**; listen to **`SettlementSnapshotsRefreshedEvent`** if you care about workstation gaps.

See: `com.androiddoctorr.populi.api.event.SettlementPopulationChangedEvent`.

---

## Example listener (Gradle mod / addon)

```java
package example.addon;

import com.androiddoctorr.populi.api.event.SettlementPopulationChangedEvent;
import com.androiddoctorr.populi.api.event.SettlementSnapshotsRefreshedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "example_addon", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SettlementEventWatchdog {

    @SubscribeEvent
    public static void onPopulation(SettlementPopulationChangedEvent event) {
        for (SettlementPopulationChangedEvent.Shift s : event.getShifts()) {
            // Prefer debug logging — avoid chat spam for players.
        }
    }

    @SubscribeEvent
    public static void onSnapshot(SettlementSnapshotsRefreshedEvent event) {
        int rows = event.getRecordsAfter().size();
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(SettlementEventWatchdog::onPopulation);
        MinecraftForge.EVENT_BUS.addListener(SettlementEventWatchdog::onSnapshot);
    }
}
```

**Note:** Settlement bookkeeping defaults **off** (`subsystems.settlementBookkeeping` in **`world/serverconfig/populi-server.toml`**). Discovery interval **`settlementDiscoveryIntervalTicks`** must be **`> 0`** for periodic passes (**`0`** disables scanner-driven refreshes). When MineColonies is **detected** on the masked coexistence line, **`settlementDiscoverySkipWhenMinecoloniesPresent=true`** (**default**) omits villagers **inside MineColonies colony borders** from Populi clustering (reflective **`IColony#isCoordInColony`**); passes still run so **outside** vanilla-style groups keep updating. **`compatOverrides`** only masks detection — **`assumeMinecoloniesAbsent`** also disables claim deferral so Populi behaves as if MineColonies were unavailable. **`settlementDiscoveryExclusionZones`** adds manual rectangles; **`settlementEnvelopePadding*`** inflates the **villager-feet** part of **`settlementEnvelope`**; when **`settlementPoiSurvey*`** runs, **`settlementEnvelope`** also **includes** extents of surveyed bed/workstation POIs (persisted **`Envelope{Min,Max}`** per row); **`settlementPoiSurveyExtraWorkstationPois`** augments workstation POI ids for POI-lite.

Also see **`docs/phases/phase-b.md`** and **`docs/testing-coexistence.md`**.
