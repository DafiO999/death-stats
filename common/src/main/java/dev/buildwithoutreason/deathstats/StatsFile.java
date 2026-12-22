package dev.buildwithoutreason.deathstats;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import dev.buildwithoutreason.deathstats.core.LifeTracker;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/** Keeps the current life of one player in one world or server between sessions. */
final class StatsFile {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();

    private final Path path;

    StatsFile(Path gameDirectory, String world, UUID player) {
        // World names and addresses can hold characters that file names can't.
        UUID name = UUID.nameUUIDFromBytes((world + '\n' + player).getBytes(StandardCharsets.UTF_8));
        path = gameDirectory.resolve("deathstats").resolve(name + ".json");
    }

    /** @return the saved state, or null if there is none or it can't be read */
    LifeTracker.State load() {
        if (!Files.exists(path)) return null;
        try {
            var state = GSON.fromJson(Files.readString(path), LifeTracker.State.class);
            return state == null || state.lifeStart() == null ? null : state;
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Could not read {}", path, e);
            return null;
        }
    }

    void save(LifeTracker.State state) {
        try {
            Files.createDirectories(path.getParent());
            Path unfinished = path.resolveSibling(path.getFileName() + ".tmp");
            Files.writeString(unfinished, GSON.toJson(state));
            Files.move(unfinished, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", path, e);
        }
    }
}
