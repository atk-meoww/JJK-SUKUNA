package me.sukuna.pmntt.skills;

import me.sukuna.pmntt.PMNTT;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

import java.util.Collection;

/**
 * Phân (Cleave) — Kỹ thuật thích nghi của Sukuna.
 *
 * Chém tập trung mạnh mẽ theo hướng player đang nhìn,
 * hình nón 45°, tầm xa 15 block.
 * Damage thích nghi: 80 — luôn xuyên phá.
 *
 * Particle: SWEEP_ATTACK fan-shape + DRAGON_BREATH + WITCH ở tâm.
 * Sound: ENTITY_WITHER_SHOOT + ENTITY_PLAYER_ATTACK_SWEEP.
 */
public final class Cleave {

    private static final int    RANGE      = 15;
    private static final double CONE_COS   = Math.cos(Math.toRadians(45));

    private final PMNTT plugin;

    public Cleave(PMNTT plugin) {
        this.plugin = plugin;
    }

    /** Kích hoạt Phân theo hướng player đang nhìn. */
    public void cast(Player player) {
        Location center = player.getLocation().clone();
        World world = center.getWorld();
        if (world == null) return;

        float yaw = player.getLocation().getYaw();
        double radYaw  = Math.toRadians(-yaw + 90);
        final double fwdX = Math.cos(radYaw);
        final double fwdZ = Math.sin(radYaw);

        Bukkit.getRegionScheduler().run(plugin, center, t -> {

            world.spawnParticle(Particle.WITCH,         center, 80, 0.2, 0.6, 0.2, 0.6);
            world.spawnParticle(Particle.DRAGON_BREATH, center, 60, 0.1, 0.4, 0.1, 0.5);
            world.spawnParticle(Particle.CRIT,          center, 25, 0.3, 0.5, 0.3, 0.6);
            world.playSound(center, Sound.ENTITY_WITHER_SHOOT,        2.0f, 0.4f);
            world.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.5f, 0.3f);

            for (int d = 1; d <= RANGE; d++) {
                for (double spread = -Math.PI / 4; spread <= Math.PI / 4 + 0.01;
                        spread += Math.PI / 20) {
                    double cos = Math.cos(spread);
                    double sin = Math.sin(spread);

                    double ax = fwdX * cos - fwdZ * sin;
                    double az = fwdX * sin + fwdZ * cos;

                    double x = center.getX() + ax * d;
                    double z = center.getZ() + az * d;

                    world.spawnParticle(Particle.SWEEP_ATTACK,
                            x, center.getY() + 0.2, z, 1, 0, 0, 0, 0);
                    world.spawnParticle(Particle.SWEEP_ATTACK,
                            x, center.getY() + 1.0, z, 1, 0, 0, 0, 0);
                    world.spawnParticle(Particle.SWEEP_ATTACK,
                            x, center.getY() + 1.8, z, 1, 0, 0, 0, 0);
                    world.spawnParticle(Particle.CRIT,
                            x, center.getY() + 1.0, z, 1, 0.1, 0.1, 0.1, 0.4);
                }
            }

            for (int i = 0; i < 20; i++) {
                double rDist  = 1.0 + Math.random() * RANGE;
                double spread = (Math.random() * Math.PI / 2) - Math.PI / 4;
                double cos    = Math.cos(spread);
                double sin    = Math.sin(spread);
                double ax = fwdX * cos - fwdZ * sin;
                double az = fwdX * sin + fwdZ * cos;
                double rx = center.getX() + ax * rDist;
                double rz = center.getZ() + az * rDist;
                double ry = center.getY() + Math.random() * 3.0;
                world.spawnParticle(Particle.SWEEP_ATTACK, rx, ry, rz, 1, 0, 0, 0, 0);
            }
            for (int i = 0; i < 15; i++) {
                double rDist  = Math.random() * RANGE;
                double spread = (Math.random() * Math.PI / 2) - Math.PI / 4;
                double cos    = Math.cos(spread);
                double sin    = Math.sin(spread);
                double ax = fwdX * cos - fwdZ * sin;
                double az = fwdX * sin + fwdZ * cos;
                double rx = center.getX() + ax * rDist;
                double rz = center.getZ() + az * rDist;
                world.spawnParticle(Particle.CRIT,  rx, center.getY() + Math.random() * 2, rz, 1, 0, 0, 0, 0.5);
                world.spawnParticle(Particle.WITCH, rx, center.getY() + Math.random() * 2, rz, 1, 0.1, 0.1, 0.1, 0.1);
            }

            Collection<Entity> nearby = world.getNearbyEntities(
                    center, RANGE + 1, 3, RANGE + 1);

            for (Entity e : nearby) {
                if (!(e instanceof LivingEntity living)) continue;
                if (e.equals(player)) continue;

                Location eLoc = e.getLocation();
                double edx  = eLoc.getX() - center.getX();
                double edz  = eLoc.getZ() - center.getZ();
                double eMag = Math.sqrt(edx * edx + edz * edz);

                if (eMag < 0.1 || eMag > RANGE) continue;

                double dot = (edx / eMag) * fwdX + (edz / eMag) * fwdZ;
                if (dot < CONE_COS) continue;

                Bukkit.getRegionScheduler().run(plugin, eLoc, et -> {
                    if (living.isDead()) return;

                    living.damage(120.0, player);
                    living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 5));
                    living.addPotionEffect(new PotionEffect(PotionEffectType.WITHER,   100, 2));
                    living.setFreezeTicks(Math.min(living.getFreezeTicks() + 60, 140));

                    Location hitLoc = eLoc.clone().add(0, 1, 0);
                    world.spawnParticle(Particle.SWEEP_ATTACK,  hitLoc, 10, 0.5, 0.4, 0.5, 0);
                    world.spawnParticle(Particle.DRAGON_BREATH, hitLoc, 20, 0.4, 0.5, 0.4, 0.2);
                    world.spawnParticle(Particle.CRIT,          hitLoc, 12, 0.4, 0.4, 0.4, 0.6);
                    world.playSound(eLoc, Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.5f, 0.6f);
                });
            }
        });
    }
}
