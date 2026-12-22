package xyz.doctoroyster.pearl.block;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import xyz.doctoroyster.pearl.Pearl;
import xyz.doctoroyster.pearl.item.ModItems;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Pearl.MODID);
    private static final SoundType OYSTER_BED_SOUND = new DeferredSoundType(1.0F, 1.0F,
            () -> SoundEvents.SUSPICIOUS_SAND_BREAK, () -> SoundEvents.SAND_STEP, () -> SoundEvents.SAND_PLACE,
            () -> SoundEvents.SAND_HIT, () -> SoundEvents.SAND_FALL);

    public static final DeferredBlock<Block> AKOYA_OYSTER_BED = BLOCKS.registerBlock("akoya_oyster_bed",
            properties -> new AkoyaOysterBedBlock(properties.mapColor(MapColor.SAND).sound(OYSTER_BED_SOUND)
                    .strength(1.5F).requiresCorrectToolForDrops()));

    public static void register(IEventBus eventBus) {
        ModItems.ITEMS.registerSimpleBlockItem(AKOYA_OYSTER_BED);
        BLOCKS.register(eventBus);
    }
}
