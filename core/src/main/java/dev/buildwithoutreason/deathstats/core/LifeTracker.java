package dev.buildwithoutreason.deathstats.core;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Splits a player's ever-growing statistics into lives.
 *
 * <p>The server only knows totals, so the tracker remembers the totals from the start of the current life. It is fed
 * the totals when the player joins, dies and respawns, and its {@link State} is saved between sessions.
 */
public final class LifeTracker {
    public static final String DEATHS = "minecraft:custom/minecraft:deaths";

    public enum Moment {
        JOIN, DEATH, RESPAWN
    }

    /** What has to be remembered between sessions. Saved as JSON by its field names. */
    public static final class State {
        private final Map<String, Integer> lifeStart;
        private final boolean dead;
        private final Life lastLife;

        State(Map<String, Integer> lifeStart, boolean dead, Life lastLife) {
            this.lifeStart = Collections.unmodifiableMap(new HashMap<>(lifeStart));
            this.dead = dead;
            this.lastLife = lastLife;
        }

        /** Totals at the start of the current life, or from when the mod first saw it. */
        public Map<String, Integer> lifeStart() {
            return lifeStart;
        }

        /** Whether the player died and hasn't respawned yet. */
        public boolean dead() {
            return dead;
        }

        /** The life that ended last, or null if none was recorded. */
        public Life lastLife() {
            return lastLife;
        }
    }

    private final Function<Life, Map<String, Integer>> measure;
    private State state;
    /** Set by a death that isn't in the totals yet, or that happened before the mod was installed. */
    private boolean unrecordedDeath;

    /**
     * @param state   the saved state for this world and player, or null if there is none
     * @param measure gives the statistics of a life that can become records
     */
    public LifeTracker(State state, Function<Life, Map<String, Integer>> measure) {
        this.measure = measure;
        this.state = state;
    }

    public State state() {
        return state;
    }

    /**
     * Records the totals the server sent for a moment.
     *
     * @return false if the totals are older than the moment, so newer ones must be waited for
     */
    public boolean record(Moment moment, Map<String, Integer> totals) {
        if (moment == Moment.DEATH) return die(totals);
        // Respawning also happens when changing dimension, which doesn't start a new life.
        if (moment == Moment.JOIN || state == null) join(totals);
        else if (state.dead || unrecordedDeath || deaths(totals) != deaths(state.lifeStart)) {
            start(totals);
        }
        if (moment != Moment.JOIN) unrecordedDeath = false;
        return true;
    }

    private void join(Map<String, Integer> totals) {
        if (deaths(totals) == 0) {
            // Nobody has died here yet, so this life began with every total at zero, even if the mod is new.
            state = new State(Collections.emptyMap(), false, null);
        } else if (state == null || deaths(totals) != deaths(state.lifeStart)) {
            // The player died without the mod, or the world was replaced.
            start(totals);
        }
    }

    private boolean die(Map<String, Integer> totals) {
        if (state != null && deaths(totals) == deaths(state.lifeStart)) {
            // Either the player rejoined while dead, or these totals are from just before the death.
            unrecordedDeath = !state.dead;
            return state.dead;
        }
        Life life = null;
        if (state != null) life = Life.between(state.lifeStart, totals, best());
        else if (deaths(totals) == 1) life = Life.between(Collections.emptyMap(), totals, best());
        state = new State(totals, true, life);
        unrecordedDeath = false;
        return true;
    }

    /** The most of each statistic in the lives so far. */
    private Map<String, Integer> best() {
        if (state == null || state.lastLife == null) return Collections.emptyMap();
        return state.lastLife.bestAfter(measure.apply(state.lastLife));
    }

    private void start(Map<String, Integer> totals) {
        state = new State(totals, false, state == null ? null : state.lastLife);
    }

    private static int deaths(Map<String, Integer> totals) {
        return totals.getOrDefault(DEATHS, 0);
    }
}
