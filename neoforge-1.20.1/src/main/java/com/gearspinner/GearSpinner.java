package com.gearspinner;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(GearSpinner.ID)
public class GearSpinner {
    public static final String ID = "gearspinner";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);

    public static final RegistryObject<RailBlock> RAIL = BLOCKS.register("spinner_rail",
            () -> new RailBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final RegistryObject<Item> RAIL_ITEM = ITEMS.register("spinner_rail",
            () -> new BlockItem(RAIL.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPINNER = ITEMS.register("spinner",
            () -> new SpinnerItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<EntityType<SpinnerEntity>> SPINNER_ENTITY =
            ENTITIES.register("spinner", () -> EntityType.Builder
                    .<SpinnerEntity>of(SpinnerEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.35F).clientTrackingRange(8).updateInterval(1)
                    .noSave().build("spinner"));

    public GearSpinner() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(SPINNER.get());
                event.accept(RAIL_ITEM.get());
            }
        });
    }
}
