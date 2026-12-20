package me.sukuna.pmntt.skills;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import me.sukuna.pmntt.PMNTT;
import me.sukuna.pmntt.listeners.TempleProtection;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * TempleBuilder — Paste ngôi đền từ schematic FAWE và quản lý sụp đổ.
 *
 * Schematic: plugins/FastAsyncWorldEdit/schematics/pmntt.schem
 *
 * Khi buildTemple():
 *   1. Đọc pmntt.schem bằng WorldEdit API (FAWE runtime)
 *   2. Paste tại vị trí player
 *   3. Đăng ký vùng bảo vệ vào TempleProtection
 *
 * Khi collapseTemple():
 *   1. Hủy đăng ký bảo vệ
 *   2. Xóa từng layer từ trên xuống với particle + âm thanh
 */
public final class TempleBuilder {

    private static final String SCHEM_PATH =
            "plugins/FastAsyncWorldEdit/schematics/pmntt.schem";

    private static final int COLLAPSE_RADIUS = 16;
    private static final int COLLAPSE_TOP    = 22;
    private static final int COLLAPSE_BOT    = -2;

    private final PMNTT            plugin;
    private final TempleProtection protection;

    /** UUID player → origin đền của họ */
    private final Map<UUID, Location> templeOrigins = new HashMap<>();

    public TempleBuilder(PMNTT plugin, TempleProtection protection) {
        this.plugin     = plugin;
        this.protection = protection;
    }


    public void buildTemple(Player player, Location origin) {
        final Location base = origin.getBlock().getLocation().clone();

        File schemFile = new File(SCHEM_PATH);

        if (!schemFile.exists()) {
            Bukkit.getRegionScheduler().run(plugin, base, t ->
                    player.sendMessage("§c[PMNTT] Không tìm thấy file:\n§7" + SCHEM_PATH));
            return;
        }

        Bukkit.getAsyncScheduler().runNow(plugin, asyncTask -> {
            try {
                ClipboardFormat format = ClipboardFormats.findByFile(schemFile);
                if (format == null) {
                    Bukkit.getRegionScheduler().run(plugin, base, t ->
                            player.sendMessage("§c[PMNTT] Không nhận dạng được định dạng schematic!"));
                    return;
                }

                try (ClipboardReader reader = format.getReader(new FileInputStream(schemFile))) {
                    Clipboard clipboard = reader.read();

                    com.sk89q.worldedit.world.World weWorld = BukkitAdapter.adapt(base.getWorld());
                    BlockVector3 to = BlockVector3.at(
                            base.getBlockX(), base.getBlockY(), base.getBlockZ());

                    try (EditSession editSession = WorldEdit.getInstance()
                            .newEditSession(weWorld)) {

                        Operation op = new ClipboardHolder(clipboard)
                                .createPaste(editSession)
                                .to(to)
                                .ignoreAirBlocks(false)
                                .build();

                        Operations.complete(op);
                    }
                }

                templeOrigins.put(player.getUniqueId(), base);
                protection.protect(player.getUniqueId(), base);

                player.teleportAsync(base.clone().add(0.5, 0, 0.5)).thenAccept(success -> {
                    Bukkit.getRegionScheduler().run(plugin, base, rt -> {
                        base.getWorld().playSound(base, Sound.ENTITY_WITHER_SPAWN, 2.0f, 0.5f);
                        player.sendMessage("§4[PMNTT] §6☠ Phục Ma Ngự Trù Tử — khai mở!");
                        player.sendMessage("§7[PMNTT] Bạn đã được đưa đến ngôi đền.");
                    });
                });

            } catch (Exception e) {
                plugin.getLogger().severe("[PMNTT] Lỗi paste schematic: " + e.getMessage());
                e.printStackTrace();
                Bukkit.getRegionScheduler().run(plugin, base, t ->
                        player.sendMessage("§c[PMNTT] Lỗi paste schematic! Xem console server."));
            }
        });
    }


    public void collapseTemple(Player player) {
        UUID pid    = player.getUniqueId();
        Location origin = templeOrigins.remove(pid);

        protection.unprotect(pid);

        if (origin == null) return;

        World world = origin.getWorld();
        if (world == null) return;

        Bukkit.getRegionScheduler().run(plugin, origin, t ->
                world.playSound(origin, Sound.ENTITY_WITHER_DEATH, 1.5f, 0.4f));

        final int totalLayers = COLLAPSE_TOP - COLLAPSE_BOT + 1;

        for (int i = 0; i < totalLayers; i++) {
            final int y         = COLLAPSE_TOP - i;
            final long delayMs  = (long) i * 100;

            Bukkit.getAsyncScheduler().runDelayed(plugin, asyncTask -> {
                for (int dx = -COLLAPSE_RADIUS; dx <= COLLAPSE_RADIUS; dx++) {
                    for (int dz = -COLLAPSE_RADIUS; dz <= COLLAPSE_RADIUS; dz++) {
                        Location blockLoc = origin.clone().add(dx, y, dz);
                        Bukkit.getRegionScheduler().run(plugin, blockLoc, rt -> {
                            Block b = blockLoc.getBlock();
                            if (!b.getType().isAir() && b.getType() != Material.BEDROCK) {
                                BlockData bd = b.getBlockData();
                                world.spawnParticle(Particle.BLOCK,
                                        blockLoc.clone().add(0.5, 0.5, 0.5),
                                        5, 0.3, 0.3, 0.3, 0.05, bd);
                                world.spawnParticle(Particle.SMOKE,
                                        blockLoc.clone().add(0.5, 0.5, 0.5),
                                        3, 0.2, 0.2, 0.2, 0.03);
                                b.setType(Material.AIR);
                            }
                        });
                    }
                }
                if (Math.abs(y) % 3 == 0) {
                    Bukkit.getRegionScheduler().run(plugin, origin, rt ->
                            world.playSound(origin, Sound.BLOCK_STONE_BREAK,
                                    0.8f, 0.4f + (COLLAPSE_TOP - y) * 0.02f));
                }
            }, delayMs, TimeUnit.MILLISECONDS);
        }
    }
}
