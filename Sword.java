package com.nexusai.blox_fruits;

import net.minecraft.item.ToolMaterials;
import net.minecraft.util.Rarity;

/** Kilic Tuccari'ndan XP ile alinan 5 kilic. */
public enum Sword {
    CUTLASS("cutlass", "Cutlass", 150, ToolMaterials.IRON, 3, -2.4F, Rarity.COMMON),
    KATANA("katana", "Katana", 800, ToolMaterials.IRON, 5, -2.2F, Rarity.UNCOMMON),
    DUAL_HEADED("dual_headed_blade", "Dual-Headed Blade", 3000, ToolMaterials.DIAMOND, 5, -2.2F, Rarity.RARE),
    BISENTO("bisento", "Bisento", 8000, ToolMaterials.DIAMOND, 8, -2.8F, Rarity.EPIC),
    DARK_BLADE("dark_blade", "Dark Blade", 20000, ToolMaterials.NETHERITE, 8, -2.4F, Rarity.EPIC);

    public final String id;
    public final String display;
    /** XP fiyati */
    public final int price;
    public final ToolMaterials material;
    public final int baseDamage;
    public final float speed;
    public final Rarity rarity;

    Sword(String id, String display, int price, ToolMaterials material, int baseDamage, float speed, Rarity rarity) {
        this.id = id;
        this.display = display;
        this.price = price;
        this.material = material;
        this.baseDamage = baseDamage;
        this.speed = speed;
        this.rarity = rarity;
    }
}
