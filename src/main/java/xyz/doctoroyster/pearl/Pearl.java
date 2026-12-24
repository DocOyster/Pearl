package xyz.doctoroyster.pearl;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import xyz.doctoroyster.pearl.block.ModBlocks;
import xyz.doctoroyster.pearl.item.ModCreativeModeTabs;
import xyz.doctoroyster.pearl.item.ModItems;
import xyz.doctoroyster.pearl.menu.SieveMenu;
import xyz.doctoroyster.pearl.recipe.PearlRecipe;

@Mod(Pearl.MODID)
public class Pearl {
    public static final String MODID = "pearl";

    public Pearl(IEventBus modEventBus) {
        ModSounds.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        PearlRecipe.register(modEventBus);
        SieveMenu.register(modEventBus);
    }
}
