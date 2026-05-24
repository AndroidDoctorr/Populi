package com.androiddoctorr.populi.settlement;

import com.androiddoctorr.populi.PopuliServerConfig;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Iterator;
import java.util.Set;

/**
 * 1.18.2 variant — Forge {@linkplain ForgeRegistries#POI_TYPES} + raw {@linkplain PoiType} (pre-Holder refactor).
 *
 * @see SettlementDiscoveryRunner counts bed / workstation fields on {@linkplain SettlementRecord}.
 */
public final class SettlementPoiSignals {

    private static final ResourceLocation HOME = rl("home");

    private static final Set<ResourceLocation> JOB_POI_IDS = Set.of(
            rl("armorer"),
            rl("butcher"),
            rl("cartographer"),
            rl("cleric"),
            rl("farmer"),
            rl("fisherman"),
            rl("fletcher"),
            rl("leatherworker"),
            rl("librarian"),
            rl("mason"),
            rl("shepherd"),
            rl("toolsmith"),
            rl("weaponsmith"));

    private SettlementPoiSignals() {
    }

    private static ResourceLocation rl(String path) {
        return new ResourceLocation(path);
    }

    /** @param poiBudgetRemain decremented once per POI iterated (even outside horizontal footprint). */
    public static BedsWorkstations countNearby(
            ServerLevel overworld,
            BlockPos center,
            int horizontalBlockRadius,
            int[] poiBudgetRemain) {

        InfrastructureScan scan = scanInfrastructure(overworld, center, horizontalBlockRadius, poiBudgetRemain);
        return new BedsWorkstations(scan.beds(), scan.workstations());
    }

    /** Single slab pass — counts plus optional hull around counted HOME / workstation POIs. */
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

        int chunkRadiusGuess = Math.min(32, Math.max(1, Mth.positiveCeilDiv(horizontalBlockRadius, 16) + 1));

        Iterator<PoiRecord> it =
                pm.getInSquare(SettlementPoiSignals::countsTowardInfrastructure, center, chunkRadiusGuess, PoiManager.Occupancy.ANY)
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

            PoiType t = record.getPoiType();
            ResourceLocation id = ForgeRegistries.POI_TYPES.getKey(t);

            boolean contributed = false;
            if (HOME.equals(id)) {
                beds++;
                contributed = true;
            } else if (id != null && isJobPoiId(id)) {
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

    private static boolean isJobPoiId(ResourceLocation id) {
        return JOB_POI_IDS.contains(id)
                || PopuliServerConfig.settlementPoiSurveyExtraWorkstationPoisParsed.contains(id);
    }

    private static boolean countsTowardInfrastructure(PoiType type) {
        ResourceLocation id = ForgeRegistries.POI_TYPES.getKey(type);
        return HOME.equals(id) || id != null && isJobPoiId(id);
    }

    private static boolean withinHorizontal(BlockPos center, BlockPos pos, int radiusBlocks) {
        long dx = Math.abs((long) center.getX() - pos.getX());
        long dz = Math.abs((long) center.getZ() - pos.getZ());
        return Math.max(dx, dz) <= radiusBlocks;
    }

    /** {@code poiHull} is {@code null} when the survey scanned but counted no matching POIs. */
    public record InfrastructureScan(int beds, int workstations, @Nullable SettlementEnvelope poiHull) {}

    public record BedsWorkstations(int beds, int workstations) {}
}
