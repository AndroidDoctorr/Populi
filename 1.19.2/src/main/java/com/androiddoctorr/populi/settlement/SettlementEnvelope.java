package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;

/**
 * Axis-aligned settlement footprint ({@linkplain SettlementRecord} field). Corners are <strong>block-inclusive</strong>
 * on each axis until we need sub-block precision elsewhere.
 *
 * @param minInclusive Minimum corner inside the bounding box (each coordinate ≤ matching max coordinate).
 * @param maxInclusive Maximum corner inside the bounding box.
 */
public record SettlementEnvelope(BlockPos minInclusive, BlockPos maxInclusive) {

    private static final String TAG_MIN = "Min";
    private static final String TAG_MAX = "Max";

    public boolean contains(BlockPos pos) {
        return pos.getX() >= minInclusive.getX()
                && pos.getX() <= maxInclusive.getX()
                && pos.getY() >= minInclusive.getY()
                && pos.getY() <= maxInclusive.getY()
                && pos.getZ() >= minInclusive.getZ()
                && pos.getZ() <= maxInclusive.getZ();
    }

    public CompoundTag writeNbt() {
        CompoundTag tag = new CompoundTag();
        tag.put(TAG_MIN, NbtUtils.writeBlockPos(minInclusive));
        tag.put(TAG_MAX, NbtUtils.writeBlockPos(maxInclusive));
        return tag;
    }

    /**
     * @return Parsed envelope or {@code null} when corners are absent (corrupted/partial disks).
     */
    public static SettlementEnvelope readEnvelopeTag(CompoundTag env) {
        if (env == null) {
            return null;
        }
        if (!env.contains(TAG_MIN, Tag.TAG_COMPOUND) || !env.contains(TAG_MAX, Tag.TAG_COMPOUND)) {
            return null;
        }
        BlockPos mn = NbtUtils.readBlockPos(env.getCompound(TAG_MIN));
        BlockPos mx = NbtUtils.readBlockPos(env.getCompound(TAG_MAX));
        return new SettlementEnvelope(mn, mx);
    }
}
