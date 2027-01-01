package io.github.docoyster.pearl.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import io.github.docoyster.pearl.block.AkoyaColonyBlock;
import io.github.docoyster.pearl.block.ModBlocks;

public final class CopperOysterTongsItem extends Item {
    public CopperOysterTongsItem(Properties properties) {
        super(properties.durability(128).enchantable(14));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        var pos = context.getClickedPos();
        var state = context.getLevel().getBlockState(pos);
        if (player == null || (!AkoyaColonyBlock.isMature(state) && !state.is(ModBlocks.AKOYA_OYSTER_BED.get()))) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            var catchStack = harvest(level, pos, true);
            if (catchStack.isEmpty()) return InteractionResult.FAIL;
            player.getInventory().placeItemBackInInventory(catchStack);
            context.getItemInHand().hurtAndBreak(1, player, context.getHand());
        }
        return InteractionResult.SUCCESS;
    }

    // Re-read and reset before giving out items so two harvesters cannot claim the same oysters.
    private static ItemStack harvest(ServerLevel level, BlockPos pos, boolean allowWild) {
        var state = level.getBlockState(pos);
        boolean wild = allowWild && state.is(ModBlocks.AKOYA_OYSTER_BED.get());
        if (!wild && !AkoyaColonyBlock.isMature(state)) return ItemStack.EMPTY;
        var next = wild ? Blocks.SAND.defaultBlockState() : state.setValue(AkoyaColonyBlock.AGE, 0);
        if (!level.setBlockAndUpdate(pos, next)) return ItemStack.EMPTY;
        level.playSound(null, pos, SoundEvents.COPPER_STEP, SoundSource.BLOCKS, 1.0F, 1.0F);
        return new ItemStack(ModItems.AKOYA_OYSTER.get(), wild ? 1 : 2);
    }

    public static void registerDispenser() {
        DispenserBlock.registerBehavior(ModItems.COPPER_OYSTER_TONGS.get(), new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                var pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                var oysters = harvest(source.level(), pos, false);
                setSuccess(!oysters.isEmpty());
                if (!oysters.isEmpty()) {
                    Block.popResource(source.level(), pos, oysters);
                    stack.hurtAndBreak(1, source.level(), null, item -> {});
                }
                return stack;
            }
        });
    }
}
