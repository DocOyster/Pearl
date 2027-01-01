package io.github.docoyster.pearl;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import io.github.docoyster.pearl.block.AkoyaOysterBedBlock;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.block.AkoyaColonyBlock;
import io.github.docoyster.pearl.item.ModItems;

@EventBusSubscriber(modid = Pearl.MODID)
public final class PearlEvents {
    @SubscribeEvent
    public static void breathe(LivingBreatheEvent event) {
        if (!event.canBreathe() && event.getEntity() instanceof Player player
                && player.getOffhandItem().is(ModItems.AKOYA_PEARL_BRACELET.get())
                && player.getEyeInFluidType() == NeoForgeMod.WATER_TYPE.value()) {
            event.setCanBreathe(true);
            event.setRefillAirAmount(0);
        }
    }

    // Work scales with swimmers, even when thousands of beds are loaded.
    @SubscribeEvent
    public static void oysterAir(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
                || player.tickCount % AkoyaOysterBedBlock.BUBBLE_INTERVAL != 0
                || player.getAirSupply() >= player.getMaxAirSupply()) return;
        var eyes = BlockPos.containing(player.getEyePosition());
        var state = player.level().getBlockState(eyes);
        // A waterlogged colony includes its own cell. A solid bed starts one cell higher.
        for (int i = 0; i <= AkoyaOysterBedBlock.BUBBLE_HEIGHT; i++) {
            if ((i > 0 && state.is(ModBlocks.AKOYA_OYSTER_BED.get()))
                    || (i < AkoyaOysterBedBlock.BUBBLE_HEIGHT && AkoyaColonyBlock.suppliesAir(state))) {
                player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + 25));
                return;
            }
            if (i == AkoyaOysterBedBlock.BUBBLE_HEIGHT || !state.is(Blocks.WATER)) break;
            state = player.level().getBlockState(eyes.below(i + 1));
        }
    }

    private static int yieldOf(ItemStack stack) {
        if (stack.is(ModItems.AKOYA_SHELL.get())) return 1;
        if (stack.is(ModItems.PEARL_FRAGMENT.get())) return 3;
        return 0;
    }

    private static int outputCount(GrindstoneEvent event) {
        var top = event.getTopItem();
        var bottom = event.getBottomItem();
        int a = yieldOf(top);
        int b = yieldOf(bottom);
        if ((a == 0 && !top.isEmpty()) || (b == 0 && !bottom.isEmpty())) return 0;
        return a + b;
    }

    @SubscribeEvent
    public static void preview(GrindstoneEvent.OnPlaceItem event) {
        int count = outputCount(event);
        if (count > 0) {
            event.setOutput(ModItems.PEARLESCENCE.toStack(count));
            event.setXp(0);
        }
    }

    @SubscribeEvent
    public static void grind(GrindstoneEvent.OnTakeItem event) {
        if (outputCount(event) == 0) return;
        event.setXp(0);
        var top = event.getTopItem();
        var bottom = event.getBottomItem();
        if (top.getCount() > 1) event.setNewTopItem(top.copyWithCount(top.getCount() - 1));
        if (bottom.getCount() > 1) event.setNewBottomItem(bottom.copyWithCount(bottom.getCount() - 1));
    }
}
