package com.androiddoctorr.populi.settlement;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persisted settlement table — Phase B persistence until clustering publishes real aggregates.
 */
public class PopuliSettlementData extends SavedData {

    public static final SavedData.Factory<PopuliSettlementData> FACTORY = new SavedData.Factory<>(
            PopuliSettlementData::new,
            PopuliSettlementData::load,
            null);

    /** Bump only when migrating on-disk settlement rows. */
    public static final int DATA_FORMAT_VERSION = 1;

    private static final String TAG_VERSION = "Fmt";
    private static final String TAG_SETTLEMENT_LIST = "Settlements";

    private final Map<UUID, SettlementRecord> settlementsById = new LinkedHashMap<>();

    public PopuliSettlementData() {
    }

    public static PopuliSettlementData load(CompoundTag root, HolderLookup.Provider registries) {
        PopuliSettlementData data = new PopuliSettlementData();
        if (!root.contains(TAG_VERSION, Tag.TAG_INT)) {
            return data;
        }
        if (root.getInt(TAG_VERSION) != DATA_FORMAT_VERSION) {
            return data;
        }
        if (!root.contains(TAG_SETTLEMENT_LIST, Tag.TAG_LIST)) {
            return data;
        }
        ListTag list = root.getList(TAG_SETTLEMENT_LIST, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            SettlementRecord rec = SettlementRecord.read(entry);
            data.settlementById().put(rec.id(), rec);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt(TAG_VERSION, DATA_FORMAT_VERSION);
        ListTag list = new ListTag();
        for (SettlementRecord rec : settlementsById.values()) {
            list.add(rec.write());
        }
        tag.put(TAG_SETTLEMENT_LIST, list);
        return tag;
    }

    public Map<UUID, SettlementRecord> settlementById() {
        return settlementsById;
    }

    public Collection<SettlementRecord> settlementsView() {
        return Collections.unmodifiableCollection(settlementsById.values());
    }

    public int settlementCount() {
        return settlementsById.size();
    }

    /** Replaces the entire in-memory settlement table (Phase B clustering). */
    public void replaceAll(Map<UUID, SettlementRecord> next) {
        settlementsById.clear();
        settlementsById.putAll(next);
        setDirty();
    }
}
