package io.github.docoyster.pearl.mixin;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import io.github.docoyster.pearl.item.ModItems;

@Mixin(MerchantOffer.class)
abstract class MerchantOfferMixin {
    @Unique
    private static boolean pearl$plainEmerald(ItemCost cost) {
        return cost.item().value() == Items.EMERALD && cost.components().isEmpty();
    }

    @Unique
    private static boolean pearl$accepts(ItemCost cost, ItemStack stack) {
        return stack.is(ModItems.AKOYA_PEARL.get()) ? pearl$plainEmerald(cost) : cost.test(stack);
    }

    // Vanilla already consumes the correct amounts for straight substitutions.
    // A split payment is possible only when the second payment slot is free.
    @Inject(method = "satisfiedBy", at = @At("HEAD"), cancellable = true)
    private void pearl$match(ItemStack a, ItemStack b, CallbackInfoReturnable<Boolean> result) {
        if (!a.is(ModItems.AKOYA_PEARL.get()) && !b.is(ModItems.AKOYA_PEARL.get())) return;
        MerchantOffer offer = (MerchantOffer) (Object) this;
        var first = offer.getItemCostA();
        if (!pearl$accepts(first, a)) return;
        int price = offer.getCostA().getCount();
        var second = offer.getItemCostB();
        if (second.isPresent()) {
            var cost = second.get();
            if (a.getCount() >= price && b.getCount() >= cost.count() && pearl$accepts(cost, b)) {
                result.setReturnValue(true);
            }
        } else if (pearl$plainEmerald(first) && (b.isEmpty() || pearl$accepts(first, b))
                && a.getCount() + b.getCount() >= price) {
            result.setReturnValue(true);
        }
    }

    @Inject(method = "take", at = @At("HEAD"), cancellable = true)
    private void pearl$split(ItemStack a, ItemStack b, CallbackInfoReturnable<Boolean> result) {
        if (a.isEmpty() || b.isEmpty() || (!a.is(ModItems.AKOYA_PEARL.get()) && !b.is(ModItems.AKOYA_PEARL.get()))) return;
        MerchantOffer offer = (MerchantOffer) (Object) this;
        if (offer.getItemCostB().isPresent() || !pearl$plainEmerald(offer.getItemCostA()) || !offer.satisfiedBy(a, b)) return;
        int price = offer.getCostA().getCount();
        int paid = Math.min(price, a.getCount());
        a.shrink(paid);
        b.shrink(price - paid);
        result.setReturnValue(true);
    }
}
