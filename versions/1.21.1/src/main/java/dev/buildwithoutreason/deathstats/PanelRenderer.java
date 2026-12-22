package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.PanelLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Draws a life between the score and the buttons. */
public final class PanelRenderer {
    /** The clock at noon. As an item, it would turn with the time of day. */
    private static final ResourceLocation CLOCK = ResourceLocation.withDefaultNamespace("textures/item/clock_00.png");
    private static final ResourceLocation HEART = ResourceLocation.withDefaultNamespace("hud/heart/full");
    private static final Component NOTE = Component.translatable("deathstats.partly_recorded");
    private static final int WHITE = 0xFFFFFFFF;
    private static final int YELLOW = 0xFFFFFF55;

    private PanelRenderer() {}

    public static void draw(GuiGraphics graphics, Font font, LifeSummary summary, PanelLayout layout) {
        if (layout.noted()) graphics.drawCenteredString(font, NOTE, layout.center(), layout.noteY(), WHITE);
        drawTime(graphics, font, summary.survived(), layout);
        for (int i = 0; i < layout.shown(); i++) {
            var line = summary.lines().get(i);
            int center = layout.centerX(i);
            int x = center - (PanelLayout.ICON_SPACE + font.width(line.value())) / 2;
            int y = layout.y(i);
            if (line.icon().isEmpty()) graphics.blitSprite(HEART, x + 3, y + 3, 9, 9);
            else graphics.renderItem(line.icon(), x, y);
            graphics.drawString(font, line.value(), x + PanelLayout.ICON_SPACE, y + 4, YELLOW);
            graphics.drawCenteredString(font, line.label(), center, y + 16, WHITE);
        }
    }

    /** The time is twice as large as the rest and centered on its own, with the clock to its left. */
    private static void drawTime(GuiGraphics graphics, Font font, LifeSummary.Line survived, PanelLayout layout) {
        int x = layout.center() - font.width(survived.value());
        int y = layout.timeY();
        graphics.blit(CLOCK, x - 20, y, 0, 0, 16, 16, 16, 16);
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(2, 2, 1);
        graphics.drawString(font, survived.value(), 0, 0, YELLOW);
        pose.popPose();
        graphics.drawCenteredString(font, survived.label(), layout.center(), y + 19, WHITE);
    }
}
