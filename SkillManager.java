package com.nexusai.blox_fruits;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Skill kullanimi, bekleme sureleri, XP ve istemci senkronu. */
public final class SkillManager {
    private SkillManager() {}

    private static final Map<UUID, long[]> COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> GLOBAL = new ConcurrentHashMap<>();

    public static void cast(ServerPlayerEntity p, int slot) {
        if (slot < 0 || slot > 3) return;
        PlayerData d = PlayerData.get(p.getUuid());
        Fruit f = d.equippedFruit();
        if (f == null) {
            p.sendMessage(Text.literal("Once bir meyve ye! (Meyveye sag tikla)").formatted(Formatting.RED), true);
            return;
        }
        int level = d.level(f);
        if (level < Fruit.UNLOCK[slot]) {
            p.sendMessage(Text.literal("[" + Fruit.KEYS[slot] + "] kilitli! Gereken seviye: " + Fruit.UNLOCK[slot])
                    .formatted(Formatting.RED), true);
            return;
        }
        long now = p.getServer().getTicks();
        Long g = GLOBAL.get(p.getUuid());
        if (g != null && now < g) return;
        long[] cd = COOLDOWNS.computeIfAbsent(p.getUuid(), k -> new long[4]);
        if (now < cd[slot]) {
            double sec = (cd[slot] - now) / 20.0;
            p.sendMessage(Text.literal(String.format("Bekleme: %.1f sn", sec)).formatted(Formatting.GRAY), true);
            return;
        }

        Ability a = f.abilities[slot];
        double power = f.rarity.damage * (1.0 + level * 0.02);
        ServerWorld sw = p.getServerWorld();
        int hits = Abilities.cast(a, p, sw, power);

        cd[slot] = now + a.cooldown;
        GLOBAL.put(p.getUuid(), now + 10);

        p.sendMessage(Text.literal(f.display + " | [" + Fruit.KEYS[slot] + "] " + a.display)
                .formatted(f.rarity.color), true);
        gainXp(p, 5 + hits * 5);
    }

    /** Yenen meyveye XP verir (ayni zamanda kilic cuzdanina eklenir). */
    public static void gainXp(ServerPlayerEntity p, int amount) {
        PlayerData d = PlayerData.get(p.getUuid());
        Fruit f = d.equippedFruit();
        if (f == null || amount <= 0) return;

        int before = d.level(f);
        d.wallet += amount;
        boolean up = d.addXp(f, amount);
        if (up) {
            int now = d.level(f);
            p.sendMessage(Text.literal(f.display + " seviye atladi! Ustalik " + now).formatted(Formatting.GREEN), false);
            for (int i = 1; i < 4; i++) {
                if (before < Fruit.UNLOCK[i] && now >= Fruit.UNLOCK[i]) {
                    p.sendMessage(Text.literal("Yeni guc acildi: [" + Fruit.KEYS[i] + "] " + f.abilities[i].display)
                            .formatted(Formatting.GOLD), false);
                }
            }
            p.getServerWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
                    SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0F, 1.2F);
            PlayerData.save();
        }
        sync(p);
    }

    public static void sync(ServerPlayerEntity p) {
        PlayerData d = PlayerData.get(p.getUuid());
        Fruit f = d.equippedFruit();
        int lvl = f == null ? 0 : d.level(f);
        int xp = f == null ? 0 : d.xp(f);
        ServerPlayNetworking.send(p, new SyncPayload(f == null ? "" : f.id, lvl, xp, PlayerData.need(lvl), d.wallet));
    }
}
