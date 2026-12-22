package dev.buildwithoutreason.deathstats.v1_18_2;

import dev.buildwithoutreason.deathstats.Canvas;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class ScreenCanvas implements Canvas {
    private static final ResourceLocation CLOCK = new ResourceLocation("textures/item/clock_00.png");

    private final PoseStack pose;
    private final Font font;

    public ScreenCanvas(PoseStack pose, Font font) {
        this.pose = pose;
        this.font = font;
    }

    @Override
    public void text(String text, int x, int y, int color) {
        font.drawShadow(pose, text, x, y, color);
    }

    @Override
    public void centeredText(Component text, int center, int y, int color) {
        GuiComponent.drawCenteredString(pose, font, text, center, y, color);
    }

    @Override
    public void largeText(String text, int x, int y, int color) {
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(2, 2, 1);
        text(text, 0, 0, color);
        pose.popPose();
    }

    @Override
    public void item(ItemStack stack, int x, int y) {
        Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(stack, x, y);
    }

    @Override
    public void clock(int x, int y) {
        bind(CLOCK);
        GuiComponent.blit(pose, x, y, 0, 0, 16, 16, 16, 16);
    }

    @Override
    public void heart(int x, int y) {
        bind(GuiComponent.GUI_ICONS_LOCATION);
        GuiComponent.blit(pose, x, y, 52, 0, 9, 9, 256, 256);
    }

    private static void bind(ResourceLocation texture) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    @Override
    public void fill(int x, int y, int width, int height, int color) {
        GuiComponent.fill(pose, x, y, x + width, y + height, color);
    }

    @Override
    public void gradient(int width, int height, int top, int bottom) {
        new Gradient().draw(pose, width, height, top, bottom);
    }

    /** Only screens may draw gradients. */
    private static final class Gradient extends GuiComponent {
        private void draw(PoseStack pose, int width, int height, int top, int bottom) {
            fillGradient(pose, 0, 0, width, height, top, bottom);
        }
    }
}
