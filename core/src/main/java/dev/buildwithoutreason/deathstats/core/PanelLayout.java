package dev.buildwithoutreason.deathstats.core;

import java.util.Arrays;

/**
 * Fits the statistics above the death screen's title, the one part of the screen without chat, hearts or the hotbar
 * showing through.
 *
 * @param shown    how many statistics fit
 * @param columnsX where each column starts
 */
public record PanelLayout(int shown, int[] columnsX) {
    public static final int HEADING_Y = 6;
    public static final int ICON_SPACE = 20;
    private static final int FIRST_ROW_Y = 18;
    private static final int ROW_HEIGHT = 18;
    /** The title starts at 60 at every window size, which leaves room for two rows. */
    private static final int ROWS = 2;
    private static final int MAX_COLUMNS = 4;
    private static final int GAP = 8;
    private static final int MARGIN = 4;

    /** @param textWidths width of each statistic's text, most important first */
    public static PanelLayout fit(int screenWidth, int... textWidths) {
        for (int columns = Math.min(MAX_COLUMNS, textWidths.length); columns > 0; columns--) {
            int shown = Math.min(textWidths.length, ROWS * columns);
            int[] widths = new int[columns];
            for (int i = 0; i < shown; i++) {
                widths[i % columns] = Math.max(widths[i % columns], ICON_SPACE + textWidths[i]);
            }
            int total = Arrays.stream(widths).sum() + GAP * (columns - 1);
            // Two short rows look better than one that runs across the whole screen.
            boolean lonelyRow = columns == textWidths.length && columns > 2;
            if (total > screenWidth - 2 * MARGIN || lonelyRow) continue;
            int[] x = new int[columns];
            x[0] = (screenWidth - total) / 2;
            for (int i = 1; i < columns; i++) x[i] = x[i - 1] + widths[i - 1] + GAP;
            return new PanelLayout(shown, x);
        }
        return new PanelLayout(0, new int[0]);
    }

    public int x(int index) {
        return columnsX[index % columnsX.length];
    }

    public int y(int index) {
        return FIRST_ROW_Y + index / columnsX.length * ROW_HEIGHT;
    }
}
