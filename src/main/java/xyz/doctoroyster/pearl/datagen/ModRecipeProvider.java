package xyz.doctoroyster.pearl.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import xyz.doctoroyster.pearl.Pearl;
import xyz.doctoroyster.pearl.recipe.PearlRecipe;

public class ModRecipeProvider extends RecipeProvider {
    protected ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        SpecialRecipeBuilder.special(PearlRecipe::new).save(output, Pearl.MODID + ":pearl_processing");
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
