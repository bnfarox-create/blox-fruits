package com.nexusai.blox_fruits;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.random.Random;

/** Sansa gore meyve secer. Sans 0..999. */
public final class Roller {
    private Roller() {}

    public static Fruit roll(int luck, Random rnd) {
        luck = Math.max(0, Math.min(PlayerData.MAX_LUCK, luck));
        double factor = 1.0 + luck / 25.0;
        FruitRarity[] rs = FruitRarity.values();
        double[] w = new double[rs.length];
        double total = 0;
        for (int i = 0; i < rs.length; i++) {
            w[i] = rs[i].weight * Math.pow(factor, i);
            total += w[i];
        }
        double r = rnd.nextDouble() * total;
        FruitRarity chosen = rs[rs.length - 1];
        for (int i = 0; i < rs.length; i++) {
            r -= w[i];
            if (r <= 0) { chosen = rs[i]; break; }
        }
        List<Fruit> pool = new ArrayList<>();
        for (Fruit f : Fruit.values()) if (f.rarity == chosen) pool.add(f);
        return pool.get(rnd.nextInt(pool.size()));
    }
}
