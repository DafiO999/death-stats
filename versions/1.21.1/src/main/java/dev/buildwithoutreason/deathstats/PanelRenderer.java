package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.PanelLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Draws a life between the score and the buttons. */
public final class PanelRenderer {
    private static final ResourceLocation HEART = ResourceLocation.withDefaultNamespace("hud/heart/full");
    private static final Component NOTE = Component.translatable("deathstats.partly_recorded");
    private static final int WHITE = 0xFFFFFFFF;

    private PanelRenderer() {}

    public static void draw(GuiGraphics graphics, Font font, LifeSummary summary, PanelLayout layout, int width) {
        if (layout.noted()) graphics.drawCenteredString(font, NOTE, width / 2, layout.noteY(), WHITE);
        for (int i = 0; i < layout.shown(); i++) {
            var line = summary.lines().get(i);
            int x = layout.x(i);
            int y = layout.y(i);
            if (line.icon().isEmpty()) graphics.blitSprite(HEART, x + 3, y + 3, 9, 9);
            else graphics.renderItem(line.icon(), x, y);
            graphics.drawString(font, line.text(), x + PanelLayout.ICON_SPACE, y + 4, WHITE);
        }
    }
}
