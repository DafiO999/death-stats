package dev.buildwithoutreason.deathstats.core;

import java.util.HashMap;
import java.util.Map;

/**
 * What changed in a player's statistics during one life.
 *
 * @param gained  how much each statistic grew, without the ones that didn't
 * @param partial whether the start of this life was missed, for example because the mod was installed midway
 */
public record Life(Map<String, Integer> gained, boolean partial) {
    public static Life between(Map<String, Integer> start, Map<String, Integer> end, boolean partial) {
        Map<String, Integer> gained = new HashMap<>();
        end.forEach((stat, value) -> {
            int growth = value - start.getOrDefault(stat, 0);
            if (growth > 0) gained.put(stat, growth);
        });
        return new Life(gained, partial);
    }
}
