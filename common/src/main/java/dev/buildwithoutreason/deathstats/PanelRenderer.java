package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.PanelLayout;
import net.minecraft.client.gui.Font;

/** Draws a life between the score and the buttons. */
final class PanelRenderer {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int YELLOW = 0xFFFFFF55;

    private PanelRenderer() {}

    static void draw(Canvas canvas, Font font, LifeSummary summary, PanelLayout layout) {
        drawTime(canvas, font, summary.survived(), layout);
        for (int i = 0; i < layout.shown(); i++) {
            LifeSummary.Line line = summary.lines().get(i);
            int center = layout.centerX(i);
            int x = center - (PanelLayout.ICON_SPACE + font.width(line.value())) / 2;
            int y = layout.y(i);
            if (line.icon().isEmpty()) canvas.heart(x + 3, y + 3);
            else canvas.item(line.icon(), x, y);
            canvas.text(line.value(), x + PanelLayout.ICON_SPACE, y + 4, YELLOW);
            canvas.centeredText(line.label(), center, y + 16, WHITE);
        }
    }

    /** The time is twice as large as the rest and centered on its own, with the clock to its left. */
    private static void drawTime(Canvas canvas, Font font, LifeSummary.Line survived, PanelLayout layout) {
        int x = layout.center() - font.width(survived.value());
        int y = layout.timeY();
        canvas.clock(x - 20, y);
        canvas.largeText(survived.value(), x, y, YELLOW);
        canvas.centeredText(survived.label(), layout.center(), y + 19, WHITE);
    }
}
