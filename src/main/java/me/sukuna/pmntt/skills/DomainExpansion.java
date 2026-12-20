package me.sukuna.pmntt.skills;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.sukuna.pmntt.PMNTT;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Collection;

/**
 * DomainExpansion — "Lãnh Địa Không Kết Giới".
 *
 * Chạy song song với SureHit, mỗi 20 tick:
 *  - Particle vòng tròn r=16 tại y+0 (PORTAL) và y+8 (SOUL_FIRE_FLAME)
 *  - Âm thanh BLOCK_SCULK_SHRIEKER_SHRIEK
 *  - Title cho player + mọi player trong r=30
 *
 * Folia: dùng RegionScheduler.runAtFixedRate tại location ban đầu của player.
 */
public final class DomainExpansion {

    private final PMNTT plugin;

    public DomainExpansion(PMNTT plugin) {
        this.plugin = plugin;
    }


    public ScheduledTask expand(Player player) {
        Location startLoc = player.getLocation();

        return Bukkit.getRegionScheduler().runAtFixedRate(plugin, startLoc, task -> {
            if (!player.isOnline()) {
                task.cancel();
                return;
            }

            Location center = player.getLocation();
            World world = center.getWorld();
            if (world == null) return;

            for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 16.0) {
                double x = center.getX() + 16.0 * Math.cos(angle);
                double z = center.getZ() + 16.0 * Math.sin(angle);

                world.spawnParticle(Particle.PORTAL,
                        x, center.getY(), z,
                        3, 0, 0, 0, 0.1);

                world.spawnParticle(Particle.SOUL_FIRE_FLAME,
                        x, center.getY() + 8.0, z,
                        2, 0, 0, 0, 0.05);
            }

            world.playSound(center, Sound.BLOCK_SCULK_SHRIEKER_SHRIEK, 1.0f, 0.5f);

            Title title = Title.title(
                    Component.text("\u00a74PHỤC MA NGỰ TRÙ TỬ"),
                    Component.text("\u00a77Lãnh địa vô biên đã khai mở"),
                    Title.Times.times(
                            Duration.ofMillis(500),
                            Duration.ofMillis(2000),
                            Duration.ofMillis(500)
                    )
            );

            Collection<Entity> nearby = world.getNearbyEntities(center, 30, 30, 30);
            nearby.stream()
                    .filter(e -> e instanceof Player)
                    .map(e -> (Player) e)
                    .forEach(p -> p.showTitle(title));

            player.showTitle(title);

        }, 1L, 20L);
    }


    public void collapse(ScheduledTask task) {
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }
}
