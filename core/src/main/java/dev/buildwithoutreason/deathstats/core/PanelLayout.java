package dev.buildwithoutreason.deathstats.core;

import java.util.Arrays;

/**
 * Arranges the death screen around the statistics: the title, cause of death and score move up, the time survived goes
 * below them in large text, then the other statistics in centered cells, and the buttons follow side by side.
 */
public final class PanelLayout {
    /** A cell has an icon and the value in its first line and the name in its second. */
    public static final int ICON_SPACE = 18;
    public static final int BUTTON_WIDTH = 100;
    private static final int COLUMNS = 3;
    private static final int ROWS = 2;
    private static final int ROW_HEIGHT = 30;
    private static final int TIME_HEIGHT = 34;
    private static final int GAP = 16;
    private static final int SMALLEST_GAP = 4;
    private static final int MARGIN = 4;

    private final int center;
    private final int top;
    private final int shown;
    private final int columns;
    private final int pitch;

    private PanelLayout(int center, int top, int shown, int columns, int pitch) {
        this.center = center;
        this.top = top;
        this.shown = shown;
        this.columns = columns;
        this.pitch = pitch;
    }

    /** @param cellWidths width of each statistic, most important first */
    public static PanelLayout fit(int screenWidth, int screenHeight, int... cellWidths) {
        for (int columns = COLUMNS; columns > 0; columns--) {
            int shown = Math.min(cellWidths.length, ROWS * columns);
            int widest = Arrays.stream(cellWidths, 0, shown).max().orElse(0);
            int space = screenWidth - 2 * MARGIN - widest;
            int pitch = columns == 1 ? 0 : Math.min(widest + GAP, space / (columns - 1));
            if (space < 0 || columns > 1 && pitch < widest + SMALLEST_GAP) continue;
            return new PanelLayout(screenWidth / 2, top(screenHeight), shown, columns, pitch);
        }
        return new PanelLayout(screenWidth / 2, top(screenHeight), 0, 1, 0);
    }

    /** Leaves room for every row while the statistics are on their way, so little moves when they arrive. */
    public static PanelLayout waiting(int screenWidth, int screenHeight) {
        return new PanelLayout(screenWidth / 2, top(screenHeight), ROWS * COLUMNS, COLUMNS, 0);
    }

    /** Minecraft makes the screen at least 240 high; in taller ones the arrangement sits a little above the middle. */
    private static int top(int screenHeight) {
        return Math.max(0, (screenHeight - 240) / 3);
    }

    /** The middle of the screen. */
    public int center() {
        return center;
    }

    /** How many statistics fit below the time survived. */
    public int shown() {
        return shown;
    }

    /** How many of them go in a full row. */
    public int columns() {
        return columns;
    }

    public int titleY() {
        return top + 14;
    }

    public int causeY() {
        return top + 38;
    }

    public int scoreY() {
        return top + 50;
    }

    public int timeY() {
        return top + 68;
    }

    /** The middle of a cell. Rows that aren't full are centered too. */
    public int centerX(int index) {
        int inRow = Math.min(columns, shown - index / columns * columns);
        return center - (inRow - 1) * pitch / 2 + index % columns * pitch;
    }

    public int y(int index) {
        return timeY() + TIME_HEIGHT + index / columns * ROW_HEIGHT;
    }

    public int buttonsY() {
        int rows = (shown + columns - 1) / columns;
        return timeY() + TIME_HEIGHT + rows * ROW_HEIGHT + 4;
    }
}
