package com.nexusai.blox_fruits;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Tum meyve guclerinin sunucu tarafli uygulamasi. */
public final class Abilities {
    private Abilities() {}

    /** Gucu kullanir, vurulan hedef sayisini dondurur (XP icin). */
    public static int cast(Ability a, ServerPlayerEntity p, ServerWorld w, double power) {
        Vec3d look = p.getRotationVec(1.0F).normalize();
        Vec3d eye = p.getEyePos();
        int hits = 0;

        switch (a) {
            case FIRE_BLAST -> {
                play(w, p, SoundEvents.ENTITY_BLAZE_SHOOT);
                trail(w, ParticleTypes.FLAME, eye, look, 12);
                for (LivingEntity e : front(p, w, look, 12, 1.6)) {
                    hurt(w, p, e, 6 * power);
                    e.setOnFireFor(6);
                    hits++;
                }
            }
            case ICE_FREEZE -> {
                play(w, p, SoundEvents.ENTITY_PLAYER_HURT_FREEZE);
                trail(w, ParticleTypes.SNOWFLAKE, eye, look, 10);
                for (LivingEntity e : front(p, w, look, 10, 1.8)) {
                    hurt(w, p, e, 4 * power);
                    eff(e, StatusEffects.SLOWNESS, 100, 4);
                    e.setFrozenTicks(220);
                    hits++;
                }
            }
            case LIGHTNING -> {
                List<LivingEntity> t = front(p, w, look, 15, 3.0);
                if (t.isEmpty()) {
                    strike(w, new Vec3d(eye.x + look.x * 8, p.getY(), eye.z + look.z * 8));
                }
                for (LivingEntity e : t) {
                    strike(w, e.getPos());
                    hurt(w, p, e, 8 * power);
                    hits++;
                }
            }
            case SHOCKWAVE -> {
                play(w, p, SoundEvents.ENTITY_WARDEN_SONIC_BOOM);
                ring(w, ParticleTypes.CLOUD, p.getPos().add(0, 0.2, 0), 2.5);
                ring(w, ParticleTypes.CLOUD, p.getPos().add(0, 0.2, 0), 5.0);
                for (LivingEntity e : around(p, w, p.getPos(), 6)) {
                    hurt(w, p, e, 5 * power);
                    push(e, e.getPos().subtract(p.getPos()).normalize().multiply(1.2).add(0, 0.4, 0));
                    hits++;
                }
            }
            case DASH -> {
                play(w, p, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH);
                for (LivingEntity e : front(p, w, look, 5, 1.5)) {
                    hurt(w, p, e, 4 * power);
                    hits++;
                }
                push(p, look.multiply(2.2).add(0, 0.2, 0));
                eff(p, StatusEffects.SLOW_FALLING, 40, 0);
                burst(w, ParticleTypes.CLOUD, p.getPos().add(0, 0.5, 0), 20, 0.4);
            }
            case HEAL -> {
                play(w, p, SoundEvents.ENTITY_PLAYER_LEVELUP);
                p.heal((float) (6 + power * 2));
                eff(p, StatusEffects.REGENERATION, 100, 1);
                burst(w, ParticleTypes.HEART, p.getPos().add(0, 1.2, 0), 10, 0.5);
            }
            case EXPLOSION -> {
                List<LivingEntity> t = front(p, w, look, 14, 2.0);
                Vec3d c = t.isEmpty()
                        ? new Vec3d(eye.x + look.x * 8, eye.y + look.y * 8, eye.z + look.z * 8)
                        : t.get(0).getPos();
                hits += blast(w, p, c, 4.5, 10 * power, 0);
            }
            case METEOR -> {
                List<LivingEntity> t = front(p, w, look, 20, 3.0);
                Vec3d c = t.isEmpty()
                        ? new Vec3d(p.getX() + look.x * 10, p.getY(), p.getZ() + look.z * 10)
                        : t.get(0).getPos();
                burst(w, ParticleTypes.LAVA, c.add(0, 3, 0), 40, 1.5);
                burst(w, ParticleTypes.FLAME, c.add(0, 1, 0), 60, 2.0);
                hits += blast(w, p, c, 6.0, 16 * power, 5);
            }
            case PULL -> {
                play(w, p, SoundEvents.ENTITY_ENDERMAN_TELEPORT);
                for (LivingEntity e : around(p, w, p.getPos(), 12)) {
                    push(e, p.getPos().subtract(e.getPos()).normalize().multiply(1.2).add(0, 0.2, 0));
                    hurt(w, p, e, 2 * power);
                    burst(w, ParticleTypes.PORTAL, e.getPos().add(0, 1, 0), 15, 0.4);
                    hits++;
                }
                ring(w, ParticleTypes.PORTAL, p.getPos().add(0, 0.5, 0), 3.0);
            }
            case POISON_CLOUD -> {
                play(w, p, SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL);
                ring(w, ParticleTypes.WITCH, p.getPos().add(0, 0.5, 0), 3.0);
                ring(w, ParticleTypes.WITCH, p.getPos().add(0, 1.0, 0), 5.0);
                for (LivingEntity e : around(p, w, p.getPos(), 6)) {
                    eff(e, StatusEffects.POISON, 160, 1);
                    eff(e, StatusEffects.WEAKNESS, 120, 0);
                    hurt(w, p, e, 2 * power);
                    hits++;
                }
            }
            case DARKNESS -> {
                play(w, p, SoundEvents.ENTITY_WITHER_SHOOT);
                ring(w, ParticleTypes.LARGE_SMOKE, p.getPos().add(0, 0.8, 0), 4.0);
                ring(w, ParticleTypes.LARGE_SMOKE, p.getPos().add(0, 1.5, 0), 7.0);
                for (LivingEntity e : around(p, w, p.getPos(), 9)) {
                    eff(e, StatusEffects.BLINDNESS, 140, 0);
                    eff(e, StatusEffects.WITHER, 80, 0);
                    hits++;
                }
            }
            case FLY -> {
                play(w, p, SoundEvents.ENTITY_ENDER_DRAGON_FLAP);
                push(p, new Vec3d(look.x * 1.2, 1.1, look.z * 1.2));
                eff(p, StatusEffects.SLOW_FALLING, 200, 0);
                burst(w, ParticleTypes.CLOUD, p.getPos(), 25, 0.5);
            }
            case SPEED -> {
                play(w, p, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH);
                eff(p, StatusEffects.SPEED, 240, 2);
                eff(p, StatusEffects.JUMP_BOOST, 240, 1);
                burst(w, ParticleTypes.CLOUD, p.getPos().add(0, 0.3, 0), 20, 0.4);
            }
            case RAGE -> {
                play(w, p, SoundEvents.ENTITY_RAVAGER_ROAR);
                eff(p, StatusEffects.STRENGTH, 300, 2);
                eff(p, StatusEffects.RESISTANCE, 300, 1);
                burst(w, ParticleTypes.ANGRY_VILLAGER, p.getPos().add(0, 2, 0), 12, 0.6);
            }
            case SHIELD -> {
                play(w, p, SoundEvents.BLOCK_BEACON_ACTIVATE);
                eff(p, StatusEffects.ABSORPTION, 400, 3);
                eff(p, StatusEffects.RESISTANCE, 200, 2);
                ring(w, ParticleTypes.END_ROD, p.getPos().add(0, 1.0, 0), 1.5);
            }
            case SLASH -> {
                play(w, p, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP);
                trail(w, ParticleTypes.SWEEP_ATTACK, eye, look, 6);
                for (LivingEntity e : front(p, w, look, 6, 2.2)) {
                    hurt(w, p, e, 9 * power);
                    hits++;
                }
            }
        }
        return hits;
    }

