package io.github.docoyster.pearl.recipe;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.docoyster.pearl.item.ModItems;
import io.github.docoyster.pearl.Pearl;

public final class PearlRecipe extends CustomRecipe {
    private static final int PEARL_CHANCE_PERCENT = 30;
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Pearl.MODID);
    private static final Supplier<Serializer<PearlRecipe>> SERIALIZER =
            SERIALIZERS.register("pearl_processing", () -> new Serializer<>(PearlRecipe::new));

    public PearlRecipe(CraftingBookCategory category) {
        super(category);
    }

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    @Override
    public RecipeSerializer<PearlRecipe> getSerializer() {
        return SERIALIZER.get();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.ingredientCount() != 2) return false;
        ItemStack tool = ItemStack.EMPTY;
        boolean crush = false;
        boolean shuck = false;
        for (ItemStack stack : input.items()) {
            if (stack.is(ModItems.AKOYA_OYSTER.get())) shuck = true;
            else if (stack.is(ModItems.AKOYA_PEARL.get())) crush = true;
            else if (!stack.isEmpty()) tool = stack;
        }
        if (!tool.isDamageableItem() || tool.isBroken()) return false;
        if (crush) return tool.is(ItemTags.PICKAXES);
        return shuck && (tool.is(ItemTags.PICKAXES) || tool.is(ItemTags.AXES)
                || tool.is(ItemTags.SHOVELS) || tool.is(ItemTags.HOES) || tool.is(ItemTags.SWORDS));
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (ItemStack stack : input.items()) {
            if (stack.is(ModItems.AKOYA_PEARL.get())) return ModItems.PEARL_FRAGMENT.toStack();
        }
        return ModItems.AKOYA_SHELL.toStack();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.is(ModItems.AKOYA_OYSTER.get())) {
                // The shell is guaranteed. A bonus pearl goes back into the oyster slot.
                if (ThreadLocalRandom.current().nextInt(100) < PEARL_CHANCE_PERCENT) {
                    remaining.set(slot, ModItems.AKOYA_PEARL.toStack());
                }
                playCraftSound(SoundEvents.TURTLE_EGG_BREAK, 0.65F);
            } else if (stack.is(ModItems.AKOYA_PEARL.get())) {
                playCraftSound(SoundEvents.DRIPSTONE_BLOCK_BREAK, 1.0F);
                // One fragment is the result. Roll the rest only when the craft is taken.
                // Vanilla moves the remainder to inventory if more pearls occupy this slot.
                int extra = ThreadLocalRandom.current().nextInt(4);
                if (extra > 0) remaining.set(slot, ModItems.PEARL_FRAGMENT.toStack(extra));
            } else if (stack.isDamageableItem()) {
                ItemStack tool = stack.copyWithCount(1);
                tool.setDamageValue(tool.getDamageValue() + 1);
                if (!tool.isBroken()) remaining.set(slot, tool);
            }
        }
        return remaining;
    }

    private static void playCraftSound(SoundEvent sound, float volume) {
        if (CommonHooks.getCraftingPlayer() instanceof ServerPlayer player) {
            player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, volume, 1.0F);
        }
    }
}