package dev.buildwithoutreason.deathstats.v1_21_10;

import dev.buildwithoutreason.deathstats.Canvas;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class ScreenCanvas implements Canvas {
    private static final ResourceLocation CLOCK = ResourceLocation.withDefaultNamespace("textures/item/clock_00.png");
    private static final ResourceLocation HEART = ResourceLocation.withDefaultNamespace("hud/heart/full");

    private final GuiGraphics graphics;
    private final Font font;

    public ScreenCanvas(GuiGraphics graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
    }

    @Override
    public void text(String text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color);
    }

    @Override
    public void centeredText(Component text, int center, int y, int color) {
        graphics.drawCenteredString(font, text, center, y, color);
    }

    @Override
    public void largeText(String text, int x, int y, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(2, 2);
        text(text, 0, 0, color);
        graphics.pose().popMatrix();
    }

    @Override
    public void item(ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x, y);
    }

    @Override
    public void clock(int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CLOCK, x, y, 0, 0, 16, 16, 16, 16);
    }

    @Override
    public void heart(int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HEART, x, y, 9, 9);
    }

    @Override
    public void fill(int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, color);
    }

    @Override
    public void gradient(int width, int height, int top, int bottom) {
        graphics.fillGradient(0, 0, width, height, top, bottom);
    }
}
