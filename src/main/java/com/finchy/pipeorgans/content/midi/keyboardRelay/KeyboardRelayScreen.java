package com.finchy.pipeorgans.content.midi.keyboardRelay;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import com.zurrtum.create.foundation.gui.menu.MenuType;
import net.minecraft.client.renderer.RenderPipelines;
import com.finchy.pipeorgans.client.POScreens;
import net.minecraft.client.renderer.RenderPipelines;
import com.finchy.pipeorgans.PipeOrgans;
import net.minecraft.client.renderer.RenderPipelines;
import com.finchy.pipeorgans.init.AllBlocks;
import net.minecraft.client.renderer.RenderPipelines;
import com.zurrtum.create.client.foundation.gui.AllGuiTextures;
import net.minecraft.client.renderer.RenderPipelines;
import com.zurrtum.create.client.foundation.gui.menu.AbstractSimiContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import com.zurrtum.create.client.catnip.gui.element.GuiGameElement;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.ItemStack;

@net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)
public class KeyboardRelayScreen extends AbstractSimiContainerScreen<KeyboardRelayMenu> {

    public static KeyboardRelayScreen create(Minecraft mc, MenuType<KeyboardRelayBlockEntity> type, int syncId, Inventory inventory, Component title, RegistryFriendlyByteBuf extraData) {
        KeyboardRelayBlockEntity be = POScreens.readHolder(mc, extraData, KeyboardRelayBlockEntity.class);
        return be == null ? null : type.create(KeyboardRelayScreen::new, syncId, inventory, title, be);
    }

    private static final ResourceLocation GUI_TEXTURE = PipeOrgans.asResource("textures/gui/keyboard_relay.png");
    private static final int GUI_WIDTH = 193;
    private static final int GUI_HEIGHT = 139;

    private final ItemStack renderedItem = AllBlocks.KEYBOARD_RELAY.asStack();

    public KeyboardRelayScreen(KeyboardRelayMenu container, Inventory inv, Component title) {
        super(container, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        setWindowSize(GUI_WIDTH, GUI_HEIGHT + 4 + AllGuiTextures.PLAYER_INVENTORY.getHeight());
        setWindowOffset(-11, 8);
        super.init();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, (177-font.width(title))/2, 4, 0xFF505050, false);
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int invX = getLeftOfCentered(AllGuiTextures.PLAYER_INVENTORY.getWidth())-15;
        int invY = topPos + GUI_HEIGHT + 4;
        renderPlayerInventory(pGuiGraphics, invX, invY);

        pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);

        GuiGameElement.of(renderedItem)
                .<GuiGameElement.GuiRenderBuilder>at(leftPos + GUI_WIDTH, topPos + GUI_HEIGHT - 40, -200)
                .scale(3)
                .render(pGuiGraphics);
    }
}
