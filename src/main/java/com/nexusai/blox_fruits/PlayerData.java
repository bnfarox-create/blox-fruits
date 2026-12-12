package com.nexusai.blox_fruits;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.loader.api.FabricLoader;

/** Oyuncu basina sans (luck) ve meyve seviyeleri. config/blox_fruits_data.json icine kaydedilir. */
public class PlayerData {
    public static final int MAX_LEVEL = 700;
    public static final int MAX_LUCK = 999;

    public int luck = 0;
    /** meyve id -> [seviye, xp] */
    public Map<String, int[]> fruits = new HashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Map<String, PlayerData> ALL = new HashMap<>();
    private static final Map<UUID, Integer> SKILL = new ConcurrentHashMap<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("blox_fruits_data.json");
    }

    public static synchronized PlayerData get(UUID id) {
        return ALL.computeIfAbsent(id.toString(), k -> new PlayerData());
    }

    public static int selectedSkill(UUID id) { return SKILL.getOrDefault(id, 0); }
    public static void setSelectedSkill(UUID id, int s) { SKILL.put(id, s); }

    public static int need(int level) { return 2 + level / 30; }

    public int level(Fruit f) {
        int[] a = fruits.get(f.id);
        return a == null ? 0 : a[0];
    }

    public int xp(Fruit f) {
        int[] a = fruits.get(f.id);
        return a == null ? 0 : a[1];
    }

    /** XP ekler, seviye atladiysa true doner. */
    public boolean addXp(Fruit f, int amount) {
        int[] a = fruits.computeIfAbsent(f.id, k -> new int[2]);
        if (a[0] >= MAX_LEVEL) return false;
        a[1] += amount;
        boolean up = false;
        while (a[0] < MAX_LEVEL && a[1] >= need(a[0])) {
            a[1] -= need(a[0]);
            a[0]++;
            up = true;
        }
        return up;
    }

    public static synchronized void load() {
        try {
            Path p = file();
            if (Files.exists(p)) {
                Type t = new TypeToken<Map<String, PlayerData>>() {}.getType();
                Map<String, PlayerData> m = GSON.fromJson(Files.readString(p), t);
                if (m != null) ALL = new HashMap<>(m);
            }
        } catch (Exception e) {
            BloxFruitsMod.LOGGER.error("Blox Fruits verisi okunamadi", e);
        }
    }

    public static synchronized void save() {
        try {
            Files.writeString(file(), GSON.toJson(ALL));
        } catch (Exception e) {
            BloxFruitsMod.LOGGER.error("Blox Fruits verisi kaydedilemedi", e);
        }
    }
}
