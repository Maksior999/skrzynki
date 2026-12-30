package pl.skrzynki;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/** Punkty, skiny i ustawienia, zapisywane w config/skrzynki.json */
public class Data {
    public int points = 0;
    public int ticks = 0;
    public Set<String> owned = new HashSet<>();           // stary format, przenoszony do drops
    public List<Drop> drops = new ArrayList<>();
    public Map<String, String> equipped = new HashMap<>(); // przedmiot -> uid egzemplarza

    // ustawienia
    public boolean showItems = true;
    public boolean showHelmet = true;
    public boolean showChestplate = true;
    public boolean showLeggings = true;
    public boolean showBoots = true;
    public boolean showHud = true;

    public static final String[] WEAR_NAMES = {"Factory New", "Minimal Wear", "Field-Tested", "Well-Worn", "Battle-Scarred"};
    public static final String[] WEAR_SHORT = {"FN", "MW", "FT", "WW", "BS"};

    /** Jeden wylosowany egzemplarz skina */
    public static class Drop {
        public String uid;
        public String skin;
        public float wear;   // float 0.00 - 1.00
        public int pattern;  // 0-5, ostatni jest rzadki

        public static Drop create(String skin) {
            Random random = new Random();
            Drop d = new Drop();
            d.uid = UUID.randomUUID().toString();
            d.skin = skin;
            d.wear = random.nextFloat();
            d.pattern = random.nextInt(100) < 3 ? 5 : random.nextInt(5);
            return d;
        }

        public int wearLevel() {
            return wear < 0.07f ? 0 : wear < 0.15f ? 1 : wear < 0.38f ? 2 : wear < 0.45f ? 3 : 4;
        }

        public String modelId() {
            return skin + "_p" + pattern + "_w" + wearLevel();
        }

        public String details() {
            return WEAR_NAMES[wearLevel()] + "  float " + String.format(Locale.ROOT, "%.4f", wear)
                    + "  pattern #" + (pattern + 1) + (pattern == 5 ? " (rzadki)" : "");
        }
    }

    public Drop byUid(String uid) {
        for (Drop d : drops) {
            if (d.uid.equals(uid)) return d;
        }
        return null;
    }

    /** Skin zalozony na dany przedmiot albo null */
    public Drop equippedOn(String item) {
        String uid = equipped.get(item);
        return uid == null ? null : byUid(uid);
    }

    private void migrate() {
        for (String skin : owned) {
            Drop d = Drop.create(skin);
            drops.add(d);
            equipped.replaceAll((item, value) -> value.equals(skin) ? d.uid : value);
        }
        if (!owned.isEmpty()) {
            owned.clear();
            save();
        }
    }

    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skrzynki.json");
    public static Data INSTANCE = load();

    private static Data load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) {
                    d.migrate();
                    return d;
                }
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
