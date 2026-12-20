package me.sukuna.pmntt.listeners;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TempleProtection — Listener bảo vệ tất cả block trong vùng ngôi đền.
 *
 * Khi một player kích hoạt đền, vùng xung quanh origin (±15 ngang, y-2..y+20)
 * sẽ được bảo vệ: không thể phá block bằng tay hay bằng nổ.
 *
 * Khi đền sụp đổ (/pmntt stop), vùng bảo vệ bị xóa tự động.
 */
public final class TempleProtection implements Listener {

    private static final int H_RADIUS = 15;
    private static final int Y_MIN    = -2;
    private static final int Y_MAX    = 22;

    /** UUID player → tọa độ gốc đền của họ */
    private final Map<UUID, Location> protectedRegions = new ConcurrentHashMap<>();


    /** Bảo vệ vùng đền quanh origin cho player có UUID này. */
    public void protect(UUID ownerUUID, Location origin) {
        protectedRegions.put(ownerUUID, origin.clone());
    }

    /** Hủy bảo vệ vùng đền của player (khi đền sụp đổ). */
    public void unprotect(UUID ownerUUID) {
        protectedRegions.remove(ownerUUID);
    }

    /** Lấy tất cả origin hiện đang bảo vệ. */
    public Collection<Location> allOrigins() {
        return protectedRegions.values();
    }


    private boolean isProtected(Location loc) {
        for (Location origin : protectedRegions.values()) {
            if (!loc.getWorld().equals(origin.getWorld())) continue;
            int dx = Math.abs(loc.getBlockX() - origin.getBlockX());
            int dy = loc.getBlockY() - origin.getBlockY();
            int dz = Math.abs(loc.getBlockZ() - origin.getBlockZ());
            if (dx <= H_RADIUS && dy >= Y_MIN && dy <= Y_MAX && dz <= H_RADIUS) {
                return true;
            }
        }
        return false;
    }


    /** Chặn player phá block trong lãnh địa. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (isProtected(event.getBlock().getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(
                    "§4[PMNTT] §c☠ Khối này được lãnh địa bảo vệ — không thể phá!");
        }
    }

    /** Chặn vụ nổ entity (TNT, creeper...) phá block trong lãnh địa. */
    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(b -> isProtected(b.getLocation()));
    }

    /** Chặn vụ nổ block (TNT đặt tay...) phá block trong lãnh địa. */
    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(b -> isProtected(b.getLocation()));
    }
}
