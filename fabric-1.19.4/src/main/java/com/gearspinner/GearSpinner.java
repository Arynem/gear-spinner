package com.gearspinner;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;

public class GearSpinner implements ModInitializer {
    public static final String ID = "gearspinner";

    public static final RailBlock RAIL = Registry.register(BuiltInRegistries.BLOCK, id("spinner_rail"),
            new RailBlock(BlockBehaviour.Properties.of(Material.METAL)
                    .strength(0.5F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final Item RAIL_ITEM = Registry.register(BuiltInRegistries.ITEM, id("spinner_rail"),
            new BlockItem(RAIL, new Item.Properties()));
    public static final Item SPINNER = Registry.register(BuiltInRegistries.ITEM, id("spinner"),
            new SpinnerItem(new Item.Properties().stacksTo(1)));
    public static final EntityType<SpinnerEntity> SPINNER_ENTITY = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, id("spinner"),
            EntityType.Builder.<SpinnerEntity>of(SpinnerEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.35F).clientTrackingRange(8).updateInterval(1)
                    .noSave().build("spinner"));

    private static ResourceLocation id(String path) {
        return new ResourceLocation(ID, path);
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(SPINNER);
            entries.accept(RAIL_ITEM);
        });
    }
}
