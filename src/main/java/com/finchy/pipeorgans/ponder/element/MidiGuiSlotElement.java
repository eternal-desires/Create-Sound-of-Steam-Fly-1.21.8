package com.finchy.pipeorgans.ponder.element;

import com.finchy.pipeorgans.PipeOrgans;
import org.joml.Matrix3x2fStack;
import net.minecraft.client.renderer.RenderPipelines;
import com.zurrtum.create.client.catnip.gui.element.GuiGameElement;
import com.zurrtum.create.client.catnip.gui.element.ScreenElement;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.client.ponder.foundation.PonderScene;
import com.zurrtum.create.client.ponder.foundation.element.AnimatedOverlayElementBase;
import com.zurrtum.create.client.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class MidiGuiSlotElement extends AnimatedOverlayElementBase {
    private final Vec3 sceneSpace;
    private final Pointing direction;
    public ItemStack item;
    private final int channel;

    private static final MidiGuiSlotSprite SPRITE = new MidiGuiSlotSprite();

    public MidiGuiSlotElement(Vec3 sceneSpace, Pointing direction, ItemStack item, int channel) {
        this.sceneSpace = sceneSpace;
        this.direction = direction;
        this.item = item;
        this.channel = channel;
    }

    @Override
    public void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks, float fade) {
        int width = MidiGuiSlotSprite.width+2;
        int height = MidiGuiSlotSprite.height+2;

        float xFade = direction == Pointing.RIGHT ? -1 : direction == Pointing.LEFT ? 1 : 0;
        float yFade = direction == Pointing.DOWN ? -1 : direction == Pointing.UP ? 1 : 0;
        xFade *= 10 * (1 - fade);
        yFade *= 10 * (1 - fade);

        if (fade < 1 / 16f)
            return;
        Vec2 sceneToScreen = scene.getTransform()
                .sceneToScreen(sceneSpace, partialTicks);

        Matrix3x2fStack poseStack = graphics.pose();
        poseStack.pushMatrix();
        poseStack.translate(sceneToScreen.x + xFade, sceneToScreen.y + yFade);

        PonderUI.renderSpeechBox(graphics, 0, 0, width, height, false, direction, true);
        poseStack.pushMatrix();
        SPRITE.render(graphics, 1, 1);
        poseStack.popMatrix();

        graphics.drawString(Minecraft.getInstance().font, String.valueOf(channel), 7, 6, 0xFFFFFFFF);

        if (!item.isEmpty()) {
            GuiGameElement.of(item)
                    .<GuiGameElement.GuiRenderBuilder>at(21, 2)
                    .render(graphics);
        }

        poseStack.popMatrix();
    }

    private static class MidiGuiSlotSprite implements ScreenElement {
        private static final ResourceLocation SPRITE_ATLAS = PipeOrgans.asResource("textures/ponder/ponder_sprites.png");
        private static final int SPRITE_ATLAS_SIZE = 64;
        private static final int width = 37;
        private static final int height = 18;

        @Override
        public void render(GuiGraphics graphics, int x, int y) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, SPRITE_ATLAS, x, y, 0, 0, width, height, SPRITE_ATLAS_SIZE, SPRITE_ATLAS_SIZE);
        }
    }
}