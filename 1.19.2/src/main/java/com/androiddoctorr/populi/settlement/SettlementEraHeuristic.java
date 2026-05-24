package com.androiddoctorr.populi.settlement;

/**
 * Cheap integer score → {@link SettlementEra} mapping so discovery + logs show movement before datapack ladders exist.
 *
 * <p>Weights favor workstations slightly (profession breadth) plus villager population; beds cap out in the score to avoid
 * double-counting housing vs population in pathological cases.
 */
public final class SettlementEraHeuristic {

    private SettlementEraHeuristic() {
    }

    static int score(int populationEstimate, int bedCount, int workstationCount) {
        int p = Math.max(0, populationEstimate);
        int b = Math.max(0, bedCount);
        int w = Math.max(0, workstationCount);
        return p * 3 + w * 5 + Math.min(b, 32);
    }

    public static SettlementEra estimate(int populationEstimate, int bedCount, int workstationCount) {
        if (populationEstimate <= 0) {
            return SettlementEra.UNKNOWN;
        }
        int s = score(populationEstimate, bedCount, workstationCount);
        if (s < 12) {
            return SettlementEra.PREHISTORIC;
        }
        if (s < 28) {
            return SettlementEra.ANCIENT;
        }
        if (s < 48) {
            return SettlementEra.IRON_AGE;
        }
        if (s < 80) {
            return SettlementEra.MODERN;
        }
        return SettlementEra.INDUSTRIAL;
    }
}
