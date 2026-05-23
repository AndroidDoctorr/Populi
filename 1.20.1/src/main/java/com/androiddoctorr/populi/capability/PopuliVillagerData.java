package com.androiddoctorr.populi.capability;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Mutable backing store for {@link IPopuliVillagerData}.
 */
public final class PopuliVillagerData implements IPopuliVillagerData {

    @Nullable
    private UUID settlementId;

    @Nullable
    public UUID getSettlementId() {
        return settlementId;
    }

    public void setSettlementId(@Nullable UUID settlementId) {
        this.settlementId = settlementId;
    }
}
