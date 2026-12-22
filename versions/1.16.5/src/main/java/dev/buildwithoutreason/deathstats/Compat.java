package dev.buildwithoutreason.deathstats;

import net.minecraft.client.gui.components.Button;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.world.item.Item;

import java.util.Map;

/** The parts of Minecraft that the shared code uses and that other Minecraft versions have elsewhere. */
final class Compat {
    private Compat() {}

    static Component translatable(String key) {
        return new TranslatableComponent(key);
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

    static void place(Button button, int x, int y, int width) {
        button.x = x;
        button.y = y;
        button.setWidth(width);
    }
}
