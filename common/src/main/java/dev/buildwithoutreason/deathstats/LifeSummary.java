package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Life;
import dev.buildwithoutreason.deathstats.core.LifeStat;
import dev.buildwithoutreason.deathstats.core.Playtime;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.StatFormatter;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A life as the death screen shows it. */
public final class LifeSummary {
    /** One statistic with its icon and name. */
    public static final class Line {
        private final ItemStack icon;
        private final Component label;
        private final String value;

        private Line(ItemStack icon, Component label, String value) {
            this.icon = icon;
            this.label = label;
            this.value = value;
        }

        /** The item to draw, or an empty stack for a heart. */
        public ItemStack icon() {
            return icon;
        }

        public Component label() {
            return label;
        }

        public String value() {
            return value;
        }
    }

    private final Line survived;
    private final List<Line> lines;

    private LifeSummary(Line survived, List<Line> lines) {
        this.survived = survived;
        this.lines = lines;
    }

    /** The time survived, which is always there. */
    public Line survived() {
        return survived;
    }

    /** The other statistics that aren't zero, most important first. */
    public List<Line> lines() {
        return lines;
    }

    boolean isEmpty() {
        return lines.isEmpty() && survived.value().equals(Playtime.format(0));
    }

    static LifeSummary of(Life life) {
        Set<String> blocks = new HashSet<>();
        for (Item item : Compat.items()) {
            if (item instanceof BlockItem) blocks.add(Compat.id(item));
        }
        List<Line> lines = new ArrayList<>();
        for (LifeStat stat : LifeStat.values()) {
            int value = stat.in(life, blocks::contains);
            if (value > 0 && stat != LifeStat.TIME_SURVIVED) lines.add(line(stat, value));
        }
        int survived = LifeStat.TIME_SURVIVED.in(life, blocks::contains);
        return new LifeSummary(line(LifeStat.TIME_SURVIVED, survived), lines);
    }

    private static Line line(LifeStat stat, int value) {
        return new Line(icon(stat), Compat.translatable(stat.translationKey), number(stat.format, value));
    }

    private static String number(LifeStat.Format format, int value) {
        switch (format) {
            case TIME: return Playtime.format(value);
            case DISTANCE: return StatFormatter.DISTANCE.format(value);
            case TENTHS: return StatFormatter.DIVIDE_BY_TEN.format(value);
            default: return StatFormatter.DEFAULT.format(value);
        }
    }

    private static ItemStack icon(LifeStat stat) {
        switch (stat) {
            case TIME_SURVIVED: return new ItemStack(Items.CLOCK);
            case MOB_KILLS: return new ItemStack(Items.ZOMBIE_HEAD);
            case DISTANCE: return new ItemStack(Items.LEATHER_BOOTS);
            case BLOCKS_MINED: return new ItemStack(Items.IRON_PICKAXE);
            case DAMAGE_DEALT: return new ItemStack(Items.IRON_SWORD);
            case DAMAGE_TAKEN: return ItemStack.EMPTY;
            case PLAYER_KILLS: return new ItemStack(Items.PLAYER_HEAD);
            case BLOCKS_PLACED: return new ItemStack(Items.BRICKS);
            case ITEMS_CRAFTED: return new ItemStack(Items.CRAFTING_TABLE);
            case FISH_CAUGHT: return new ItemStack(Items.COD);
            case ANIMALS_BRED: return new ItemStack(Items.WHEAT);
            case TRADES: return new ItemStack(Items.EMERALD);
            case ITEMS_ENCHANTED: return new ItemStack(Items.ENCHANTING_TABLE);
            case CHESTS_OPENED: return new ItemStack(Items.CHEST);
            case JUMPS: return new ItemStack(Items.RABBIT_FOOT);
            default: throw new IllegalArgumentException("No icon for " + stat);
        }
    }
}
