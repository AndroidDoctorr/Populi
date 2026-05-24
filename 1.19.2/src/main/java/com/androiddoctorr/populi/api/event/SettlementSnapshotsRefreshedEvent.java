package com.androiddoctorr.populi.api.event;

import com.androiddoctorr.populi.settlement.SettlementRecord;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.eventbus.api.Event;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Fired on the Forge <strong>game</strong> bus after overworld clustering refreshes persisted settlement snapshots.
 *
 * <p>The map is immutable; treat it as a read-only aggregate for the tick it was fired.
 *
 * <p>For per-settlement population deltas, subscribe to {@link SettlementPopulationChangedEvent} (runs immediately before
 * this event whenever there was a population change).
 */
public final class SettlementSnapshotsRefreshedEvent extends Event {

    private final MinecraftServer server;
    private final Map<UUID, SettlementRecord> records;

    public SettlementSnapshotsRefreshedEvent(MinecraftServer server, Map<UUID, SettlementRecord> records) {
        this.server = server;
        this.records = Collections.unmodifiableMap(new LinkedHashMap<>(records));
    }

    public MinecraftServer getServer() {
        return server;
    }

    /** Current settlement ids → aggregates after this discovery cycle. */
    public Map<UUID, SettlementRecord> getRecordsAfter() {
        return records;
    }
}
