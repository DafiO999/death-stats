package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.PanelLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/** Draws a life above the death screen's title. */
public final class PanelRenderer {
    private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/full");
    private static final int WHITE = 0xFFFFFFFF;

    private PanelRenderer() {}

    public static void draw(GuiGraphicsExtractor graphics, Font font, LifeSummary summary, int width) {
        var lines = summary.lines();
        var layout = PanelLayout.fit(width, lines.stream().mapToInt(line -> font.width(line.text())).toArray());
        if (layout.shown() == 0) return;
        graphics.centeredText(font, summary.heading(), width / 2, PanelLayout.HEADING_Y, WHITE);
        for (int i = 0; i < layout.shown(); i++) {
            var line = lines.get(i);
            int x = layout.x(i);
            int y = layout.y(i);
            if (line.icon().isEmpty()) graphics.blitSprite(GuiPipeline.TEXTURED, HEART, x + 3, y + 3, 9, 9);
            else graphics.item(line.icon(), x, y);
            graphics.text(font, line.text(), x + PanelLayout.ICON_SPACE, y + 4, WHITE);
        }
    }
}
