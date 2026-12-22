package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Life;
import dev.buildwithoutreason.deathstats.core.PanelLayout;
import dev.buildwithoutreason.deathstats.core.Settings;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** A life as the death screen shows it. */
public final class LifeSummary {
    /** One statistic with its icon and name. */
    static final class Line {
        final String id;
        final Component label;
        final String value;
        private final boolean heart;
        private final ItemStack icon;

        private Line(StatKind kind, int value) {
            id = kind.id;
            label = kind.label();
            this.value = kind.format(value);
            heart = kind.icon == null;
            icon = heart ? ItemStack.EMPTY : stack(kind);
        }

        /** Only the icon, for a list. */
        static Line icon(StatKind kind) {
            return new Line(kind, 0);
        }

        void drawIcon(Canvas canvas, int x, int y) {
            if (heart) canvas.heart(x + 3, y + 3);
            else if (!icon.isEmpty()) canvas.item(icon, x, y);
        }

        int width(Font font) {
            return Math.max(PanelLayout.ICON_SPACE + font.width(value), font.width(label));
        }

        /** Since 26.1, items know what they are only after the first world was opened. Until then there is no icon. */
        private static ItemStack stack(StatKind kind) {
            try {
                return new ItemStack(kind.icon);
            } catch (RuntimeException e) {
                return ItemStack.EMPTY;
            }
        }
    }

    private final boolean empty;
    private final Line survived;
    private final List<Line> lines;
    private final List<Line> moved;

    private LifeSummary(boolean empty, Line survived, List<Line> lines, List<Line> moved) {
        this.empty = empty;
        this.survived = survived;
        this.lines = lines;
        this.moved = moved;
    }

    /** Whether nothing happened in this life. */
    boolean isEmpty() {
        return empty;
    }

    Line survived() {
        return survived;
    }

    /** The other statistics that the player wants to see, most important first. */
    List<Line> lines() {
        return lines;
    }

    /** The statistics that the player moved on their own. */
    List<Line> moved() {
        return moved;
    }

    /** The widths of {@link #lines}, for the layout. */
    int[] widths(Font font) {
        return lines.stream().mapToInt(line -> line.width(font)).toArray();
    }

    static LifeSummary of(Life life, Settings settings) {
        return make(life, settings, false);
    }

    /**
     * Every statistic that the player wants to see, with an example where there is no number.
     *
     * @param life the life to take numbers from, or null
     */
    static LifeSummary example(Life life, Settings settings) {
        return make(life, settings, true);
    }

    private static LifeSummary make(Life life, Settings settings, boolean examples) {
        List<Line> lines = new ArrayList<>();
        List<Line> moved = new ArrayList<>();
        int time = value(StatKind.survived(), life, examples);
        boolean empty = time < 20;
        for (String id : settings.ordered(StatKind.ids())) {
            StatKind kind = StatKind.all().get(id);
            int value = value(kind, life, examples);
            if (value > 0) empty = false;
            if (!settings.shows(id, kind.usual) || value == 0 && !settings.zeros()) continue;
            (settings.place(id) == null ? lines : moved).add(new Line(kind, value));
        }
        return new LifeSummary(empty, new Line(StatKind.survived(), time), lines, moved);
    }

    private static int value(StatKind kind, Life life, boolean examples) {
        int value = life == null ? 0 : kind.in(life);
        return value == 0 && examples ? kind.example() : value;
    }
}
