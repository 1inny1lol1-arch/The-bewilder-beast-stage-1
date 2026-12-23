package com.example.bewilderbeast;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public class EndEvents {
    // A brand-new End is marked as "dragon already beaten". Existing fights are left alone.
    static void onLevelLoad(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.END) return;
        EndDragonFight fight = level.getDragonFight();
        if (fight == null || fight.dragonKilled || fight.previouslyKilled || fight.dragonUUID != null) return;
        fight.dragonKilled = true;
        fight.previouslyKilled = true;
        fight.needsStateScanning = false;
        RitualData data = RitualData.get(level);
        data.needsPortal = true;
        data.setDirty();
    }

    static void onEnterEnd(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getTo() != Level.END || !(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel end = player.server.getLevel(Level.END);
        RitualData data = RitualData.get(end);
        if (!data.needsPortal || end.getDragonFight() == null) return;
        for (int x = -2; x <= 2; x++)
            for (int z = -2; z <= 2; z++) end.getChunk(x, z);
        end.getDragonFight().spawnExitPortal(true);
        end.getDragonFight().spawnNewGateway();
        data.needsPortal = false;
        data.setDirty();
    }

    private static List<IceCrystalEntity> crystals(ServerLevel end) {
        return end.getEntitiesOfClass(IceCrystalEntity.class, new AABB(-5, 0, -5, 6, 256, 6));
    }

    static void tryRitual(ServerLevel end) {
        RitualData data = RitualData.get(end);
        if (data.ritualTicks > 0) return;
        List<IceCrystalEntity> found = crystals(end);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            boolean filled = found.stream().anyMatch(c -> {
                int x = c.getBlockX(), z = c.getBlockZ();
                int out = x * side.getStepX() + z * side.getStepZ();
                int across = Math.abs(x * side.getStepZ()) + Math.abs(z * side.getStepX());
                return out >= 2 && across <= 1;
            });
            if (!filled) return;
        }
        found.forEach(IceCrystalEntity::discard);
        data.ritualTicks = 100;
        data.setDirty();
        end.playSound(null, 0, 65, 0, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 4F, 1.4F);
    }

    static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel end) || end.dimension() != Level.END) return;
        RitualData data = RitualData.get(end);
        // Wait until someone is here, so the ritual is not wasted on an empty End
        List<ServerPlayer> nearby = end.players().stream()
                .filter(p -> p.getX() * p.getX() + p.getZ() * p.getZ() < 48 * 48).toList();
        if (data.ritualTicks <= 0 || nearby.isEmpty()) return;
        data.ritualTicks--;
        data.setDirty();
        double y = nearby.get(0).getY();
        double radius = (100 - data.ritualTicks) / 8.0;
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            end.sendParticles(ParticleTypes.SNOWFLAKE, Math.cos(a) * radius, y + 0.5, Math.sin(a) * radius,
                    3, 0.2, 0.3, 0.2, 0.01);
        }
        if (data.ritualTicks == 0) nearby.forEach(Kingdom::send);
    }
}
