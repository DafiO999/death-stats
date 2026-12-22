package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Life;
import dev.buildwithoutreason.deathstats.core.LifeStat;
import dev.buildwithoutreason.deathstats.core.Playtime;
import net.minecraft.core.registries.BuiltInRegistries;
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

/**
 * A life as the death screen shows it.
 *
 * @param partial  whether the start of the life was missed, which the screen has to say
 * @param survived the time survived, which is always there
 * @param lines    the other statistics that aren't zero, most important first
 */
public record LifeSummary(boolean partial, Line survived, List<Line> lines) {
    /** @param icon the item to draw, or an empty stack for a heart */
    public record Line(ItemStack icon, Component label, String value) {}

    boolean isEmpty() {
        return lines.isEmpty() && survived.value().equals(Playtime.format(0));
    }

    static LifeSummary of(Life life) {
        Set<String> blocks = new HashSet<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof BlockItem) blocks.add(String.valueOf(BuiltInRegistries.ITEM.getKey(item)));
        }
        List<Line> lines = new ArrayList<>();
        for (LifeStat stat : LifeStat.values()) {
            int value = stat.in(life, blocks::contains);
            if (value > 0 && stat != LifeStat.TIME_SURVIVED) lines.add(line(stat, value));
        }
        int survived = LifeStat.TIME_SURVIVED.in(life, blocks::contains);
        return new LifeSummary(life.partial(), line(LifeStat.TIME_SURVIVED, survived), lines);
    }

    private static Line line(LifeStat stat, int value) {
        String number = switch (stat.format) {
            case TIME -> Playtime.format(value);
            case DISTANCE -> StatFormatter.DISTANCE.format(value);
            case TENTHS -> StatFormatter.DIVIDE_BY_TEN.format(value);
            case COUNT -> StatFormatter.DEFAULT.format(value);
        };
        return new Line(icon(stat), Component.translatable(stat.translationKey), number);
    }

    private static ItemStack icon(LifeStat stat) {
        return switch (stat) {
            case TIME_SURVIVED -> new ItemStack(Items.CLOCK);
            case MOB_KILLS -> new ItemStack(Items.ZOMBIE_HEAD);
            case DISTANCE -> new ItemStack(Items.LEATHER_BOOTS);
            case BLOCKS_MINED -> new ItemStack(Items.IRON_PICKAXE);
            case DAMAGE_DEALT -> new ItemStack(Items.IRON_SWORD);
            case DAMAGE_TAKEN -> ItemStack.EMPTY;
            case PLAYER_KILLS -> new ItemStack(Items.PLAYER_HEAD);
            case BLOCKS_PLACED -> new ItemStack(Items.BRICKS);
            case ITEMS_CRAFTED -> new ItemStack(Items.CRAFTING_TABLE);
            case FISH_CAUGHT -> new ItemStack(Items.COD);
            case ANIMALS_BRED -> new ItemStack(Items.WHEAT);
            case TRADES -> new ItemStack(Items.EMERALD);
            case ITEMS_ENCHANTED -> new ItemStack(Items.ENCHANTING_TABLE);
            case CHESTS_OPENED -> new ItemStack(Items.CHEST);
            case JUMPS -> new ItemStack(Items.RABBIT_FOOT);
        };
    }
}
