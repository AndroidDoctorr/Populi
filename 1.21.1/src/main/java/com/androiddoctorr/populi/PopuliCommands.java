package com.androiddoctorr.populi;

import com.androiddoctorr.populi.compat.ModEnvironmentSnapshot;
import com.androiddoctorr.populi.settlement.PopuliSettlementData;
import com.androiddoctorr.populi.settlement.PopuliSettlementSupport;
import com.androiddoctorr.populi.settlement.SettlementEra;
import com.androiddoctorr.populi.settlement.SettlementRecord;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Operator-only diagnostics until a proper debug UI exists.
 * <p>1.20+ {@link net.minecraft.commands.CommandSourceStack#sendSuccess} takes a {@link java.util.function.Supplier}.
 * The 1.18 / 1.19 MDKs keep small copies in {@code PopuliCommands} (non-supplier constructors).
 */
@Mod.EventBusSubscriber(modid = Populi.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PopuliCommands {

    /** Vanilla-style permission parity with {@code /give}, {@code /tp}, etc. */
    private static final int GAMEMASTER_PERM = 2;

    private PopuliCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal(Populi.MODID)
                        .requires(source -> source.hasPermission(GAMEMASTER_PERM))
                        .then(Commands.literal("coexistence")
                                .executes(context -> {
                                    ModEnvironmentSnapshot raw = ModEnvironmentSnapshot.rawFromModList();
                                    ModEnvironmentSnapshot masked = ModEnvironmentSnapshot.maskedForServer();
                                    context.getSource().sendSuccess(() -> Component.literal(reportCoexistence(raw, masked)), false);
                                    return 1;
                                }))
                        .then(Commands.literal("bookkeeping")
                                .executes(context -> {
                                    MinecraftServer server = context.getSource().getServer();
                                    context.getSource().sendSuccess(() -> Component.literal(reportBookkeeping(server)), false);
                                    return 1;
                                })));
    }

    private static String reportCoexistence(ModEnvironmentSnapshot raw, ModEnvironmentSnapshot masked) {
        return "[Populi] coexistence:"
                + System.lineSeparator() + "  Raw (ModList / classpath): "
                + raw.toCompactLine()
                + System.lineSeparator() + "  Effective (masked): "
                + masked.toCompactLine()
                + System.lineSeparator() + "  compatOverrides: "
                + PopuliServerConfig.describeActiveCompatOverrides()
                + System.lineSeparator() + "  masterEnabled: "
                + PopuliServerConfig.masterEnabled
                + System.lineSeparator() + "  settlementBookkeeping: "
                + PopuliServerConfig.settlementBookkeeping
                + System.lineSeparator() + "Tip: toggle populi-common / populi-server debug keys or run with / without contrast mods.";
    }

    private static String reportBookkeeping(MinecraftServer server) {
        StringBuilder sb = new StringBuilder();
        sb.append("[Populi] bookkeeping:");
        sb.append(System.lineSeparator()).append("  masterEnabled: ").append(PopuliServerConfig.masterEnabled);
        sb.append(System.lineSeparator()).append("  settlementBookkeeping: ").append(PopuliServerConfig.settlementBookkeeping);
        sb.append(System.lineSeparator()).append("  settlementCadenceHeartbeatTicks: ").append(PopuliServerConfig.settlementCadenceHeartbeatTicks);
        sb.append(System.lineSeparator()).append("  settlementDiscoveryIntervalTicks: ").append(PopuliServerConfig.settlementDiscoveryIntervalTicks);
        sb.append(System.lineSeparator()).append("  clusterRadiusBlocks: ").append(PopuliServerConfig.settlementClusterHorizontalRadiusBlocks);
        sb.append(System.lineSeparator()).append("  clusteringMaxVillagersCap: ").append(PopuliServerConfig.settlementClusteringMaxVillagers);
        sb.append(System.lineSeparator()).append("  settlementDiscoverySkipWhenMinecoloniesPresent: ")
                .append(PopuliServerConfig.settlementDiscoverySkipWhenMinecoloniesPresent);
        sb.append(System.lineSeparator()).append("  settlementPoiSurveyEnabled: ").append(PopuliServerConfig.settlementPoiSurveyEnabled);
        sb.append(System.lineSeparator()).append("  settlementPoiSurveyHorizontalBlockRadius: ")
                .append(PopuliServerConfig.settlementPoiSurveyHorizontalBlockRadius);
        sb.append(System.lineSeparator()).append("  settlementPoiSurveyMaxPoiTouchesPerDiscovery: ")
                .append(PopuliServerConfig.settlementPoiSurveyMaxPoiTouchesPerDiscovery);
        sb.append(System.lineSeparator()).append("  settlementEnvelopePaddingHorizontalBlocks: ")
                .append(PopuliServerConfig.settlementEnvelopePaddingHorizontalBlocks);
        sb.append(System.lineSeparator()).append("  settlementEnvelopePaddingVerticalBlocks: ")
                .append(PopuliServerConfig.settlementEnvelopePaddingVerticalBlocks);
        sb.append(System.lineSeparator())
                .append("  settlementDiscoveryLogSettlementRows: ")
                .append(PopuliServerConfig.settlementDiscoveryLogSettlementRows);
        sb.append(System.lineSeparator()).append("  settlementDiscoveryExclusionZones (parsed rects): ")
                .append(PopuliServerConfig.settlementDiscoveryExclusionZonesParsed.size());
        sb.append(System.lineSeparator()).append("  settlementPoiSurveyExtraWorkstationPois (ids): ")
                .append(PopuliServerConfig.settlementPoiSurveyExtraWorkstationPoisParsed.size());
        ModEnvironmentSnapshot masked = ModEnvironmentSnapshot.maskedForServer();
        sb.append(System.lineSeparator()).append("  coexistence (masked compact): ").append(masked.toCompactLine());

        if (!PopuliServerConfig.masterEnabled || !PopuliServerConfig.settlementBookkeeping) {
            sb.append(System.lineSeparator()).append("  settlement rows: (SavedData inactive until master + bookkeeping are true)");
        } else {
            PopuliSettlementData data = PopuliSettlementSupport.getOrCreate(server);
            int rows = data.settlementCount();
            int withEnvelope = 0;
            int surveyMergedPois = 0;
            for (SettlementRecord rec : data.settlementsView()) {
                if (rec.hasEnvelope()) {
                    withEnvelope++;
                }
                if (rec.envelopeIncludesSurveyedPois()) {
                    surveyMergedPois++;
                }
            }
            sb.append(System.lineSeparator()).append("  settlement rows: ").append(rows);
            sb.append(System.lineSeparator()).append("  envelopes persisted (rows w/ hull): ").append(withEnvelope);
            sb.append(System.lineSeparator())
                    .append("  envelopes w/ POI survey merge flag (EnvSrvPoi): ")
                    .append(surveyMergedPois)
                    .append(" (>=1 HOME/job POI counted in survey footprint last pass)");
            appendSettlementEraDistrictSummary(sb, data);
            sb.append(System.lineSeparator()).append("  SavedData id: ").append(PopuliSettlementSupport.DATA_NAME);
        }
        sb.append(System.lineSeparator()).append("Tip: enable subsystems in world/serverconfig/populi-server.toml then rejoin / restart.");
        return sb.toString();
    }

    private static void appendSettlementEraDistrictSummary(StringBuilder sb, PopuliSettlementData data) {
        int[] eraTally = new int[SettlementEra.values().length];
        int districtSlots = 0;
        for (SettlementRecord rec : data.settlementsView()) {
            eraTally[rec.era().ordinal()]++;
            districtSlots += rec.districtPartitionIds().size();
        }
        sb.append(System.lineSeparator()).append("  settlementEra heuristic (non-empty): ");
        boolean anyEra = false;
        for (SettlementEra era : SettlementEra.values()) {
            int c = eraTally[era.ordinal()];
            if (c <= 0) {
                continue;
            }
            if (anyEra) {
                sb.append(", ");
            }
            anyEra = true;
            sb.append(era.name()).append('=').append(c);
        }
        if (!anyEra) {
            sb.append("(none)");
        }
        sb.append(System.lineSeparator())
                .append("  districtPartitionIds persisted (total slots across rows): ")
                .append(districtSlots);
    }
}
