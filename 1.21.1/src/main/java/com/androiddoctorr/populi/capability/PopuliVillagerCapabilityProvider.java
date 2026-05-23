package com.androiddoctorr.populi.capability;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nullable;

/**
 * Serializes {@link PopuliVillagerData} into villager entity NBT.
 */
public final class PopuliVillagerCapabilityProvider implements ICapabilitySerializable<CompoundTag> {

    private static final String TAG_SETTLEMENT_ID = "SettlementId";

    private final PopuliVillagerData data = new PopuliVillagerData();
    private final LazyOptional<IPopuliVillagerData> optional = LazyOptional.of(() -> data);

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (data.getSettlementId() != null) {
            tag.putUUID(TAG_SETTLEMENT_ID, data.getSettlementId());
        }
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        if (tag.contains(TAG_SETTLEMENT_ID)) {
            data.setSettlementId(tag.getUUID(TAG_SETTLEMENT_ID));
        } else {
            data.setSettlementId(null);
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        return PopuliCapabilities.POPULI_VILLAGER.orEmpty(cap, this.optional);
    }
}
