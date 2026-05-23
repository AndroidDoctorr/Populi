package com.androiddoctorr.populi.capability;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Per-villager attachment for Populi. Phase B: optional {@link UUID} pointer toward a persisted settlement row.
 */
public interface IPopuliVillagerData {

    @Nullable
    UUID getSettlementId();

    void setSettlementId(@Nullable UUID settlementId);
}
