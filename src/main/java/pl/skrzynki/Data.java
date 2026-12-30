package pl.skrzynki;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Punkty i skiny, zapisywane w config/skrzynki.json */
public class Data {
    public int points = 0;
    public int ticks = 0;
    public Set<String> owned = new HashSet<>();
    public Map<String, String> equipped = new HashMap<>(); // typ -> rzadkosc

    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skrzynki.json");
    public static Data INSTANCE = load();

    private static Data load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) return d;
            }
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
        return new Data();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
