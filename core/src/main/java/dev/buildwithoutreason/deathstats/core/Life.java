package dev.buildwithoutreason.deathstats.core;

import java.util.HashMap;
import java.util.Map;

/** What changed in a player's statistics during one life. Saved as JSON by its field names. */
public final class Life {
    private final Map<String, Integer> gained;

    public Life(Map<String, Integer> gained) {
        this.gained = gained;
    }

    public static Life between(Map<String, Integer> start, Map<String, Integer> end) {
        Map<String, Integer> gained = new HashMap<>();
        end.forEach((stat, value) -> {
            int growth = value - start.getOrDefault(stat, 0);
            if (growth > 0) gained.put(stat, growth);
        });
        return new Life(gained);
    }

    /** How much each statistic grew, without the ones that didn't. */
    public Map<String, Integer> gained() {
        return gained;
    }
}
