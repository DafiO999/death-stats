package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.LifeTracker;
import dev.buildwithoutreason.deathstats.core.LifeTracker.Moment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.world.level.storage.LevelResource;

import java.util.HashMap;
import java.util.Map;

/**
 * Asks the server for statistics, as the vanilla Statistics screen does, whenever a life begins or ends.
 * Everything here runs on the client thread.
 */
public final class DeathStats {
    private static final Map<String, Integer> totals = new HashMap<>();
    private static StatsFile file;
    private static LifeTracker tracker;
    /** What the next statistics from the server are for, or null if nothing was asked. */
    private static Moment awaited;
    private static LifeSummary summary;

    private DeathStats() {}

    /** The life that just ended, or null while it isn't known. */
    public static LifeSummary summary() {
        return summary;
    }

    public static void onJoin() {
        var minecraft = Minecraft.getInstance();
        totals.clear();
        file = new StatsFile(minecraft.gameDirectory.toPath(), world(minecraft), minecraft.player.getUUID());
        tracker = new LifeTracker(file.load());
        request(Moment.JOIN);
    }

    public static void onDeath() {
        request(Moment.DEATH);
    }

    public static void onRespawn() {
        request(Moment.RESPAWN);
    }

    /** The server sends every total once after joining, then only those that changed. */
    public static void onStats(Map<Stat<?>, Integer> changed) {
        changed.forEach((stat, value) -> totals.put(id(stat), value));
        if (awaited == null || tracker == null) return;
        var before = tracker.state();
        if (!tracker.record(awaited, totals)) return;
        var state = tracker.state();
        if (awaited == Moment.DEATH && state.lastLife() != null) summary = LifeSummary.of(state.lastLife());
        awaited = null;
        if (state != before) file.save(state);
    }

    private static void request(Moment moment) {
        var connection = Minecraft.getInstance().getConnection();
        summary = null;
        if (connection == null) return;
        awaited = moment;
        connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
    }

    private static String world(Minecraft minecraft) {
        var local = minecraft.getSingleplayerServer();
        if (local != null) {
            return "world:" + local.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
        }
        var server = minecraft.getCurrentServer();
        if (server == null) return "server";
        return "server:" + (server.ip == null || server.ip.isBlank() ? server.name : server.ip);
    }

    /** For example {@code minecraft:mined/minecraft:stone}. */
    private static <T> String id(Stat<T> stat) {
        StatType<T> type = stat.getType();
        return BuiltInRegistries.STAT_TYPE.getKey(type) + "/" + type.getRegistry().getKey(stat.getValue());
    }
}
