package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class SettlementHorizontalClusterPlannerTest {

    private static final UUID U1 = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID U2 = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID U3 = UUID.fromString("00000000-0000-0000-0000-000000000003");

    @Test
    void mergesWhenWithinSquaredRadius() {
        List<SettlementHorizontalClusterPlanner.VillagerClusterInput> in =
                Arrays.asList(
                        new SettlementHorizontalClusterPlanner.VillagerClusterInput(U1, new BlockPos(0, 60, 0)),
                        new SettlementHorizontalClusterPlanner.VillagerClusterInput(U2, new BlockPos(2, 61, 0)));
        List<List<SettlementHorizontalClusterPlanner.VillagerClusterInput>> out =
                SettlementHorizontalClusterPlanner.clusterByHorizontalRadiusSq(in, 4 * 4L);
        assertEquals(1, out.size());
        assertEquals(2, out.get(0).size());
    }

    @Test
    void splitsWhenBeyondSquaredRadius() {
        List<SettlementHorizontalClusterPlanner.VillagerClusterInput> in =
                Arrays.asList(
                        new SettlementHorizontalClusterPlanner.VillagerClusterInput(U1, new BlockPos(0, 60, 0)),
                        new SettlementHorizontalClusterPlanner.VillagerClusterInput(U2, new BlockPos(100, 60, 0)));
        List<List<SettlementHorizontalClusterPlanner.VillagerClusterInput>> out =
                SettlementHorizontalClusterPlanner.clusterByHorizontalRadiusSq(in, 4 * 4L);
        assertEquals(2, out.size());
        assertEquals(1, out.get(0).size());
        assertEquals(1, out.get(1).size());
    }

    @Test
    void mergesChainWhenAdjacentEdgesWithinThreshold() {
        List<SettlementHorizontalClusterPlanner.VillagerClusterInput> in =
                Arrays.asList(
                        new SettlementHorizontalClusterPlanner.VillagerClusterInput(U1, new BlockPos(0, 60, 0)),
                        new SettlementHorizontalClusterPlanner.VillagerClusterInput(U2, new BlockPos(2, 60, 0)),
                        new SettlementHorizontalClusterPlanner.VillagerClusterInput(U3, new BlockPos(4, 60, 0)));
        List<List<SettlementHorizontalClusterPlanner.VillagerClusterInput>> out =
                SettlementHorizontalClusterPlanner.clusterByHorizontalRadiusSq(in, 2 * 2L);
        assertEquals(1, out.size());
        assertEquals(3, out.get(0).size());
    }
}
