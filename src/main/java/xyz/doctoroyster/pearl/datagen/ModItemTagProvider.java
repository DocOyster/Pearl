package xyz.doctoroyster.pearl.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import xyz.doctoroyster.pearl.block.ModBlocks;
import xyz.doctoroyster.pearl.Pearl;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, Pearl.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (var family : ModBlocks.NACRE) {
            tag(ItemTags.STAIRS).add(family.stairs().get().asItem());
            tag(ItemTags.SLABS).add(family.slab().get().asItem());
            tag(ItemTags.WALLS).add(family.wall().get().asItem());
        }
    }
}
