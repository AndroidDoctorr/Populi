package com.androiddoctorr.populi;

import com.androiddoctorr.populi.compat.ModEnvironmentSnapshot;
import com.androiddoctorr.populi.settlement.PopuliSettlementData;
import com.androiddoctorr.populi.settlement.PopuliSettlementSupport;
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
        ModEnvironmentSnapshot masked = ModEnvironmentSnapshot.maskedForServer();
        sb.append(System.lineSeparator()).append("  coexistence (masked compact): ").append(masked.toCompactLine());

        if (!PopuliServerConfig.masterEnabled || !PopuliServerConfig.settlementBookkeeping) {
            sb.append(System.lineSeparator()).append("  settlement rows: (SavedData inactive until master + bookkeeping are true)");
        } else {
            PopuliSettlementData data = PopuliSettlementSupport.getOrCreate(server);
            sb.append(System.lineSeparator()).append("  settlement rows: ").append(data.settlementCount());
            sb.append(System.lineSeparator()).append("  SavedData id: ").append(PopuliSettlementSupport.DATA_NAME);
        }
        sb.append(System.lineSeparator()).append("Tip: enable subsystems in world/serverconfig/populi-server.toml then rejoin / restart.");
        return sb.toString();
    }
}
