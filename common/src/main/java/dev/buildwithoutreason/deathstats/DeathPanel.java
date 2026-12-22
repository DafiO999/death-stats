package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Box;
import dev.buildwithoutreason.deathstats.core.Element;
import dev.buildwithoutreason.deathstats.core.PanelLayout;
import dev.buildwithoutreason.deathstats.core.Settings;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The statistics on one death screen, and where they push the vanilla parts of it. */
public final class DeathPanel {
    /** The mixin into the death screen holds its panel, and the other mixins into it ask for it here. */
    public interface Holder {
        DeathPanel deathstats$panel();
    }

    /** Minecraft lets the player press the buttons after this many ticks, so they shouldn't move much later. */
    private static final int BUTTON_DELAY = 20;
    /** Far enough above the screen to hide a text. */
    private static final int HIDDEN = -1000;

    private boolean asked;
    private LifeSummary summary;
    /** Null while the screen looks as Minecraft made it. */
    private PanelLayout layout;
    private Box title;
    private Box cause;
    private Box score;
    private int screenWidth;
    private Button editButton;
    /** Where Minecraft and other mods put the buttons. The first two are respawn or spectate, then title screen. */
    private final Map<Button, Box> buttons = new LinkedHashMap<>();
    private boolean buttonsMoved;

    /** The screen is set up again whenever the window is resized, but the player died only once. */
    public void open() {
        buttons.clear();
        buttonsMoved = false;
        editButton = null;
        if (asked) return;
        asked = true;
        DeathStats.onDeath();
    }

    /** @return the button that opens the editor, or null if the player doesn't want it */
    public Button editButton(Screen screen, Font font) {
        if (!DeathStats.settings().editButton()) return null;
        Component label = Compat.translatable("deathstats.edit");
        int width = Math.max(40, font.width(label) + 12);
        editButton = Compat.button(label, screen.width - width - 4, 4, width, () -> Menu.show(new LayoutEditor(), screen));
        return editButton;
    }

    /**
     * @param widgets everything on the screen
     * @param cause   the cause of death, or null if it isn't known
     */
    public void arrange(Font font, List<? extends GuiEventListener> widgets, Component title, Component cause, Component score,
                        int width, int height, int ticksOpen) {
        summary = DeathStats.summary();
        screenWidth = width;
        layout = layout(font, width, height, ticksOpen);
        if (layout != null) {
            this.title = text(Element.TITLE, 2 * font.width(title));
            this.cause = text(Element.CAUSE, cause == null ? 0 : font.width(cause));
            this.score = text(Element.SCORE, score == null ? 0 : font.width(score));
        }
        for (GuiEventListener widget : widgets) {
            if (widget instanceof Button && widget != editButton) buttons.computeIfAbsent((Button) widget, Compat::box);
        }
        if (buttons.size() >= 2) moveButtons(height);
    }

    private Box text(Element element, int width) {
        Box box = layout.box(element, width);
        return DeathStats.settings().shows(element) ? box : box.at(box.x, HIDDEN);
    }

    private void moveButtons(int height) {
        if (layout == null) {
            if (buttonsMoved) buttons.forEach(Compat::place);
            buttonsMoved = false;
            return;
        }
        buttonsMoved = true;
        Iterator<Map.Entry<Button, Box>> entries = buttons.entrySet().iterator();
        Map.Entry<Button, Box> first = entries.next();
        Map.Entry<Button, Box> second = entries.next();
        Box row = layout.box(Element.BUTTONS, 0);
        int width = PanelLayout.BUTTON_WIDTH;
        Compat.place(first.getKey(), new Box(row.x, row.y, width, row.height));
        Compat.place(second.getKey(), new Box(row.x + row.width - width, row.y, width, row.height));
        // Buttons that other mods put beside or below Minecraft's stay beside or below them.
        while (entries.hasNext()) {
            Map.Entry<Button, Box> other = entries.next();
            Box box = other.getValue();
            if (box.y + box.height <= first.getValue().y) continue;
            int below = Math.max(0, box.y - second.getValue().y);
            int x = box.x + row.centerX() - screenWidth / 2;
            Compat.place(other.getKey(), box.at(Math.max(0, Math.min(x, screenWidth - box.width)), Math.min(row.y + below, height - box.height)));
        }
    }

    public void draw(Canvas canvas, Font font) {
        if (summary != null && layout != null) PanelRenderer.draw(canvas, font, summary, layout, DeathStats.settings());
    }

    /** The title is drawn at twice the size, so its position is halved. */
    public int titleX(int vanilla) {
        return layout == null ? vanilla : title.centerX() / 2;
    }

    public int titleY(int vanilla) {
        return layout == null ? vanilla : title.y / 2;
    }

    public int causeX(int vanilla) {
        return layout == null ? vanilla : cause.centerX();
    }

    public int causeY(int vanilla) {
        return layout == null ? vanilla : cause.y;
    }

    public int causeEndY(int vanilla) {
        return layout == null ? vanilla : cause.y + 9;
    }

    public int scoreX(int vanilla) {
        return layout == null ? vanilla : score.centerX();
    }

    public int scoreY(int vanilla) {
        return layout == null ? vanilla : score.y;
    }

    /** @return null to leave the screen as Minecraft made it because there is nothing to show */
    private PanelLayout layout(Font font, int width, int height, int ticksOpen) {
        Settings settings = DeathStats.settings();
        if (!settings.enabled()) return null;
        if (summary == null) return ticksOpen < BUTTON_DELAY ? PanelLayout.waiting(settings, width, height) : null;
        return summary.isEmpty() ? null : PanelLayout.fit(settings, width, height, summary.widths(font));
    }
}
