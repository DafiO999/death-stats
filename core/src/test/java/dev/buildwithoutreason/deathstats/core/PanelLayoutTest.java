package dev.buildwithoutreason.deathstats.core;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class PanelLayoutTest {
    @Test
    void keepsEverythingApartAndClearOfTheHearts() {
        for (int width = 320; width <= 960; width += 20) {
            for (int height = 240; height <= 540; height += 20) {
                for (int count = 0; count <= 14; count++) {
                    int[] cells = new int[count];
                    for (int i = 0; i < count; i++) cells[i] = 40 + i * 37 % 90;
                    for (boolean noted : new boolean[] {false, true}) {
                        check(PanelLayout.fit(width, height, noted, cells), width, height, cells,
                                width + "x" + height + ", " + count + " statistics, noted " + noted);
                    }
                }
            }
        }
    }

    private static void check(PanelLayout layout, int width, int height, int[] cells, String size) {
        assertEquals(cells.length > 0, layout.shown() > 0, size);
        assertTrue(layout.timeY() >= layout.scoreY() + 9, size);
        if (layout.noted()) assertTrue(layout.timeY() >= layout.noteY() + 9, size);
        for (int i = 0; i < layout.shown(); i++) {
            int end = layout.centerX(i) + (cells[i] + 1) / 2;
            assertTrue(layout.centerX(i) - (cells[i] + 1) / 2 >= 0 && end <= width, size);
            // The time survived is 18 high with its name under it, and a cell is 25 high.
            assertTrue(layout.y(i) >= layout.timeY() + 28, size);
            assertTrue(layout.y(i) + 25 <= layout.buttonsY(), size);
            boolean hasRightNeighbour = i + 1 < layout.shown() && layout.y(i + 1) == layout.y(i);
            if (hasRightNeighbour) assertTrue(end < layout.centerX(i + 1) - cells[i + 1] / 2, size);
        }
        // The hearts are drawn 39 above the bottom edge.
        assertTrue(layout.buttonsY() + 20 <= height - 39, size);
    }

    @Test
    void showsSixInTheNarrowestWindow() {
        // Mob Kills, Distance, Blocks Mined, Damage Dealt, Damage Taken, Blocks Placed
        var layout = PanelLayout.fit(320, 240, true, 46, 54, 64, 68, 72, 72, 72);
        assertEquals(6, layout.shown());
        assertEquals(3, layout.columns());
    }

    @Test
    void usesFewerColumnsForLongNames() {
        assertEquals(2, PanelLayout.fit(320, 240, false, 130, 140, 130, 140, 130).columns());
        assertEquals(1, PanelLayout.fit(320, 240, false, 200, 200, 200).columns());
    }

    @Test
    void centersEveryRow() {
        for (int count = 1; count <= 6; count++) {
            int[] cells = new int[count];
            Arrays.fill(cells, 60);
            var layout = PanelLayout.fit(427, 240, false, cells);
            int row = (count - 1) / 3 * 3;
            assertEquals(2 * layout.center(), layout.centerX(row) + layout.centerX(count - 1), 1, count + " statistics");
        }
    }

    @Test
    void buttonsFollowTheLastRow() {
        int onlyTime = PanelLayout.fit(427, 240, false).buttonsY();
        int oneRow = PanelLayout.fit(427, 240, false, 90, 90).buttonsY();
        int twoRows = PanelLayout.fit(427, 240, false, 90, 90, 90, 90).buttonsY();
        assertEquals(30, oneRow - onlyTime);
        assertEquals(30, twoRows - oneRow);
        assertEquals(twoRows, PanelLayout.waiting(427, 240).buttonsY());
    }
}
