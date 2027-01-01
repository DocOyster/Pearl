package io.github.docoyster.pearl.worldgen;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import io.github.docoyster.pearl.Pearl;

public final class ModWorldgen {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Pearl.MODID);
    private static final String NAME = "akoya_oyster_patch";
    private static final Identifier ID = Identifier.fromNamespaceAndPath(Pearl.MODID, NAME);
    private static final Supplier<AkoyaPatchFeature> PATCH = FEATURES.register(NAME, AkoyaPatchFeature::new);
    // Shallow retries require the same weight. Weights of 70 or more also allow rare large colonies.
    static final Map<ResourceKey<Biome>, Integer> HABITATS = Map.of(
            Biomes.LUKEWARM_OCEAN, 100, Biomes.OCEAN, 80, Biomes.STONY_SHORE, 80, Biomes.BEACH, 70,
            Biomes.WARM_OCEAN, 30, Biomes.DEEP_LUKEWARM_OCEAN, 20, Biomes.DEEP_OCEAN, 10);

    public static RegistrySetBuilder registries() {
        var configured = ResourceKey.create(Registries.CONFIGURED_FEATURE, ID);
        var placed = ResourceKey.create(Registries.PLACED_FEATURE, ID);
        var modifier = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ID);
        return new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, context -> context.register(configured,
                        new ConfiguredFeature<>(PATCH.get(), NoneFeatureConfiguration.INSTANCE)))
                .add(Registries.PLACED_FEATURE, context -> context.register(placed, new PlacedFeature(
                        context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(configured),
                        List.of(InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR),
                                BiomeFilter.biome()))))
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, context -> {
                    var biomes = context.lookup(Registries.BIOME);
                    var habitats = HABITATS.keySet().stream()
                            .sorted(Comparator.comparing(key -> key.identifier().toString()))
                            .map(biomes::getOrThrow).toList();
                    context.register(modifier, new BiomeModifiers.AddFeaturesBiomeModifier(
                            HolderSet.direct(habitats),
                            HolderSet.direct(context.lookup(Registries.PLACED_FEATURE).getOrThrow(placed)),
                            GenerationStep.Decoration.TOP_LAYER_MODIFICATION));
                });
    }
}
