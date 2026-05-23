package com.androiddoctorr.populi.settlement;

import com.androiddoctorr.populi.Populi;
import com.androiddoctorr.populi.PopuliServerConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.slf4j.Logger;

import javax.annotation.Nullable;

/**
 * Registers and retrieves {@link PopuliSettlementData} when bookkeeping runs.
 */
public final class PopuliSettlementSupport {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** SavedData registry id — stable across revisions; migrate via {@link PopuliSettlementData#DATA_FORMAT_VERSION}. */
    public static final String DATA_NAME = Populi.MODID + "_settlements_v0";

    private PopuliSettlementSupport() {
    }

    public static boolean bookkeepingActive() {
        return PopuliServerConfig.masterEnabled && PopuliServerConfig.settlementBookkeeping;
    }

    /**
     * Returns live overworld SavedData container for settlement rows, registering an empty row set on first touch.
     * Call only while {@link #bookkeepingActive()} is true unless you deliberately want dormant registration (tests).
     */
    public static PopuliSettlementData getOrCreate(MinecraftServer server) {
        DimensionDataStorage storage = server.overworld().getDataStorage();
        return storage.computeIfAbsent(PopuliSettlementData::load, PopuliSettlementData::new, DATA_NAME);
    }

    /** Like {@link #getOrCreate} but honours subsystem flags for read-only callers. */
    @Nullable
    public static PopuliSettlementData getIfReady(MinecraftServer server) {
        if (!PopuliServerConfig.masterEnabled || !PopuliServerConfig.settlementBookkeeping) {
            return null;
        }
        return getOrCreate(server);
    }

    /**
     * Loads/creates persisted settlement table when master + bookkeeping are enabled — log once for smoke tests.
     */
    public static void bootstrap(MinecraftServer server) {
        if (!bookkeepingActive()) {
            return;
        }
        PopuliSettlementData data = getOrCreate(server);
        LOGGER.info("[Populi] Settlement SavedData ready ({}) settlements={}", DATA_NAME, data.settlementCount());
    }
}
