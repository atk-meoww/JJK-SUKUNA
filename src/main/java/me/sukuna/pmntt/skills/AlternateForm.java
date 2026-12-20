package me.sukuna.pmntt.skills;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.sukuna.pmntt.PMNTT;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AlternateForm — Dạng thứ 2 của Sukuna (JJK).
 *
 * Khi /pmntt form2:
 *  • 1 Giant (thân chính — không AI)
 *  • 1 Warden (nhãn trung tâm — không AI)
 *  • 10 Vex (nhát chém nguyền — AI bật, tự tấn công mục tiêu gần)
 *  • 4 Phantom (bóng tối bay — AI bật)
 *  • Slash task định kỳ (mỗi 2s): SWEEP_ATTACK 360° r=12 + damage 35 + Wither kẻ địch
 *
 * /pmntt clear — xóa hết entity + hủy slash task.
 */
public final class AlternateForm {

    private final PMNTT plugin;

    /** Entity đã spawn theo player UUID */
    private final Map<UUID, List<UUID>> spawnedEntities = new HashMap<>();

    /** Slash task định kỳ theo player UUID */
    private final Map<UUID, ScheduledTask> slashTasks = new ConcurrentHashMap<>();

    public AlternateForm(PMNTT plugin) {
        this.plugin = plugin;
    }


