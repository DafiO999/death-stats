package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.PanelLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Draws a life between the score and the buttons. */
public final class PanelRenderer {
    /** The clock at noon. As an item, it would turn with the time of day. */
    private static final Identifier CLOCK = Identifier.withDefaultNamespace("textures/item/clock_00.png");
    private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/full");
    private static final Component NOTE = Component.translatable("deathstats.partly_recorded");
    private static final int WHITE = 0xFFFFFFFF;
    private static final int YELLOW = 0xFFFFFF55;

    private PanelRenderer() {}

    public static void draw(GuiGraphicsExtractor graphics, Font font, LifeSummary summary, PanelLayout layout) {
        if (layout.noted()) graphics.centeredText(font, NOTE, layout.center(), layout.noteY(), WHITE);
        drawTime(graphics, font, summary.survived(), layout);
        for (int i = 0; i < layout.shown(); i++) {
            var line = summary.lines().get(i);
            int center = layout.centerX(i);
            int x = center - (PanelLayout.ICON_SPACE + font.width(line.value())) / 2;
            int y = layout.y(i);
            if (line.icon().isEmpty()) graphics.blitSprite(GuiPipeline.TEXTURED, HEART, x + 3, y + 3, 9, 9);
            else graphics.item(line.icon(), x, y);
            graphics.text(font, line.value(), x + PanelLayout.ICON_SPACE, y + 4, YELLOW);
            graphics.centeredText(font, line.label(), center, y + 16, WHITE);
        }
    }

    /** The time is twice as large as the rest and centered on its own, with the clock to its left. */
    private static void drawTime(GuiGraphicsExtractor graphics, Font font, LifeSummary.Line survived, PanelLayout layout) {
        int x = layout.center() - font.width(survived.value());
        int y = layout.timeY();
        graphics.blit(GuiPipeline.TEXTURED, CLOCK, x - 20, y, 0, 0, 16, 16, 16, 16);
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(2, 2);
        graphics.text(font, survived.value(), 0, 0, YELLOW);
        pose.popMatrix();
        graphics.centeredText(font, survived.label(), layout.center(), y + 19, WHITE);
    }
}
