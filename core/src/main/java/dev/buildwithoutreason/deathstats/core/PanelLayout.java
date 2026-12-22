package dev.buildwithoutreason.deathstats.core;

import java.util.Arrays;

/**
 * Arranges the death screen around the statistics: the title, cause of death and score move up, the time survived goes
 * below them in large text, then the other statistics in centered cells, and the buttons follow side by side. What the
 * player hid leaves no gap, and what the player moved goes there instead.
 */
public final class PanelLayout {
    /** A cell has an icon and the value in its first line and the name in its second. */
    public static final int ICON_SPACE = 18;
    public static final int CELL_HEIGHT = 25;
    public static final int BUTTON_WIDTH = 100;
    public static final int BUTTON_HEIGHT = 20;
    public static final int COLUMNS = 3;
    private static final int ROW_HEIGHT = 30;
    private static final int TIME_HEIGHT = 28;
    private static final int GAP = 16;
    private static final int SMALLEST_GAP = 4;
    private static final int MARGIN = 4;

    private final Settings settings;
    private final int screenWidth;
    private final int screenHeight;
    private final int titleY;
    private final int causeY;
    private final int scoreY;
    private final int timeY;
    private final int gridY;
    private final int shown;
    private final int columns;
    private final int pitch;
    private final int widest;
    /** How far the player moved the cells. */
    private final int gridMoveX;
    private final int gridMoveY;

    private PanelLayout(Settings settings, int screenWidth, int screenHeight, int[] cells) {
        this.settings = settings;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        // Minecraft makes the screen at least 240 high; in taller ones the arrangement sits a little above the middle.
        titleY = Math.max(0, (screenHeight - 240) / 3) + 14;
        causeY = titleY + (settings.shows(Element.TITLE) ? 24 : 0);
        scoreY = causeY + (settings.shows(Element.CAUSE) ? 12 : 0);
        timeY = scoreY + (settings.shows(Element.SCORE) ? 18 : 6);
        gridY = timeY + (settings.shows(Element.SURVIVED) ? TIME_HEIGHT + 6 : 0);
        int rows = Math.max(0, Math.min(settings.rows(), (screenHeight - gridY - 2 * MARGIN - BUTTON_HEIGHT) / ROW_HEIGHT));

        int columns = COLUMNS;
        int shown = 0;
        int widest = 0;
        int pitch = 0;
        for (; columns > 0; columns--) {
            shown = Math.min(cells.length, rows * columns);
            widest = Arrays.stream(cells, 0, shown).max().orElse(0);
            int space = screenWidth - 2 * MARGIN - widest;
            pitch = columns == 1 ? 0 : Math.min(widest + GAP, space / (columns - 1));
            if (space >= 0 && (columns == 1 || pitch >= widest + SMALLEST_GAP)) break;
        }
        this.shown = columns == 0 ? 0 : shown;
        this.columns = Math.max(columns, 1);
        this.pitch = pitch;
        this.widest = widest;
        Box home = home(Element.STATISTICS, 0);
        Box placed = placed(Element.STATISTICS.id, home);
        gridMoveX = placed.x - home.x;
        gridMoveY = placed.y - home.y;
    }

    /** @param cellWidths width of each statistic that wasn't moved on its own, most important first */
    public static PanelLayout fit(Settings settings, int screenWidth, int screenHeight, int... cellWidths) {
        return new PanelLayout(settings, screenWidth, screenHeight, cellWidths);
    }

    /** Leaves room for every row while the statistics are on their way, so little moves when they arrive. */
    public static PanelLayout waiting(Settings settings, int screenWidth, int screenHeight) {
        return fit(settings, screenWidth, screenHeight, new int[settings.rows() * COLUMNS]);
    }

    /** How many statistics fit below the time survived. */
    public int shown() {
        return shown;
    }

    /** How many of them go in a full row. */
    public int columns() {
        return columns;
    }

    /**
     * Where an element goes.
     *
     * @param width how wide the element is, which only matters for the ones with text of their own
     */
    public Box box(Element element, int width) {
        return placed(element.id, home(element, width));
    }

    /** Where an element goes unless the player moves it. */
    public Box home(Element element, int width) {
        int center = screenWidth / 2;
        switch (element) {
            case TITLE: return Box.around(center, titleY, width, 18);
            case CAUSE: return Box.around(center, causeY, width, 9);
            case SCORE: return Box.around(center, scoreY, width, 9);
            case SURVIVED: return Box.around(center, timeY, width, settings.shows(element) ? TIME_HEIGHT : 0);
            case STATISTICS:
                int inRow = Math.min(columns, shown);
                return Box.around(center, gridY, shown == 0 ? 0 : (inRow - 1) * pitch + widest,
                        shown == 0 ? 0 : rows() * ROW_HEIGHT - (ROW_HEIGHT - CELL_HEIGHT));
            default: return Box.around(center, gridY + rows() * ROW_HEIGHT + 4, 2 * BUTTON_WIDTH + 4, BUTTON_HEIGHT);
        }
    }

    /** Where the statistic at this position goes. Rows that aren't full are centered too. */
    public Box cell(int index, int width) {
        int inRow = Math.min(columns, shown - index / columns * columns);
        int center = screenWidth / 2 - (inRow - 1) * pitch / 2 + index % columns * pitch;
        return Box.around(center + gridMoveX, gridY + index / columns * ROW_HEIGHT + gridMoveY, width, CELL_HEIGHT);
    }

    /** Where a statistic goes that the player moved on its own. */
    public Box moved(String id, int width) {
        return placed(id, Box.around(screenWidth / 2, gridY, width, CELL_HEIGHT));
    }

    private Box placed(String id, Box home) {
        Spot spot = settings.place(id);
        return spot == null ? home : spot.place(home, screenWidth, screenHeight);
    }

    private int rows() {
        return (shown + columns - 1) / columns;
    }
}
