package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.PanelLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;

import java.util.List;

/** Decides where the parts of the death screen go, the same way on every Minecraft version. */
public final class DeathScreenArranger {
    /** Minecraft lets the player press the buttons after this many ticks, so they shouldn't move much later. */
    private static final int BUTTON_DELAY = 20;

    private DeathScreenArranger() {}

    /** @return the arrangement, or null to leave the screen as Minecraft made it because there is nothing to show */
    public static PanelLayout arrange(Font font, LifeSummary summary, int width, int height, int ticksOpen) {
        if (summary == null) return ticksOpen < BUTTON_DELAY ? PanelLayout.waiting(width, height) : null;
        if (summary.isEmpty()) return null;
        return PanelLayout.fit(width, height, summary.partial(), summary.lines().stream()
                .mapToInt(line -> Math.max(PanelLayout.ICON_SPACE + font.width(line.value()), font.width(line.label())))
                .toArray());
    }

    /** @param buttons respawn or spectate, then title screen */
    public static void moveButtons(List<Button> buttons, PanelLayout layout, int width, int height) {
        if (buttons.size() < 2) return;
        var respawn = buttons.get(0);
        var quit = buttons.get(1);
        if (layout == null) {
            place(respawn, width / 2 - 100, height / 4 + 72, 200);
            place(quit, width / 2 - 100, height / 4 + 96, 200);
        } else {
            place(respawn, width / 2 - 2 - PanelLayout.BUTTON_WIDTH, layout.buttonsY(), PanelLayout.BUTTON_WIDTH);
            place(quit, width / 2 + 2, layout.buttonsY(), PanelLayout.BUTTON_WIDTH);
        }
    }

    private static void place(Button button, int x, int y, int width) {
        button.setPosition(x, y);
        button.setWidth(width);
    }
}
