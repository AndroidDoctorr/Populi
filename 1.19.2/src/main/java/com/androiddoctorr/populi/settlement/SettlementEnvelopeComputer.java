package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.npc.Villager;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Derives Phase B **`settlementEnvelope`** from clustered villager block positions (+ padding) and unions with POI
 * infrastructure corners when available.
 */
public final class SettlementEnvelopeComputer {

    private SettlementEnvelopeComputer() {
    }

    public static SettlementEnvelope fromVillagerCluster(
            List<Villager> cluster, int minBuildHeight, int maxBuildHeightExclusive, int horizontalPad, int verticalPad) {

        Iterator<Villager> it = cluster.iterator();
        if (!it.hasNext()) {
            throw new IllegalArgumentException("cluster");
        }

        Villager first = it.next();
        BlockPos fp = first.blockPosition();
        int minX = fp.getX();
        int maxX = fp.getX();
        int minY = fp.getY();
        int maxY = fp.getY();
        int minZ = fp.getZ();
        int maxZ = fp.getZ();

        while (it.hasNext()) {
            BlockPos p = it.next().blockPosition();
            minX = Math.min(minX, p.getX());
            maxX = Math.max(maxX, p.getX());
            minY = Math.min(minY, p.getY());
            maxY = Math.max(maxY, p.getY());
            minZ = Math.min(minZ, p.getZ());
            maxZ = Math.max(maxZ, p.getZ());
        }

        minX -= horizontalPad;
        maxX += horizontalPad;
        minZ -= horizontalPad;
        maxZ += horizontalPad;
        minY -= verticalPad;
        maxY += verticalPad;

        return fromBlockExtents(minBuildHeight, maxBuildHeightExclusive, minX, maxX, minY, maxY, minZ, maxZ);
    }

    /**
     * Stable pure helper for tests — same clamps as villager clustering path.
     */
    public static SettlementEnvelope fromFootprints(
            Iterable<BlockPos> feet,
            int minBuildHeight,
            int maxBuildHeightExclusive,
            int horizontalPad,
            int verticalPad) {

        Iterator<BlockPos> it = feet.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException("feet");
        }

        BlockPos fp = it.next();
        int minX = fp.getX();
        int maxX = fp.getX();
        int minY = fp.getY();
        int maxY = fp.getY();
        int minZ = fp.getZ();
        int maxZ = fp.getZ();

        while (it.hasNext()) {
            BlockPos p = it.next();
            minX = Math.min(minX, p.getX());
            maxX = Math.max(maxX, p.getX());
            minY = Math.min(minY, p.getY());
            maxY = Math.max(maxY, p.getY());
            minZ = Math.min(minZ, p.getZ());
            maxZ = Math.max(maxZ, p.getZ());
        }

        minX -= horizontalPad;
        maxX += horizontalPad;
        minZ -= horizontalPad;
        maxZ += horizontalPad;
        minY -= verticalPad;
        maxY += verticalPad;

        return fromBlockExtents(minBuildHeight, maxBuildHeightExclusive, minX, maxX, minY, maxY, minZ, maxZ);
    }

    /**
     * Merges two axis-aligned envelopes (typically padded villager hull ∪ exact POI slab corners from the survey).
     * {@code b} may be {@code null} ({@code a} is returned verbatim).
     */
    public static SettlementEnvelope union(
            SettlementEnvelope a, SettlementEnvelope b, int minBuildHeight, int maxBuildHeightExclusive) {
        Objects.requireNonNull(a, "a");
        if (b == null) {
            return a;
        }
        return fromBlockExtents(
                minBuildHeight,
                maxBuildHeightExclusive,
                Math.min(a.minInclusive().getX(), b.minInclusive().getX()),
                Math.max(a.maxInclusive().getX(), b.maxInclusive().getX()),
                Math.min(a.minInclusive().getY(), b.minInclusive().getY()),
                Math.max(a.maxInclusive().getY(), b.maxInclusive().getY()),
                Math.min(a.minInclusive().getZ(), b.minInclusive().getZ()),
                Math.max(a.maxInclusive().getZ(), b.maxInclusive().getZ()));
    }

    /**
     * Clamps arbitrary block extents to dimension height and normalizes inverted horizontal axes (no padding).
     */
    public static SettlementEnvelope fromBlockExtents(
            int minBuildHeight,
            int maxBuildHeightExclusive,
            int minX,
            int maxX,
            int minY,
            int maxY,
            int minZ,
            int maxZ) {

        int topInclusive = Math.max(minBuildHeight, maxBuildHeightExclusive - 1);

        if (minX > maxX) {
            int swap = minX;
            minX = maxX;
            maxX = swap;
        }
        if (minZ > maxZ) {
            int swap = minZ;
            minZ = maxZ;
            maxZ = swap;
        }

        minY = Math.min(topInclusive, Math.max(minBuildHeight, minY));
        maxY = Math.min(topInclusive, Math.max(minBuildHeight, maxY));
        if (minY > maxY) {
            maxY = minY;
        }

        return new SettlementEnvelope(new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ));
    }
}
