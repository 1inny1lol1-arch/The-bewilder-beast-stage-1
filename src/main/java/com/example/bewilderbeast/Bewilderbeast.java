package com.example.bewilderbeast;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Bewilderbeast.ID)
public class Bewilderbeast {
    public static final String ID = "bewilderbeast";

    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);

    public static final DeferredItem<Item> ICE_CRYSTAL =
            ITEMS.register("ice_crystal", () -> new IceCrystalItem(new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<IceCrystalEntity>> CRYSTAL_ENTITY =
            ENTITIES.register("ice_crystal", () -> EntityType.Builder
                    .<IceCrystalEntity>of(IceCrystalEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.5F).build("ice_crystal"));

    public Bewilderbeast(IEventBus modBus) {
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) e.accept(ICE_CRYSTAL.get());
        });
        if (FMLEnvironment.dist == Dist.CLIENT) ClientSetup.init(modBus);
        NeoForge.EVENT_BUS.addListener(EndEvents::onLevelLoad);
        NeoForge.EVENT_BUS.addListener(EndEvents::onEnterEnd);
        NeoForge.EVENT_BUS.addListener(EndEvents::onLevelTick);
        NeoForge.EVENT_BUS.addListener(Kingdom::onPlayerTick);
    }
}
