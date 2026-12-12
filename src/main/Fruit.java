package com.nexusai.blox_fruits;

public enum Fruit {
    ROCKET("rocket", "Rocket", FruitRarity.COMMON, Ability.DASH, Ability.SHOCKWAVE, Ability.EXPLOSION, Ability.METEOR),
    SPIN("spin", "Spin", FruitRarity.COMMON, Ability.SLASH, Ability.SHOCKWAVE, Ability.SPEED, Ability.EXPLOSION),
    BLADE("blade", "Blade", FruitRarity.COMMON, Ability.SLASH, Ability.DASH, Ability.SHOCKWAVE, Ability.RAGE),
    SPRING("spring", "Spring", FruitRarity.COMMON, Ability.DASH, Ability.SHOCKWAVE, Ability.FLY, Ability.EXPLOSION),
    BOMB("bomb", "Bomb", FruitRarity.COMMON, Ability.EXPLOSION, Ability.SHOCKWAVE, Ability.METEOR, Ability.RAGE),
    SMOKE("smoke", "Smoke", FruitRarity.COMMON, Ability.DARKNESS, Ability.DASH, Ability.POISON_CLOUD, Ability.FLY),
    SPIKE("spike", "Spike", FruitRarity.COMMON, Ability.SLASH, Ability.SHOCKWAVE, Ability.EXPLOSION, Ability.RAGE),
    FLAME("flame", "Flame", FruitRarity.UNCOMMON, Ability.FIRE_BLAST, Ability.EXPLOSION, Ability.METEOR, Ability.SHOCKWAVE),
    ICE("ice", "Ice", FruitRarity.UNCOMMON, Ability.ICE_FREEZE, Ability.SHIELD, Ability.SHOCKWAVE, Ability.METEOR),
    SAND("sand", "Sand", FruitRarity.UNCOMMON, Ability.PULL, Ability.SHOCKWAVE, Ability.DARKNESS, Ability.EXPLOSION),
    DARK("dark", "Dark", FruitRarity.UNCOMMON, Ability.DARKNESS, Ability.PULL, Ability.METEOR, Ability.SHOCKWAVE),
    EAGLE("eagle", "Eagle", FruitRarity.UNCOMMON, Ability.FLY, Ability.DASH, Ability.SLASH, Ability.SHOCKWAVE),
    DIAMOND("diamond", "Diamond", FruitRarity.UNCOMMON, Ability.SHIELD, Ability.SHOCKWAVE, Ability.RAGE, Ability.EXPLOSION),
    LIGHT("light", "Light", FruitRarity.RARE, Ability.SLASH, Ability.DASH, Ability.EXPLOSION, Ability.SPEED),
    RUBBER("rubber", "Rubber", FruitRarity.RARE, Ability.DASH, Ability.SHOCKWAVE, Ability.RAGE, Ability.EXPLOSION),
    GHOST("ghost", "Ghost", FruitRarity.RARE, Ability.DARKNESS, Ability.FLY, Ability.POISON_CLOUD, Ability.PULL),
    MAGMA("magma", "Magma", FruitRarity.RARE, Ability.FIRE_BLAST, Ability.METEOR, Ability.EXPLOSION, Ability.SHOCKWAVE),
    QUAKE("quake", "Quake", FruitRarity.LEGENDARY, Ability.SHOCKWAVE, Ability.EXPLOSION, Ability.METEOR, Ability.RAGE),
    BUDDHA("buddha", "Buddha", FruitRarity.LEGENDARY, Ability.SHIELD, Ability.RAGE, Ability.SHOCKWAVE, Ability.EXPLOSION),
    LOVE("love", "Love", FruitRarity.LEGENDARY, Ability.HEAL, Ability.SPEED, Ability.PULL, Ability.SHIELD),
    SPIDER("spider", "Spider", FruitRarity.LEGENDARY, Ability.POISON_CLOUD, Ability.PULL, Ability.SLASH, Ability.DARKNESS),
    SOUND("sound", "Sound", FruitRarity.LEGENDARY, Ability.SHOCKWAVE, Ability.SPEED, Ability.EXPLOSION, Ability.PULL),
    PHOENIX("phoenix", "Phoenix", FruitRarity.LEGENDARY, Ability.HEAL, Ability.FIRE_BLAST, Ability.FLY, Ability.METEOR),
    PORTAL("portal", "Portal", FruitRarity.LEGENDARY, Ability.DASH, Ability.PULL, Ability.FLY, Ability.EXPLOSION),
    RUMBLE("rumble", "Rumble", FruitRarity.LEGENDARY, Ability.LIGHTNING, Ability.DASH, Ability.METEOR, Ability.SHOCKWAVE),
    PAIN("pain", "Pain", FruitRarity.LEGENDARY, Ability.SLASH, Ability.RAGE, Ability.LIGHTNING, Ability.EXPLOSION),
    BLIZZARD("blizzard", "Blizzard", FruitRarity.LEGENDARY, Ability.ICE_FREEZE, Ability.SHOCKWAVE, Ability.METEOR, Ability.SHIELD),
    GRAVITY("gravity", "Gravity", FruitRarity.MYTHICAL, Ability.PULL, Ability.METEOR, Ability.SHOCKWAVE, Ability.DARKNESS),
    MAMMOTH("mammoth", "Mammoth", FruitRarity.MYTHICAL, Ability.RAGE, Ability.SHOCKWAVE, Ability.SHIELD, Ability.METEOR),
    TREX("trex", "T-Rex", FruitRarity.MYTHICAL, Ability.RAGE, Ability.SLASH, Ability.EXPLOSION, Ability.SHOCKWAVE),
    DOUGH("dough", "Dough", FruitRarity.MYTHICAL, Ability.PULL, Ability.SHIELD, Ability.EXPLOSION, Ability.SLASH),
    SHADOW("shadow", "Shadow", FruitRarity.MYTHICAL, Ability.DARKNESS, Ability.PULL, Ability.METEOR, Ability.SLASH),
    VENOM("venom", "Venom", FruitRarity.MYTHICAL, Ability.POISON_CLOUD, Ability.DARKNESS, Ability.EXPLOSION, Ability.PULL),
    CONTROL("control", "Control", FruitRarity.MYTHICAL, Ability.PULL, Ability.FLY, Ability.SHOCKWAVE, Ability.METEOR),
    SPIRIT("spirit", "Spirit", FruitRarity.MYTHICAL, Ability.HEAL, Ability.DARKNESS, Ability.LIGHTNING, Ability.SHIELD),
    DRAGON("dragon", "Dragon", FruitRarity.MYTHICAL, Ability.FIRE_BLAST, Ability.FLY, Ability.METEOR, Ability.RAGE),
    LEOPARD("leopard", "Leopard", FruitRarity.MYTHICAL, Ability.SLASH, Ability.SPEED, Ability.RAGE, Ability.DASH),
    KITSUNE("kitsune", "Kitsune", FruitRarity.MYTHICAL, Ability.FIRE_BLAST, Ability.DASH, Ability.LIGHTNING, Ability.SPEED);

    /** Z / X / C / V skilleri icin gereken meyve seviyesi. */
    public static final int[] UNLOCK = {0, 5, 10, 20};
    public static final String[] KEYS = {"Z", "X", "C", "V"};

    public final String id;
    public final String display;
    public final FruitRarity rarity;
    public final Ability[] abilities;

    Fruit(String id, String display, FruitRarity rarity, Ability a, Ability b, Ability c, Ability d) {
        this.id = id;
        this.display = display;
        this.rarity = rarity;
        this.abilities = new Ability[]{a, b, c, d};
    }

    public static Fruit byId(String id) {
        if (id == null || id.isEmpty()) return null;
        for (Fruit f : values()) if (f.id.equals(id)) return f;
        return null;
    }
}
