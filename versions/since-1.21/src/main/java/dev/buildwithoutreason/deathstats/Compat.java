package dev.buildwithoutreason.deathstats;

import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.world.item.Item;

import java.util.Map;

/**
 * The parts of Minecraft that the shared code uses and that versions before 1.21 have elsewhere. A jar for several
 * versions holds this class once, compiled for the oldest, so it only calls what all of them have. That is why it asks
 * holders for names: the class of the IDs themselves was renamed in 1.21.11.
 */
final class Compat {
    private Compat() {}

    static Component translatable(String key) {
        return Component.translatable(key);
    }

    static Iterable<Item> items() {
        return BuiltInRegistries.ITEM;
    }

    static String id(Item item) {
        return BuiltInRegistries.ITEM.wrapAsHolder(item).getRegisteredName();
    }

    /** For example {@code minecraft:mined/minecraft:stone}. */
    static <T> String id(Stat<T> stat) {
        StatType<T> type = stat.getType();
        return BuiltInRegistries.STAT_TYPE.wrapAsHolder(type).getRegisteredName() + "/"
                + type.getRegistry().wrapAsHolder(stat.getValue()).getRegisteredName();
    }

    static Map<Stat<?>, Integer> stats(ClientboundAwardStatsPacket packet) {
        return packet.stats();
    }

    static void place(Button button, int x, int y, int width) {
        button.setPosition(x, y);
        button.setWidth(width);
    }
}
