package io.github.docoyster.pearl.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import io.github.docoyster.pearl.Pearl;
import io.github.docoyster.pearl.menu.SieveMenu;

@EventBusSubscriber(modid = Pearl.MODID, value = Dist.CLIENT)
public final class SieveScreen extends AbstractContainerScreen<SieveMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Pearl.MODID, "textures/gui/copper_sieve.png");
    private Button shake;

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.register(SieveMenu.TYPE.get(), SieveScreen::new);
    }

    public SieveScreen(SieveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 248;
        imageHeight = 236;
    }

    @Override
    protected void init() {
        super.init();
        shake = addRenderableWidget(Button.builder(Component.translatable("gui.pearl.shake"), button -> {
            if (menu.canShake()) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SieveMenu.SHAKE);
        }).bounds(leftPos + 163, topPos + 67, 76, 20).build());
        shake.active = menu.canShake();
    }

    @Override
    protected void containerTick() {
        shake.active = menu.canShake();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float tick, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0,
                imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // Only the Shake button needs a label.
    }
}
