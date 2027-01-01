package io.github.docoyster.pearl.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.Pearl;

public class ModBlockTagProvider extends BlockTagsProvider {
    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, Pearl.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.AKOYA_OYSTER_BED.get(), ModBlocks.AKOYA_SHELL_CLUSTER.get());
        for (var family : ModBlocks.NACRE) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(family.base().get(), family.stairs().get(),
                    family.slab().get(), family.wall().get());
            tag(BlockTags.STAIRS).add(family.stairs().get());
            tag(BlockTags.SLABS).add(family.slab().get());
            tag(BlockTags.WALLS).add(family.wall().get());
        }
    }
}
