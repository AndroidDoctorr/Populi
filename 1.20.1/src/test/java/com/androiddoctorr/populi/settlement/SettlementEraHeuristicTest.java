package com.androiddoctorr.populi.settlement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SettlementEraHeuristicTest {

    @Test
    void zeroPopulationAlwaysUnknown() {
        assertEquals(SettlementEra.UNKNOWN, SettlementEraHeuristic.estimate(0, 99, 99));
    }

    @Test
    void scoreThresholdsRoughlySeparateBuckets() {
        assertEquals(SettlementEra.PREHISTORIC, SettlementEraHeuristic.estimate(2, 0, 1));
        assertEquals(SettlementEra.ANCIENT, SettlementEraHeuristic.estimate(4, 4, 1));
        assertEquals(SettlementEra.IRON_AGE, SettlementEraHeuristic.estimate(10, 2, 1));
        assertEquals(SettlementEra.MODERN, SettlementEraHeuristic.estimate(14, 0, 7));
        assertEquals(SettlementEra.INDUSTRIAL, SettlementEraHeuristic.estimate(14, 0, 9));
    }
}
