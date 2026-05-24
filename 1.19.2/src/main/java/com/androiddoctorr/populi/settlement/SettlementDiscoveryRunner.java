package com.androiddoctorr.populi.settlement;

import com.androiddoctorr.populi.PopuliCommonConfig;
import com.androiddoctorr.populi.PopuliServerConfig;
import com.androiddoctorr.populi.api.event.SettlementPopulationChangedEvent;
import com.androiddoctorr.populi.api.event.SettlementSnapshotsRefreshedEvent;
import com.androiddoctorr.populi.capability.PopuliCapabilities;
import com.androiddoctorr.populi.compat.ModEnvironmentSnapshot;
import com.androiddoctorr.populi.compat.SettlementMinecoloniesClaimProbe;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Phase B — union-find clustering of {@linkplain ServerLevel#overworld() overworld}-loaded villagers into settlement rows.
 */
public final class SettlementDiscoveryRunner {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final double WORLD_XY = 3.0e7;

    /** Throttle WARN when clustering is skipped due to villager overload. */
    private static long lastOverloadWarningGameTime;

    private SettlementDiscoveryRunner() {
    }

    public static void run(MinecraftServer server) {
        if (!PopuliSettlementSupport.bookkeepingActive()) {
            return;
        }

        ServerLevel overworld = server.overworld();

        boolean deferMineColoniesClaims =
                PopuliServerConfig.settlementDiscoverySkipWhenMinecoloniesPresent
                        && ModEnvironmentSnapshot.maskedForServer().minecolonies();
        Predicate<BlockPos> standsInMineColoniesClaim =
                SettlementMinecoloniesClaimProbe.deferral(overworld, deferMineColoniesClaims);

        List<Villager> allLoaded = collectOverworldVillagers(overworld);

        PopuliSettlementData data = PopuliSettlementSupport.getOrCreate(server);
        Map<UUID, SettlementRecord> previousById = new LinkedHashMap<>(data.settlementById());

        List<Villager> clusterEligible = new ArrayList<>();
        int minecoloniesClaimDeferrals = 0;
        for (Villager v : allLoaded) {
            BlockPos p = v.blockPosition();
            if (SettlementDiscoveryExclusions.excludes(
                    p, PopuliServerConfig.settlementDiscoveryExclusionZonesParsed)) {
                continue;
            }
            if (standsInMineColoniesClaim.test(p)) {
                minecoloniesClaimDeferrals++;
                continue;
            }
            clusterEligible.add(v);
        }

        if (clusterEligible.isEmpty()) {
            syncVillagerSettlementPointers(allLoaded, List.of());
            if (PopuliCommonConfig.verboseLogging) {
                LOGGER.info(
                        "[Populi] Settlement discovery gt={}: clusterEligible=0 (all excluded rectangles and/or MineColonies claims)"
                                + " — villager SettlementId pointers cleared; SavedData untouched.",
                        overworld.getGameTime());
            }
            return;
        }

        if (clusterEligible.size() > PopuliServerConfig.settlementClusteringMaxVillagers) {
            long gt = overworld.getGameTime();
            if (gt - lastOverloadWarningGameTime > 72000L || lastOverloadWarningGameTime == 0L) {
                lastOverloadWarningGameTime = gt;
                LOGGER.warn(
                        "[Populi] Skipping settlement clustering: {} eligible villagers exceeds cap {}.",
                        clusterEligible.size(),
                        PopuliServerConfig.settlementClusteringMaxVillagers);
            }
            return;
        }

        long radiusSq = square((long) PopuliServerConfig.settlementClusterHorizontalRadiusBlocks);

        List<SettlementHorizontalClusterPlanner.VillagerClusterInput> standins = new ArrayList<>(clusterEligible.size());
        Map<UUID, Villager> villagersById = new LinkedHashMap<>();
        for (Villager v : clusterEligible) {
            standins.add(new SettlementHorizontalClusterPlanner.VillagerClusterInput(v.getUUID(), v.blockPosition()));
            villagersById.put(v.getUUID(), v);
        }

        List<List<SettlementHorizontalClusterPlanner.VillagerClusterInput>> planned =
                SettlementHorizontalClusterPlanner.clusterByHorizontalRadiusSq(standins, radiusSq);
        List<List<Villager>> clusters = new ArrayList<>();
        for (List<SettlementHorizontalClusterPlanner.VillagerClusterInput> group : planned) {
            ArrayList<Villager> row = new ArrayList<>(group.size());
            for (SettlementHorizontalClusterPlanner.VillagerClusterInput in : group) {
                Villager v = villagersById.get(in.uuid());
                if (v != null) {
                    row.add(v);
                }
            }
            if (!row.isEmpty()) {
                clusters.add(row);
            }
        }

        int[] poiBudgetRemain =
                new int[] {Math.max(0, PopuliServerConfig.settlementPoiSurveyMaxPoiTouchesPerDiscovery)};
        LinkedHashMap<UUID, SettlementRecord> nextRecords =
                buildRecords(overworld, clusters, previousById, poiBudgetRemain);

        maybeLogSettlementSnapshots(overworld, nextRecords);

        data.replaceAll(nextRecords);
        syncVillagerSettlementPointers(allLoaded, clusters);

        List<SettlementPopulationChangedEvent.Shift> popShifts = computePopulationShifts(previousById, nextRecords);
        if (!popShifts.isEmpty()) {
            MinecraftForge.EVENT_BUS.post(new SettlementPopulationChangedEvent(server, popShifts));
        }
        MinecraftForge.EVENT_BUS.post(new SettlementSnapshotsRefreshedEvent(server, new LinkedHashMap<>(data.settlementById())));

        if (PopuliCommonConfig.verboseLogging) {
            LOGGER.info(
                    "[Populi] Settlement discovery gt={}: settlements={} villagersScanned={} clusterEligible={} mineColoniesClaimDeferrals={}",
                    overworld.getGameTime(),
                    nextRecords.size(),
                    allLoaded.size(),
                    clusterEligible.size(),
                    deferMineColoniesClaims ? minecoloniesClaimDeferrals : 0);
        }
    }

    /**
     * Diffs persisted population estimates (cluster size heuristic) immediately before vs after one discovery cycle.
     */
    static List<SettlementPopulationChangedEvent.Shift> computePopulationShifts(
            Map<UUID, SettlementRecord> before, Map<UUID, SettlementRecord> after) {
        List<SettlementPopulationChangedEvent.Shift> out = new ArrayList<>();

        for (Map.Entry<UUID, SettlementRecord> e : after.entrySet()) {
            UUID id = e.getKey();
            int nextPop = e.getValue().populationEstimate();
            SettlementRecord prevRow = before.get(id);
            int prevPop = prevRow != null ? prevRow.populationEstimate() : 0;
            if (prevPop != nextPop) {
                out.add(new SettlementPopulationChangedEvent.Shift(id, prevPop, nextPop));
            }
        }
        for (Map.Entry<UUID, SettlementRecord> e : before.entrySet()) {
            UUID id = e.getKey();
            if (!after.containsKey(id)) {
                out.add(new SettlementPopulationChangedEvent.Shift(id, e.getValue().populationEstimate(), 0));
            }
        }
        return out;
    }

    private static LinkedHashMap<UUID, SettlementRecord> buildRecords(
            ServerLevel overworld,
            List<List<Villager>> clusters,
            Map<UUID, SettlementRecord> previousById,
            int[] poiBudgetRemain) {
        LinkedHashMap<UUID, SettlementRecord> out = new LinkedHashMap<>();
        for (List<Villager> cluster : clusters) {
            if (cluster.isEmpty()) {
                continue;
            }
            UUID settlementId =
                    cluster.stream().map(Entity::getUUID).min(UUID::compareTo).orElseThrow();
            BlockPos cen = centroid(cluster);
            int pop = cluster.size();
            SettlementRecord prev = previousById.get(settlementId);
            long raidGt = prev != null ? prev.lastRaidGameTime() : 0L;
            SettlementTier tier = prev != null ? prev.tier() : SettlementTier.UNKNOWN;

            int beds = prev != null ? prev.bedCount() : 0;
            int workstations = prev != null ? prev.workstationCount() : 0;
            SettlementEnvelope villagerHull =
                    SettlementEnvelopeComputer.fromVillagerCluster(
                            cluster,
                            overworld.getMinBuildHeight(),
                            overworld.getMaxBuildHeight(),
                            PopuliServerConfig.settlementEnvelopePaddingHorizontalBlocks,
                            PopuliServerConfig.settlementEnvelopePaddingVerticalBlocks);

            SettlementEnvelope footprint = villagerHull;
            boolean envelopeSurveyedPois = false;
            if (PopuliServerConfig.settlementPoiSurveyEnabled && poiBudgetRemain[0] > 0) {
                SettlementPoiSignals.InfrastructureScan scan =
                        SettlementPoiSignals.scanInfrastructure(
                                overworld,
                                cen,
                                PopuliServerConfig.settlementPoiSurveyHorizontalBlockRadius,
                                poiBudgetRemain);
                beds = scan.beds();
                workstations = scan.workstations();
                SettlementEnvelope poiHull = scan.poiHull();
                envelopeSurveyedPois = poiHull != null;
                footprint =
                        SettlementEnvelopeComputer.union(
                                villagerHull,
                                poiHull,
                                overworld.getMinBuildHeight(),
                                overworld.getMaxBuildHeight());
            }

            SettlementEra era = SettlementEraHeuristic.estimate(pop, beds, workstations);
            List<UUID> districts = prev != null ? prev.districtPartitionIds() : List.of();

            SettlementRecord row =
                    new SettlementRecord(
                            settlementId,
                            cen,
                            pop,
                            beds,
                            workstations,
                            raidGt,
                            tier,
                            era,
                            footprint,
                            envelopeSurveyedPois,
                            districts);
            out.put(settlementId, row);
        }
        return out;
    }

    private static void maybeLogSettlementSnapshots(ServerLevel overworld, Map<UUID, SettlementRecord> nextRecords) {
        if (!PopuliServerConfig.settlementDiscoveryLogSettlementRows) {
            return;
        }
        long gt = overworld.getGameTime();
        for (SettlementRecord row : nextRecords.values()) {
            LOGGER.info(
                    "[Populi] settlement snapshot gt={} idPrefix={} center={} era={} tier={} pop={} beds={} workstations={}"
                            + " envelope={} envSrvPoi={} districtNodes={}",
                    gt,
                    shortId(row.id()),
                    row.hasCenter() ? formatBlockPos(row.center()) : "-",
                    row.era(),
                    row.tier(),
                    row.populationEstimate(),
                    row.bedCount(),
                    row.workstationCount(),
                    formatEnvelopeCorners(row.envelope()),
                    row.envelopeIncludesSurveyedPois(),
                    row.districtPartitionIds().size());
        }
    }

    private static String shortId(UUID id) {
        String s = id.toString();
        return s.substring(0, Math.min(8, s.length()));
    }

    private static String formatBlockPos(BlockPos p) {
        return p.getX() + " " + p.getY() + " " + p.getZ();
    }

    private static String formatEnvelopeCorners(SettlementEnvelope env) {
        if (env == null) {
            return "-";
        }
        return "("
                + env.minInclusive().getX()
                + ","
                + env.minInclusive().getY()
                + ","
                + env.minInclusive().getZ()
                + ")-("
                + env.maxInclusive().getX()
                + ","
                + env.maxInclusive().getY()
                + ","
                + env.maxInclusive().getZ()
                + ")";
    }

    private static BlockPos centroid(List<Villager> cluster) {
        long sx = 0;
        long sy = 0;
        long sz = 0;
        for (Villager v : cluster) {
            BlockPos p = v.blockPosition();
            sx += p.getX();
            sy += p.getY();
            sz += p.getZ();
        }
        int n = cluster.size();
        return new BlockPos(
                (int) Math.floor((double) sx / n),
                (int) Math.floor((double) sy / n),
                (int) Math.floor((double) sz / n));
    }

    /** Applies settlement ids from {@code clusters} to every villager in {@code scanned}; clears when absent. */
    private static void syncVillagerSettlementPointers(List<Villager> scanned, List<List<Villager>> clusters) {
        Map<UUID, UUID> villagerIdToSettlement = new HashMap<>();
        for (List<Villager> cluster : clusters) {
            if (cluster.isEmpty()) {
                continue;
            }
            UUID settlementId =
                    cluster.stream().map(Entity::getUUID).min(UUID::compareTo).orElseThrow();
            for (Villager v : cluster) {
                villagerIdToSettlement.put(v.getUUID(), settlementId);
            }
        }
        for (Villager v : scanned) {
            UUID settlementId = villagerIdToSettlement.get(v.getUUID());
            v.getCapability(PopuliCapabilities.POPULI_VILLAGER).ifPresent(d -> d.setSettlementId(settlementId));
        }
    }

    private static List<Villager> collectOverworldVillagers(ServerLevel overworld) {
        AABB bb = new AABB(
                -WORLD_XY,
                overworld.getMinBuildHeight(),
                -WORLD_XY,
                WORLD_XY,
                overworld.getMaxBuildHeight(),
                WORLD_XY);

        List<Villager> list = overworld.getEntitiesOfClass(Villager.class, bb);
        ArrayList<Villager> survivors = new ArrayList<>(list.size());
        for (Villager v : list) {
            if (v.isAlive() && !v.isRemoved()) {
                survivors.add(v);
            }
        }
        survivors.sort(Comparator.comparing(Entity::getUUID));
        return survivors;
    }

    private static long square(long radius) {
        return radius * radius;
    }
}
