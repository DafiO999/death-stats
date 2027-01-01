package dev.buildwithoutreason.deathstats.core;

import dev.buildwithoutreason.deathstats.core.LifeTracker.Moment;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LifeSessionTest {
    private static final String TIME = "minecraft:custom/minecraft:play_one_minute";
    private static final String JUMPS = "minecraft:custom/minecraft:jump";

    private final Map<String, Integer> totals = new HashMap<>(Map.of(LifeTracker.DEATHS, 0, TIME, 0, JUMPS, 0));
    private final LifeSession session = new LifeSession(() -> null, Life::gained);
    /** Between two answers with totals, a server before Minecraft 1.17 waits for more than this many ticks. */
    private final int limit = 300;
    private int sinceAnswer = limit + 1;

    /** Plays for some ticks, asking again whenever the session wants to. */
    private void play(int ticks) {
        for (int i = 0; i < ticks; i++) {
            sinceAnswer++;
            totals.merge(TIME, 1, Integer::sum);
            if (session.tick()) ask();
        }
    }

    private void ask() {
        boolean answers = sinceAnswer > limit;
        if (answers) sinceAnswer = 0;
        session.answer(answers ? Map.copyOf(totals) : Map.of());
    }

    private void happens(Moment moment) {
        if (moment == Moment.DEATH) totals.merge(LifeTracker.DEATHS, 1, Integer::sum);
        session.begin(moment);
        ask();
    }

    private int lastLife(String stat) {
        return session.state().lastLife().gained().getOrDefault(stat, 0);
    }

    @Test
    void answersAtOnceAfterALongLife() {
        happens(Moment.JOIN);
        play(400);
        happens(Moment.DEATH);
        assertEquals(400, lastLife(TIME));
    }

    @Test
    void asksAgainAfterAShortLifeAndLeavesOutTheWait() {
        happens(Moment.JOIN);
        play(100);
        happens(Moment.DEATH);
        assertNull(session.state().lastLife());
        play(limit);
        assertEquals(100, lastLife(TIME));
    }

    @Test
    void leavesOutTheTimeSpentDead() {
        happens(Moment.JOIN);
        play(400);
        happens(Moment.DEATH);
        play(50);
        happens(Moment.RESPAWN);
        totals.merge(JUMPS, 3, Integer::sum);
        play(500);
        happens(Moment.DEATH);
        assertEquals(500, lastLife(TIME));
        assertEquals(3, lastLife(JUMPS));
    }

    @Test
    void countsFromTheFirstAnswerWhenTheStartOfALifeWasMissed() {
        happens(Moment.JOIN);
        play(100);
        happens(Moment.DEATH);
        play(10);
        happens(Moment.RESPAWN);
        play(1000);
        happens(Moment.DEATH);
        assertTrue(lastLife(TIME) < 1000);
        play(400);
        happens(Moment.RESPAWN);
        play(400);
        happens(Moment.DEATH);
        assertEquals(400, lastLife(TIME));
    }

    @Test
    void changingDimensionKeepsTheLife() {
        happens(Moment.JOIN);
        play(100);
        happens(Moment.RESPAWN);
        play(900);
        happens(Moment.DEATH);
        assertEquals(1000, lastLife(TIME));
    }

    @Test
    void leavesTheSavedStateAloneUntilTheServerAnswers() {
        LifeSession session = new LifeSession(() -> fail("The saved state may still be loading"), Life::gained);
        session.begin(Moment.JOIN);
        for (int i = 0; i < 100; i++) session.tick();
    }

    @Test
    void doesNotAskAgainWithoutNeed() {
        happens(Moment.JOIN);
        for (int i = 0; i < 1000; i++) assertFalse(session.tick());
    }
}
