package com.androiddoctorr.populi.compat;

/**
 * Mod ids used for {@link net.minecraftforge.fml.ModList} presence checks.
 * Verify against each mod jar's {@code META-INF/mods.toml} before relying on detection.
 */
public final class KnownForeignModIds {

    /** Minecraft Comes Alive Reborn — verify (often {@code mca}). */
    public static final String MCA = "mca";

    public static final String MINECOLONIES = "minecolonies";

    /** Easy Villagers — verify. */
    public static final String EASY_VILLAGERS = "easy_villagers";

    /** Guard Villagers — verify. */
    public static final String GUARD_VILLAGERS = "guardvillagers";

    /** VillagersPlus — verify (loader-specific jars may differ). */
    public static final String VILLAGERS_PLUS = "villagersplus";

    /** More Villagers family — verify mod id for your target line. */
    public static final String MORE_VILLAGERS = "morevillagers";

    /** Serilum Villager Names — verify. */
    public static final String VILLAGER_NAMES = "villagernames";

    private KnownForeignModIds() {
    }
}