    public void spawnForm(Player player) {
        UUID pid = player.getUniqueId();
        spawnedEntities.putIfAbsent(pid, new ArrayList<>());
        List<UUID> uuidList = spawnedEntities.get(pid);

        Location origin = player.getLocation();
        World world = origin.getWorld();
        if (world == null) return;

        Bukkit.getRegionScheduler().run(plugin, origin, t -> {
            Giant giant = world.spawn(origin.clone(), Giant.class);
            giant.setCustomName("§4☠ Phục Ma Ngự Trù Tử ☠");
            giant.setCustomNameVisible(true);
            giant.setAI(false);
            giant.setSilent(false);
            giant.setRemoveWhenFarAway(false);
            uuidList.add(giant.getUniqueId());

            world.spawnParticle(Particle.WITCH,         origin, 80, 1.0, 1.5, 1.0, 0.4);
            world.spawnParticle(Particle.DRAGON_BREATH, origin, 60, 0.5, 1.0, 0.5, 0.3);
            world.playSound(origin, Sound.ENTITY_WITHER_SPAWN, 2.0f, 0.5f);
        });

        Location wardenLoc = origin.clone().add(0, 1, 0);
        Bukkit.getRegionScheduler().run(plugin, wardenLoc, t -> {
            Warden warden = world.spawn(wardenLoc, Warden.class);
            warden.setCustomName("§4◉ Nhãn Diệt Thế");
            warden.setCustomNameVisible(true);
            warden.setAI(false);
            warden.setSilent(false);
            warden.setRemoveWhenFarAway(false);
            uuidList.add(warden.getUniqueId());
        });

        for (int i = 0; i < 10; i++) {
            double angle  = i * (Math.PI * 2.0 / 10);
            double radius = 3.0 + (i % 3) * 1.5;
            double yOff   = (i % 4) * 0.8;
            Location vexLoc = origin.clone().add(
                    radius * Math.cos(angle),
                    yOff,
                    radius * Math.sin(angle));

            Bukkit.getRegionScheduler().run(plugin, vexLoc, t -> {
                Vex vex = world.spawn(vexLoc, Vex.class);
                vex.setCustomName("§5⚔ Nhát Chém Nguyền");
                vex.setCustomNameVisible(false);
                vex.setAI(true);
                vex.setSilent(false);
                vex.setRemoveWhenFarAway(false);
                vex.setHealth(200);
                vex.setLifeTicks(Integer.MAX_VALUE);
                uuidList.add(vex.getUniqueId());
            });
        }

        for (int i = 0; i < 4; i++) {
            double angle   = i * (Math.PI / 2);
            double radius  = 5.0;
            Location pLoc = origin.clone().add(
                    radius * Math.cos(angle),
                    4.0 + i * 0.5,
                    radius * Math.sin(angle));

            Bukkit.getRegionScheduler().run(plugin, pLoc, t -> {
                Phantom phantom = world.spawn(pLoc, Phantom.class);
                phantom.setCustomName("§8◈ Bóng Nguyền");
                phantom.setCustomNameVisible(false);
                phantom.setAI(true);
                phantom.setSilent(false);
                phantom.setRemoveWhenFarAway(false);
                phantom.setSize(3);
                uuidList.add(phantom.getUniqueId());
            });
        }

        ScheduledTask old = slashTasks.remove(pid);
        if (old != null) try { old.cancel(); } catch (Exception ignored) {}

        ScheduledTask slashTask = Bukkit.getRegionScheduler().runAtFixedRate(
                plugin, origin, task -> {

                    if (!player.isOnline() || player.isDead()) {
                        task.cancel();
                        return;
                    }

                    Location center = player.getLocation();
                    World w = center.getWorld();
                    if (w == null) return;

                    final int CLOSE_DIRS  = 24;
                    final int CLOSE_RANGE = 15;
                    for (int dir = 0; dir < CLOSE_DIRS; dir++) {
                        double ang = dir * (Math.PI * 2.0 / CLOSE_DIRS);
                        for (int d = 2; d <= CLOSE_RANGE; d++) {
                            double x = center.getX() + d * Math.cos(ang);
                            double z = center.getZ() + d * Math.sin(ang);
                            w.spawnParticle(Particle.SWEEP_ATTACK, x, center.getY() + 0.5, z, 1, 0, 0, 0, 0);
                            w.spawnParticle(Particle.SWEEP_ATTACK, x, center.getY() + 1.5, z, 1, 0, 0, 0, 0);
                            w.spawnParticle(Particle.SWEEP_ATTACK, x, center.getY() + 2.5, z, 1, 0, 0, 0, 0);
                        }
                    }

                    for (int i = 0; i < 80; i++) {
                        double r   = 2.0 + Math.random() * 500;
                        double ang = Math.random() * 2 * Math.PI;
                        double rx  = center.getX() + r * Math.cos(ang);
                        double rz  = center.getZ() + r * Math.sin(ang);
                        double ry  = center.getY() + Math.random() * 4.0;
                        w.spawnParticle(Particle.SWEEP_ATTACK, rx, ry, rz, 1, 0, 0, 0, 0);
                    }

                    for (int i = 0; i < 30; i++) {
                        double r   = Math.random() * 300;
                        double ang = Math.random() * 2 * Math.PI;
                        double rx  = center.getX() + r * Math.cos(ang);
                        double rz  = center.getZ() + r * Math.sin(ang);
                        w.spawnParticle(Particle.CRIT,          rx, center.getY() + Math.random() * 3, rz, 1, 0, 0, 0, 0.8);
                        w.spawnParticle(Particle.WITCH,         rx, center.getY() + Math.random() * 3, rz, 1, 0.1, 0.2, 0.1, 0.2);
                        w.spawnParticle(Particle.DRAGON_BREATH, rx, center.getY() + Math.random() * 3, rz, 1, 0.1, 0.1, 0.1, 0.1);
                    }

                    for (Entity e : w.getNearbyEntities(center, 200, 20, 200)) {
                        if (!(e instanceof LivingEntity living)) continue;
                        if (e.equals(player)) continue;
                        if (e instanceof Player) continue;

                        Location eLoc = e.getLocation();
                        Bukkit.getRegionScheduler().run(plugin, eLoc, et -> {
                            if (living.isDead()) return;
                            living.damage(35.0, player);
                            living.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 60, 1));
                            w.spawnParticle(Particle.SWEEP_ATTACK,
                                    eLoc.clone().add(0, 1, 0), 5, 0.3, 0.3, 0.3, 0);
                        });
                    }

                    for (Player online : Bukkit.getOnlinePlayers()) {
                        if (online.equals(player)) continue;
                        if (!online.getWorld().equals(w)) continue;

                        double dist = online.getLocation().distance(center);
                        if (dist > 5000) continue;

                        Location pLoc = online.getLocation();
                        Bukkit.getRegionScheduler().run(plugin, pLoc, pt -> {
                            if (online.isDead() || !online.isOnline()) return;
                            online.damage(35.0, player);
                            online.addPotionEffect(new PotionEffect(PotionEffectType.WITHER,   60, 1));
                            online.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 3));
                            w.spawnParticle(Particle.SWEEP_ATTACK,
                                    pLoc.clone().add(0, 1, 0), 8, 0.4, 0.4, 0.4, 0);
                            w.spawnParticle(Particle.CRIT,
                                    pLoc.clone().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0.8);
                        });
                    }

                    w.playSound(center, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 2.0f, 0.3f);
                    w.playSound(center, Sound.BLOCK_BEACON_AMBIENT,       0.8f, 0.3f);
                    w.playSound(center, Sound.ENTITY_WITHER_SHOOT,        0.6f, 0.6f);

                }, 20L, 40L);

        slashTasks.put(pid, slashTask);
    }


    public void clearEntities(Player player) {
        UUID pid = player.getUniqueId();

        ScheduledTask task = slashTasks.remove(pid);
        if (task != null) try { task.cancel(); } catch (Exception ignored) {}

        List<UUID> uuidList = spawnedEntities.getOrDefault(pid, List.of());
        for (UUID entityUUID : uuidList) {
            Entity e = Bukkit.getEntity(entityUUID);
            if (e != null && !e.isDead()) {
                Bukkit.getRegionScheduler().run(plugin, e.getLocation(), t -> {
                    if (!e.isDead()) {
                        e.getWorld().spawnParticle(Particle.EXPLOSION,
                                e.getLocation(), 3, 0.5, 0.5, 0.5, 0.1);
                        e.remove();
                    }
                });
            }
        }

        spawnedEntities.remove(pid);
    }
}
