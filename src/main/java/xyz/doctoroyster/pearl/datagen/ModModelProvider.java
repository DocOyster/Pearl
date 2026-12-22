package xyz.doctoroyster.pearl.datagen;

import java.util.stream.Stream;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import xyz.doctoroyster.pearl.Pearl;
import xyz.doctoroyster.pearl.block.ModBlocks;
import xyz.doctoroyster.pearl.item.ModItems;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, Pearl.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        blocks.createTrivialBlock(ModBlocks.AKOYA_OYSTER_BED.get(), TexturedModel.CUBE_TOP_BOTTOM);
        items.generateFlatItem(ModItems.AKOYA_OYSTER.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.AKOYA_PEARL.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.PEARL_FRAGMENT.get(), ModelTemplates.FLAT_ITEM);
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return ModItems.ITEMS.getEntries().stream();
    }
}
