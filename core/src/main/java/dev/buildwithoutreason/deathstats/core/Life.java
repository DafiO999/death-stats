package dev.buildwithoutreason.deathstats.core;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** What changed in a player's statistics during one life. Saved as JSON by its field names. */
public final class Life {
    private final Map<String, Integer> gained;
    /** The most of each shown statistic in any life before this one. Missing from lives saved before 0.2.0. */
    private final Map<String, Integer> best;

    public Life(Map<String, Integer> gained) {
        this(gained, Collections.emptyMap());
    }

    Life(Map<String, Integer> gained, Map<String, Integer> best) {
        this.gained = gained;
        this.best = best;
    }

    /** @param best what {@link #bestAfter} gave for the life before this one */
    public static Life between(Map<String, Integer> start, Map<String, Integer> end, Map<String, Integer> best) {
        Map<String, Integer> gained = new HashMap<>();
        end.forEach((stat, value) -> {
            int growth = value - start.getOrDefault(stat, 0);
            if (growth > 0) gained.put(stat, growth);
        });
        return new Life(gained, best);
    }

    /** How much each statistic grew, without the ones that didn't. */
    public Map<String, Integer> gained() {
        return gained;
    }

    /**
     * Whether this life has more of a statistic than every life before it. The first life to have any of it doesn't
     * count, because there was nothing to beat.
     */
    public boolean isRecord(String stat, int value) {
        int before = best == null ? 0 : best.getOrDefault(stat, 0);
        return before > 0 && value > before;
    }

    /** @param values the shown statistics of this life */
    Map<String, Integer> bestAfter(Map<String, Integer> values) {
        Map<String, Integer> result = best == null ? new HashMap<>() : new HashMap<>(best);
        values.forEach((stat, value) -> result.merge(stat, value, Math::max));
        return result;
    }
}
