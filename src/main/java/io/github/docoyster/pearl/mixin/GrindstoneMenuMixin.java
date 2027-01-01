package io.github.docoyster.pearl.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import io.github.docoyster.pearl.item.ModItems;

@Mixin(GrindstoneMenu.class)
abstract class GrindstoneMenuMixin {
    // Vanilla accepts a partial transfer, then replaces the result on take.
    // Require space for the whole operation so no powder disappears.
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void pearl$checkSpace(Player player, int index, CallbackInfoReturnable<ItemStack> result) {
        if (index != GrindstoneMenu.RESULT_SLOT) return;
        var menu = (GrindstoneMenu) (Object) this;
        var powder = menu.getSlot(index).getItem();
        if (!powder.is(ModItems.PEARLESCENCE.get())) return;
        int needed = powder.getCount();
        for (int i = index + 1; i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            var stack = slot.getItem();
            if (stack.isEmpty()) return;
            if (ItemStack.isSameItemSameComponents(stack, powder)) {
                needed -= slot.getMaxStackSize(powder) - stack.getCount();
                if (needed <= 0) return;
            }
        }
        result.setReturnValue(ItemStack.EMPTY);
    }
}
