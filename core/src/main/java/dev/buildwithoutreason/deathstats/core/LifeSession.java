package dev.buildwithoutreason.deathstats.core;

import dev.buildwithoutreason.deathstats.core.LifeTracker.Moment;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Collects the server's answers about statistics and hands them to the {@link LifeTracker}.
 *
 * <p>The server sends every total once after joining, then only those that changed. Before Minecraft 1.17 it sends them
 * at most every 15 seconds and answers with nothing in between, so then it has to be asked again.
 */
public final class LifeSession {
    /** How many ticks to wait before asking again. */
    private static final int PATIENCE = 20;
    private static final String TIME = "minecraft:custom/minecraft:play_one_minute";

    private final Map<String, Integer> totals = new HashMap<>();
    private final Supplier<LifeTracker.State> saved;
    private final Function<Life, Map<String, Integer>> measure;
    /** Null until the saved state is needed, which gives it time to load. */
    private LifeTracker tracker;
    /** What the next answer is for, or null if nothing was asked. */
    private Moment awaited;
    private boolean refused;
    private int ticksSinceMoment;
    private int ticksSinceTotals;

    /**
     * @param saved   gives the saved state for this world and player, or null if there is none
     * @param measure gives the statistics of a life that can become records
     */
    public LifeSession(Supplier<LifeTracker.State> saved, Function<Life, Map<String, Integer>> measure) {
        this.saved = saved;
        this.measure = measure;
    }

    public LifeTracker.State state() {
        return tracker().state();
    }

    /** Something happened that the caller now asks the server's statistics for. */
    public void begin(Moment moment) {
        awaited = moment;
        refused = false;
        ticksSinceMoment = 0;
    }

    /** @return whether to ask the server again */
    public boolean tick() {
        ticksSinceMoment++;
        ticksSinceTotals++;
        return awaited != null && refused && ticksSinceMoment % PATIENCE == 0;
    }

    /**
     * @param changed the totals the server sent
     * @return whether the moment they were asked for is now recorded
     */
    public boolean answer(Map<String, Integer> changed) {
        if (changed.isEmpty()) {
            refused = true;
            // Only the time played grows while the player is dead, so the totals at the respawn are known anyway.
            return awaited == Moment.RESPAWN && state() != null && state().dead()
                    && record(Moment.RESPAWN, totalsAfter(ticksSinceTotals));
        }
        totals.putAll(changed);
        ticksSinceTotals = 0;
        if (awaited == null) return false;
        // The time played went on during the wait, but the life didn't.
        if (refused && awaited == Moment.DEATH) return record(Moment.DEATH, totalsAfter(-ticksSinceMoment));
        return record(awaited, totals);
    }

    private LifeTracker tracker() {
        if (tracker == null) tracker = new LifeTracker(saved.get(), measure);
        return tracker;
    }

    private boolean record(Moment moment, Map<String, Integer> totals) {
        if (!tracker().record(moment, totals)) return false;
        awaited = null;
        return true;
    }

    private Map<String, Integer> totalsAfter(int ticks) {
        Map<String, Integer> shifted = new HashMap<>(totals);
        shifted.computeIfPresent(TIME, (stat, time) -> time + ticks);
        return shifted;
    }
}
