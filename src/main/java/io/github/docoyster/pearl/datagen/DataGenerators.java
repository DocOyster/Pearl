package io.github.docoyster.pearl.datagen;

import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import io.github.docoyster.pearl.Pearl;
import io.github.docoyster.pearl.worldgen.ModWorldgen;

@EventBusSubscriber(modid = Pearl.MODID)
public final class DataGenerators {
    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var lookup = event.getLookupProvider();
        generator.addProvider(true, new DatapackBuiltinEntriesProvider(output, lookup,
                ModWorldgen.registries(), Set.of(Pearl.MODID)));
        generator.addProvider(true, new ModModelProvider(output));
        generator.addProvider(true, new ModSoundProvider(output));
        generator.addProvider(true, new ModRecipeProvider.Runner(output, lookup));
        generator.addProvider(true, new ModBlockTagProvider(output, lookup));
        generator.addProvider(true, new ModItemTagProvider(output, lookup));
        generator.addProvider(true, new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK)), lookup));
    }
}
