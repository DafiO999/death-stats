package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.LifeTracker;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.UUID;

/** Keeps the current life of one player in one world or server between sessions. */
final class StatsFile {
    private final JsonFile<LifeTracker.State> file;

    StatsFile(Path gameDirectory, String world, UUID player) {
        // World names and addresses can hold characters that file names can't.
        UUID name = UUID.nameUUIDFromBytes((world + '\n' + player).getBytes(StandardCharsets.UTF_8));
        file = new JsonFile<>(gameDirectory.resolve("deathstats").resolve(name + ".json"), LifeTracker.State.class);
    }

    /** @return the saved state, or null if there is none or it can't be read */
    LifeTracker.State load() {
        LifeTracker.State state = file.load();
        return state == null || state.lifeStart() == null ? null : state;
    }

    void save(LifeTracker.State state) {
        file.save(state);
    }
}
