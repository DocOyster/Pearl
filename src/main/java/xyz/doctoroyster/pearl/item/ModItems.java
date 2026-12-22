package xyz.doctoroyster.pearl.item;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import xyz.doctoroyster.pearl.Pearl;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Pearl.MODID);

    private static final FoodProperties OYSTER_FOOD = new FoodProperties.Builder()
            .nutrition(5).saturationModifier(0.4F).build();

    public static final DeferredItem<Item> AKOYA_OYSTER = ITEMS.registerSimpleItem("akoya_oyster",
            props -> props.food(OYSTER_FOOD).component(DataComponents.LORE, hint("tooltip.pearl.shuck")));
    public static final DeferredItem<Item> AKOYA_SHELL = ITEMS.registerSimpleItem("akoya_shell");
    public static final DeferredItem<Item> AKOYA_PEARL = ITEMS.registerSimpleItem("akoya_pearl",
            props -> props.component(DataComponents.LORE, hint("tooltip.pearl.crush")));
    public static final DeferredItem<Item> PEARL_FRAGMENT = ITEMS.registerSimpleItem("pearl_fragment");

    private static ItemLore hint(String key) {
        return new ItemLore(List.of(Component.translatable(key)));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
