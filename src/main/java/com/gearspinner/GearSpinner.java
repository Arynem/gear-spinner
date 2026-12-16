package com.gearspinner;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(GearSpinner.ID)
public class GearSpinner {
    public static final String ID = "gearspinner";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);

    public static final DeferredBlock<RailBlock> RAIL = BLOCKS.register("spinner_rail",
            () -> new RailBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final DeferredItem<BlockItem> RAIL_ITEM = ITEMS.registerSimpleBlockItem(RAIL);
    public static final DeferredItem<SpinnerItem> SPINNER = ITEMS.register("spinner",
            () -> new SpinnerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<EntityType<?>, EntityType<SpinnerEntity>> SPINNER_ENTITY =
            ENTITIES.register("spinner", () -> EntityType.Builder
                    .<SpinnerEntity>of(SpinnerEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.35F).passengerAttachments(0.35F).clientTrackingRange(8).updateInterval(1)
                    .noSave().build("spinner"));

    public GearSpinner(IEventBus modBus) {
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
