package xyz.doctoroyster.pearl.datagen;

import java.util.stream.Stream;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import xyz.doctoroyster.pearl.block.AkoyaOysterBedBlock;
import xyz.doctoroyster.pearl.block.ModBlocks;
import xyz.doctoroyster.pearl.item.ModItems;
import xyz.doctoroyster.pearl.Pearl;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, Pearl.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        var bed = ModBlocks.AKOYA_OYSTER_BED.get();
        var model = BlockModelGenerators.plainModel(TexturedModel.CUBE_TOP_BOTTOM.create(bed, blocks.modelOutput));
        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(bed).with(
                PropertyDispatch.initial(AkoyaOysterBedBlock.ROTATION)
                        .select(0, BlockModelGenerators.variants(model))
                        .select(1, BlockModelGenerators.variants(model.with(BlockModelGenerators.Y_ROT_90)))
                        .select(2, BlockModelGenerators.variants(model.with(BlockModelGenerators.Y_ROT_180)))
                        .select(3, BlockModelGenerators.variants(model.with(BlockModelGenerators.Y_ROT_270)))
                        .select(AkoyaOysterBedBlock.AUTOMATIC, BlockModelGenerators.createRotatedVariants(model))));
        items.generateFlatItem(ModItems.AKOYA_OYSTER.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.AKOYA_SHELL.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.AKOYA_PEARL.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.PEARL_FRAGMENT.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.COPPER_SIEVE.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.PERFECT_AKOYA_PEARL.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.AKOYA_PEARL_BRACELET.get(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.PEARLESCENCE.get(), ModelTemplates.FLAT_ITEM);
        for (var family : ModBlocks.NACRE) {
            blocks.family(family.base().get()).stairs(family.stairs().get())
                    .slab(family.slab().get()).wall(family.wall().get());
        }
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