package io.github.docoyster.pearl.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.item.ModItems;
import io.github.docoyster.pearl.Pearl;
import io.github.docoyster.pearl.recipe.PearlRecipe;

public class ModRecipeProvider extends RecipeProvider {
    protected ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        SpecialRecipeBuilder.special(PearlRecipe::new).save(output, Pearl.MODID + ":pearl_processing");
        shaped(RecipeCategory.TOOLS, ModItems.COPPER_SIEVE.get())
                .pattern("# #").pattern(" # ").define('#', Items.COPPER_INGOT)
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT)).save(output);
        var shell = ModItems.AKOYA_SHELL.get();
        shaped(RecipeCategory.MISC, ModBlocks.AKOYA_SHELL_CLUSTER.get())
                .pattern("##").pattern("##").define('#', shell)
                .unlockedBy(getHasName(shell), has(shell)).save(output);
        var oyster = ModItems.AKOYA_OYSTER.get();
        shaped(RecipeCategory.TOOLS, ModItems.COPPER_OYSTER_TONGS.get())
                .pattern("C C").pattern(" N ").pattern("S S")
                .define('C', Items.COPPER_INGOT).define('N', Items.COPPER_NUGGET).define('S', Items.STICK)
                .unlockedBy(getHasName(oyster), has(oyster)).save(output);
        var perfect = ModItems.PERFECT_AKOYA_PEARL.get();
        shaped(RecipeCategory.TOOLS, ModItems.AKOYA_PEARL_BRACELET.get())
                .pattern("###").pattern("# #").pattern("###").define('#', perfect)
                .unlockedBy(getHasName(perfect), has(perfect)).save(output);

        var category = RecipeCategory.BUILDING_BLOCKS;
        ItemLike material = ModItems.PEARLESCENCE.get();
        for (var family : ModBlocks.NACRE) {
            var base = family.base().get();
            shaped(category, base, material == ModItems.PEARLESCENCE.get() ? 1 : 4)
                    .pattern("##").pattern("##").define('#', material)
                    .unlockedBy(getHasName(material), has(material)).save(output);
            stairBuilder(family.stairs().get(), Ingredient.of(base))
                    .unlockedBy(getHasName(base), has(base)).save(output);
            slab(category, family.slab().get(), base);
            wall(category, family.wall().get(), base);
            // The cutter can skip finishing steps but cannot reverse them.
            for (var source : ModBlocks.NACRE) {
                var from = source.base().get();
                cut(from, family.stairs().get(), 1);
                cut(from, family.slab().get(), 2);
                cut(from, family.wall().get(), 1);
                if (from == base) break;
                cut(from, base, 1);
            }
            material = base;
        }
    }

    private void cut(ItemLike from, ItemLike result, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(from), RecipeCategory.BUILDING_BLOCKS, result, count)
                .unlockedBy(getHasName(from), has(from))
                .save(output, Pearl.MODID + ":" + getConversionRecipeName(result, from) + "_stonecutting");
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, lookup);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider lookup, RecipeOutput output) {
            return new ModRecipeProvider(lookup, output);
        }

        @Override
        public String getName() {
            return "Pearl recipes";
        }
    }
}
