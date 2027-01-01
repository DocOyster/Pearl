package io.github.docoyster.pearl.datagen;

import java.util.stream.Stream;
import java.util.Optional;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import io.github.docoyster.pearl.block.AkoyaColonyBlock;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import io.github.docoyster.pearl.block.AkoyaOysterBedBlock;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.item.ModItems;
import io.github.docoyster.pearl.Pearl;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, Pearl.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        var bed = ModBlocks.AKOYA_OYSTER_BED.get();
        var wild = new ModelTemplate(Optional.of(ModelLocationUtils.getModelLocation(bed, "_wild")), Optional.empty());
        var model = BlockModelGenerators.plainModel(wild.create(bed, new TextureMapping(), blocks.modelOutput));
        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(bed).with(
                PropertyDispatch.initial(AkoyaOysterBedBlock.ROTATION)
                        .select(0, BlockModelGenerators.variants(model))
                        .select(1, BlockModelGenerators.variants(model.with(BlockModelGenerators.Y_ROT_90)))
                        .select(2, BlockModelGenerators.variants(model.with(BlockModelGenerators.Y_ROT_180)))
                        .select(3, BlockModelGenerators.variants(model.with(BlockModelGenerators.Y_ROT_270)))
                        .select(AkoyaOysterBedBlock.AUTOMATIC, BlockModelGenerators.createRotatedVariants(model))));
        var cluster = ModBlocks.AKOYA_SHELL_CLUSTER.get();
        var stages = PropertyDispatch.initial(AkoyaColonyBlock.AGE, AkoyaColonyBlock.ROTATION);
        for (int age : AkoyaColonyBlock.AGE.getPossibleValues()) {
            var shell = BlockModelGenerators.plainModel(ModelLocationUtils.getModelLocation(cluster, "_" + age));
            stages.select(age, 0, BlockModelGenerators.variants(shell))
                    .select(age, 1, BlockModelGenerators.variants(shell.with(BlockModelGenerators.Y_ROT_90)))
                    .select(age, 2, BlockModelGenerators.variants(shell.with(BlockModelGenerators.Y_ROT_180)))
                    .select(age, 3, BlockModelGenerators.variants(shell.with(BlockModelGenerators.Y_ROT_270)));
        }
        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(cluster).with(stages));
        items.generateFlatItem(cluster.asItem(), ModelTemplates.FLAT_ITEM);
        items.generateFlatItem(ModItems.COPPER_OYSTER_TONGS.get(), ModelTemplates.FLAT_ITEM);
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
