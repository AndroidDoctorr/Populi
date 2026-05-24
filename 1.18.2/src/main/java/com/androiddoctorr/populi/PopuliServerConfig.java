package com.androiddoctorr.populi;

import com.androiddoctorr.populi.settlement.SettlementDiscoveryExclusions;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Dedicated server & integrated server gameplay toggles (authoritative).
 */
@Mod.EventBusSubscriber(modid = Populi.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PopuliServerConfig {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue MASTER_ENABLED = BUILDER
            .comment("Master switch for Populi gameplay systems. When false, later phases stay inert even if compiled in.")
            .define("masterEnabled", true);

    private static final ForgeConfigSpec.BooleanValue SUBSYSTEM_SETTLEMENT_BOOKKEEPING = BUILDER
            .comment("Phase B: village aggregates & settlement stats (stub may register SavedData when enabled).")
            .define("subsystems.settlementBookkeeping", false);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_DISCOVERY_TICKS = BUILDER
            .comment(
                    "Phase B overworld clustering: run union-find settlements every N gametime ticks. 0 disables.",
                    "Example: ~600 (= 30 seconds at 20 tps).")
            .defineInRange("settlementDiscoveryIntervalTicks", 600, 0, 1_440_000);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_CLUSTER_RADIUS = BUILDER
            .comment(
                    "Horizontal Euclidean distance threshold (XZ only) merging loaded villagers into the same settlement row.",
                    "Tune with QA: villagers split when dragged farther apart than this.")
            .defineInRange("settlementClusterHorizontalRadiusBlocks", 48, 8, 512);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_CLUSTERING_MAX_VILL = BUILDER
            .comment(
                    "Safety cap — if overworld detects more surviving vanilla Villager entities loaded than this, discovery skips once (WARN throttled).",
                    "Precludes O(n²) explosion on mob-farm extremes.")
            .defineInRange("settlementClusteringMaxVillagers", 384, 16, 4096);

    private static final ForgeConfigSpec.BooleanValue SETTLEMENT_DISCOVERY_SKIP_MINECOLONIES = BUILDER
            .comment(
                    "Phase B coexistence — when TRUE (default) and MineColonies is detected (ModList respecting compatOverrides),",
                    "loaded overworld villagers standing inside MineColonies colony borders are excluded from clustering (SettlementId cleared on sync).",
                    "Villagers and vanilla clusters OUTSIDE those claims remain discovered; discovery still runs.",
                    "Set FALSE only if Populi must track colonists deliberately (risk of double settlement authority close to colonies).")
            .define("settlementDiscoverySkipWhenMinecoloniesPresent", true);

    private static final ForgeConfigSpec.BooleanValue SETTLEMENT_POI_SURVEY_ENABLED = BUILDER
            .comment(
                    "If TRUE: each discovery pass recomputes bed + vanilla-profession workstation counts near each cluster centroid.",
                    "If FALSE: preserves prior stub behaviour (reuse last persisted workstation/bed ints until changed manually).")
            .define("settlementPoiSurveyEnabled", true);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_POI_HORIZ_RADIUS_BLOCKS = BUILDER
            .comment(
                    "Horizontal Chebyshev (XZ) footprint in blocks centered on centroid when querying PoiManager for HOME/job sites.",
                    "Keep modest — large pulls touch more slabs.")
            .defineInRange("settlementPoiSurveyHorizontalBlockRadius", 48, 8, 256);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_POI_MAX_TOUCHES = BUILDER
            .comment(
                    "Hard ceiling on total POI records examined across ALL settlements in ONE discovery iteration.",
                    "Prevents unusually dense POI maps from exploding tick time.")
            .defineInRange("settlementPoiSurveyMaxPoiTouchesPerDiscovery", 4096, 64, 32_768);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_ENVELOPE_PAD_HORIZ = BUILDER
            .comment(
                    "Phase B: horizontal (±XZ) inflate on persisted settlementEnvelope built from clustered villager feet.",
                    "0 keeps the hull tight against entity positions.")
            .defineInRange("settlementEnvelopePaddingHorizontalBlocks", 16, 0, 512);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_ENVELOPE_PAD_VERT = BUILDER
            .comment(
                    "Phase B: vertical (±Y) inflate for settlementEnvelope; still clamped to current dimension height bounds.")
            .defineInRange("settlementEnvelopePaddingVerticalBlocks", 8, 0, 512);

    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> SETTLEMENT_DISCOVERY_EXCLUSION_ZONES = BUILDER
            .comment(
                    "Phase B: overworld XZ rectangles where villagers are excluded from clustering (SavedData unaffected for them until sync clears pointers).",
                    "Each entry: \"minX,minZ,maxX,maxZ\" integers (corners normalized automatically). Empty = none.")
            // Forge 40: list-path + Supplier overload only (single-string overload appears in later Forge).
            .defineListAllowEmpty(Collections.singletonList("settlementDiscoveryExclusionZones"),
                    Collections::emptyList,
                    PopuliServerConfig::isTomlPrimitiveString);

    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> SETTLEMENT_POI_EXTRA_WORKSTATION_IDS = BUILDER
            .comment(
                    "POI-lite: extra POINT_OF_INTEREST_TYPE registry ids counted as villager workstations (modded professions).",
                    "Examples look like \"mymod:tinker_station\". Vanilla jobs already covered internally.")
            .defineListAllowEmpty(Collections.singletonList("settlementPoiSurveyExtraWorkstationPois"),
                    Collections::emptyList,
                    PopuliServerConfig::isTomlPrimitiveString);

    private static final ForgeConfigSpec.IntValue SETTLEMENT_BOOKKEEPING_HEARTBEAT_TICKS = BUILDER
            .comment(
                    "Phase B: if greater than zero, logs an INFO line with settlement SavedData counts every N overworld gametime ticks (20/s).",
                    "0 disables noisy heartbeats. Example: set to ~120–600 briefly while validating packs.")
            .defineInRange("settlementCadenceHeartbeatTicks", 0, 0, 720000);

    private static final ForgeConfigSpec.BooleanValue SETTLEMENT_DISCOVERY_LOG_SETTLEMENT_ROWS = BUILDER
            .comment(
                    "Phase B QA: logs one INFO line per settlement after each discovery pass (subset id prefix, centroid, heuristic era, pops, envelope).",
                    "Very noisy — enable only during pack validation; prefers single-player or staging servers.")
            .define("settlementDiscoveryLogSettlementRows", false);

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
    /** When zero, disables overworld clustering (see {@link #SETTLEMENT_DISCOVERY_TICKS}). */
    public static int settlementDiscoveryIntervalTicks;
    public static int settlementClusterHorizontalRadiusBlocks;
    public static int settlementClusteringMaxVillagers;
    public static boolean settlementDiscoverySkipWhenMinecoloniesPresent;
    public static boolean settlementPoiSurveyEnabled;
    public static int settlementPoiSurveyHorizontalBlockRadius;
    public static int settlementPoiSurveyMaxPoiTouchesPerDiscovery;
    public static int settlementEnvelopePaddingHorizontalBlocks;
    public static int settlementEnvelopePaddingVerticalBlocks;
    public static boolean settlementDiscoveryLogSettlementRows;
    public static List<SettlementDiscoveryExclusions.XzRect> settlementDiscoveryExclusionZonesParsed = List.of();
    public static Set<ResourceLocation> settlementPoiSurveyExtraWorkstationPoisParsed = Set.of();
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
        settlementDiscoveryIntervalTicks = SETTLEMENT_DISCOVERY_TICKS.get();
        settlementClusterHorizontalRadiusBlocks = SETTLEMENT_CLUSTER_RADIUS.get();
        settlementClusteringMaxVillagers = SETTLEMENT_CLUSTERING_MAX_VILL.get();
        settlementDiscoverySkipWhenMinecoloniesPresent = SETTLEMENT_DISCOVERY_SKIP_MINECOLONIES.get();
        settlementPoiSurveyEnabled = SETTLEMENT_POI_SURVEY_ENABLED.get();
        settlementPoiSurveyHorizontalBlockRadius = SETTLEMENT_POI_HORIZ_RADIUS_BLOCKS.get();
        settlementPoiSurveyMaxPoiTouchesPerDiscovery = SETTLEMENT_POI_MAX_TOUCHES.get();
        settlementEnvelopePaddingHorizontalBlocks = SETTLEMENT_ENVELOPE_PAD_HORIZ.get();
        settlementEnvelopePaddingVerticalBlocks = SETTLEMENT_ENVELOPE_PAD_VERT.get();
        settlementDiscoveryLogSettlementRows = SETTLEMENT_DISCOVERY_LOG_SETTLEMENT_ROWS.get();
        settlementDiscoveryExclusionZonesParsed = parseExclusionZones(SETTLEMENT_DISCOVERY_EXCLUSION_ZONES.get());
        settlementPoiSurveyExtraWorkstationPoisParsed = parseExtraWorkstationPois(SETTLEMENT_POI_EXTRA_WORKSTATION_IDS.get());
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

    private static boolean isTomlPrimitiveString(Object o) {
        return o instanceof String;
    }

    private static List<SettlementDiscoveryExclusions.XzRect> parseExclusionZones(List<? extends String> raw) {
        ArrayList<SettlementDiscoveryExclusions.XzRect> out = new ArrayList<>();
        int line = 0;
        for (String s : raw) {
            line++;
            if (s == null || s.isBlank()) {
                continue;
            }
            String[] p = s.split(",");
            if (p.length != 4) {
                LOGGER.warn("[Populi] Invalid settlementDiscoveryExclusionZones entry #{} (need 4 ints): {}", line, s);
                continue;
            }
            try {
                int a = Integer.parseInt(p[0].trim());
                int b = Integer.parseInt(p[1].trim());
                int c = Integer.parseInt(p[2].trim());
                int d = Integer.parseInt(p[3].trim());
                out.add(SettlementDiscoveryExclusions.XzRect.normalizeCorners(a, b, c, d));
            } catch (NumberFormatException ex) {
                LOGGER.warn("[Populi] Non-integer coordinates in settlementDiscoveryExclusionZones entry #{}: {}", line, s);
            }
        }
        return List.copyOf(out);
    }

    private static Set<ResourceLocation> parseExtraWorkstationPois(List<? extends String> raw) {
        LinkedHashSet<ResourceLocation> out = new LinkedHashSet<>();
        int line = 0;
        for (String s : raw) {
            line++;
            if (s == null || s.isBlank()) {
                continue;
            }
            Optional<ResourceLocation> id = tryParseResourceLocation(s.trim());
            if (id.isEmpty()) {
                LOGGER.warn("[Populi] Invalid ResourceLocation in settlementPoiSurveyExtraWorkstationPois entry #{}: {}", line, s);
                continue;
            }
            out.add(id.get());
        }
        return Set.copyOf(out);
    }

    @SuppressWarnings("removal") // Parsed serverconfig strings rely on ctor compatible with Forge 1.18–1.21 lines.
    private static Optional<ResourceLocation> tryParseResourceLocation(String raw) {
        try {
            return Optional.of(new ResourceLocation(raw));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
