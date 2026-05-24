package com.androiddoctorr.populi.settlement;

import com.androiddoctorr.populi.PopuliServerConfig;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

import java.util.Iterator;
import java.util.Set;

/**
 * Cheap HOME + vanilla profession workstation counts around a settlement centroid using {@link PoiManager}.
 *
 * <p>Each iterated {@link PoiRecord} consumes one slot from {@code poiBudgetRemain[0]}, even when it falls outside the
 * horizontal footprint (budget bounds how many POIs we peel from Mojang&apos;s slab index per discovery pass).
 *
 * <p>When surveying, tracked POIs also contribute corners to {@linkplain SettlementRecord envelope} merging (exact block
 * positions counted as beds/workstations inside the Chebyshev radius).
 */
public final class SettlementPoiSignals {

    private static final Set<ResourceKey<PoiType>> VANILLA_PROFESSION_POI_KEYS = Set.of(
            PoiTypes.ARMORER,
            PoiTypes.BUTCHER,
            PoiTypes.CARTOGRAPHER,
            PoiTypes.CLERIC,
            PoiTypes.FARMER,
            PoiTypes.FISHERMAN,
            PoiTypes.FLETCHER,
            PoiTypes.LEATHERWORKER,
            PoiTypes.LIBRARIAN,
            PoiTypes.MASON,
            PoiTypes.SHEPHERD,
            PoiTypes.TOOLSMITH,
            PoiTypes.WEAPONSMITH);

    private SettlementPoiSignals() {
    }

    /** @param poiBudgetRemain single-element mutable counter shared across settlements in one discovery pass. */
    public static BedsWorkstations countNearby(
            ServerLevel overworld,
            BlockPos center,
            int horizontalBlockRadius,
            int[] poiBudgetRemain) {

        InfrastructureScan scan = scanInfrastructure(overworld, center, horizontalBlockRadius, poiBudgetRemain);
        return new BedsWorkstations(scan.beds(), scan.workstations());
    }

    /**
     * Single POI slab pass for bed/workstation totals plus an optional hull of counted infrastructure block positions (no
     * padding).
     */
    public static InfrastructureScan scanInfrastructure(
            ServerLevel overworld,
            BlockPos center,
            int horizontalBlockRadius,
            int[] poiBudgetRemain) {

        int minH = overworld.getMinBuildHeight();
        int maxEx = overworld.getMaxBuildHeight();

        int beds = 0;
        int workstations = 0;

        if (horizontalBlockRadius <= 0 || poiBudgetRemain[0] <= 0) {
            return new InfrastructureScan(beds, workstations, null);
        }

        PoiManager pm = overworld.getPoiManager();
        int estimatedChunkRadius =
                Math.min(32, Math.max(1, Mth.positiveCeilDiv(horizontalBlockRadius, 16) + 1));

        Iterator<PoiRecord> it =
                pm.getInSquare(
                                SettlementPoiSignals::countsTowardInfrastructure,
                                center,
                                estimatedChunkRadius,
                                PoiManager.Occupancy.ANY)
                        .iterator();

        boolean hasCountedPoi = false;
        int pMinX = 0;
        int pMaxX = 0;
        int pMinY = 0;
        int pMaxY = 0;
        int pMinZ = 0;
        int pMaxZ = 0;

        while (it.hasNext() && poiBudgetRemain[0] > 0) {
            PoiRecord record = it.next();
            poiBudgetRemain[0]--;

            BlockPos pos = record.getPos();
            if (!withinHorizontal(center, pos, horizontalBlockRadius)) {
                continue;
            }

            Holder<PoiType> t = record.getPoiType();

            boolean contributed = false;
            if (t.is(PoiTypes.HOME)) {
                beds++;
                contributed = true;
            } else if (isProfessionSite(t)) {
                workstations++;
                contributed = true;
            }

            if (contributed) {
                int x = pos.getX();
                int y = pos.getY();
                int z = pos.getZ();
                if (!hasCountedPoi) {
                    hasCountedPoi = true;
                    pMinX = pMaxX = x;
                    pMinY = pMaxY = y;
                    pMinZ = pMaxZ = z;
                } else {
                    pMinX = Math.min(pMinX, x);
                    pMaxX = Math.max(pMaxX, x);
                    pMinY = Math.min(pMinY, y);
                    pMaxY = Math.max(pMaxY, y);
                    pMinZ = Math.min(pMinZ, z);
                    pMaxZ = Math.max(pMaxZ, z);
                }
            }
        }

        @Nullable
        SettlementEnvelope poiHull =
                hasCountedPoi
                        ? SettlementEnvelopeComputer.fromBlockExtents(minH, maxEx, pMinX, pMaxX, pMinY, pMaxY, pMinZ, pMaxZ)
                        : null;
        return new InfrastructureScan(beds, workstations, poiHull);
    }

    private static boolean countsTowardInfrastructure(Holder<PoiType> holder) {
        return holder.is(PoiTypes.HOME) || isProfessionSite(holder);
    }

    private static boolean isProfessionSite(Holder<PoiType> holder) {
        for (ResourceKey<PoiType> key : VANILLA_PROFESSION_POI_KEYS) {
            if (holder.is(key)) {
                return true;
            }
        }
        return holder
                .unwrapKey()
                .map(ResourceKey::location)
                .filter(loc -> PopuliServerConfig.settlementPoiSurveyExtraWorkstationPoisParsed.contains(loc))
                .isPresent();
    }

    private static boolean withinHorizontal(BlockPos center, BlockPos pos, int radiusBlocks) {
        long dx = Math.abs((long) center.getX() - pos.getX());
        long dz = Math.abs((long) center.getZ() - pos.getZ());
        return Math.max(dx, dz) <= radiusBlocks;
    }

    /** Written into {@linkplain SettlementRecord}; {@code poiHull} is {@code null} when survey ran but counted no POIs. */
    public record InfrastructureScan(int beds, int workstations, @Nullable SettlementEnvelope poiHull) {}

    /** Written into {@linkplain SettlementRecord}. */
    public record BedsWorkstations(int beds, int workstations) {}
}
