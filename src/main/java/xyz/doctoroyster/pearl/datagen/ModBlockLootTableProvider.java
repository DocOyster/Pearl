package xyz.doctoroyster.pearl.datagen;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import xyz.doctoroyster.pearl.block.ModBlocks;
import xyz.doctoroyster.pearl.item.ModItems;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropOther(ModBlocks.AKOYA_OYSTER_BED.get(), ModItems.AKOYA_OYSTER.get());
        for (var family : ModBlocks.NACRE) {
            dropSelf(family.base().get());
            dropSelf(family.stairs().get());
            dropSelf(family.wall().get());
            add(family.slab().get(), this::createSlabItemTable);
        }
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
