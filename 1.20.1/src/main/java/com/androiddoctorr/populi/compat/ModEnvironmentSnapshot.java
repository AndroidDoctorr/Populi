package com.androiddoctorr.populi.compat;

import com.androiddoctorr.populi.PopuliServerConfig;
import net.minecraftforge.fml.ModList;

/**
 * Immutable snapshot of optional coexistence mods — built per query.
 *
 * <p>Use {@link #rawFromModList()} during early boot (e.g. common setup) before server config may exist.
 * Use {@link #maskedForServer()} on the dedicated / integrated server thread so {@code compatOverrides} apply.
 */
public record ModEnvironmentSnapshot(
        boolean mca,
        boolean minecolonies,
        boolean easyVillagers,
        boolean guardVillagers,
        boolean villagersPlus,
        boolean moreVillagers,
        boolean villagerNames
) {

    public static ModEnvironmentSnapshot rawFromModList() {
        ModList list = ModList.get();
        return new ModEnvironmentSnapshot(
                list.isLoaded(KnownForeignModIds.MCA),
                list.isLoaded(KnownForeignModIds.MINECOLONIES),
                list.isLoaded(KnownForeignModIds.EASY_VILLAGERS),
                list.isLoaded(KnownForeignModIds.GUARD_VILLAGERS),
                list.isLoaded(KnownForeignModIds.VILLAGERS_PLUS),
                list.isLoaded(KnownForeignModIds.MORE_VILLAGERS),
                list.isLoaded(KnownForeignModIds.VILLAGER_NAMES)
        );
    }

    public static ModEnvironmentSnapshot maskedForServer() {
        ModList list = ModList.get();
        return new ModEnvironmentSnapshot(
                masked(list.isLoaded(KnownForeignModIds.MCA), PopuliServerConfig.compatAssumeMcaAbsent),
                masked(list.isLoaded(KnownForeignModIds.MINECOLONIES), PopuliServerConfig.compatAssumeMinecoloniesAbsent),
                masked(list.isLoaded(KnownForeignModIds.EASY_VILLAGERS), PopuliServerConfig.compatAssumeEasyVillagersAbsent),
                masked(list.isLoaded(KnownForeignModIds.GUARD_VILLAGERS), PopuliServerConfig.compatAssumeGuardVillagersAbsent),
                masked(list.isLoaded(KnownForeignModIds.VILLAGERS_PLUS), PopuliServerConfig.compatAssumeVillagersPlusAbsent),
                masked(list.isLoaded(KnownForeignModIds.MORE_VILLAGERS), PopuliServerConfig.compatAssumeMoreVillagersAbsent),
                masked(list.isLoaded(KnownForeignModIds.VILLAGER_NAMES), PopuliServerConfig.compatAssumeVillagerNamesAbsent)
        );
    }

    /** Single-line booleans — good for log files and chat copy/paste. */
    public String toCompactLine() {
        return ("mca=" + mca
                + " minecolonies=" + minecolonies
                + " easy_villagers=" + easyVillagers
                + " guardvillagers=" + guardVillagers
                + " villagersplus=" + villagersPlus
                + " morevillagers=" + moreVillagers
                + " villagernames=" + villagerNames);
    }

    /** Readable pseudo-table for verbose debug logs. */
    public String toMultilineAscii() {
        return line(KnownForeignModIds.MCA, mca)
                + line(KnownForeignModIds.MINECOLONIES, minecolonies)
                + line(KnownForeignModIds.EASY_VILLAGERS, easyVillagers)
                + line(KnownForeignModIds.GUARD_VILLAGERS, guardVillagers)
                + line(KnownForeignModIds.VILLAGERS_PLUS, villagersPlus)
                + line(KnownForeignModIds.MORE_VILLAGERS, moreVillagers)
                + line(KnownForeignModIds.VILLAGER_NAMES, villagerNames);
    }

    private static String line(String modId, boolean loaded) {
        return (loaded ? "[+] " : "[ ] ") + modId + " loaded=" + loaded + System.lineSeparator();
    }

    private static boolean masked(boolean loaded, boolean forceAbsent) {
        return forceAbsent ? false : loaded;
    }
}
