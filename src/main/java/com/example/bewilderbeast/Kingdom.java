package com.example.bewilderbeast;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// Placeholder arena for stage one
public class Kingdom {
    static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(Bewilderbeast.ID, "frozen_kingdom"));

    static void send(ServerPlayer player) {
        ServerLevel level = player.server.getLevel(KEY);
        if (level == null) return;
        BlockPos centre = new BlockPos(0, 64, 0);
        if (!level.getBlockState(centre).is(Blocks.BLUE_ICE)) {
            for (BlockPos pos : BlockPos.betweenClosed(-24, 64, -24, 24, 64, 24))
                if (pos.getX() * pos.getX() + pos.getZ() * pos.getZ() <= 576)
                    level.setBlockAndUpdate(pos, Blocks.PACKED_ICE.defaultBlockState());
            level.setBlockAndUpdate(centre, Blocks.BLUE_ICE.defaultBlockState());
        }
        player.teleportTo(level, 0.5, 65, 8.5, 180F, 0F);
        player.sendSystemMessage(Component.translatable("message.bewilderbeast.arrive"));
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().dimension() != KEY) return;
        boolean onExit = player.isShiftKeyDown() && player.level().getBlockState(player.getOnPos()).is(Blocks.BLUE_ICE);
        if (!onExit && player.getY() > 20) return;
        ServerLevel end = player.server.getLevel(Level.END);
        end.getChunk(2, 0);
        int y = end.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, 40, 0);
        player.resetFallDistance();
        player.teleportTo(end, 40.5, Math.max(y, 70), 0.5, 90F, 0F);
    }
}
