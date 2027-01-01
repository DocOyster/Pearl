package io.github.docoyster.pearl.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.docoyster.pearl.block.ModBlocks;
import io.github.docoyster.pearl.Pearl;

public final class ModCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Pearl.MODID);

    public static void register(IEventBus eventBus) {
        TABS.register("pearl", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.pearl"))
                .icon(ModItems.AKOYA_PEARL::toStack)
                .displayItems((parameters, output) -> {
                    output.accept(ModBlocks.AKOYA_OYSTER_BED.get());
                    output.accept(ModItems.AKOYA_OYSTER.get());
                    output.accept(ModItems.AKOYA_SHELL.get());
                    output.accept(ModBlocks.AKOYA_SHELL_CLUSTER.get());
                    output.accept(ModItems.COPPER_OYSTER_TONGS.get());
                    output.accept(ModItems.AKOYA_PEARL.get());
                    output.accept(ModItems.PEARL_FRAGMENT.get());
                    output.accept(ModItems.COPPER_SIEVE.get());
                    output.accept(ModItems.PERFECT_AKOYA_PEARL.get());
                    output.accept(ModItems.AKOYA_PEARL_BRACELET.get());
                    output.accept(ModItems.PEARLESCENCE.get());
                    for (var family : ModBlocks.NACRE) {
                        output.accept(family.base().get());
                        output.accept(family.stairs().get());
                        output.accept(family.slab().get());
                        output.accept(family.wall().get());
                    }
                }).build());
        TABS.register(eventBus);
    }
}
