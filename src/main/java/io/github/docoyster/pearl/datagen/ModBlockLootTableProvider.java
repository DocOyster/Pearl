package io.github.docoyster.pearl.datagen;

import java.util.Set;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import io.github.docoyster.pearl.block.AkoyaColonyBlock;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.item.ModItems;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropOther(ModBlocks.AKOYA_OYSTER_BED.get(), ModItems.AKOYA_OYSTER.get());
        var cluster = ModBlocks.AKOYA_SHELL_CLUSTER.get();
        var mature = StatePropertiesPredicate.Builder.properties().hasProperty(AkoyaColonyBlock.AGE, AkoyaColonyBlock.MATURE);
        add(cluster, applyExplosionDecay(cluster, LootTable.lootTable()
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.AKOYA_SHELL.get())
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4)))))
                .withPool(LootPool.lootPool().when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(cluster)
                        .setProperties(mature)).add(LootItem.lootTableItem(ModItems.AKOYA_OYSTER.get())
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2)))))));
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
