package me.sukuna.pmntt.skills;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.sukuna.pmntt.PMNTT;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

import java.util.Collection;

/**
 * SureHit — Tất Trúng (v2):
 *
 *  BUFF PLAYER:  Speed II + Resistance II (liên tục khi kỹ năng đang chạy)
 *  GIẢI:         Phá block r=16 mỗi 10 tick
 *  BÁT:          20 damage + Wither III (chảy máu) + Slowness V (đi chậm)
 *                + Đóng băng (setFreezeTicks) + Particle SWEEP_ATTACK + SNOWFLAKE tại kẻ địch
 *  SOUND:        ENTITY_WITHER_SHOOT + ENTITY_PLAYER_ATTACK_SWEEP
 *
 *  Không còn vòng kiếm xoay quanh player — thay bằng hiệu ứng chém thẳng vào kẻ địch.
 */
public final class SureHit {

    private final PMNTT plugin;

    public SureHit(PMNTT plugin) {
        this.plugin = plugin;
    }

    public ScheduledTask activate(Player player) {
        Location startLoc = player.getLocation();

        return Bukkit.getRegionScheduler().runAtFixedRate(plugin, startLoc, task -> {
            if (!player.isOnline()) {
                task.cancel();
                return;
            }

            Location center = player.getLocation();
            World world = center.getWorld();
            if (world == null) return;

            Bukkit.getRegionScheduler().run(plugin, center, pt -> {
                player.addPotionEffect(
                        new PotionEffect(PotionEffectType.SPEED, 30, 1, false, false, false));
                player.addPotionEffect(
                        new PotionEffect(PotionEffectType.RESISTANCE, 30, 1, false, false, false));
            });

            Bukkit.getRegionScheduler().run(plugin, center, blockTask -> {
                for (int dx = -16; dx <= 16; dx++) {
                    for (int dy = -5; dy <= 5; dy++) {
                        for (int dz = -16; dz <= 16; dz++) {
                            if (dx * dx + dz * dz > 16 * 16) continue;
                            Location bLoc = center.clone().add(dx, dy, dz);
                            org.bukkit.block.Block b = bLoc.getBlock();
                            Material m = b.getType();
                            if (!m.isAir()
                                    && m != Material.BEDROCK
                                    && m != Material.BARRIER) {
                                b.setType(Material.AIR, false);
                            }
                        }
                    }
                }
            });

            Collection<Entity> nearby = world.getNearbyEntities(center, 16, 16, 16);
            for (Entity e : nearby) {
                if (e instanceof LivingEntity living && !e.equals(player)) {
                    Location eLoc = e.getLocation();

                    Bukkit.getRegionScheduler().run(plugin, eLoc, entityTask -> {
                        if (living.isDead()) return;

                        living.damage(50.0, player);

                        living.addPotionEffect(
                                new PotionEffect(PotionEffectType.WITHER, 100, 2));

                        living.addPotionEffect(
                                new PotionEffect(PotionEffectType.SLOWNESS, 60, 4));

                        int newFreeze = Math.min(living.getFreezeTicks() + 80, 140);
                        living.setFreezeTicks(newFreeze);

                        Location hitLoc = eLoc.clone().add(0, 1.0, 0);
                        world.spawnParticle(Particle.SWEEP_ATTACK, hitLoc, 5, 0.4, 0.3, 0.4, 0);
                        world.spawnParticle(Particle.SNOWFLAKE,    hitLoc, 12, 0.4, 0.3, 0.4, 0.08);
                        world.spawnParticle(Particle.CRIT,         hitLoc, 8,  0.3, 0.3, 0.3, 0.4);
                    });
                }
            }


            for (int i = 0; i < 12; i++) {
                double angle = Math.random() * 2 * Math.PI;
                double r     = 3.0 + Math.random() * 3.0;
                double x = center.getX() + r * Math.cos(angle);
                double z = center.getZ() + r * Math.sin(angle);
                double y = center.getY() + Math.random() * 2.0;
                world.spawnParticle(Particle.SWEEP_ATTACK, x, y, z, 1, 0, 0, 0, 0);
            }

            for (int i = 0; i < 10; i++) {
                double angle = Math.random() * 2 * Math.PI;
                double r     = 6.0 + Math.random() * 6.0;
                double x = center.getX() + r * Math.cos(angle);
                double z = center.getZ() + r * Math.sin(angle);
                double y = center.getY() + Math.random() * 3.0;
                world.spawnParticle(Particle.SWEEP_ATTACK, x, y, z, 1, 0, 0, 0, 0);
            }

            for (int i = 0; i < 6; i++) {
                double angle = Math.random() * 2 * Math.PI;
                double r     = 2.0 + Math.random() * 8.0;
                double x = center.getX() + r * Math.cos(angle);
                double z = center.getZ() + r * Math.sin(angle);
                double y = center.getY() + 2.0 + Math.random() * 3.0;
                world.spawnParticle(Particle.SWEEP_ATTACK, x, y, z, 1, 0, 0, 0, 0);
            }

            for (int i = 0; i < 8; i++) {
                double ax = (Math.random() * 8) - 4;
                double ay = Math.random() * 3;
                double az = (Math.random() * 8) - 4;
                world.spawnParticle(Particle.CRIT,
                        center.getX() + ax, center.getY() + ay, center.getZ() + az,
                        1, 0, 0, 0, 0.5);
            }

            world.spawnParticle(Particle.SOUL, center, 6, 0.5, 0.5, 0.5, 0.05);

            world.playSound(center, Sound.ENTITY_WITHER_SHOOT,        1.0f, 0.5f);
            world.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.6f);
            world.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.7f, 1.2f);

        }, 1L, 10L);
    }

    public void deactivate(ScheduledTask task) {
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }
}
