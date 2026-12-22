package dev.buildwithoutreason.deathstats;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Finds what is for the running Minecraft version, because one jar can cover several. Each line of the
 * {@code deathstats.versions} file, which the build writes, has the first version it is for and then its mixins.
 * This is used before Minecraft starts, so it can't use any Minecraft class.
 */
final class MinecraftVersion {
    private MinecraftVersion() {}

    static List<String> mixins() {
        try (BufferedReader versions = read("deathstats.versions"); BufferedReader game = read("version.json")) {
            String running = new Gson().fromJson(game, JsonObject.class).get("id").getAsString();
            List<String> mixins = Collections.emptyList();
            for (String line = versions.readLine(); line != null; line = versions.readLine()) {
                List<String> words = Arrays.asList(line.split(" "));
                if (isAtLeast(running, words.get(0))) mixins = words.subList(1, words.size());
            }
            return mixins;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The package with the code for this version, which its last mixin is in too. */
    static String folder() {
        List<String> mixins = mixins();
        String last = mixins.get(mixins.size() - 1);
        return last.substring(0, last.indexOf('.'));
    }

    private static BufferedReader read(String file) throws IOException {
        InputStream stream = MinecraftVersion.class.getClassLoader().getResourceAsStream(file);
        if (stream == null) throw new IOException("Death Stats could not find " + file);
        return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    private static boolean isAtLeast(String version, String oldest) {
        String[] have = version.split("[^0-9]+");
        String[] need = oldest.split("[^0-9]+");
        for (int i = 0; i < need.length; i++) {
            int difference = (i < have.length ? Integer.parseInt(have[i]) : 0) - Integer.parseInt(need[i]);
            if (difference != 0) return difference > 0;
        }
        return true;
    }
}