    // ---------------- yardimcilar ----------------

    private static void hurt(ServerWorld w, ServerPlayerEntity p, LivingEntity e, double dmg) {
        e.damage(w.getDamageSources().playerAttack(p), (float) dmg);
    }

    private static void eff(LivingEntity e, RegistryEntry<StatusEffect> effect, int ticks, int amp) {
        e.addStatusEffect(new StatusEffectInstance(effect, ticks, amp));
    }

    private static void push(net.minecraft.entity.Entity e, Vec3d v) {
        e.setVelocity(v);
        e.velocityModified = true;
    }

    private static void play(ServerWorld w, ServerPlayerEntity p, SoundEvent s) {
        w.playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    private static void burst(ServerWorld w, ParticleEffect t, Vec3d pos, int count, double spread) {
        w.spawnParticles(t, pos.x, pos.y, pos.z, count, spread, spread, spread, 0.02);
    }

    private static void ring(ServerWorld w, ParticleEffect t, Vec3d c, double r) {
        for (int i = 0; i < 36; i++) {
            double ang = Math.PI * 2 * i / 36.0;
            w.spawnParticles(t, c.x + Math.cos(ang) * r, c.y, c.z + Math.sin(ang) * r, 1, 0.05, 0.05, 0.05, 0.01);
        }
    }

    private static void trail(ServerWorld w, ParticleEffect t, Vec3d from, Vec3d dir, double len) {
        for (double d = 1; d <= len; d += 0.6) {
            Vec3d v = from.add(dir.multiply(d)).add(0, -0.3, 0);
            w.spawnParticles(t, v.x, v.y, v.z, 3, 0.15, 0.15, 0.15, 0.01);
        }
    }

    private static void strike(ServerWorld w, Vec3d pos) {
        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w);
        if (bolt != null) {
            bolt.refreshPositionAfterTeleport(pos);
            bolt.setCosmetic(true);
            w.spawnEntity(bolt);
        }
    }

