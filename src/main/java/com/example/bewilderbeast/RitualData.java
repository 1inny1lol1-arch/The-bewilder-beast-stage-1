package com.example.bewilderbeast;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class RitualData extends SavedData {
    boolean needsPortal;
    int ritualTicks;

    static RitualData get(ServerLevel end) {
        return end.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(RitualData::new, RitualData::load), "bewilderbeast_ritual");
    }
    private static RitualData load(CompoundTag tag, HolderLookup.Provider registries) {
        RitualData data = new RitualData();
        data.needsPortal = tag.getBoolean("needsPortal");
        data.ritualTicks = tag.getInt("ritualTicks");
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("needsPortal", needsPortal);
        tag.putInt("ritualTicks", ritualTicks);
        return tag;
    }
}
