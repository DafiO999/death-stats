package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Box;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;

/** The parts of Minecraft that the shared code uses and that other Minecraft versions have elsewhere. */
final class Compat {
    private Compat() {}

    static Component translatable(String key, Object... values) {
        return Component.translatable(key, values);
    }

    static Component literal(String text) {
        return Component.literal(text);
    }

    static Iterable<Item> items() {
        return BuiltInRegistries.ITEM;
    }

    static String id(Item item) {
        return String.valueOf(BuiltInRegistries.ITEM.getKey(item));
    }

    /** For example {@code minecraft:mined/minecraft:stone}. */
    static <T> String id(Stat<T> stat) {
        StatType<T> type = stat.getType();
        return BuiltInRegistries.STAT_TYPE.getKey(type) + "/" + type.getRegistry().getKey(stat.getValue());
    }

    static Map<Stat<?>, Integer> stats(ClientboundAwardStatsPacket packet) {
        return packet.getStats();
    }

    /** Finds every general statistic, Minecraft's own and those of mods, with the way it writes its numbers. */
    static void eachGeneralStat(BiConsumer<String, IntFunction<String>> found) {
        eachStat(Stats.CUSTOM, found);
    }

    private static <T> void eachStat(StatType<T> type, BiConsumer<String, IntFunction<String>> found) {
        for (T value : type.getRegistry()) {
            Stat<T> stat = type.get(value);
            found.accept(id(stat), stat::format);
        }
    }

    /** The kinds of statistics, for example {@code minecraft:mined}. */
    static List<String> statTypes() {
        List<String> types = new ArrayList<>();
        for (StatType<?> type : BuiltInRegistries.STAT_TYPE) types.add(String.valueOf(BuiltInRegistries.STAT_TYPE.getKey(type)));
        return types;
    }

    static Button button(Component label, int x, int y, int width, Runnable action) {
        return Button.builder(label, button -> action.run()).bounds(x, y, width, 20).build();
    }

    static Box box(Button button) {
        return new Box(button.getX(), button.getY(), button.getWidth(), button.getHeight());
    }

    static void place(Button button, Box box) {
        button.setPosition(box.x, box.y);
        button.setWidth(box.width);
    }
}
