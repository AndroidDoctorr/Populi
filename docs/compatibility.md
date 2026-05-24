# Populi — compatibility notes (living doc)

Hands-on procedures + command walkthrough: **[testing-coexistence.md](./testing-coexistence.md)**.

Mods Populi probes for coexistence (**see `KnownForeignModIds` in Java**). Confirm each **`mod_id`** inside the downloadable jar (`META-INF/mods.toml`) before trusting detection in production packs.

## Mod IDs to verify against jars

| Coexistence probe | Canonical `KnownForeignModIds` constant | Notes |
|-------------------|----------------------------------------|--------|
| Minecraft Comes Alive Reborn | `mca` | Confirm on your MCA Reborn file for this MC line. |
| MineColonies | `minecolonies` | Claim-border deferral (Phase B discovery) uses reflective **`IColony#isCoordInColony`** — no Populi compile dep; adjust if MineColonies reshapes its API. |
| Easy Villagers | `easy_villagers` | Verify. |
| Guard Villagers | `guardvillagers` | Verify. |
| VillagersPlus | `villagersplus` | Loader-specific jars may differ. |
| More Villagers (family) | `morevillagers` | Re-employed / Neo branches may use another id. |
| Villager Names (Serilum) | `villagernames` | Often paired with `collective`. |

## Server config overrides

When auto-detect is wrong for a pack, use **`populi-server.toml`** → `compatOverrides.*` to **treat a mod as absent** for snapshot purposes (see `PopuliServerConfig`).

## Test matrix (fill as you go)

| Your MC + Forge | MCA | MineColonies | Populi Phase A jar | Notes |
|-------------------|-----|--------------|---------------------|-------|
| | | | | |
