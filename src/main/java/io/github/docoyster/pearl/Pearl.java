package io.github.docoyster.pearl;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import io.github.docoyster.pearl.item.CopperOysterTongsItem;
import net.neoforged.fml.common.Mod;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.item.ModCreativeModeTabs;
import io.github.docoyster.pearl.item.ModItems;
import io.github.docoyster.pearl.menu.SieveMenu;
import io.github.docoyster.pearl.recipe.PearlRecipe;
import io.github.docoyster.pearl.worldgen.ModWorldgen;

@Mod(Pearl.MODID)
public class Pearl {
    public static final String MODID = "pearl";

    public Pearl(IEventBus modEventBus) {
        ModSounds.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModWorldgen.FEATURES.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        PearlRecipe.register(modEventBus);
        SieveMenu.register(modEventBus);
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(CopperOysterTongsItem::registerDispenser));
    }
}
