package dev.buildwithoutreason.deathstats;

import dev.buildwithoutreason.deathstats.core.LifeTracker;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Keeps the current life of one player in one world or server between sessions. After a long time in a world the file
 * is large enough to stop the game for a few frames, so it is read and written on another thread.
 */
final class StatsFile {
    /** One thread, so that everything happens in order. It ends when there is nothing to do. */
    private static final ExecutorService DISK = new ThreadPoolExecutor(0, 1, 1, TimeUnit.SECONDS, new LinkedBlockingQueue<>(),
            task -> new Thread(task, "Death Stats"));

    private final JsonFile<LifeTracker.State> file;

    StatsFile(Path gameDirectory, String world, UUID player) {
        // World names and addresses can hold characters that file names can't.
        UUID name = UUID.nameUUIDFromBytes((world + '\n' + player).getBytes(StandardCharsets.UTF_8));
        file = new JsonFile<>(gameDirectory.resolve("deathstats").resolve(name + ".json"), LifeTracker.State.class);
    }

    /** @return gives the saved state once it is loaded, or null if there is none or it can't be read */
    Supplier<LifeTracker.State> load() {
        return CompletableFuture.supplyAsync(() -> {
            LifeTracker.State state = file.load();
            return state == null || state.lifeStart() == null ? null : state;
        }, DISK)::join;
    }

    void save(LifeTracker.State state) {
        DISK.execute(() -> file.save(state));
    }
}
