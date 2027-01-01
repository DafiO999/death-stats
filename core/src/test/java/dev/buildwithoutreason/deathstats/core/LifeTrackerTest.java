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

    private static LifeTracker tracker(LifeTracker.State state) {
        return new LifeTracker(state, Life::gained);
    }

    private static boolean isRecord(LifeTracker tracker) {
        return tracker.state().lastLife().isRecord(JUMPS, jumps(tracker));
    }

    /** Dies and respawns after some jumps. */
    private static boolean livesARecord(LifeTracker tracker, int deaths, int jumpsBefore, int jumpsAfter) {
        tracker.record(Moment.DEATH, totals(deaths, jumpsAfter));
        assertEquals(jumpsAfter - jumpsBefore, jumps(tracker));
        boolean record = isRecord(tracker);
        tracker.record(Moment.RESPAWN, totals(deaths, jumpsAfter));
        return record;
    }

    @Test
    void onlyMoreThanInEveryEarlierLifeIsARecord() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, totals(0, 0));
        assertFalse(livesARecord(tracker, 1, 0, 10), "There was nothing to beat");
        assertTrue(livesARecord(tracker, 2, 10, 30));
        assertFalse(livesARecord(tracker, 3, 30, 45));
        assertFalse(livesARecord(tracker, 4, 45, 65), "The same is not more");
        assertTrue(livesARecord(tracker, 5, 65, 86));
    }

    @Test
    void firstTimeSomethingHappensIsNoRecord() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, totals(0, 0));
        assertFalse(livesARecord(tracker, 1, 0, 0));
        assertFalse(livesARecord(tracker, 2, 0, 4));
        assertTrue(livesARecord(tracker, 3, 4, 9));
    }

    @Test
    void rejoiningWhileDeadKeepsTheRecord() {
        var first = tracker(null);
        first.record(Moment.JOIN, totals(0, 0));
        livesARecord(first, 1, 0, 3);
        first.record(Moment.DEATH, totals(2, 8));
        var second = tracker(first.state());
        second.record(Moment.JOIN, totals(2, 8));
        assertTrue(second.record(Moment.DEATH, totals(2, 8)));
        assertTrue(isRecord(second));
    }

    @Test
    void newWorldOfTheSameNameHasNoRecords() {
        var first = tracker(null);
        first.record(Moment.JOIN, totals(0, 0));
        livesARecord(first, 1, 0, 3);
        var second = tracker(first.state());
        second.record(Moment.JOIN, totals(0, 0));
        assertFalse(livesARecord(second, 1, 0, 50));
    }

    @Test
    void lifeSavedBeforeThereWereRecordsIsTheFirstToBeat() {
        // What Gson makes of a file from 0.1.0.
        var old = new LifeTracker.State(totals(3, 20), false, new Life(Map.of(JUMPS, 6), null));
        assertFalse(old.lastLife().isRecord(JUMPS, 6));
        var tracker = tracker(old);
        tracker.record(Moment.JOIN, totals(3, 25));
        assertTrue(livesARecord(tracker, 4, 20, 27));
    }

    @Test
    void countsEachLifeFromItsRespawn() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, Map.of());
        assertTrue(tracker.record(Moment.DEATH, totals(1, 10)));
        assertEquals(10, jumps(tracker));
        tracker.record(Moment.RESPAWN, totals(1, 12));
        tracker.record(Moment.DEATH, totals(2, 15));
        assertEquals(3, jumps(tracker));
    }

    @Test
    void firstLifeIsCompleteEvenIfTheModIsNew() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, totals(0, 50));
        tracker.record(Moment.DEATH, totals(1, 60));
        assertEquals(60, jumps(tracker));
    }

    @Test
    void lifeJoinedMidwayCountsFromThere() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, totals(4, 50));
        tracker.record(Moment.DEATH, totals(5, 60));
        assertEquals(10, jumps(tracker));
        tracker.record(Moment.RESPAWN, totals(5, 60));
        tracker.record(Moment.DEATH, totals(6, 61));
        assertEquals(1, jumps(tracker));
    }

    @Test
    void savedLifeContinuesInTheNextSession() {
        var first = tracker(null);
        first.record(Moment.JOIN, totals(2, 5));
        first.record(Moment.DEATH, totals(3, 6));
        first.record(Moment.RESPAWN, totals(3, 6));
        var second = tracker(first.state());
        second.record(Moment.JOIN, totals(3, 20));
        second.record(Moment.DEATH, totals(4, 26));
        assertEquals(20, jumps(second));
    }

    @Test
    void deathWithoutTheModStartsANewLife() {
        var first = tracker(null);
        first.record(Moment.JOIN, totals(0, 0));
        var second = tracker(first.state());
        second.record(Moment.JOIN, totals(2, 30));
        second.record(Moment.DEATH, totals(3, 34));
        assertEquals(4, jumps(second));
    }

    @Test
    void rejoiningWhileDeadShowsTheSameLife() {
        var first = tracker(null);
        first.record(Moment.JOIN, totals(0, 0));
        first.record(Moment.DEATH, totals(1, 7));
        var second = tracker(first.state());
        second.record(Moment.JOIN, totals(1, 7));
        assertTrue(second.record(Moment.DEATH, totals(1, 7)));
        assertEquals(7, jumps(second));
    }

    @Test
    void installingTheModWhileDeadCountsTheNextLifeFully() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, totals(3, 20));
        assertFalse(tracker.record(Moment.DEATH, totals(3, 20)));
        tracker.record(Moment.RESPAWN, totals(3, 21));
        tracker.record(Moment.DEATH, totals(4, 26));
        assertEquals(5, jumps(tracker));
    }

    @Test
    void totalsFromBeforeTheDeathAreIgnored() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, totals(1, 5));
        assertFalse(tracker.record(Moment.DEATH, totals(1, 8)));
        assertTrue(tracker.record(Moment.DEATH, totals(2, 9)));
        assertEquals(4, jumps(tracker));
    }

    @Test
    void changingDimensionKeepsTheLife() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, totals(0, 0));
        tracker.record(Moment.RESPAWN, totals(0, 8));
        tracker.record(Moment.DEATH, totals(1, 11));
        assertEquals(11, jumps(tracker));
    }

    @Test
    void immediateRespawnStartsANewLife() {
        var tracker = tracker(null);
        tracker.record(Moment.JOIN, totals(0, 0));
        tracker.record(Moment.RESPAWN, totals(1, 8));
        tracker.record(Moment.DEATH, totals(2, 11));
        assertEquals(3, jumps(tracker));
    }

    @Test
    void deathBeforeAnyTotalsShowsOnlyAKnownLife() {
        var known = tracker(null);
        known.record(Moment.DEATH, totals(1, 9));
        assertEquals(9, jumps(known));
        var unknown = tracker(null);
        unknown.record(Moment.DEATH, totals(5, 9));
        assertNull(unknown.state().lastLife());
    }
}
