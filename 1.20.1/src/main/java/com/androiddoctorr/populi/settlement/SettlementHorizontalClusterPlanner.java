package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Pure union-find clustering on horizontal XZ distance (squared threshold) — testable without {@code Villager} entities.
 */
public final class SettlementHorizontalClusterPlanner {

    /** Immutable stand-in for union-find input (positions only). */
    public record VillagerClusterInput(UUID uuid, BlockPos blockPosition) {
    }

    private SettlementHorizontalClusterPlanner() {
    }

    /**
     * Clusters {@code villagers} when horizontal (XZ) squared distance &le; {@code radiusSqBlocks}.
     * Input is copied and sorted by {@link VillagerClusterInput#uuid} for deterministic bucket order.
     */
    public static List<List<VillagerClusterInput>> clusterByHorizontalRadiusSq(
            List<VillagerClusterInput> villagers, long radiusSqBlocks) {
        int n = villagers.size();
        if (n == 0) {
            return List.of();
        }

        ArrayList<VillagerClusterInput> sorted = new ArrayList<>(villagers);
        sorted.sort(Comparator.comparing(VillagerClusterInput::uuid));

        DisjointSet ds = new DisjointSet(n);
        BlockPos[] pos = new BlockPos[n];
        for (int i = 0; i < n; i++) {
            pos[i] = sorted.get(i).blockPosition();
        }

        for (int i = 0; i < n; i++) {
            BlockPos a = pos[i];
            long ax = a.getX();
            long az = a.getZ();
            for (int j = i + 1; j < n; j++) {
                BlockPos b = pos[j];
                long dx = ax - (long) b.getX();
                long dz = az - (long) b.getZ();
                long d2 = dx * dx + dz * dz;
                if (d2 <= radiusSqBlocks) {
                    ds.union(i, j);
                }
            }
        }

        Map<Integer, List<VillagerClusterInput>> bucket = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            int root = ds.find(i);
            bucket.computeIfAbsent(root, unused -> new ArrayList<>()).add(sorted.get(i));
        }
        return new ArrayList<>(bucket.values());
    }

    private static final class DisjointSet {

        private final int[] parent;
        private final int[] rank;

        DisjointSet(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
            }
        }

        int find(int i) {
            if (parent[i] != i) {
                parent[i] = find(parent[i]);
            }
            return parent[i];
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) {
                return;
            }
            if (rank[ra] < rank[rb]) {
                parent[ra] = rb;
            } else if (rank[rb] < rank[ra]) {
                parent[rb] = ra;
            } else {
                parent[rb] = ra;
                rank[ra]++;
            }
        }
    }
}
