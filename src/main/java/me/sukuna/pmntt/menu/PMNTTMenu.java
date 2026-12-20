package me.sukuna.pmntt.menu;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/**
 * PMNTTMenu — Inventory GUI 5 hàng cho plugin PMNTT.
 *
 * Mở bằng lệnh: /pmntt menu
 *
 * Layout (45 slots — 5 hàng):
 *   Row 0: border tím
 *   Row 1: SHRINE | SURE | GIAI | PHAN
 *   Row 2: separator
 *   Row 3: FORM2 | STOP | CLEAR
 *   Row 4: border tím
 */
public final class PMNTTMenu {

    public static final String TITLE = "§4☠ §5Phục Ma Ngự Trù Tử §4☠";

    public static void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 45, TITLE);

        ItemStack border = glass(Material.PURPLE_STAINED_GLASS_PANE, "§r");
        ItemStack dark   = glass(Material.BLACK_STAINED_GLASS_PANE,  "§r");
        ItemStack sep    = glass(Material.GRAY_STAINED_GLASS_PANE,   "§r");

        for (int i = 0;  i < 9;  i++) inv.setItem(i, border);
        for (int i = 36; i < 45; i++) inv.setItem(i, border);
        inv.setItem(9,  dark); inv.setItem(17, dark);
        inv.setItem(18, sep);  inv.setItem(26, sep);
        inv.setItem(27, dark); inv.setItem(35, dark);


        inv.setItem(10, skill(
                Material.NETHER_STAR,
                "§6§l☠ Phục Ma Ngự Trù Tử",
                List.of(
                        "§7Triệu hồi Malevolent Shrine",
                        "§7sau §f5 giây§7.",
                        "",
                        "§7TP về đền sau khi xây xong.",
                        "",
                        "§8» /pmntt"
                ), true));

        inv.setItem(11, skill(
                Material.BLAZE_POWDER,
                "§5§l✦ Tất Trúng",
                List.of(
                        "§7Khai triển lãnh địa vô biên.",
                        "§7Auto-hit §fmọi kẻ địch§7.",
                        "",
                        "§a+ Speed II §7+ §aResistance II",
                        "§c- Wither §7+ §cSlowness §7+ §cFreeze",
                        "",
                        "§8» /pmntt sure"
                ), false));

        inv.setItem(12, skill(
                Material.IRON_SWORD,
                "§5§l⚔ Giải (Dismantle)",
                List.of(
                        "§7Sóng chém lan rộng §f360°§7.",
                        "§7Phạm vi: §f2000 block",
                        "§7Damage: §c100§7 mỗi nhát",
                        "",
                        "§7Chém §fnhiều nhát§7 vào",
                        "§7không khí xung quanh.",
                        "",
                        "§8» /pmntt giai"
                ), true));

        inv.setItem(13, skill(
                Material.DIAMOND_SWORD,
                "§5§l⚔ Phân (Cleave)",
                List.of(
                        "§7Chém hình nón §f45°§7",
                        "§7về hướng đang nhìn.",
                        "§7Phạm vi: §f15 block",
                        "§7Damage: §c120§7 mỗi nhát",
                        "",
                        "§8» /pmntt phan"
                ), true));

        inv.setItem(14, dark);
        inv.setItem(15, dark);
        inv.setItem(16, dark);

        for (int i = 19; i <= 25; i++) inv.setItem(i, sep);


        inv.setItem(28, skill(
                Material.WITHER_SKELETON_SKULL,
                "§4§l☠ Dạng Thứ 2",
                List.of(
                        "§7Triệu hồi:",
                        "§f  • 10 Vex §7(tự tấn công)",
                        "§f  • 4 Phantom §7(bay + tấn công)",
                        "",
                        "§7Slash task: §fmỗi 2 giây",
                        "§7Phạm vi mob: §f200 block",
                        "§7Phạm vi player: §f5000 block",
                        "",
                        "§8» /pmntt form2"
                ), false));

        inv.setItem(29, dark);

        inv.setItem(30, skill(
                Material.BARRIER,
                "§c§lDừng Tất Cả",
                List.of(
                        "§7Đóng lãnh địa.",
                        "§7Sụp đổ ngôi đền.",
                        "§7Hủy mọi task đang chạy.",
                        "",
                        "§8» /pmntt stop"
                ), false));

        inv.setItem(31, dark);

        inv.setItem(32, skill(
                Material.TNT,
                "§e§lXóa Entity",
                List.of(
                        "§7Dọn sạch toàn bộ entity",
                        "§7đã được triệu hồi bởi Form 2.",
                        "",
                        "§8» /pmntt clear"
                ), false));

        inv.setItem(33, dark);
        inv.setItem(34, dark);

        player.openInventory(inv);
    }


    /** Tạo item kỹ năng có tên, lore, và tuỳ chọn hiệu ứng glint (enchant fake). */
    private static ItemStack skill(Material mat, String name,
                                   List<String> lore, boolean glint) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.setDisplayName(name);
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES,
                ItemFlag.HIDE_UNBREAKABLE);

        if (glint) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        }

        item.setItemMeta(meta);
        return item;
    }

    /** Tạo kính màu làm border (không có tên thực). */
    private static ItemStack glass(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }
}
