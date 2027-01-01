package dev.buildwithoutreason.deathstats.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SettingsTest {
    private final Settings settings = new Settings();

    @Test
    void keepsTheUsualOrderUntilThePlayerChangesIt() {
        assertEquals(List.of("a", "b", "c"), settings.ordered(List.of("a", "b", "c")));
        settings.move(List.of("a", "b", "c"), "c", "a");
        assertEquals(List.of("c", "a", "b"), settings.ordered(List.of("a", "b", "c")));
        settings.move(List.of("a", "b", "c"), "c", "b");
        assertEquals(List.of("a", "b", "c"), settings.ordered(List.of("a", "b", "c")));
    }

    @Test
    void putsNewStatisticsAfterTheOnesTheyFollow() {
        settings.move(List.of("a", "b", "c"), "c", "a");
        assertEquals(List.of("new", "c", "a", "b"), settings.ordered(List.of("new", "a", "b", "c")));
        assertEquals(List.of("c", "a", "new", "newer", "b"), settings.ordered(List.of("a", "new", "newer", "b", "c")));
    }

    @Test
    void remembersStatisticsOfRemovedMods() {
        settings.move(List.of("a", "b", "mod"), "mod", "a");
        settings.move(List.of("a", "b"), "b", "a");
        assertEquals(List.of("b", "a"), settings.ordered(List.of("a", "b")));
        assertEquals(List.of("b", "a", "mod"), settings.ordered(List.of("a", "b", "mod")));
    }

    @Test
    void ignoresMovesToOrFromNowhere() {
        settings.move(List.of("a", "b"), "x", "a");
        settings.move(List.of("a", "b"), "a", "x");
        assertEquals(List.of("a", "b"), settings.ordered(List.of("a", "b")));
    }

    @Test
    void resetsEachPartOnItsOwn() {
        settings.show("title", false);
        settings.show("jumps", false);
        settings.put("title", new Spot(0, 0));
        settings.nextRows();
        settings.toggleRecords();
        settings.resetStatistics();
        assertTrue(settings.shows("jumps", true));
        assertFalse(settings.shows(Element.TITLE));
        settings.resetOptions();
        assertTrue(settings.shows(Element.TITLE));
        assertEquals(2, settings.rows());
        assertTrue(settings.records());
        assertNotNull(settings.place("title"));
        settings.resetPlaces();
        assertNull(settings.place("title"));
    }

    @Test
    void goesThroughEveryNumberOfRows() {
        for (int rows : new int[] {3, 4, 1, 2}) {
            settings.nextRows();
            assertEquals(rows, settings.rows());
        }
    }

    @Test
    void bringsPlacesBackOntoTheScreen() {
        settings.put("title", new Spot(-3, 7));
        settings.put("score", new Spot(Double.NaN, 0.5));
        settings.put("cause", null);
        settings.repaired();
        Box title = settings.place("title").place(new Box(0, 0, 20, 10), 100, 100);
        assertEquals(0, title.x);
        assertEquals(90, title.y);
        assertEquals(0, settings.place("score").place(new Box(0, 0, 20, 10), 100, 100).x);
        assertNull(settings.place("cause"));
    }
}
