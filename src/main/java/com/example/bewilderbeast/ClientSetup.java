package com.example.bewilderbeast;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ClientSetup {
    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
                e.registerEntityRenderer(Bewilderbeast.CRYSTAL_ENTITY.get(), Renderer::new));
    }

    static class Renderer extends EntityRenderer<IceCrystalEntity> {
        private final EntityRendererProvider.Context context;
        Renderer(EntityRendererProvider.Context context) { super(context); this.context = context; }

        @Override public void render(IceCrystalEntity crystal, float yaw, float partial, PoseStack pose,
                                     MultiBufferSource buffers, int light) {
            pose.pushPose();
            pose.translate(0, 0.6, 0);
            pose.mulPose(Axis.YP.rotationDegrees((crystal.tickCount + partial) * 3));
            pose.scale(2.5F, 2.5F, 2.5F);
            context.getItemRenderer().renderStatic(new ItemStack(Bewilderbeast.ICE_CRYSTAL.get()),
                    ItemDisplayContext.GROUND, 0xF000F0, OverlayTexture.NO_OVERLAY, pose, buffers,
                    crystal.level(), crystal.getId());
            pose.popPose();
        }
        @Override public ResourceLocation getTextureLocation(IceCrystalEntity crystal) {
            return InventoryMenu.BLOCK_ATLAS;
        }
    }
}
