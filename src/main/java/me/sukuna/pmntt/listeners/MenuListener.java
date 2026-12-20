package me.sukuna.pmntt.listeners;

import me.sukuna.pmntt.menu.PMNTTMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * MenuListener — Xử lý click trong inventory GUI của PMNTT.
 *
 * Khi player click vào item trong menu:
 *  1. Hủy sự kiện (tránh lấy item)
 *  2. Đóng inventory
 *  3. Chạy lệnh tương ứng qua player.performCommand()
 */
public final class MenuListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        String title = event.getView().getTitle();
        if (!PMNTTMenu.TITLE.equals(title)) return;

        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        ItemMeta meta = clicked.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) return;

        String name = meta.getDisplayName();

        String cmd = switch (name) {
            case "§6§l☠ Phục Ma Ngự Trù Tử"  -> "pmntt";
            case "§5§l✦ Tất Trúng"            -> "pmntt sure";
            case "§5§l⚔ Giải (Dismantle)"    -> "pmntt giai";
            case "§5§l⚔ Phân (Cleave)"       -> "pmntt phan";
            case "§4§l☠ Dạng Thứ 2"          -> "pmntt form2";
            case "§c§lDừng Tất Cả"            -> "pmntt stop";
            case "§e§lXóa Entity"             -> "pmntt clear";
            default -> null;
        };

        if (cmd != null) {
            player.closeInventory();
            player.performCommand(cmd);
        }
    }
}
