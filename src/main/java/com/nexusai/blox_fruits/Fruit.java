package com.nexusai.blox_fruits;

public enum Fruit {
    ROCKET("rocket", "Rocket", FruitRarity.COMMON, Ability.DASH, Ability.SHOCKWAVE, Ability.EXPLOSION),
    SPIN("spin", "Spin", FruitRarity.COMMON, Ability.SLASH, Ability.SHOCKWAVE, Ability.SPEED),
    BLADE("blade", "Blade", FruitRarity.COMMON, Ability.SLASH, Ability.DASH, Ability.SHOCKWAVE),
    SPRING("spring", "Spring", FruitRarity.COMMON, Ability.DASH, Ability.SHOCKWAVE, Ability.FLY),
    BOMB("bomb", "Bomb", FruitRarity.COMMON, Ability.EXPLOSION, Ability.SHOCKWAVE, Ability.METEOR),
    SMOKE("smoke", "Smoke", FruitRarity.COMMON, Ability.DARKNESS, Ability.DASH, Ability.POISON_CLOUD),
    SPIKE("spike", "Spike", FruitRarity.COMMON, Ability.SLASH, Ability.SHOCKWAVE, Ability.EXPLOSION),
    FLAME("flame", "Flame", FruitRarity.UNCOMMON, Ability.FIRE_BLAST, Ability.EXPLOSION, Ability.METEOR),
    ICE("ice", "Ice", FruitRarity.UNCOMMON, Ability.ICE_FREEZE, Ability.SHIELD, Ability.SHOCKWAVE),
    SAND("sand", "Sand", FruitRarity.UNCOMMON, Ability.PULL, Ability.SHOCKWAVE, Ability.DARKNESS),
    DARK("dark", "Dark", FruitRarity.UNCOMMON, Ability.DARKNESS, Ability.PULL, Ability.METEOR),
    EAGLE("eagle", "Eagle", FruitRarity.UNCOMMON, Ability.FLY, Ability.DASH, Ability.SLASH),
    DIAMOND("diamond", "Diamond", FruitRarity.UNCOMMON, Ability.SHIELD, Ability.SHOCKWAVE, Ability.RAGE),
    LIGHT("light", "Light", FruitRarity.RARE, Ability.SLASH, Ability.DASH, Ability.EXPLOSION),
    RUBBER("rubber", "Rubber", FruitRarity.RARE, Ability.DASH, Ability.SHOCKWAVE, Ability.RAGE),
    GHOST("ghost", "Ghost", FruitRarity.RARE, Ability.DARKNESS, Ability.FLY, Ability.POISON_CLOUD),
    MAGMA("magma", "Magma", FruitRarity.RARE, Ability.FIRE_BLAST, Ability.METEOR, Ability.EXPLOSION),
    QUAKE("quake", "Quake", FruitRarity.LEGENDARY, Ability.SHOCKWAVE, Ability.EXPLOSION, Ability.METEOR),
    BUDDHA("buddha", "Buddha", FruitRarity.LEGENDARY, Ability.SHIELD, Ability.RAGE, Ability.SHOCKWAVE),
    LOVE("love", "Love", FruitRarity.LEGENDARY, Ability.HEAL, Ability.SPEED, Ability.PULL),
    SPIDER("spider", "Spider", FruitRarity.LEGENDARY, Ability.POISON_CLOUD, Ability.PULL, Ability.SLASH),
    SOUND("sound", "Sound", FruitRarity.LEGENDARY, Ability.SHOCKWAVE, Ability.SPEED, Ability.EXPLOSION),
    PHOENIX("phoenix", "Phoenix", FruitRarity.LEGENDARY, Ability.HEAL, Ability.FIRE_BLAST, Ability.FLY),
    PORTAL("portal", "Portal", FruitRarity.LEGENDARY, Ability.DASH, Ability.PULL, Ability.FLY),
    RUMBLE("rumble", "Rumble", FruitRarity.LEGENDARY, Ability.LIGHTNING, Ability.DASH, Ability.METEOR),
    PAIN("pain", "Pain", FruitRarity.LEGENDARY, Ability.SLASH, Ability.RAGE, Ability.LIGHTNING),
    BLIZZARD("blizzard", "Blizzard", FruitRarity.LEGENDARY, Ability.ICE_FREEZE, Ability.SHOCKWAVE, Ability.METEOR),
    GRAVITY("gravity", "Gravity", FruitRarity.MYTHICAL, Ability.PULL, Ability.METEOR, Ability.SHOCKWAVE),
    MAMMOTH("mammoth", "Mammoth", FruitRarity.MYTHICAL, Ability.RAGE, Ability.SHOCKWAVE, Ability.SHIELD),
    TREX("trex", "T-Rex", FruitRarity.MYTHICAL, Ability.RAGE, Ability.SLASH, Ability.EXPLOSION),
    DOUGH("dough", "Dough", FruitRarity.MYTHICAL, Ability.PULL, Ability.SHIELD, Ability.EXPLOSION),
    SHADOW("shadow", "Shadow", FruitRarity.MYTHICAL, Ability.DARKNESS, Ability.PULL, Ability.METEOR),
    VENOM("venom", "Venom", FruitRarity.MYTHICAL, Ability.POISON_CLOUD, Ability.DARKNESS, Ability.EXPLOSION),
    CONTROL("control", "Control", FruitRarity.MYTHICAL, Ability.PULL, Ability.FLY, Ability.SHOCKWAVE),
    SPIRIT("spirit", "Spirit", FruitRarity.MYTHICAL, Ability.HEAL, Ability.DARKNESS, Ability.LIGHTNING),
    DRAGON("dragon", "Dragon", FruitRarity.MYTHICAL, Ability.FIRE_BLAST, Ability.FLY, Ability.METEOR),
    LEOPARD("leopard", "Leopard", FruitRarity.MYTHICAL, Ability.SLASH, Ability.SPEED, Ability.RAGE),
    KITSUNE("kitsune", "Kitsune", FruitRarity.MYTHICAL, Ability.FIRE_BLAST, Ability.DASH, Ability.LIGHTNING);

    /** Skill 1 / 2 / 3 icin gereken meyve seviyesi. */
    public static final int[] UNLOCK = {0, 15, 50};

    public final String id;
    public final String display;
    public final FruitRarity rarity;
    public final Ability[] abilities;

    Fruit(String id, String display, FruitRarity rarity, Ability a, Ability b, Ability c) {
        this.id = id;
        this.display = display;
        this.rarity = rarity;
        this.abilities = new Ability[]{a, b, c};
    }

    public static Fruit byId(String id) {
        for (Fruit f : values()) if (f.id.equals(id)) return f;
        return null;
    }
}
