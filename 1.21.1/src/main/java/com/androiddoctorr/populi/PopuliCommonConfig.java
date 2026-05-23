package com.androiddoctorr.populi;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Client + common config file (shared across single-player common setup).
 */
@Mod.EventBusSubscriber(modid = Populi.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PopuliCommonConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue DUMP_MOD_ENVIRONMENT_ON_STARTUP = BUILDER
            .comment("Log which coexistence-related mods were detected at startup (verbose).")
            .define("debugDumpModEnvironmentOnStartup", false);

    private static final ForgeConfigSpec.BooleanValue VERBOSE_LOGGING = BUILDER
            .comment("Emit extra Populi diagnostic logs (may be spammy).")
            .define("verboseLogging", false);

    private static final ForgeConfigSpec.BooleanValue LOG_COMPACT_COEXISTENCE_ON_SERVER_START = BUILDER
            .comment(
                    "Logs compact coexistence summaries when the dedicated / integrated server starts (raw ModList vs compatOverrides-masked).",
                    "Useful while validating packs; disable for quieter production servers.")
            .define("logCompactCoexistenceOnServerStart", true);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static boolean dumpModEnvironmentOnStartup;
    public static boolean verboseLogging;
    /** Two-line coexistence summary at server boot (classpath vs masked). */
    public static boolean logCompactCoexistenceOnServerStart;

    private PopuliCommonConfig() {
    }

    @SubscribeEvent
    static void onModConfigLoading(final ModConfigEvent event) {
        ModConfig cfg = event.getConfig();
        if (!cfg.getModId().equals(Populi.MODID) || cfg.getSpec() != SPEC) {
            return;
        }

        dumpModEnvironmentOnStartup = DUMP_MOD_ENVIRONMENT_ON_STARTUP.get();
        verboseLogging = VERBOSE_LOGGING.get();
        logCompactCoexistenceOnServerStart = LOG_COMPACT_COEXISTENCE_ON_SERVER_START.get();
    }
}
