package dev.buildwithoutreason.deathstats.core;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class PanelLayoutTest {
    @Test
    void staysOnScreenAboveTheTitle() {
        for (int width = 320; width <= 960; width += 20) {
            for (int count = 1; count <= 15; count++) {
                int[] texts = new int[count];
                for (int i = 0; i < count; i++) texts[i] = 60 + i * 37 % 90;
                var layout = PanelLayout.fit(width, texts);
                String size = width + " wide, " + count + " statistics";
                assertTrue(layout.shown() > 0, size);
                for (int i = 0; i < layout.shown(); i++) {
                    int end = layout.x(i) + PanelLayout.ICON_SPACE + texts[i];
                    assertTrue(layout.x(i) >= 0 && end <= width, size);
                    assertTrue(layout.y(i) + 16 < 60, size);
                    boolean hasRightNeighbour = i + 1 < layout.shown() && layout.y(i + 1) == layout.y(i);
                    if (hasRightNeighbour) assertTrue(end < layout.x(i + 1), size);
                }
            }
        }
    }

    @Test
    void fillsBothRowsOfADefaultWindow() {
        // Survived: 1:23:45, Mob Kills: 12, Distance: 12.34 km, Blocks Mined: 1,234, damage dealt and taken
        int[] texts = {92, 68, 104, 104, 114, 114, 80, 80};
        assertEquals(6, PanelLayout.fit(427, texts).shown());
        Arrays.fill(texts, 100);
        assertEquals(8, PanelLayout.fit(640, texts).shown());
    }

    @Test
    void showsNothingWithoutStatisticsOrRoom() {
        assertEquals(0, PanelLayout.fit(427).shown());
        assertEquals(0, PanelLayout.fit(100, 120, 90).shown());
    }
}
