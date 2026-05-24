package com.androiddoctorr.populi.api.event;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.eventbus.api.Event;

import java.util.List;
import java.util.UUID;

/**
 * Fired on the Forge <strong>game</strong> bus after overworld discovery commits a new snapshot, but <strong>only</strong>
 * when at least one settlement’s {@linkplain com.androiddoctorr.populi.settlement.SettlementRecord#populationEstimate()
 * population estimate} changed (including creation with a positive count or removal / empty cluster).
 *
 * <p>{@link #getShifts()} is immutable. For the full table after the pass, listen to
 * {@link SettlementSnapshotsRefreshedEvent} (which always follows this event when the latter fires).
 */
public final class SettlementPopulationChangedEvent extends Event {

    /**
     * @param settlementId settlement row key stable across merges (see clustering).
     * @param populationBefore previous estimate; {@code 0} if the row did not exist.
     * @param populationAfter new estimate; {@code 0} if the settlement row vanished this cycle.
     */
    public record Shift(UUID settlementId, int populationBefore, int populationAfter) {
    }

    private final MinecraftServer server;
    private final List<Shift> shifts;

    public SettlementPopulationChangedEvent(MinecraftServer server, List<Shift> shifts) {
        this.server = server;
        this.shifts = List.copyOf(shifts);
    }

    public MinecraftServer getServer() {
        return server;
    }

    public List<Shift> getShifts() {
        return shifts;
    }
}
