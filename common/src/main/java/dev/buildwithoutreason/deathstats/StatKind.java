package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Life;
import dev.buildwithoutreason.deathstats.core.LifeStat;
import dev.buildwithoutreason.deathstats.core.Playtime;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.StatFormatter;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/**
 * A statistic that the death screen can show. Besides the ones in {@link LifeStat}, these are all of Minecraft's general
 * statistics and those that mods add, which need nothing but to be registered like Minecraft's own.
 */
final class StatKind {
    /** An hour, or 720 metres. Each format writes it differently. */
    private static final int LARGE = 72_000;
    private static final String GENERAL = "minecraft:custom/";
    /** General statistics that say nothing about a life, or the same as the time survived. */
    private static final Set<String> LEFT_OUT = new HashSet<>(Arrays.asList(
            GENERAL + "minecraft:deaths", GENERAL + "minecraft:leave_game", GENERAL + "minecraft:time_since_death",
            GENERAL + "minecraft:time_since_rest", GENERAL + "minecraft:total_world_time"));

    private static Map<String, StatKind> all;
    private static StatKind survived;

    /** The name in the settings file. */
    final String id;
    /** Whether its icon is a heart instead of an item. */
    final boolean heart;
    /** Whether it is shown unless the player hides it. */
    final boolean usual;
    private final Component label;
    private final ToIntFunction<Life> value;
    private final IntFunction<String> format;
    private final int example;
    /** Finding one takes a look at every item, so it waits until the icon is needed. */
    private final Supplier<Item> findIcon;
    private Item icon;

    private StatKind(String id, Supplier<Item> findIcon, boolean usual, Component label, ToIntFunction<Life> value,
                     IntFunction<String> format, int example) {
        this.id = id;
        this.findIcon = findIcon;
        heart = findIcon == null;
        this.usual = usual;
        this.label = label;
        this.value = value;
        this.format = format;
        this.example = example;
    }

    /** Every statistic but the time survived, in the usual order. */
    static Map<String, StatKind> all() {
        if (all == null) all = Collections.unmodifiableMap(find());
        return all;
    }

    /** The IDs of {@link #all}. */
    static List<String> ids() {
        return new ArrayList<>(all().keySet());
    }

    static StatKind survived() {
        all();
        return survived;
    }

    /** The value of every statistic in a life, by its ID, without the ones that are zero. */
    static Map<String, Integer> measure(Life life) {
        Map<String, Integer> values = new HashMap<>();
        for (StatKind kind : all().values()) values.put(kind.id, kind.in(life));
        values.put(survived.id, survived.in(life));
        values.values().removeIf(value -> value == 0);
        return values;
    }

    /** The item to draw, unless it is a heart. */
    Item icon() {
        if (icon == null) icon = findIcon.get();
        return icon;
    }

    Component label() {
        return label;
    }

    int in(Life life) {
        return value.applyAsInt(life);
    }

    String format(int value) {
        return format.apply(value);
    }

    /** A number to arrange the screen with while there is no real one. */
    int example() {
        return example;
    }

    private static Map<String, StatKind> find() {
        Set<String> blocks = new HashSet<>();
        for (Item item : Compat.items()) {
            if (item instanceof BlockItem) blocks.add(Compat.id(item));
        }
        Map<String, StatKind> found = new LinkedHashMap<>();
        for (LifeStat stat : LifeStat.values()) {
            StatKind kind = new StatKind(stat.id, stat == LifeStat.DAMAGE_TAKEN ? null : () -> icon(stat), true,
                    Compat.translatable(stat.translationKey), life -> stat.in(life, blocks::contains),
                    value -> number(stat.format, value), example(stat));
            if (stat == LifeStat.TIME_SURVIVED) survived = kind;
            else found.put(kind.id, kind);
        }
        List<StatKind> minecraft = new ArrayList<>();
        Compat.eachGeneralStat((id, format) -> {
            if (LifeStat.covers(id) || LEFT_OUT.contains(id)) return;
            String name = id.substring(GENERAL.length());
            boolean modded = !name.startsWith("minecraft:");
            StatKind kind = new StatKind(id, () -> icon(name, format), modded, label("stat.", name),
                    life -> life.gained().getOrDefault(id, 0), format, example(format));
            if (modded) found.put(id, kind);
            else minecraft.add(kind);
        });
        for (String type : Compat.statTypes()) {
            if (type.startsWith("minecraft:")) continue;
            found.put(type, new StatKind(type, () -> icon(type, StatFormatter.DEFAULT::format), true,
                    label("stat_type.", type), life -> sum(life, type + "/"), StatFormatter.DEFAULT::format, 12));
        }
        for (StatKind kind : minecraft) found.put(kind.id, kind);
        return found;
    }

