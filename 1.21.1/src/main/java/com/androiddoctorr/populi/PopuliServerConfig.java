package com.androiddoctorr.populi;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Dedicated server & integrated server gameplay toggles (authoritative).
 */
@Mod.EventBusSubscriber(modid = Populi.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PopuliServerConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue MASTER_ENABLED = BUILDER
            .comment("Master switch for Populi gameplay systems. When false, later phases stay inert even if compiled in.")
            .define("masterEnabled", true);

    private static final ForgeConfigSpec.BooleanValue SUBSYSTEM_SETTLEMENT_BOOKKEEPING = BUILDER
            .comment("Phase B: village aggregates & settlement stats (stub may register SavedData when enabled).")
            .define("subsystems.settlementBookkeeping", false);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_BOOKKEEPING_HEARTBEAT_TICKS = BUILDER
            .comment(
                    "Phase B: if greater than zero, logs an INFO line with settlement SavedData counts every N overworld gametime ticks (20/s).",
                    "0 disables noisy heartbeats. Example: set to ~120–600 briefly while validating packs.")
            .defineInRange("settlementCadenceHeartbeatTicks", 0, 0, 720000);

    private static final ForgeConfigSpec.BooleanValue SUBSYSTEM_TRAITS = BUILDER
            .comment("Phase C: personality / traits (future).")
            .define("subsystems.traits", false);

    private static final ForgeConfigSpec.BooleanValue SUBSYSTEM_AWARENESS = BUILDER
            .comment("Phase D: awareness sensors (future).")
            .define("subsystems.awareness", false);

    private static final ForgeConfigSpec.BooleanValue SUBSYSTEM_PLANNER = BUILDER
            .comment("Phase E: planner / abilities (future).")
            .define("subsystems.planner", false);

    private static final ForgeConfigSpec.BooleanValue SUBSYSTEM_PROFESSIONS = BUILDER
            .comment("Phase F: conditional professions (future).")
            .define("subsystems.professions", false);

    private static final ForgeConfigSpec.BooleanValue SUBSYSTEM_BUILDER = BUILDER
            .comment("Phase G: villager construction (future).")
            .define("subsystems.builder", false);

    private static final ForgeConfigSpec.BooleanValue SUBSYSTEM_OPTIONAL_SOCIAL = BUILDER
            .comment("Phase H: optional names / opinions / karma overlays (future).")
            .define("subsystems.optionalSocial", false);

    private static final ForgeConfigSpec.BooleanValue COMPAT_ASSUME_ABSENT_MCA = BUILDER
            .comment("Coexistence snapshots: treat MCA as absent even if the mod is loaded.")
            .define("compatOverrides.assumeMcaAbsent", false);

    private static final ForgeConfigSpec.BooleanValue COMPAT_ASSUME_ABSENT_MINECOLONIES = BUILDER
            .comment("Coexistence snapshots: treat MineColonies as absent even if loaded.")
            .define("compatOverrides.assumeMinecoloniesAbsent", false);

    private static final ForgeConfigSpec.BooleanValue COMPAT_ASSUME_ABSENT_EASY_VILLAGERS = BUILDER
            .define("compatOverrides.assumeEasyVillagersAbsent", false);

    private static final ForgeConfigSpec.BooleanValue COMPAT_ASSUME_ABSENT_GUARD_VILLAGERS = BUILDER
            .define("compatOverrides.assumeGuardVillagersAbsent", false);

    private static final ForgeConfigSpec.BooleanValue COMPAT_ASSUME_ABSENT_VILLAGERS_PLUS = BUILDER
            .define("compatOverrides.assumeVillagersPlusAbsent", false);

    private static final ForgeConfigSpec.BooleanValue COMPAT_ASSUME_ABSENT_MORE_VILLAGERS = BUILDER
            .define("compatOverrides.assumeMoreVillagersAbsent", false);

    private static final ForgeConfigSpec.BooleanValue COMPAT_ASSUME_ABSENT_VILLAGER_NAMES = BUILDER
            .define("compatOverrides.assumeVillagerNamesAbsent", false);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static boolean masterEnabled;
    public static boolean settlementBookkeeping;
    /** When zero, disables periodic bookkeeping INFO logs (see {@link #SETTLEMENT_BOOKKEEPING_HEARTBEAT_TICKS}). */
    public static int settlementCadenceHeartbeatTicks;
    public static boolean traits;
    public static boolean awareness;
    public static boolean planner;
    public static boolean professions;
    public static boolean builder;
    public static boolean optionalSocial;

    public static boolean compatAssumeMcaAbsent;
    public static boolean compatAssumeMinecoloniesAbsent;
    public static boolean compatAssumeEasyVillagersAbsent;
    public static boolean compatAssumeGuardVillagersAbsent;
    public static boolean compatAssumeVillagersPlusAbsent;
    public static boolean compatAssumeMoreVillagersAbsent;
    public static boolean compatAssumeVillagerNamesAbsent;

    /**
     * Human-readable summary of compat overrides currently forcing probes to pretend mods are absent.
     */
    public static String describeActiveCompatOverrides() {
        StringBuilder sb = new StringBuilder();
        appendIf(sb, compatAssumeMcaAbsent, "mca");
        appendIf(sb, compatAssumeMinecoloniesAbsent, "minecolonies");
        appendIf(sb, compatAssumeEasyVillagersAbsent, "easy_villagers");
        appendIf(sb, compatAssumeGuardVillagersAbsent, "guardvillagers");
        appendIf(sb, compatAssumeVillagersPlusAbsent, "villagersplus");
        appendIf(sb, compatAssumeMoreVillagersAbsent, "morevillagers");
        appendIf(sb, compatAssumeVillagerNamesAbsent, "villagernames");
        return sb.length() == 0 ? "(none)" : sb.toString();
    }

    private static void appendIf(StringBuilder sink, boolean flag, String slug) {
        if (!flag) {
            return;
        }
        if (sink.length() > 0) {
            sink.append(", ");
        }
        sink.append(slug);
    }

    private PopuliServerConfig() {
    }

    @SubscribeEvent
    static void onModConfigLoading(final ModConfigEvent event) {
        ModConfig cfg = event.getConfig();
        if (!cfg.getModId().equals(Populi.MODID) || cfg.getSpec() != SPEC) {
            return;
        }

        masterEnabled = MASTER_ENABLED.get();
        settlementBookkeeping = SUBSYSTEM_SETTLEMENT_BOOKKEEPING.get();
        settlementCadenceHeartbeatTicks = SETTLEMENT_BOOKKEEPING_HEARTBEAT_TICKS.get();
        traits = SUBSYSTEM_TRAITS.get();
        awareness = SUBSYSTEM_AWARENESS.get();
        planner = SUBSYSTEM_PLANNER.get();
        professions = SUBSYSTEM_PROFESSIONS.get();
        builder = SUBSYSTEM_BUILDER.get();
        optionalSocial = SUBSYSTEM_OPTIONAL_SOCIAL.get();

        compatAssumeMcaAbsent = COMPAT_ASSUME_ABSENT_MCA.get();
        compatAssumeMinecoloniesAbsent = COMPAT_ASSUME_ABSENT_MINECOLONIES.get();
        compatAssumeEasyVillagersAbsent = COMPAT_ASSUME_ABSENT_EASY_VILLAGERS.get();
        compatAssumeGuardVillagersAbsent = COMPAT_ASSUME_ABSENT_GUARD_VILLAGERS.get();
        compatAssumeVillagersPlusAbsent = COMPAT_ASSUME_ABSENT_VILLAGERS_PLUS.get();
        compatAssumeMoreVillagersAbsent = COMPAT_ASSUME_ABSENT_MORE_VILLAGERS.get();
        compatAssumeVillagerNamesAbsent = COMPAT_ASSUME_ABSENT_VILLAGER_NAMES.get();
    }
}
