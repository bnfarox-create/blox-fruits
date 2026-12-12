package com.nexusai.blox_fruits;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;

/** Oyuncu verisi: sans, yenen meyve, meyve seviyeleri, XP cuzdani, canta. config/blox_fruits_data.json */
public class PlayerData {
    public static final int MAX_LEVEL = 700;
    public static final int MAX_LUCK = 999;

    /** Seviye atlamak icin gereken XP: ilk seviyeler bu liste, sonrasi hep son deger. */
    public static final int[] NEED = {10, 20, 30, 40, 50, 80, 100, 200, 400, 500, 800, 1000};

    public int luck = 0;
    /** Su an yenmis (aktif) meyve id'si, bossa yok. */
    public String equipped = "";
    /** Harcanabilir XP (kilic almak icin). Her kazanilan meyve XP'si buraya da eklenir. */
    public int wallet = 0;
    public boolean bagGiven = false;
    public List<String> bag = new ArrayList<>();
    /** meyve id -> [seviye, xp] */
    public Map<String, int[]> fruits = new HashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Map<String, PlayerData> ALL = new HashMap<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("blox_fruits_data.json");
    }

    public static synchronized PlayerData get(UUID id) {
        PlayerData d = ALL.computeIfAbsent(id.toString(), k -> new PlayerData());
        if (d.bag == null) d.bag = new ArrayList<>();
        if (d.equipped == null) d.equipped = "";
        if (d.fruits == null) d.fruits = new HashMap<>();
        return d;
    }

    public static int need(int level) {
        return NEED[Math.min(Math.max(level, 0), NEED.length - 1)];
    }

    public Fruit equippedFruit() {
        return Fruit.byId(equipped);
    }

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
