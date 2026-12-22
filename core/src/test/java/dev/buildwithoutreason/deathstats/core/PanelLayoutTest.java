package dev.buildwithoutreason.deathstats.core;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class PanelLayoutTest {
    private final Settings settings = new Settings();

    @Test
    void keepsEverythingApartAndClearOfTheHearts() {
        // The hearts are drawn 39 above the bottom edge.
        checkSizes(39);
    }

    @Test
    void keepsEveryRowOnTheScreen() {
        for (int rows = 3; rows <= Settings.MOST_ROWS; rows++) {
            settings.nextRows();
            assertEquals(rows, settings.rows());
            checkSizes(4);
        }
    }

    @Test
    void leavesNoGapForWhatIsHidden() {
        int before = fit(427, 240, 60).box(Element.BUTTONS, 0).y;
        settings.show("title", false);
        assertEquals(before - 24, fit(427, 240, 60).box(Element.BUTTONS, 0).y);
        settings.show("survived", false);
        assertEquals(before - 24 - 34, fit(427, 240, 60).box(Element.BUTTONS, 0).y);
        settings.show("cause", false);
        settings.show("score", false);
        checkSizes(4);
    }

    private PanelLayout fit(int width, int height, int... cells) {
        return PanelLayout.fit(settings, width, height, cells);
    }

    private void checkSizes(int bottomMargin) {
        for (int width = 320; width <= 960; width += 20) {
            for (int height = 240; height <= 540; height += 20) {
                for (int count = 0; count <= 14; count++) {
                    int[] cells = new int[count];
                    for (int i = 0; i < count; i++) cells[i] = 40 + i * 37 % 90;
                    check(fit(width, height, cells), width, height - bottomMargin, cells,
                            width + "x" + height + ", " + count + " statistics");
                }
            }
        }
    }

    private void check(PanelLayout layout, int width, int bottom, int[] cells, String size) {
        assertEquals(cells.length > 0, layout.shown() > 0, size);
        Box survived = layout.box(Element.SURVIVED, 80);
        Box buttons = layout.box(Element.BUTTONS, 0);
        if (settings.shows(Element.SCORE)) assertTrue(survived.y >= layout.box(Element.SCORE, 60).y + 9, size);
        for (int i = 0; i < layout.shown(); i++) {
            Box cell = layout.cell(i, cells[i]);
            assertTrue(cell.x >= 0 && cell.x + cell.width <= width, size);
            assertTrue(cell.y >= survived.y + survived.height, size);
            assertTrue(cell.y + cell.height <= buttons.y, size);
            if (i + 1 < layout.shown()) assertFalse(cell.overlaps(layout.cell(i + 1, cells[i + 1])), size);
        }
        assertTrue(buttons.y + buttons.height <= bottom, size);
    }

    @Test
    void showsSixInTheNarrowestWindow() {
        // Mob Kills, Distance, Blocks Mined, Damage Dealt, Damage Taken, Blocks Placed
        var layout = fit(320, 240, 46, 54, 64, 68, 72, 72, 72);
        assertEquals(6, layout.shown());
        assertEquals(3, layout.columns());
    }

    @Test
    void usesFewerColumnsForLongNames() {
        assertEquals(2, fit(320, 240, 130, 140, 130, 140, 130).columns());
        assertEquals(1, fit(320, 240, 200, 200, 200).columns());
        assertEquals(0, fit(320, 240, 400).shown());
    }

    @Test
    void centersEveryRow() {
        for (int count = 1; count <= 6; count++) {
            int[] cells = new int[count];
            Arrays.fill(cells, 60);
            var layout = fit(427, 240, cells);
            int row = (count - 1) / 3 * 3;
            assertEquals(2 * 213, layout.cell(row, 60).centerX() + layout.cell(count - 1, 60).centerX(), 1, count + " statistics");
        }
    }

    @Test
    void buttonsFollowTheLastRow() {
        int onlyTime = fit(427, 240).box(Element.BUTTONS, 0).y;
        int oneRow = fit(427, 240, 90, 90).box(Element.BUTTONS, 0).y;
        int twoRows = fit(427, 240, 90, 90, 90, 90).box(Element.BUTTONS, 0).y;
        assertEquals(30, oneRow - onlyTime);
        assertEquals(30, twoRows - oneRow);
        assertEquals(twoRows, PanelLayout.waiting(settings, 427, 240).box(Element.BUTTONS, 0).y);
    }

    @Test
    void movesTheStatisticsTogether() {
        Box before = fit(427, 240, 60, 60, 60, 60).cell(3, 60);
        settings.put("statistics", new Spot(0, 1));
        var layout = fit(427, 240, 60, 60, 60, 60);
        Box grid = layout.box(Element.STATISTICS, 0);
        assertEquals(0, grid.x);
        assertEquals(240, grid.y + grid.height);
        assertEquals(240, layout.cell(3, 60).y + PanelLayout.CELL_HEIGHT);
        assertNotEquals(before.x, layout.cell(3, 60).x);
        assertTrue(grid.contains(layout.cell(0, 60).x, layout.cell(0, 60).y));
    }
}
