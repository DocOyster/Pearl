package io.github.docoyster.pearl.block;

import java.util.List;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.docoyster.pearl.item.ModItems;
import io.github.docoyster.pearl.Pearl;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Pearl.MODID);
    private static final SoundType OYSTER_BED_SOUND = new DeferredSoundType(1.0F, 1.0F,
            () -> SoundEvents.SUSPICIOUS_SAND_BREAK, () -> SoundEvents.SAND_STEP, () -> SoundEvents.SAND_PLACE,
            () -> SoundEvents.SAND_HIT, () -> SoundEvents.SAND_FALL);

    public static final DeferredBlock<Block> AKOYA_OYSTER_BED = BLOCKS.registerBlock("akoya_oyster_bed",
            properties -> new AkoyaOysterBedBlock(properties.mapColor(MapColor.SAND).sound(OYSTER_BED_SOUND)
                    .strength(1.5F).requiresCorrectToolForDrops()));

    public static final DeferredBlock<AkoyaColonyBlock> AKOYA_SHELL_CLUSTER = BLOCKS.registerBlock("akoya_shell_cluster",
            props -> new AkoyaColonyBlock(props.mapColor(MapColor.SAND).sound(SoundType.SUSPICIOUS_SAND)
                    .strength(0.5F).requiresCorrectToolForDrops().noCollision().pushReaction(PushReaction.DESTROY)));

    public record Family(DeferredBlock<Block> base, DeferredBlock<StairBlock> stairs,
                         DeferredBlock<SlabBlock> slab, DeferredBlock<WallBlock> wall) {}

    // Progression order is also the order in the creative tab and stonecutter.
    public static final List<Family> NACRE = List.of(
            family("mother_of_pearl_block", "mother_of_pearl"),
            family("polished_mother_of_pearl", "polished_mother_of_pearl"),
            family("mother_of_pearl_bricks", "mother_of_pearl_brick"),
            family("mother_of_pearl_tiles", "mother_of_pearl_tile"));

    private static Family family(String name, String stem) {
        var base = BLOCKS.registerBlock(name, props -> new Block(nacre(props)));
        return new Family(base,
                BLOCKS.registerBlock(stem + "_stairs", props -> new StairBlock(base.get().defaultBlockState(), nacre(props))),
                BLOCKS.registerBlock(stem + "_slab", props -> new SlabBlock(nacre(props))),
                BLOCKS.registerBlock(stem + "_wall", props -> new WallBlock(nacre(props))));
    }

    private static BlockBehaviour.Properties nacre(BlockBehaviour.Properties props) {
        return props.mapColor(MapColor.QUARTZ).sound(SoundType.CALCITE).strength(0.8F).requiresCorrectToolForDrops();
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.getEntries().forEach(block -> {
            if (block == AKOYA_SHELL_CLUSTER) ModItems.registerCluster();
            else ModItems.ITEMS.registerSimpleBlockItem(block);
        });
        BLOCKS.register(eventBus);
    }
}
