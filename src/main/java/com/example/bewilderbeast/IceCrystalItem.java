package com.example.bewilderbeast;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public class IceCrystalItem extends Item {
    public IceCrystalItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos base = context.getClickedPos();
        BlockPos above = base.above();
        if (!level.getBlockState(base).is(Blocks.BEDROCK) && !level.getBlockState(base).is(Blocks.OBSIDIAN))
            return InteractionResult.FAIL;
        if (!level.isEmptyBlock(above) || !level.getEntities((Entity) null, new AABB(above)).isEmpty())
            return InteractionResult.FAIL;
        if (level instanceof ServerLevel server) {
            IceCrystalEntity crystal = new IceCrystalEntity(Bewilderbeast.CRYSTAL_ENTITY.get(), server);
            crystal.setPos(above.getX() + 0.5, above.getY(), above.getZ() + 0.5);
            server.addFreshEntity(crystal);
            context.getItemInHand().shrink(1);
            if (server.dimension() == Level.END) EndEvents.tryRitual(server);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