    /** Blok kirmayan patlama: hasar + efekt. */
    private static int blast(ServerWorld w, ServerPlayerEntity p, Vec3d c, double radius, double dmg, int fireSeconds) {
        burst(w, ParticleTypes.EXPLOSION_EMITTER, c, 1, 0.0);
        burst(w, ParticleTypes.LARGE_SMOKE, c, 20, radius / 3);
        w.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.PLAYERS, 2.0F, 0.8F);
        int n = 0;
        for (LivingEntity e : around(p, w, c, radius)) {
            hurt(w, p, e, dmg);
            if (fireSeconds > 0) e.setOnFireFor(fireSeconds);
            push(e, e.getPos().subtract(c).normalize().multiply(0.8).add(0, 0.35, 0));
            n++;
        }
        return n;
    }

    private static List<LivingEntity> around(ServerPlayerEntity p, ServerWorld w, Vec3d c, double r) {
        Box box = new Box(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r);
        return w.getEntitiesByClass(LivingEntity.class, box,
                e -> e != p && e.isAlive() && e.getPos().distanceTo(c) <= r);
    }

    private static List<LivingEntity> front(ServerPlayerEntity p, ServerWorld w, Vec3d look, double range, double width) {
        Box box = p.getBoundingBox().stretch(look.multiply(range)).expand(width);
        List<LivingEntity> out = new ArrayList<>();
        Vec3d eye = p.getEyePos();
        for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, box, x -> x != p && x.isAlive())) {
            Vec3d to = e.getPos().add(0, e.getHeight() / 2.0, 0).subtract(eye);
            double d = to.dotProduct(look);
            if (d < -0.5 || d > range + 1) continue;
            double off = to.subtract(look.multiply(d)).length();
            if (off <= width + e.getWidth() / 2.0) out.add(e);
        }
        out.sort((a, b) -> Double.compare(a.squaredDistanceTo(p), b.squaredDistanceTo(p)));
        return out;
    }
}
