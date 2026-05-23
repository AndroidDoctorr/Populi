package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;

import java.util.Objects;
import java.util.UUID;

/**
 * Aggregated settlement snapshot ({@link PopuliSettlementData} value type).
 */
public final class SettlementRecord {

    private static final String TAG_ID = "Id";
    private static final String TAG_POP_ESTIMATE = "PopEst";
    private static final String TAG_BEDS = "Beds";
    private static final String TAG_WORK = "Work";
    private static final String TAG_LAST_RAID_TICK = "LastRaidGT";
    private static final String TAG_TIER = "Tier";
    private static final String TAG_CENTER = "Center";

    private final UUID id;
    /** {@link BlockPos#ZERO} means “unset” until discovery paints it ({@link #hasCenter()}). */
    private final BlockPos center;
    private final int populationEstimate;
    private final int bedCount;
    private final int workstationCount;
    private final long lastRaidGameTime;
    private final SettlementTier tier;

    public SettlementRecord(
            UUID id,
            BlockPos center,
            int populationEstimate,
            int bedCount,
            int workstationCount,
            long lastRaidGameTime,
            SettlementTier tier) {
        this.id = Objects.requireNonNull(id, "id");
        this.center = center == null ? BlockPos.ZERO : center;
        this.populationEstimate = Math.max(0, populationEstimate);
        this.bedCount = Math.max(0, bedCount);
        this.workstationCount = Math.max(0, workstationCount);
        this.lastRaidGameTime = lastRaidGameTime;
        this.tier = tier != null ? tier : SettlementTier.UNKNOWN;
    }

    public static SettlementRecord stub(UUID id) {
        return new SettlementRecord(id, null, 0, 0, 0, 0L, SettlementTier.UNKNOWN);
    }

    public UUID id() {
        return id;
    }

    public BlockPos center() {
        return center;
    }

    public boolean hasCenter() {
        return !Vec3i.ZERO.equals(center);
    }

    public int populationEstimate() {
        return populationEstimate;
    }

    public int bedCount() {
        return bedCount;
    }

    public int workstationCount() {
        return workstationCount;
    }

    public long lastRaidGameTime() {
        return lastRaidGameTime;
    }

    public SettlementTier tier() {
        return tier;
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID(TAG_ID, id);
        tag.putInt(TAG_POP_ESTIMATE, populationEstimate);
        tag.putInt(TAG_BEDS, bedCount);
        tag.putInt(TAG_WORK, workstationCount);
        tag.putLong(TAG_LAST_RAID_TICK, lastRaidGameTime);
        tag.putInt(TAG_TIER, tier.ordinal());
        if (hasCenter()) {
            tag.put(TAG_CENTER, NbtUtils.writeBlockPos(center));
        }
        return tag;
    }

    public static SettlementRecord read(CompoundTag tag, HolderLookup.Provider registries) {
        UUID id = tag.getUUID(TAG_ID);
        BlockPos center = BlockPos.ZERO;
        if (tag.contains(TAG_CENTER, Tag.TAG_COMPOUND)) {
            center = NbtUtils.readBlockPos(tag, TAG_CENTER).orElse(BlockPos.ZERO);
        }
        int pop = tag.getInt(TAG_POP_ESTIMATE);
        int beds = tag.getInt(TAG_BEDS);
        int work = tag.getInt(TAG_WORK);
        long raidGt = tag.getLong(TAG_LAST_RAID_TICK);
        int tierOrd = tag.getInt(TAG_TIER);
        SettlementTier tier = tierOrd >= 0 && tierOrd < SettlementTier.values().length
                ? SettlementTier.values()[tierOrd]
                : SettlementTier.UNKNOWN;
        return new SettlementRecord(id, center, pop, beds, work, raidGt, tier);
    }
}
