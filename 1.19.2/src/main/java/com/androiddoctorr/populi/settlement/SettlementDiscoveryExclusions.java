package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;

import java.util.List;

/**
 * Axis-aligned overworld XZ rectangles (inclusive block coordinates) where Populi skips clustering participants.
 */
public final class SettlementDiscoveryExclusions {

    public record XzRect(int minX, int minZ, int maxX, int maxZ) {

        public static XzRect normalizeCorners(int x1, int z1, int x2, int z2) {
            return new XzRect(
                    Math.min(x1, x2),
                    Math.min(z1, z2),
                    Math.max(x1, x2),
                    Math.max(z1, z2));
        }

        public boolean contains(BlockPos pos) {
            int x = pos.getX();
            int z = pos.getZ();
            return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
        }
    }

    private SettlementDiscoveryExclusions() {
    }

    public static boolean excludes(BlockPos pos, List<XzRect> rects) {
        if (rects.isEmpty()) {
            return false;
        }
        for (XzRect r : rects) {
            if (r.contains(pos)) {
                return true;
            }
        }
        return false;
    }
}
