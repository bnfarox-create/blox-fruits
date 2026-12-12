package com.nexusai.blox_fruits;

import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;

public enum FruitRarity {
    COMMON("Common", Formatting.WHITE, 55, 1.0, Rarity.COMMON),
    UNCOMMON("Uncommon", Formatting.GREEN, 25, 1.15, Rarity.UNCOMMON),
    RARE("Rare", Formatting.AQUA, 12, 1.3, Rarity.RARE),
    LEGENDARY("Legendary", Formatting.GOLD, 6, 1.6, Rarity.EPIC),
    MYTHICAL("Mythical", Formatting.LIGHT_PURPLE, 2, 2.0, Rarity.EPIC);

    public final String display;
    public final Formatting color;
    /** Sans 0 iken temel agirlik. */
    public final int weight;
    /** Guc carpani. */
    public final double damage;
    public final Rarity vanilla;

    FruitRarity(String display, Formatting color, int weight, double damage, Rarity vanilla) {
        this.display = display;
        this.color = color;
        this.weight = weight;
        this.damage = damage;
        this.vanilla = vanilla;
    }
}
