package dev.buildwithoutreason.deathstats.core;

import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/** The statistics the death screen can show, most interesting first. */
public enum LifeStat {
    /** Before Minecraft 1.17 the same statistic had another name. */
    TIME_SURVIVED(Format.TIME, "deathstats.survived", custom("play_time").or(custom("play_one_minute"))),
    MOB_KILLS(Format.COUNT, "stat.minecraft.mob_kills", custom("mob_kills")),
    DISTANCE(Format.DISTANCE, "deathstats.distance",
            stat -> stat.startsWith("minecraft:custom/") && stat.endsWith("_one_cm") && !stat.endsWith(":fall_one_cm")),
    BLOCKS_MINED(Format.COUNT, "deathstats.blocks_mined", stat -> stat.startsWith("minecraft:mined/")),
    DAMAGE_DEALT(Format.TENTHS, "stat.minecraft.damage_dealt", custom("damage_dealt")),
    DAMAGE_TAKEN(Format.TENTHS, "stat.minecraft.damage_taken", custom("damage_taken")),
    PLAYER_KILLS(Format.COUNT, "stat.minecraft.player_kills", custom("player_kills")),
    /** Placing a block counts as using its item, so the caller has to say which items are blocks. */
    BLOCKS_PLACED(Format.COUNT, "deathstats.blocks_placed", null),
    ITEMS_CRAFTED(Format.COUNT, "deathstats.items_crafted", stat -> stat.startsWith("minecraft:crafted/")),
    FISH_CAUGHT(Format.COUNT, "stat.minecraft.fish_caught", custom("fish_caught")),
    ANIMALS_BRED(Format.COUNT, "stat.minecraft.animals_bred", custom("animals_bred")),
    TRADES(Format.COUNT, "stat.minecraft.traded_with_villager", custom("traded_with_villager")),
    ITEMS_ENCHANTED(Format.COUNT, "stat.minecraft.enchant_item", custom("enchant_item")),
    CHESTS_OPENED(Format.COUNT, "stat.minecraft.open_chest", custom("open_chest")),
    JUMPS(Format.COUNT, "stat.minecraft.jump", custom("jump"));

    public enum Format { TIME, DISTANCE, TENTHS, COUNT }

    private static final String USED = "minecraft:used/";

    /** The name in the settings file. */
    public final String id = name().toLowerCase(Locale.ROOT);
    public final Format format;
    public final String translationKey;
    private final Predicate<String> includes;

    LifeStat(Format format, String translationKey, Predicate<String> includes) {
        this.format = format;
        this.translationKey = translationKey;
        this.includes = includes;
    }

    /** @param isBlock tells whether an item ID belongs to a block */
    public int in(Life life, Predicate<String> isBlock) {
        Predicate<String> counted = this == BLOCKS_PLACED
                ? stat -> stat.startsWith(USED) && isBlock.test(stat.substring(USED.length()))
                : includes;
        long sum = 0;
        for (Map.Entry<String, Integer> entry : life.gained().entrySet()) {
            if (counted.test(entry.getKey())) sum += entry.getValue();
        }
        return (int) Math.min(sum, Integer.MAX_VALUE);
    }

    /** Whether one of these is the same as a general statistic of Minecraft's, rather than a sum of several. */
    public static boolean covers(String stat) {
        for (LifeStat shown : values()) {
            if (shown != DISTANCE && shown.includes != null && shown.includes.test(stat)) return true;
        }
        return false;
    }

    private static Predicate<String> custom(String name) {
        return ("minecraft:custom/minecraft:" + name)::equals;
    }
}
