package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;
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
    private static final String TAG_ENVELOPE = "Envelope";
    private static final String TAG_ENVELOPE_SURVEYED_POIS = "EnvSrvPoi";

    /** Heuristic demographic / tech ladder ordinal — see {@link SettlementEra}. */
    private static final String TAG_ERA = "Era";

    /**
     * Optional district partition anchors (stub — discovery keeps prior list until planners populate; currently always
     * empty).
     */
    private static final String TAG_DISTRICT_NODES = "DistN";

    private static final String TAG_DISTRICT_NODE_UUID = "I";

    private final UUID id;
    /** {@link BlockPos#ZERO} means “unset” until discovery paints it ({@link #hasCenter()}). */
    private final BlockPos center;
    private final int populationEstimate;
    private final int bedCount;
    private final int workstationCount;
    private final long lastRaidGameTime;
    private final SettlementTier tier;
    private final SettlementEra era;
    /**
     * Optional axis-aligned footprint (inclusive corners) — {@code null} until first discovery persists one
     * (missing on legacy saves written before envelopes existed).
     */
    private final SettlementEnvelope envelope;
    private final boolean envelopeIncludesSurveyedPois;
    private final List<UUID> districtPartitionIds;

    public SettlementRecord(
            UUID id,
            BlockPos center,
            int populationEstimate,
            int bedCount,
            int workstationCount,
            long lastRaidGameTime,
            SettlementTier tier,
            SettlementEra era,
            SettlementEnvelope envelope,
            boolean envelopeIncludesSurveyedPois,
            List<UUID> districtPartitionIds) {
        this.id = Objects.requireNonNull(id, "id");
        this.center = center == null ? BlockPos.ZERO : center;
        this.populationEstimate = Math.max(0, populationEstimate);
        this.bedCount = Math.max(0, bedCount);
        this.workstationCount = Math.max(0, workstationCount);
        this.lastRaidGameTime = lastRaidGameTime;
        this.tier = tier != null ? tier : SettlementTier.UNKNOWN;
        this.era = era != null ? era : SettlementEra.UNKNOWN;
        this.envelope = envelope;
        this.envelopeIncludesSurveyedPois = envelopeIncludesSurveyedPois && envelope != null;
        this.districtPartitionIds = List.copyOf(districtPartitionIds != null ? districtPartitionIds : List.of());
    }

    public static SettlementRecord stub(UUID id) {
        return new SettlementRecord(
                id,
                null,
                0,
                0,
                0,
                0L,
                SettlementTier.UNKNOWN,
                SettlementEra.UNKNOWN,
                null,
                false,
                List.of());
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

    /** Heuristic era from last discovery ({@linkplain SettlementEraHeuristic}); datapack eras later. */
    public SettlementEra era() {
        return era;
    }

    /** Nullable — absent on legacy disks or stubs. */
    public SettlementEnvelope envelope() {
        return envelope;
    }

    public boolean hasEnvelope() {
        return envelope != null;
    }

    public boolean envelopeIncludesSurveyedPois() {
        return envelopeIncludesSurveyedPois;
    }

    /**
     * District / neighborhood subgraph hooks for planner partitioning — currently an empty persisted stub.
     */
    public List<UUID> districtPartitionIds() {
        return districtPartitionIds;
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID(TAG_ID, id);
        tag.putInt(TAG_POP_ESTIMATE, populationEstimate);
        tag.putInt(TAG_BEDS, bedCount);
        tag.putInt(TAG_WORK, workstationCount);
        tag.putLong(TAG_LAST_RAID_TICK, lastRaidGameTime);
        tag.putInt(TAG_TIER, tier.ordinal());
        tag.putInt(TAG_ERA, era.ordinal());
        if (hasCenter()) {
            tag.put(TAG_CENTER, NbtUtils.writeBlockPos(center));
        }
        if (envelope != null) {
            tag.put(TAG_ENVELOPE, envelope.writeNbt());
        }
        if (envelopeIncludesSurveyedPois) {
            tag.putBoolean(TAG_ENVELOPE_SURVEYED_POIS, true);
        }
        if (!districtPartitionIds.isEmpty()) {
            ListTag nodes = new ListTag();
            for (UUID partitionId : districtPartitionIds) {
                CompoundTag one = new CompoundTag();
                one.putUUID(TAG_DISTRICT_NODE_UUID, partitionId);
                nodes.add(one);
            }
            tag.put(TAG_DISTRICT_NODES, nodes);
        }
        return tag;
    }

    public static SettlementRecord read(CompoundTag tag) {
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

        SettlementEra era = SettlementEra.UNKNOWN;
        if (tag.contains(TAG_ERA, Tag.TAG_INT)) {
            int eraOrd = tag.getInt(TAG_ERA);
            if (eraOrd >= 0 && eraOrd < SettlementEra.values().length) {
                era = SettlementEra.values()[eraOrd];
            }
        }

        SettlementEnvelope envelope = null;
        if (tag.contains(TAG_ENVELOPE)) {
            envelope = SettlementEnvelope.readEnvelopeTag(tag.getCompound(TAG_ENVELOPE));
        }

        boolean envSurveyPois =
                tag.contains(TAG_ENVELOPE_SURVEYED_POIS, Tag.TAG_BYTE) && tag.getBoolean(TAG_ENVELOPE_SURVEYED_POIS);

        List<UUID> districts = List.of();
        if (tag.contains(TAG_DISTRICT_NODES, Tag.TAG_LIST)) {
            ListTag list = tag.getList(TAG_DISTRICT_NODES, Tag.TAG_COMPOUND);
            ArrayList<UUID> tmp = new ArrayList<>(list.size());
            for (int i = 0; i < list.size(); i++) {
                CompoundTag c = list.getCompound(i);
                if (c.contains(TAG_DISTRICT_NODE_UUID)) {
                    tmp.add(c.getUUID(TAG_DISTRICT_NODE_UUID));
                }
            }
            districts = List.copyOf(tmp);
        }

        return new SettlementRecord(id, center, pop, beds, work, raidGt, tier, era, envelope, envSurveyPois, districts);
    }
}
