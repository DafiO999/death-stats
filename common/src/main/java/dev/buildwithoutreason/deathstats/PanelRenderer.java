package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Box;
import dev.buildwithoutreason.deathstats.core.Element;
import dev.buildwithoutreason.deathstats.core.PanelLayout;
import dev.buildwithoutreason.deathstats.core.Settings;
import net.minecraft.client.gui.Font;

/** Draws a life onto the death screen. */
final class PanelRenderer {
    static final int WHITE = 0xFFFFFFFF;
    static final int YELLOW = 0xFFFFFF55;
    static final int GOLD = 0xFFFFAA00;
    /** The clock to the left of the time. The same space to its right keeps the time in the middle. */
    private static final int CLOCK_SPACE = 20;

    private PanelRenderer() {}

    static void draw(Canvas canvas, Font font, LifeSummary summary, PanelLayout layout, Settings settings) {
        if (settings.shows(Element.SURVIVED)) drawTime(canvas, font, summary.survived(), survived(font, summary, layout));
        for (int i = 0; i < layout.shown(); i++) {
            LifeSummary.Line line = summary.lines().get(i);
            drawLine(canvas, font, line, layout.cell(i, line.width(font)));
        }
        for (LifeSummary.Line line : summary.moved()) drawLine(canvas, font, line, layout.moved(line.id, line.width(font)));
    }

    /** Where the time survived goes. */
    static Box survived(Font font, LifeSummary summary, PanelLayout layout) {
        return layout.box(Element.SURVIVED, survivedWidth(font, summary));
    }

    static int survivedWidth(Font font, LifeSummary summary) {
        return Math.max(2 * (CLOCK_SPACE + font.width(summary.survived().value)), font.width(summary.survived().label));
    }

    private static void drawLine(Canvas canvas, Font font, LifeSummary.Line line, Box box) {
        int center = box.centerX();
        int x = center - (PanelLayout.ICON_SPACE + line.valueWidth(font)) / 2;
        line.drawIcon(canvas, x, box.y);
        line.drawValue(canvas, font, x + PanelLayout.ICON_SPACE, box.y + 4);
        canvas.centeredText(line.label, center, box.y + 16, WHITE);
    }

    /** The time is twice as large as the rest and centered on its own, with the clock to its left. */
    private static void drawTime(Canvas canvas, Font font, LifeSummary.Line survived, Box box) {
        int x = box.centerX() - font.width(survived.value);
        canvas.clock(x - CLOCK_SPACE, box.y);
        canvas.largeText(survived.value, x, box.y, YELLOW);
        canvas.centeredText(survived.label, box.centerX(), box.y + 19, survived.record ? GOLD : WHITE);
    }
}
