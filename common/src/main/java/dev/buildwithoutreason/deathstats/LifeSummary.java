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
        private static final String STAR = "\u2605";
        private static final int STAR_GAP = 3;

        final String id;
        final Component label;
        final String value;
        /** Whether the value is higher than in every life before. */
        final boolean record;
        private final boolean heart;
        private final ItemStack icon;

        private Line(StatKind kind, int value, boolean record) {
            id = kind.id;
            label = record && kind == StatKind.survived()
                    ? Compat.literal(STAR + " " + Compat.translatable("deathstats.longest_life").getString()) : kind.label();
            this.value = kind.format(value);
            this.record = record;
            heart = kind.heart;
            icon = heart ? ItemStack.EMPTY : stack(kind);
        }

        /** Only the icon, for a list. */
        static Line icon(StatKind kind) {
            return new Line(kind, 0, false);
        }

        void drawIcon(Canvas canvas, int x, int y) {
            if (heart) canvas.heart(x + 3, y + 3);
            else if (!icon.isEmpty()) canvas.item(icon, x, y);
        }

        /** Draws the value, with a star after it if it is a record. */
        void drawValue(Canvas canvas, Font font, int x, int y) {
            canvas.text(value, x, y, PanelRenderer.YELLOW);
            if (record) canvas.text(STAR, x + font.width(value) + STAR_GAP, y, PanelRenderer.GOLD);
        }

        int valueWidth(Font font) {
            return font.width(value) + (record ? STAR_GAP + font.width(STAR) : 0);
        }

        int width(Font font) {
            return Math.max(PanelLayout.ICON_SPACE + valueWidth(font), font.width(label));
        }

        /** Since 26.1, items know what they are only after the first world was opened. Until then there is no icon. */
        private static ItemStack stack(StatKind kind) {
            try {
                return new ItemStack(kind.icon());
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
            (settings.place(id) == null ? lines : moved).add(line(kind, value, life, settings));
        }
        return new LifeSummary(empty, line(StatKind.survived(), time, life, settings), lines, moved);
    }

    private static Line line(StatKind kind, int value, Life life, Settings settings) {
        // An example is no record, so this looks at the life itself.
        return new Line(kind, value, settings.records() && life != null && life.isRecord(kind.id, kind.in(life)));
    }

    private static int value(StatKind kind, Life life, boolean examples) {
        int value = life == null ? 0 : kind.in(life);
        return value == 0 && examples ? kind.example() : value;
    }
}
