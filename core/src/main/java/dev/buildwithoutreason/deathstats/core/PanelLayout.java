package dev.buildwithoutreason.deathstats.core;

import java.util.Arrays;

/**
 * Arranges the death screen around the statistics: the title, cause of death and score move up, the statistics go below
 * them, and the buttons follow side by side.
 *
 * @param top      where the arrangement starts
 * @param noted    whether a note goes above the statistics
 * @param shown    how many statistics fit
 * @param columnsX where each column starts
 */
public record PanelLayout(int top, boolean noted, int shown, int[] columnsX) {
    public static final int ICON_SPACE = 20;
    public static final int BUTTON_WIDTH = 100;
    private static final int COLUMNS = 2;
    private static final int ROWS = 4;
    private static final int ROW_HEIGHT = 18;
    private static final int NOTE_HEIGHT = 13;
    private static final int GAP = 12;
    private static final int MARGIN = 4;

    /** @param textWidths width of each statistic's text, most important first */
    public static PanelLayout fit(int screenWidth, int screenHeight, boolean noted, int... textWidths) {
        for (int columns = Math.min(COLUMNS, textWidths.length); columns > 0; columns--) {
            int shown = Math.min(textWidths.length, ROWS * columns);
            int[] widths = new int[columns];
            for (int i = 0; i < shown; i++) {
                widths[i % columns] = Math.max(widths[i % columns], ICON_SPACE + textWidths[i]);
            }
            int total = Arrays.stream(widths).sum() + GAP * (columns - 1);
            if (total > screenWidth - 2 * MARGIN) continue;
            int[] x = new int[columns];
            x[0] = (screenWidth - total) / 2;
            for (int i = 1; i < columns; i++) x[i] = x[i - 1] + widths[i - 1] + GAP;
            return new PanelLayout(top(screenHeight), noted, shown, x);
        }
        return new PanelLayout(top(screenHeight), false, 0, new int[0]);
    }

    /** Leaves room for every row while the statistics are on their way, so little moves when they arrive. */
    public static PanelLayout waiting(int screenHeight) {
        return new PanelLayout(top(screenHeight), false, ROWS * COLUMNS, new int[COLUMNS]);
    }

    /** Minecraft makes the screen at least 240 high; in taller ones the arrangement sits a little above the middle. */
    private static int top(int screenHeight) {
        return Math.max(0, (screenHeight - 240) / 3);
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

    public int noteY() {
        return top + 67;
    }

    public int x(int index) {
        return columnsX[index % columnsX.length];
    }

    public int y(int index) {
        return top + 68 + (noted ? NOTE_HEIGHT : 0) + index / columnsX.length * ROW_HEIGHT;
    }

    public int buttonsY() {
        return y(shown - 1) + ROW_HEIGHT + 6;
    }
}
