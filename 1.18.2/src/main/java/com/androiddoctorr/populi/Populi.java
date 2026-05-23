package com.androiddoctorr.populi;

import com.androiddoctorr.populi.compat.ModEnvironmentSnapshot;
import com.androiddoctorr.populi.settlement.PopuliSettlementSupport;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Populi — Phase A: bootstrap, config, coexistence probe, capability shim (empty data).
 */
@Mod(Populi.MODID)
public final class Populi {

    public static final String MODID = "populi";

    private static final Logger LOGGER = LogUtils.getLogger();

    public Populi() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(this);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, PopuliCommonConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, PopuliServerConfig.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> SafeExecutor.run("populi:phase_a_bootstrap", LOGGER, () -> {
            if (PopuliCommonConfig.dumpModEnvironmentOnStartup) {
                ModEnvironmentSnapshot raw = ModEnvironmentSnapshot.rawFromModList();
                LOGGER.info("[Populi] Mod environment RAW (classpath) compact: {}", raw.toCompactLine());
                LOGGER.info("[Populi] Mod environment RAW lines:\n{}", raw.toMultilineAscii());
            }
        }));
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        MinecraftServer server = event.getServer();
        SafeExecutor.run("populi:server_starting", LOGGER, () -> {
            if (PopuliCommonConfig.logCompactCoexistenceOnServerStart) {
                ModEnvironmentSnapshot rawProbe = ModEnvironmentSnapshot.rawFromModList();
                ModEnvironmentSnapshot maskedProbe = ModEnvironmentSnapshot.maskedForServer();
                LOGGER.info("[Populi] Coexistence (raw classpath): {}", rawProbe.toCompactLine());
                LOGGER.info("[Populi] Coexistence (effective masked): {}", maskedProbe.toCompactLine());
                LOGGER.info("[Populi] compatOverrides active: {}", PopuliServerConfig.describeActiveCompatOverrides());
            }
            if (PopuliCommonConfig.dumpModEnvironmentOnStartup) {
                ModEnvironmentSnapshot raw = ModEnvironmentSnapshot.rawFromModList();
                ModEnvironmentSnapshot masked = ModEnvironmentSnapshot.maskedForServer();
                LOGGER.info("[Populi] Verbose RAW:\n{}", raw.toMultilineAscii());
                LOGGER.info("[Populi] Verbose MASKED:\n{}", masked.toMultilineAscii());
            }

            if (!PopuliServerConfig.masterEnabled) {
                LOGGER.info("[Populi] Master switch is disabled — gameplay subsystems stay dormant.");
                return;
            }

            PopuliSettlementSupport.bootstrap(server);
        });
    }
}
