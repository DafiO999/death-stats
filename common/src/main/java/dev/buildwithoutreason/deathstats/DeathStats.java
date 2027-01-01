package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.Life;
import dev.buildwithoutreason.deathstats.core.LifeSession;
import dev.buildwithoutreason.deathstats.core.LifeTracker;
import dev.buildwithoutreason.deathstats.core.LifeTracker.Moment;
import dev.buildwithoutreason.deathstats.core.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Asks the server for statistics, as the vanilla Statistics screen does, whenever a life begins or ends.
 * Everything here runs on the client thread.
 */
public final class DeathStats {
    private static StatsFile file;
    private static LifeSession session;
    private static Life life;
    private static LifeSummary summary;
    private static JsonFile<Settings> settingsFile;
    private static Settings settings;

    private DeathStats() {}

    /** The life that just ended, or null while it isn't known. */
    public static LifeSummary summary() {
        return summary;
    }

    /** The life in {@link #summary}, or null. */
    static Life life() {
        return life;
    }

    static Settings settings() {
        if (settings == null) {
            Path folder = Minecraft.getInstance().gameDirectory.toPath().resolve("config");
            settingsFile = new JsonFile<>(folder.resolve("deathstats.json"), Settings.class);
            Settings saved = settingsFile.load();
            settings = saved == null ? new Settings() : saved.repaired();
        }
        return settings;
    }

    static void saveSettings() {
        settingsFile.save(settings());
        if (life != null) summary = LifeSummary.of(life, settings);
    }

    public static void onJoin() {
        Minecraft minecraft = Minecraft.getInstance();
        file = new StatsFile(minecraft.gameDirectory.toPath(), world(minecraft), minecraft.player.getUUID());
        session = new LifeSession(file.load(), StatKind::measure);
        begin(Moment.JOIN);
        // The first summary takes the longest, so it is made here behind the loading screen and not at the first death.
        LifeSummary.of(new Life(Collections.emptyMap()), settings());
    }

    public static void onDeath() {
        begin(Moment.DEATH);
    }

    public static void onRespawn() {
        begin(Moment.RESPAWN);
    }

    public static void onTick() {
        if (session != null && !Minecraft.getInstance().isPaused() && session.tick()) ask();
    }

    public static void onStats(ClientboundAwardStatsPacket packet) {
        if (session == null) return;
        Map<String, Integer> changed = new HashMap<>();
        Compat.stats(packet).forEach((stat, value) -> changed.put(Compat.id(stat), value));
        LifeTracker.State before = session.state();
        if (!session.answer(changed)) return;
        LifeTracker.State state = session.state();
        if (state.dead() && state.lastLife() != null) {
            life = state.lastLife();
            summary = LifeSummary.of(life, settings());
        }
        if (state != before) file.save(state);
    }

    private static void begin(Moment moment) {
        life = null;
        summary = null;
        if (session == null) return;
        session.begin(moment);
        ask();
    }

    private static void ask() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
    }

    private static String world(Minecraft minecraft) {
        IntegratedServer local = minecraft.getSingleplayerServer();
        if (local != null) {
            return "world:" + local.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
        }
        ServerData server = minecraft.getCurrentServer();
        if (server == null) return "server";
        return "server:" + (server.ip == null || server.ip.trim().isEmpty() ? server.name : server.ip);
    }
}
