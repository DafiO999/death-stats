package dev.buildwithoutreason.deathstats;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** An object kept in a file between sessions. */
final class JsonFile<T> {
    private static final Logger LOGGER = LogManager.getLogger("Death Stats");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path path;
    private final Class<T> type;

    JsonFile(Path path, Class<T> type) {
        this.path = path;
        this.type = type;
    }

    /** @return what was saved, or null if there is nothing or it can't be read */
    T load() {
        if (!Files.exists(path)) return null;
        try {
            return GSON.fromJson(new String(Files.readAllBytes(path), StandardCharsets.UTF_8), type);
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Could not read {}", path, e);
            return null;
        }
    }

    void save(T value) {
        try {
            Files.createDirectories(path.getParent());
            Path unfinished = path.resolveSibling(path.getFileName() + ".tmp");
            Files.write(unfinished, GSON.toJson(value).getBytes(StandardCharsets.UTF_8));
            Files.move(unfinished, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", path, e);
        }
    }
}
