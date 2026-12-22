package dev.buildwithoutreason.deathstats.core;

import dev.buildwithoutreason.deathstats.core.LifeTracker.Moment;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LifeTrackerTest {
    private static final String JUMPS = "minecraft:custom/minecraft:jump";

    private static Map<String, Integer> totals(int deaths, int jumps) {
        return Map.of(LifeTracker.DEATHS, deaths, JUMPS, jumps);
    }

    private static int jumps(LifeTracker tracker) {
        return tracker.state().lastLife().gained().getOrDefault(JUMPS, 0);
    }

    @Test
    void countsEachLifeFromItsRespawn() {
        var tracker = new LifeTracker(null);
        tracker.record(Moment.JOIN, Map.of());
        assertTrue(tracker.record(Moment.DEATH, totals(1, 10)));
        assertEquals(10, jumps(tracker));
        tracker.record(Moment.RESPAWN, totals(1, 12));
        tracker.record(Moment.DEATH, totals(2, 15));
        assertEquals(3, jumps(tracker));
        assertFalse(tracker.state().lastLife().partial());
    }

    @Test
    void firstLifeIsCompleteEvenIfTheModIsNew() {
        var tracker = new LifeTracker(null);
        tracker.record(Moment.JOIN, totals(0, 50));
        tracker.record(Moment.DEATH, totals(1, 60));
        assertEquals(60, jumps(tracker));
        assertFalse(tracker.state().lastLife().partial());
    }

    @Test
    void lifeJoinedMidwayIsPartial() {
        var tracker = new LifeTracker(null);
        tracker.record(Moment.JOIN, totals(4, 50));
        tracker.record(Moment.DEATH, totals(5, 60));
        assertEquals(10, jumps(tracker));
        assertTrue(tracker.state().lastLife().partial());
        tracker.record(Moment.RESPAWN, totals(5, 60));
        tracker.record(Moment.DEATH, totals(6, 61));
        assertFalse(tracker.state().lastLife().partial());
    }

    @Test
    void savedLifeContinuesInTheNextSession() {
        var first = new LifeTracker(null);
        first.record(Moment.JOIN, totals(2, 5));
        first.record(Moment.DEATH, totals(3, 6));
        first.record(Moment.RESPAWN, totals(3, 6));
        var second = new LifeTracker(first.state());
        second.record(Moment.JOIN, totals(3, 20));
        second.record(Moment.DEATH, totals(4, 26));
        assertEquals(20, jumps(second));
        assertFalse(second.state().lastLife().partial());
    }

    @Test
    void deathWithoutTheModStartsAPartialLife() {
        var first = new LifeTracker(null);
        first.record(Moment.JOIN, totals(0, 0));
        var second = new LifeTracker(first.state());
        second.record(Moment.JOIN, totals(2, 30));
        second.record(Moment.DEATH, totals(3, 34));
        assertEquals(4, jumps(second));
        assertTrue(second.state().lastLife().partial());
    }

    @Test
    void rejoiningWhileDeadShowsTheSameLife() {
        var first = new LifeTracker(null);
        first.record(Moment.JOIN, totals(0, 0));
        first.record(Moment.DEATH, totals(1, 7));
        var second = new LifeTracker(first.state());
        second.record(Moment.JOIN, totals(1, 7));
        assertTrue(second.record(Moment.DEATH, totals(1, 7)));
        assertEquals(7, jumps(second));
    }

    @Test
    void installingTheModWhileDeadCountsTheNextLifeFully() {
        var tracker = new LifeTracker(null);
        tracker.record(Moment.JOIN, totals(3, 20));
        assertFalse(tracker.record(Moment.DEATH, totals(3, 20)));
        tracker.record(Moment.RESPAWN, totals(3, 21));
        tracker.record(Moment.DEATH, totals(4, 26));
        assertEquals(5, jumps(tracker));
        assertFalse(tracker.state().lastLife().partial());
    }

    @Test
    void totalsFromBeforeTheDeathAreIgnored() {
        var tracker = new LifeTracker(null);
        tracker.record(Moment.JOIN, totals(1, 5));
        assertFalse(tracker.record(Moment.DEATH, totals(1, 8)));
        assertTrue(tracker.record(Moment.DEATH, totals(2, 9)));
        assertEquals(4, jumps(tracker));
    }

    @Test
    void changingDimensionKeepsTheLife() {
        var tracker = new LifeTracker(null);
        tracker.record(Moment.JOIN, totals(0, 0));
        tracker.record(Moment.RESPAWN, totals(0, 8));
        tracker.record(Moment.DEATH, totals(1, 11));
        assertEquals(11, jumps(tracker));
    }

    @Test
    void immediateRespawnStartsANewLife() {
        var tracker = new LifeTracker(null);
        tracker.record(Moment.JOIN, totals(0, 0));
        tracker.record(Moment.RESPAWN, totals(1, 8));
        tracker.record(Moment.DEATH, totals(2, 11));
        assertEquals(3, jumps(tracker));
    }

    @Test
    void deathBeforeAnyTotalsShowsOnlyAKnownLife() {
        var known = new LifeTracker(null);
        known.record(Moment.DEATH, totals(1, 9));
        assertEquals(9, jumps(known));
        var unknown = new LifeTracker(null);
        unknown.record(Moment.DEATH, totals(5, 9));
        assertNull(unknown.state().lastLife());
    }
}
