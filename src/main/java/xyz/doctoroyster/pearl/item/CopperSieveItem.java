package xyz.doctoroyster.pearl.item;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import xyz.doctoroyster.pearl.ModSounds;
import xyz.doctoroyster.pearl.menu.SieveMenu;

public final class CopperSieveItem extends Item {
    public CopperSieveItem(Properties properties) {
        super(properties.durability(8));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player.openMenu(new SimpleMenuProvider(
                (id, inventory, owner) -> new SieveMenu(id, inventory, hand),
                player.getItemInHand(hand).getHoverName())).isPresent()) {
            level.playSound(null, player.blockPosition(), ModSounds.SIEVE_OPEN.get(), SoundSource.PLAYERS, 0.4F, 1.14F);
        }
        return InteractionResult.SUCCESS;
    }
}
