package dev.buildwithoutreason.deathstats.core;

import java.util.Map;

/**
 * Splits a player's ever-growing statistics into lives.
 *
 * <p>The server only knows totals, so the tracker remembers the totals from the start of the current life. It is fed
 * the totals when the player joins, dies and respawns, and its {@link State} is saved between sessions.
 */
public final class LifeTracker {
    public static final String DEATHS = "minecraft:custom/minecraft:deaths";

    public enum Moment { JOIN, DEATH, RESPAWN }

    /**
     * @param lifeStart totals at the start of the current life
     * @param partial   whether {@code lifeStart} was taken after the life had already begun
     * @param dead      whether the player died and hasn't respawned yet
     * @param lastLife  the life that ended last, or null if none was recorded
     */
    public record State(Map<String, Integer> lifeStart, boolean partial, boolean dead, Life lastLife) {}

    private State state;
    /** Set by a death that isn't in the totals yet, or that happened before the mod was installed. */
    private boolean unrecordedDeath;

    /** @param state the saved state for this world and player, or null if there is none */
    public LifeTracker(State state) {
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
        return switch (moment) {
            case JOIN -> {
                join(totals);
                yield true;
            }
            case DEATH -> die(totals);
            case RESPAWN -> {
                // This also runs when changing dimension, which doesn't start a new life.
                if (state == null) join(totals);
                else if (state.dead || unrecordedDeath || deaths(totals) != deaths(state.lifeStart)) start(totals, false);
                unrecordedDeath = false;
                yield true;
            }
        };
    }

    private void join(Map<String, Integer> totals) {
        if (deaths(totals) == 0) {
            // Nobody has died here yet, so this life began with every total at zero, even if the mod is new.
            state = new State(Map.of(), false, false, null);
        } else if (state == null || deaths(totals) != deaths(state.lifeStart)) {
            // The player died without the mod, or the world was replaced.
            start(totals, true);
        }
    }

    private boolean die(Map<String, Integer> totals) {
        if (state != null && deaths(totals) == deaths(state.lifeStart)) {
            // Either the player rejoined while dead, or these totals are from just before the death.
            unrecordedDeath = !state.dead;
            return state.dead;
        }
        Life life = null;
        if (state != null) life = Life.between(state.lifeStart, totals, state.partial);
        else if (deaths(totals) == 1) life = Life.between(Map.of(), totals, false);
        state = new State(Map.copyOf(totals), false, true, life);
        unrecordedDeath = false;
        return true;
    }

    private void start(Map<String, Integer> totals, boolean partial) {
        state = new State(Map.copyOf(totals), partial, false, state == null ? null : state.lastLife);
    }

    private static int deaths(Map<String, Integer> totals) {
        return totals.getOrDefault(DEATHS, 0);
    }
}
