package dev.buildwithoutreason.deathstats.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PanelLayoutTest {
    @Test
    void keepsEverythingApartAndClearOfTheHearts() {
        for (int width = 320; width <= 960; width += 20) {
            for (int height = 240; height <= 540; height += 20) {
                for (int count = 1; count <= 15; count++) {
                    int[] texts = new int[count];
                    for (int i = 0; i < count; i++) texts[i] = 60 + i * 37 % 90;
                    for (boolean noted : new boolean[] {false, true}) {
                        check(PanelLayout.fit(width, height, noted, texts), width, height, texts,
                                width + "x" + height + ", " + count + " statistics, noted " + noted);
                    }
                }
            }
        }
    }

    private static void check(PanelLayout layout, int width, int height, int[] texts, String size) {
        assertTrue(layout.shown() > 0, size);
        assertTrue(layout.y(0) >= layout.scoreY() + 9, size);
        for (int i = 0; i < layout.shown(); i++) {
            int end = layout.x(i) + PanelLayout.ICON_SPACE + texts[i];
            assertTrue(layout.x(i) >= 0 && end <= width, size);
            assertTrue(layout.y(i) + 16 <= layout.buttonsY(), size);
            boolean hasRightNeighbour = i + 1 < layout.shown() && layout.y(i + 1) == layout.y(i);
            if (hasRightNeighbour) assertTrue(end < layout.x(i + 1), size);
        }
        // The hearts are drawn 39 above the bottom edge.
        assertTrue(layout.buttonsY() + 20 <= height - 39, size);
    }

    @Test
    void showsEightInTheNarrowestWindow() {
        // Survived: 1:23:45, Mob Kills: 12, Distance: 12.34 km, Blocks Mined: 1,234, damage dealt and taken
        assertEquals(8, PanelLayout.fit(320, 240, false, 92, 68, 104, 104, 114, 114, 80, 80, 70).shown());
    }

    @Test
    void usesOneColumnForLongText() {
        var layout = PanelLayout.fit(320, 240, false, 150, 160, 150, 160, 150);
        assertEquals(4, layout.shown());
        assertEquals(1, layout.columnsX().length);
    }

    @Test
    void buttonsFollowTheLastRow() {
        int shortLife = PanelLayout.fit(427, 240, false, 90, 90).buttonsY();
        int longLife = PanelLayout.fit(427, 240, false, 90, 90, 90, 90, 90, 90, 90, 90).buttonsY();
        assertEquals(3 * 18, longLife - shortLife);
        assertEquals(longLife, PanelLayout.waiting(240).buttonsY());
    }

    @Test
    void showsNothingWithoutStatisticsOrRoom() {
        assertEquals(0, PanelLayout.fit(427, 240, false).shown());
        assertEquals(0, PanelLayout.fit(100, 240, false, 120, 90).shown());
    }
}
