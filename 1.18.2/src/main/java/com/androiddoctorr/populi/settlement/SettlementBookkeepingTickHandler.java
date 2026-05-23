package com.androiddoctorr.populi.settlement;

import com.androiddoctorr.populi.Populi;
import com.androiddoctorr.populi.PopuliServerConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

/**
 * Periodic Phase B bookkeeping slot — clustering attaches here later.
 */
@Mod.EventBusSubscriber(modid = Populi.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SettlementBookkeepingTickHandler {

    private static final Logger LOGGER = LogUtils.getLogger();

    private SettlementBookkeepingTickHandler() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }

        int cadence = PopuliServerConfig.settlementCadenceHeartbeatTicks;
        if (cadence <= 0 || !PopuliSettlementSupport.bookkeepingActive()) {
            return;
        }

        long gameTime = server.overworld().getGameTime();
        if (gameTime == 0L || gameTime % cadence != 0L) {
            return;
        }

        PopuliSettlementData data = PopuliSettlementSupport.getOrCreate(server);
        LOGGER.info("[Populi] Settlement bookkeeping heartbeat (cadence {} gt): settlements={}", cadence, data.settlementCount());
    }
}
