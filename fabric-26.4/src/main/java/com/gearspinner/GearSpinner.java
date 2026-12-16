package com.gearspinner;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class GearSpinner implements ModInitializer {
    public static final String ID = "gearspinner";

    public static final RailBlock RAIL = Registry.register(BuiltInRegistries.BLOCK, id("spinner_rail"),
            new RailBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F).sound(net.minecraft.world.level.block.sounds.BlockSoundSets.IRON).noCollision().noOcclusion()
                    .setId(ResourceKey.create(Registries.BLOCK, id("spinner_rail")))));
    public static final Item RAIL_ITEM = Registry.register(BuiltInRegistries.ITEM, id("spinner_rail"),
            new BlockItem(RAIL, new Item.Properties().useBlockDescriptionPrefix()
                    .setId(ResourceKey.create(Registries.ITEM, id("spinner_rail")))));
    public static final Item SPINNER = Registry.register(BuiltInRegistries.ITEM, id("spinner"),
            new SpinnerItem(new Item.Properties().stacksTo(1)
                    .setId(ResourceKey.create(Registries.ITEM, id("spinner")))));
    public static final EntityType<SpinnerEntity> SPINNER_ENTITY = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, id("spinner"),
            EntityType.Builder.<SpinnerEntity>of(SpinnerEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.35F).passengerAttachments(0.35F).clientTrackingRange(8).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id("spinner"))));

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(SPINNER);
            entries.accept(RAIL_ITEM);
        });
    }
}
