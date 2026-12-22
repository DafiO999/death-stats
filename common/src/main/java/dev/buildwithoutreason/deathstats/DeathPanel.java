package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.PanelLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.ArrayList;
import java.util.List;

/** The statistics on one death screen, and where they push the vanilla parts of it. */
public final class DeathPanel {
    /** The mixin into the death screen holds its panel, and the other mixins into it ask for it here. */
    public interface Holder {
        DeathPanel deathstats$panel();
    }

    /** Minecraft lets the player press the buttons after this many ticks, so they shouldn't move much later. */
    private static final int BUTTON_DELAY = 20;

    private boolean asked;
    private LifeSummary summary;
    /** Null while the screen looks as Minecraft made it. */
    private PanelLayout layout;

    /** The screen is set up again whenever the window is resized, but the player died only once. */
    public void open() {
        if (asked) return;
        asked = true;
        DeathStats.onDeath();
    }

    /** @param widgets everything on the screen; its first two buttons are respawn or spectate, then title screen */
    public void arrange(Font font, List<? extends GuiEventListener> widgets, int width, int height, int ticksOpen) {
        summary = DeathStats.summary();
        layout = layout(font, width, height, ticksOpen);
        List<Button> buttons = new ArrayList<>();
        for (GuiEventListener widget : widgets) {
            if (widget instanceof Button) buttons.add((Button) widget);
        }
        if (buttons.size() < 2) return;
        if (layout == null) {
            Compat.place(buttons.get(0), width / 2 - 100, height / 4 + 72, 200);
            Compat.place(buttons.get(1), width / 2 - 100, height / 4 + 96, 200);
        } else {
            int buttonWidth = PanelLayout.BUTTON_WIDTH;
            Compat.place(buttons.get(0), width / 2 - 2 - buttonWidth, layout.buttonsY(), buttonWidth);
            Compat.place(buttons.get(1), width / 2 + 2, layout.buttonsY(), buttonWidth);
        }
    }

    public void draw(Canvas canvas, Font font) {
        if (summary != null && layout != null) PanelRenderer.draw(canvas, font, summary, layout);
    }

    /** The title is drawn at twice the size, so its position is halved. */
    public int titleY(int vanilla) {
        return layout == null ? vanilla : layout.titleY() / 2;
    }

    public int causeY(int vanilla) {
        return layout == null ? vanilla : layout.causeY();
    }

    public int causeEndY(int vanilla) {
        return layout == null ? vanilla : layout.causeY() + 9;
    }

    public int scoreY(int vanilla) {
        return layout == null ? vanilla : layout.scoreY();
    }

    /** @return null to leave the screen as Minecraft made it because there is nothing to show */
    private PanelLayout layout(Font font, int width, int height, int ticksOpen) {
        if (summary == null) return ticksOpen < BUTTON_DELAY ? PanelLayout.waiting(width, height) : null;
        if (summary.isEmpty()) return null;
        return PanelLayout.fit(width, height, summary.lines().stream()
                .mapToInt(line -> Math.max(PanelLayout.ICON_SPACE + font.width(line.value()), font.width(line.label())))
                .toArray());
    }
}
