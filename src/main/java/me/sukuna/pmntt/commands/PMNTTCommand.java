package me.sukuna.pmntt.commands;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.sukuna.pmntt.PMNTT;
import me.sukuna.pmntt.skills.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.*;

/**
 * PMNTTCommand — Toàn bộ sub-command của /pmntt.
 *
 * Dựa theo kỹ thuật nguyền Jujutsu Kaisen (Sukuna):
 *   /pmntt        → Phục Ma Ngự Trù Tử (Malevolent Shrine) — xây đền
 *   /pmntt sure   → Tất Trúng (trong lãnh địa) — auto-hit + cursed energy
 *   /pmntt giai   → Giải (Dismantle) — sóng chém lan rộng 360°
 *   /pmntt phan   → Phân (Cleave) — chém hình nón theo hướng nhìn
 *   /pmntt stop   → Dừng tất cả + đền sụp đổ
 *   /pmntt clear  → Xóa entity đã spawn
 *
 * Folia-safe: KHÔNG dùng BukkitScheduler.
 */
public final class PMNTTCommand implements CommandExecutor, TabCompleter {

    private final PMNTT plugin;

    private final Map<UUID, ScheduledTask> sureHitTasks = new HashMap<>();
    private final Map<UUID, ScheduledTask> domainTasks  = new HashMap<>();

    private final TempleBuilder   templeBuilder;
    private final AlternateForm   alternateForm;
    private final SureHit         sureHit;
    private final DomainExpansion domainExpansion;
    private final Dismantle       dismantle;
    private final Cleave          cleave;

    private static final Set<String> ALLOWED_PLAYERS = Set.of(
            "DieuAnhCuti",
            "HanMeoMeoz"
    );

    public PMNTTCommand(PMNTT plugin, me.sukuna.pmntt.listeners.TempleProtection protection) {
        this.plugin         = plugin;
        this.templeBuilder   = new TempleBuilder(plugin, protection);
        this.alternateForm   = new AlternateForm(plugin);
        this.sureHit         = new SureHit(plugin);
        this.domainExpansion = new DomainExpansion(plugin);
        this.dismantle       = new Dismantle(plugin);
        this.cleave          = new Cleave(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "[PMNTT] Chỉ player mới dùng được lệnh này.");
            return true;
        }

        if (!ALLOWED_PLAYERS.contains(player.getName())) {
            player.sendMessage(ChatColor.DARK_RED + "§4[PMNTT] Ngươi không đủ tư cách triệu hồi sức mạnh này.");
            return true;
        }

        String sub = (args.length > 0) ? args[0].toLowerCase(Locale.ROOT) : "";

        switch (sub) {

            case "" -> {
                player.sendMessage(ChatColor.GOLD
                        + "[PMNTT] §6☠ Phục Ma Ngự Trù Tử sẽ hiện thân sau 5 giây...");
                Bukkit.getRegionScheduler().runDelayed(plugin, player.getLocation(), task -> {
                    templeBuilder.buildTemple(player, player.getLocation());
                    player.sendMessage(ChatColor.DARK_RED + "[PMNTT] §4☠ Phục Ma Ngự Trù Tử — khai mở!");
                }, 100L);
            }

            case "sure" -> {
                UUID uid = player.getUniqueId();

                if (sureHitTasks.containsKey(uid)) {
                    sureHit.deactivate(sureHitTasks.remove(uid));
                }
                if (domainTasks.containsKey(uid)) {
                    domainExpansion.collapse(domainTasks.remove(uid));
                    domainTasks.remove(uid);
                }

                Bukkit.getRegionScheduler().run(plugin, player.getLocation(), clearTask ->
                        player.getActivePotionEffects()
                                .forEach(eff -> player.removePotionEffect(eff.getType())));

                Title domainTitle = Title.title(
                        Component.text("領土拡大 ", NamedTextColor.GOLD)
                                .decorate(TextDecoration.BOLD)
                                .append(Component.text("（Khai triển lãnh địa）",
                                        NamedTextColor.YELLOW)
                                        .decoration(TextDecoration.BOLD, false)),
                        Component.text("無悪魔を鎮圧し、死を根絶する。 ", NamedTextColor.DARK_RED)
                                .append(Component.text("（Phục ma ngự trừ tử）",
                                        NamedTextColor.RED)),
                        Title.Times.times(
                                Duration.ofMillis(600),
                                Duration.ofSeconds(4),
                                Duration.ofMillis(800))
                );

                for (Player online : Bukkit.getOnlinePlayers()) {
                    online.showTitle(domainTitle);
                    Bukkit.getRegionScheduler().run(plugin, online.getLocation(), st ->
                            online.playSound(online.getLocation(),
                                    Sound.BLOCK_BEACON_ACTIVATE, 2.0f, 0.5f));
                }

                player.sendMessage(ChatColor.DARK_PURPLE
                        + "[PMNTT] §5✦ Tất Trúng — trong lãnh địa vô biên, không ai thoát được!");
                player.sendMessage(ChatColor.GRAY + "[PMNTT] §7Toàn bộ hiệu ứng đã bị xóa sạch.");

                ScheduledTask sh = sureHit.activate(player);
                ScheduledTask de = domainExpansion.expand(player);
                sureHitTasks.put(uid, sh);
                domainTasks.put(uid, de);
            }

            case "giai" -> {
                player.sendMessage(ChatColor.DARK_PURPLE
                        + "[PMNTT] §5⚔ Giải — sóng chém nguyền lan rộng!");
                dismantle.cast(player);
            }

            case "phan" -> {
                player.sendMessage(ChatColor.DARK_PURPLE
                        + "[PMNTT] §5⚔ Phân — chém thích nghi vô biên!");
                cleave.cast(player);
            }

            case "form2" -> {
                player.sendMessage(ChatColor.DARK_RED + "[PMNTT] §4☠ Dạng thứ 2 đang hiện thân...");
                alternateForm.spawnForm(player);
            }

            case "stop" -> {
                UUID uid = player.getUniqueId();
                boolean stopped = false;

                if (sureHitTasks.containsKey(uid)) {
                    sureHit.deactivate(sureHitTasks.remove(uid));
                    stopped = true;
                }
                if (domainTasks.containsKey(uid)) {
                    domainExpansion.collapse(domainTasks.remove(uid));
                    stopped = true;
                }

                templeBuilder.collapseTemple(player);

                player.sendMessage(stopped
                        ? ChatColor.YELLOW + "[PMNTT] Lãnh địa đã đóng lại. Ngôi đền đang sụp đổ..."
                        : ChatColor.GRAY   + "[PMNTT] Không có kỹ năng nào đang hoạt động.");
            }

            case "clear" -> {
                alternateForm.clearEntities(player);
                player.sendMessage(ChatColor.GREEN + "[PMNTT] Đã xóa toàn bộ entity trong session.");
            }

            default -> player.sendMessage(ChatColor.RED
                    + "§cDùng: /pmntt [sure|giai|phan|form2|stop|clear]");
        }

        return true;
    }

    /** Hủy tất cả task — gọi khi plugin disable. */
    public void cancelAllTasks() {
        sureHitTasks.values().forEach(t -> { try { t.cancel(); } catch (Exception ignored) {} });
        domainTasks.values().forEach(t  -> { try { t.cancel(); } catch (Exception ignored) {} });
        sureHitTasks.clear();
        domainTasks.clear();
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (args.length == 1) {
            return List.of("sure", "giai", "phan", "form2", "stop", "clear")
                    .stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .toList();
        }
        return List.of();
    }
}
