package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettlementEnvelopeComputerTest {

    private static final int MIN_Y = -64;
    /** Exclusive max build height (block Y must satisfy y < this value). */
    private static final int WORLD_TOP_EXCLUSIVE = 320;

    @Test
    void paddingExpandsExtents() {
        List<BlockPos> feet = List.of(new BlockPos(0, 70, 0), new BlockPos(2, 71, 3));
        SettlementEnvelope env =
                SettlementEnvelopeComputer.fromFootprints(feet, MIN_Y, WORLD_TOP_EXCLUSIVE, 1, 2);
        assertEquals(new BlockPos(-1, 68, -1), env.minInclusive());
        assertEquals(new BlockPos(3, 73, 4), env.maxInclusive());
        assertTrue(env.contains(new BlockPos(0, 70, 0)));
    }

    @Test
    void verticalClampToWorldRoof() {
        List<BlockPos> feet = List.of(new BlockPos(5, 318, -2));
        SettlementEnvelope env =
                SettlementEnvelopeComputer.fromFootprints(feet, MIN_Y, WORLD_TOP_EXCLUSIVE, 0, 24);
        assertEquals(319, env.maxInclusive().getY());
    }

    @Test
    void unionMergesExtentsWithNullPassthrough() {
        SettlementEnvelope a =
                SettlementEnvelopeComputer.fromFootprints(List.of(new BlockPos(0, 64, 0)), MIN_Y, WORLD_TOP_EXCLUSIVE, 0, 0);
        assertEquals(a, SettlementEnvelopeComputer.union(a, null, MIN_Y, WORLD_TOP_EXCLUSIVE));

        SettlementEnvelope b =
                SettlementEnvelopeComputer.fromBlockExtents(MIN_Y, WORLD_TOP_EXCLUSIVE, 50, 50, 100, 100, -20, -20);
        SettlementEnvelope merged = SettlementEnvelopeComputer.union(a, b, MIN_Y, WORLD_TOP_EXCLUSIVE);
        assertEquals(new BlockPos(0, 64, -20), merged.minInclusive());
        assertEquals(new BlockPos(50, 100, 0), merged.maxInclusive());
    }

    @Test
    void fromBlockExtentsSwapsInvertedAxes() {
        SettlementEnvelope env = SettlementEnvelopeComputer.fromBlockExtents(MIN_Y, WORLD_TOP_EXCLUSIVE, 5, 1, -10, -20, 3, 2);
        // X/Z invert; inverted Y clamps then collapses maxY upward to match minY (−10).
        assertEquals(new BlockPos(1, -10, 2), env.minInclusive());
        assertEquals(new BlockPos(5, -10, 3), env.maxInclusive());
    }

    @Test
    void emptyFeetFails() {
        assertThrows(NoSuchElementException.class, () -> SettlementEnvelopeComputer.fromFootprints(List.of(), MIN_Y, WORLD_TOP_EXCLUSIVE, 1, 1));
    }
}
