package io.github.docoyster.pearl.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.Pearl;
import io.github.docoyster.pearl.item.ModItems;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, Pearl.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.DURABILITY_ENCHANTABLE).add(ModItems.COPPER_OYSTER_TONGS.get());
        for (var family : ModBlocks.NACRE) {
            tag(ItemTags.STAIRS).add(family.stairs().get().asItem());
            tag(ItemTags.SLABS).add(family.slab().get().asItem());
            tag(ItemTags.WALLS).add(family.wall().get().asItem());
        }
    }
}
