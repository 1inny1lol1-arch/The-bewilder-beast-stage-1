package com.example.bewilderbeast;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

// Deliberately NOT an EndCrystal, so the vanilla dragon ritual can never count it.
public class IceCrystalEntity extends Entity {
    public IceCrystalEntity(EntityType<?> type, Level level) { super(type, level); }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide && random.nextInt(3) == 0)
            level().addParticle(ParticleTypes.SNOWFLAKE, getRandomX(1), getRandomY(), getRandomZ(1), 0, 0.01, 0);
    }
    @Override public boolean isPickable() { return true; }
    @Override public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || !(source.getEntity() instanceof net.minecraft.world.entity.player.Player))
            return false;
        spawnAtLocation(Bewilderbeast.ICE_CRYSTAL.get());
        discard();
        return true;
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
