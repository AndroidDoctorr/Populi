package com.androiddoctorr.populi.settlement;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettlementRecordNbtRoundTripTest {

    private static final int MIN_Y = -64;
    private static final int TOP_EXCLUSIVE = 320;

    @Test
    void writeReadPreservesEraDistrictsEnvelopeFlags() {
        UUID settlementId = new UUID(0x1234567890ABCDEFL, 0xFEDCBA0987654321L);
        UUID districtA = UUID.randomUUID();
        List<UUID> districts = List.of(districtA);
        SettlementEnvelope env =
                SettlementEnvelopeComputer.fromBlockExtents(MIN_Y, TOP_EXCLUSIVE, 10, 20, -10, -5, -3, -1);

        SettlementRecord row =
                new SettlementRecord(
                        settlementId,
                        new BlockPos(12, 64, -7),
                        5,
                        3,
                        2,
                        1200L,
                        SettlementTier.UNKNOWN,
                        SettlementEra.IRON_AGE,
                        env,
                        true,
                        districts);

        CompoundTag tag = row.write();
        SettlementRecord decoded = SettlementRecord.read(tag);

        assertEquals(settlementId, decoded.id());
        assertEquals(new BlockPos(12, 64, -7), decoded.center());
        assertEquals(5, decoded.populationEstimate());
        assertEquals(3, decoded.bedCount());
        assertEquals(2, decoded.workstationCount());
        assertEquals(1200L, decoded.lastRaidGameTime());
        assertEquals(SettlementTier.UNKNOWN, decoded.tier());
        assertEquals(SettlementEra.IRON_AGE, decoded.era());
        assertEquals(env.minInclusive(), decoded.envelope().minInclusive());
        assertEquals(env.maxInclusive(), decoded.envelope().maxInclusive());
        assertTrue(decoded.envelopeIncludesSurveyedPois());
        assertEquals(districts, decoded.districtPartitionIds());
    }

    @Test
    void legacyTagsOmitOptionalFields() {
        CompoundTag sparse = new CompoundTag();
        UUID id = UUID.randomUUID();
        sparse.putUUID("Id", id);
        sparse.putInt("PopEst", 1);
        sparse.putInt("Beds", 0);
        sparse.putInt("Work", 0);
        sparse.putLong("LastRaidGT", 0);
        sparse.putInt("Tier", SettlementTier.UNKNOWN.ordinal());

        SettlementRecord decoded = SettlementRecord.read(sparse);
        assertEquals(id, decoded.id());
        assertEquals(SettlementEra.UNKNOWN, decoded.era());
        assertFalse(decoded.hasEnvelope());
        assertFalse(decoded.envelopeIncludesSurveyedPois());
        assertEquals(List.of(), decoded.districtPartitionIds());
    }
}
