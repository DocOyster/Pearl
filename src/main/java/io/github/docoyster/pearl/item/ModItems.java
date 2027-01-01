package io.github.docoyster.pearl.item;

import java.util.List;
import io.github.docoyster.pearl.block.ModBlocks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.docoyster.pearl.Pearl;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Pearl.MODID);

    private static final FoodProperties OYSTER_FOOD = new FoodProperties.Builder()
            .nutrition(5).saturationModifier(0.4F).build();

    public static final DeferredItem<Item> AKOYA_OYSTER = ITEMS.registerSimpleItem("akoya_oyster",
            props -> props.food(OYSTER_FOOD));
    public static final DeferredItem<? extends Item> AKOYA_SHELL = ITEMS.registerItem("akoya_shell", GrindableItem::new);
    public static final DeferredItem<Item> AKOYA_PEARL = ITEMS.registerSimpleItem("akoya_pearl");
    public static final DeferredItem<? extends Item> PEARL_FRAGMENT = ITEMS.registerItem("pearl_fragment", GrindableItem::new);
    public static final DeferredItem<Item> PERFECT_AKOYA_PEARL = ITEMS.registerSimpleItem("perfect_akoya_pearl");
    public static final DeferredItem<Item> PEARLESCENCE = ITEMS.registerSimpleItem("pearlescence");
    public static final DeferredItem<Item> AKOYA_PEARL_BRACELET = ITEMS.registerSimpleItem("akoya_pearl_bracelet",
            props -> props.stacksTo(1).component(DataComponents.LORE, hint("tooltip.pearl.breathe")));

    public static final DeferredItem<CopperSieveItem> COPPER_SIEVE = ITEMS.registerItem("copper_sieve",
            CopperSieveItem::new, props -> props.component(DataComponents.LORE, hint("tooltip.pearl.sieve")));

    public static final DeferredItem<CopperOysterTongsItem> COPPER_OYSTER_TONGS =
            ITEMS.registerItem("copper_oyster_tongs", CopperOysterTongsItem::new);

    public static void registerCluster() {
        ITEMS.registerSimpleBlockItem(ModBlocks.AKOYA_SHELL_CLUSTER,
                props -> props.component(DataComponents.LORE, hint("tooltip.pearl.cluster")));
    }

    private static final class GrindableItem extends Item {
        private GrindableItem(Properties props) {
            super(props);
        }

        @Override
        public boolean canGrindstoneRepair(ItemStack stack) {
            return true;
        }
    }

    private static ItemLore hint(String key) {
        return new ItemLore(List.of(Component.translatable(key)));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