    private static int sum(Life life, String start) {
        long sum = 0;
        for (Map.Entry<String, Integer> entry : life.gained().entrySet()) {
            if (entry.getKey().startsWith(start)) sum += entry.getValue();
        }
        return (int) Math.min(sum, Integer.MAX_VALUE);
    }

    /** The name Minecraft's own Statistics screen shows, or one made from the ID if the mod has none. */
    private static Component label(String start, String name) {
        String key = start + name.replace(':', '.');
        if (Language.getInstance().has(key)) return Compat.translatable(key);
        StringBuilder words = new StringBuilder();
        for (String word : name.substring(name.indexOf(':') + 1).split("[_./]+")) {
            if (word.isEmpty()) continue;
            if (words.length() > 0) words.append(' ');
            words.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return Compat.literal(words.toString());
    }

    /**
     * The item of the same mod that the statistic is named after, for example a furnace for interact_with_furnace
     * and a white bed for sleep_in_bed. If there is none, any item of the mod shows whose statistic it is.
     */
    private static Item icon(String name, IntFunction<String> format) {
        String words = "_" + name.substring(name.indexOf(':') + 1).replace('/', '_').replace('.', '_') + "_";
        String mod = name.substring(0, name.indexOf(':') + 1);
        Item first = null;
        Item best = null;
        int bestLength = 0;
        int bestExtra = 0;
        for (Item candidate : Compat.items()) {
            String id = Compat.id(candidate);
            if (!id.startsWith(mod)) continue;
            if (first == null) first = candidate;
            String item = id.substring(mod.length());
            int start = 0;
            while (start < item.length() && !words.contains("_" + item.substring(start) + "_")) {
                int next = item.indexOf('_', start);
                start = next < 0 ? item.length() : next + 1;
            }
            int length = item.length() - start;
            if (length > bestLength || length > 0 && length == bestLength && start < bestExtra) {
                best = candidate;
                bestLength = length;
                bestExtra = start;
            }
        }
        if (best != null) return best;
        if (isLike(format, StatFormatter.DISTANCE)) return Items.LEATHER_BOOTS;
        if (isLike(format, StatFormatter.TIME)) return Items.CLOCK;
        return first == null || mod.equals("minecraft:") ? Items.PAPER : first;
    }

    private static boolean isLike(IntFunction<String> format, StatFormatter other) {
        return format.apply(LARGE).equals(other.format(LARGE));
    }

    private static Item icon(LifeStat stat) {
        switch (stat) {
            case TIME_SURVIVED: return Items.CLOCK;
            case MOB_KILLS: return Items.ZOMBIE_HEAD;
            case DISTANCE: return Items.LEATHER_BOOTS;
            case BLOCKS_MINED: return Items.IRON_PICKAXE;
            case DAMAGE_DEALT: return Items.IRON_SWORD;
            case PLAYER_KILLS: return Items.PLAYER_HEAD;
            case BLOCKS_PLACED: return Items.BRICKS;
            case ITEMS_CRAFTED: return Items.CRAFTING_TABLE;
            case FISH_CAUGHT: return Items.COD;
            case ANIMALS_BRED: return Items.WHEAT;
            case TRADES: return Items.EMERALD;
            case ITEMS_ENCHANTED: return Items.ENCHANTING_TABLE;
            case CHESTS_OPENED: return Items.CHEST;
            case JUMPS: return Items.RABBIT_FOOT;
            default: throw new IllegalArgumentException("No icon for " + stat);
        }
    }

    private static String number(LifeStat.Format format, int value) {
        switch (format) {
            case TIME: return Playtime.format(value);
            case DISTANCE: return StatFormatter.DISTANCE.format(value);
            case TENTHS: return StatFormatter.DIVIDE_BY_TEN.format(value);
            default: return StatFormatter.DEFAULT.format(value);
        }
    }

    private static int example(LifeStat stat) {
        switch (stat.format) {
            case TIME: return 54_000;
            case DISTANCE: return 184_000;
            case TENTHS: return 1_260;
            default: return stat == LifeStat.BLOCKS_MINED || stat == LifeStat.BLOCKS_PLACED ? 312 : 24;
        }
    }

    /** Formats for distances and times count in small units. */
    private static int example(IntFunction<String> format) {
        return isLike(format, StatFormatter.DEFAULT) ? 12 : LARGE;
    }
}
