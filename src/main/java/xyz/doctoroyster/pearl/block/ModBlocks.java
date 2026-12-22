package xyz.doctoroyster.pearl.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import xyz.doctoroyster.pearl.Pearl;
import xyz.doctoroyster.pearl.item.ModItems;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Pearl.MODID);
    public static final DeferredBlock<Block> AKOYA_OYSTER_BED = BLOCKS.registerBlock("akoya_oyster_bed",
            properties -> new Block(properties.mapColor(MapColor.SAND).sound(SoundType.SAND)
                    .strength(1.5F).requiresCorrectToolForDrops()));

    public static void register(IEventBus eventBus) {
        ModItems.ITEMS.registerSimpleBlockItem(AKOYA_OYSTER_BED);
        BLOCKS.register(eventBus);
    }
}
