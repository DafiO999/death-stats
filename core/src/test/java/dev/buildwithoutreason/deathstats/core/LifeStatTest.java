package dev.buildwithoutreason.deathstats.core;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LifeStatTest {
    private static int count(LifeStat stat, Map<String, Integer> gained) {
        return stat.in(new Life(gained), "minecraft:stone"::equals);
    }

    @Test
    void addsUpDistancesExceptFalling() {
        assertEquals(30, count(LifeStat.DISTANCE, Map.of(
                "minecraft:custom/minecraft:walk_one_cm", 10,
                "minecraft:custom/minecraft:boat_one_cm", 20,
                "minecraft:custom/minecraft:fall_one_cm", 500,
                "minecraft:custom/minecraft:jump", 3)));
    }

    @Test
    void countsOnlyUsedBlocksAsPlaced() {
        assertEquals(4, count(LifeStat.BLOCKS_PLACED, Map.of(
                "minecraft:used/minecraft:stone", 4,
                "minecraft:used/minecraft:bow", 9,
                "minecraft:mined/minecraft:stone", 7)));
    }

    @Test
    void countsEveryKindOfMinedBlock() {
        assertEquals(12, count(LifeStat.BLOCKS_MINED, Map.of(
                "minecraft:mined/minecraft:stone", 7,
                "minecraft:mined/othermod:ore", 5)));
    }

    @Test
    void knowsWhichGeneralStatisticsItCovers() {
        assertTrue(LifeStat.covers("minecraft:custom/minecraft:jump"));
        assertFalse(LifeStat.covers("minecraft:custom/minecraft:sneak_time"));
        // The total distance has its parts as separate statistics.
        assertFalse(LifeStat.covers("minecraft:custom/minecraft:swim_one_cm"));
    }

    @Test
    void ignoresTotalsThatShrank() {
        assertEquals(Map.of("b", 2), Life.between(Map.of("a", 5, "b", 1), Map.of("a", 3, "b", 3), Map.of()).gained());
    }

    @Test
    void writesTimeLikeAClock() {
        assertEquals("0:05", Playtime.format(100));
        assertEquals("12:30", Playtime.format(15_000));
        assertEquals("1:01:01", Playtime.format(73_220));
    }
}
