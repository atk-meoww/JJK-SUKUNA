package me.sukuna.pmntt.skills;

import me.sukuna.pmntt.PMNTT;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Giải (Dismantle) — Kỹ thuật nguyền của Sukuna.
 *
 * Sóng chém lan toả 360°:
 *  • Tiến 50 block/tick → đạt 2000 block trong ~40 tick (2 giây)
 *  • 24 hướng, 5 tầng cao mỗi hướng
 *  • Damage entity trong 200 block đầu (phần sau là hiệu ứng thuần tuý)
 *  • 30 nhát chém ngẫu nhiên trong không khí mỗi tick
 */
public final class Dismantle {

    private static final int MAX_DIST    = 2000;
    private static final int WAVE_SPEED  = 50;
    private static final int DIRECTIONS  = 24;
    private static final int DAMAGE_DIST = 200;

    private final PMNTT plugin;

    public Dismantle(PMNTT plugin) { this.plugin = plugin; }

    public void cast(Player player) {
        Location center = player.getLocation().clone();
        World world = center.getWorld();
        if (world == null) return;

        Bukkit.getRegionScheduler().run(plugin, center, t -> {
            world.spawnParticle(Particle.WITCH,         center, 80,  0.5, 1.2, 0.5, 0.5);
            world.spawnParticle(Particle.DRAGON_BREATH, center, 60,  0.3, 0.8, 0.3, 0.4);
            world.spawnParticle(Particle.CRIT,          center, 30,  0.8, 1.0, 0.8, 0.6);
            world.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 2.0f, 0.3f);
            world.playSound(center, Sound.BLOCK_BEACON_AMBIENT,       1.5f, 0.4f);
            world.playSound(center, Sound.ENTITY_WITHER_SHOOT,        1.2f, 0.5f);
        });

        final AtomicInteger waveDist = new AtomicInteger(0);
        final Set<UUID> damaged = ConcurrentHashMap.newKeySet();

        Bukkit.getRegionScheduler().runAtFixedRate(plugin, center, task -> {
            int dist = waveDist.addAndGet(WAVE_SPEED);

            if (dist > MAX_DIST) {
                task.cancel();
                return;
            }

            if ((dist / WAVE_SPEED) % 10 == 0) {
                world.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP,
                        0.9f, 0.4f + (float) dist / MAX_DIST * 0.8f);
            }

            for (int dir = 0; dir < DIRECTIONS; dir++) {
                double angle = dir * (Math.PI * 2.0 / DIRECTIONS);
                double x = center.getX() + dist * Math.cos(angle);
                double z = center.getZ() + dist * Math.sin(angle);

                world.spawnParticle(Particle.SWEEP_ATTACK, x, center.getY() + 0.2, z, 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.SWEEP_ATTACK, x, center.getY() + 0.8, z, 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.SWEEP_ATTACK, x, center.getY() + 1.4, z, 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.SWEEP_ATTACK, x, center.getY() + 2.0, z, 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.SWEEP_ATTACK, x, center.getY() + 2.6, z, 1, 0, 0, 0, 0);
                world.spawnParticle(Particle.CRIT,         x, center.getY() + 1.4, z, 2, 0.2, 0.2, 0.2, 0.6);
                world.spawnParticle(Particle.WITCH,        x, center.getY() + 1.4, z, 1, 0.1, 0.1, 0.1, 0.1);
            }

            int rndRange = Math.min(dist + 100, 500);
            for (int i = 0; i < 30; i++) {
                double rDist = Math.random() * rndRange;
                double ang   = Math.random() * 2 * Math.PI;
                double rx    = center.getX() + rDist * Math.cos(ang);
                double rz    = center.getZ() + rDist * Math.sin(ang);
                double ry    = center.getY() + Math.random() * 3.5;
                world.spawnParticle(Particle.SWEEP_ATTACK, rx, ry, rz, 1, 0, 0, 0, 0);
            }
            for (int i = 0; i < 15; i++) {
                double rDist = Math.random() * rndRange;
                double ang   = Math.random() * 2 * Math.PI;
                double rx    = center.getX() + rDist * Math.cos(ang);
                double rz    = center.getZ() + rDist * Math.sin(ang);
                world.spawnParticle(Particle.CRIT, rx, center.getY() + Math.random() * 2, rz,
                        1, 0, 0, 0, 0.7);
            }

            if (dist <= DAMAGE_DIST + WAVE_SPEED) {
                Collection<Entity> nearby = world.getNearbyEntities(
                        center, dist + 3, 5, dist + 3);

                for (Entity e : nearby) {
                    if (!(e instanceof LivingEntity living)) continue;
                    if (e.equals(player)) continue;
                    if (damaged.contains(e.getUniqueId())) continue;

                    double eDist = e.getLocation().distance(center);
                    if (eDist < dist - WAVE_SPEED || eDist > dist + 3) continue;

                    damaged.add(e.getUniqueId());
                    Location eLoc = e.getLocation().clone();

                    Bukkit.getRegionScheduler().run(plugin, eLoc, et -> {
                        if (living.isDead()) return;
                        living.damage(100.0, player);
                        living.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 80, 2));

                        Location hit = eLoc.clone().add(0, 1, 0);
                        world.spawnParticle(Particle.SWEEP_ATTACK, hit, 8,  0.4, 0.4, 0.4, 0);
                        world.spawnParticle(Particle.CRIT,         hit, 12, 0.5, 0.5, 0.5, 0.8);
                        world.spawnParticle(Particle.WITCH,        hit, 8,  0.3, 0.3, 0.3, 0.3);
                        world.playSound(eLoc, Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.5f, 0.7f);
                    });
                }
            }
        }, 1L, 1L);
    }
}
