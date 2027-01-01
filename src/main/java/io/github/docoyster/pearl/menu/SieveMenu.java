package io.github.docoyster.pearl.menu;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.docoyster.pearl.ModSounds;
import io.github.docoyster.pearl.Pearl;
import io.github.docoyster.pearl.item.ModItems;

public final class SieveMenu extends AbstractContainerMenu {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Pearl.MODID);
    public static final Supplier<MenuType<SieveMenu>> TYPE = MENUS.register("copper_sieve",
            () -> new MenuType<>(SieveMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final int HOLES = 37;
    private static final int PERFECT_PERCENT = 10;
    public static final int SHAKE = 0;
    private final SimpleContainer tray = new SimpleContainer(HOLES);
    private final InteractionHand hand;
    private final ItemStack sieve;

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }

    private SieveMenu(int id, Inventory inventory) {
        this(id, inventory, InteractionHand.MAIN_HAND);
    }

    public SieveMenu(int id, Inventory inventory, InteractionHand hand) {
        super(TYPE.get(), id);
        this.hand = hand;
        this.sieve = inventory.player.getItemInHand(hand);

        // Match the staggered rows of the 152-pixel copper bowl.
        int index = 0;
        for (int row = -3; row <= 3; row++) {
            int width = 7 - Math.abs(row);
            for (int col = 0; col < width; col++) {
                int x = 74 + 18 * col - 9 * (width - 1);
                addSlot(new Slot(tray, index++, x, 68 + 16 * row) {
                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return stack.is(ModItems.AKOYA_PEARL.get());
                    }
                });
            }
        }
        addStandardInventorySlots(inventory, 44, 156);
    }

    public boolean canShake() {
        return tray.hasAnyMatching(stack -> stack.is(ModItems.AKOYA_PEARL.get()));
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().isClientSide() || (player.getItemInHand(hand) == sieve
                && sieve.is(ModItems.COPPER_SIEVE.get()) && !sieve.isBroken());
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != SHAKE || !(player instanceof ServerPlayer serverPlayer) || !stillValid(player) || !canShake()) {
            return false;
        }
        var level = serverPlayer.level();
        level.playSound(null, player.blockPosition(), ModSounds.SIEVE_SHAKE.get(), SoundSource.PLAYERS, 0.72F, 1.12F);
        int rejects = 0;
        for (int i = 0; i < HOLES; i++) {
            if (!tray.getItem(i).is(ModItems.AKOYA_PEARL.get())) continue;
            if (player.getRandom().nextInt(100) < PERFECT_PERCENT) {
                tray.setItem(i, ModItems.PERFECT_AKOYA_PEARL.toStack());
            } else {
                tray.setItem(i, ItemStack.EMPTY);
                rejects++;
            }
        }
        if (rejects > 0) {
            var drop = new ItemEntity(level, player.getX(), player.getY(), player.getZ(),
                    ModItems.PEARL_FRAGMENT.toStack(rejects), 0, 0.08, 0);
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        }
        // Resolve the whole tray before the final use invalidates the menu.
        sieve.hurtAndBreak(1, player, hand);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = getSlot(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < HOLES) {
            if (!moveItemStackTo(stack, HOLES, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!stack.is(ModItems.AKOYA_PEARL.get()) || !moveItemStackTo(stack, 0, HOLES, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, tray);
    }
}
