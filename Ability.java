package com.nexusai.blox_fruits;

public enum Ability {
    FIRE_BLAST("Fire Blast", 60),
    ICE_FREEZE("Ice Freeze", 80),
    LIGHTNING("Lightning Strike", 100),
    SHOCKWAVE("Shockwave", 80),
    DASH("Dash", 40),
    HEAL("Heal", 200),
    EXPLOSION("Explosion", 100),
    PULL("Pull", 100),
    POISON_CLOUD("Poison Cloud", 120),
    DARKNESS("Darkness", 140),
    FLY("Fly", 100),
    SPEED("Speed Boost", 300),
    RAGE("Rage", 400),
    SHIELD("Shield", 400),
    METEOR("Meteor", 240),
    SLASH("Slash", 40);

    public final String display;
    /** Tick cinsinden bekleme suresi. */
    public final int cooldown;

    Ability(String display, int cooldown) {
        this.display = display;
        this.cooldown = cooldown;
    }
}
