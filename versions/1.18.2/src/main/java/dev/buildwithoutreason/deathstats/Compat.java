package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Box;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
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
        return new TranslatableComponent(key, values);
    }

    static Component literal(String text) {
        return new TextComponent(text);
    }

    static Iterable<Item> items() {
        return Registry.ITEM;
    }

    static String id(Item item) {
        return String.valueOf(Registry.ITEM.getKey(item));
    }

    /** For example {@code minecraft:mined/minecraft:stone}. */
    static <T> String id(Stat<T> stat) {
        StatType<T> type = stat.getType();
        return Registry.STAT_TYPE.getKey(type) + "/" + type.getRegistry().getKey(stat.getValue());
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
        for (StatType<?> type : Registry.STAT_TYPE) types.add(String.valueOf(Registry.STAT_TYPE.getKey(type)));
        return types;
    }

    static Button button(Component label, int x, int y, int width, Runnable action) {
        return new Button(x, y, width, 20, label, button -> action.run());
    }

    static Box box(Button button) {
        return new Box(button.x, button.y, button.getWidth(), button.getHeight());
    }

    static void place(Button button, Box box) {
        button.x = box.x;
        button.y = box.y;
        button.setWidth(box.width);
    }
}
