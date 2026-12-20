package me.sukuna.pmntt;

import me.sukuna.pmntt.commands.PMNTTCommand;
import me.sukuna.pmntt.listeners.TempleProtection;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * PMNTT — Phục Ma Ngự Trù Tử
 * Main plugin class. Folia-compatible.
 */
public final class PMNTT extends JavaPlugin {

    private static PMNTT instance;
    private PMNTTCommand   commandHandler;
    private TempleProtection templeProtection;

    @Override
    public void onEnable() {
        instance = this;

        templeProtection = new TempleProtection();
        getServer().getPluginManager().registerEvents(templeProtection, this);

        commandHandler = new PMNTTCommand(this, templeProtection);

        var cmd = getCommand("pmntt");
        if (cmd != null) {
            cmd.setExecutor(commandHandler);
            cmd.setTabCompleter(commandHandler);
        } else {
            getLogger().severe("Lệnh 'pmntt' không tìm thấy trong plugin.yml!");
        }

        getLogger().info("§a[PMNTT] Phục Ma Ngự Trù Tử đã thức tỉnh.");
    }

    @Override
    public void onDisable() {
        if (commandHandler != null) commandHandler.cancelAllTasks();
        getLogger().info("§c[PMNTT] Phục Ma Ngự Trù Tử đã ngủ yên.");
    }

    public static PMNTT getInstance() { return instance; }
    public PMNTTCommand getCommandHandler() { return commandHandler; }
    public TempleProtection getTempleProtection() { return templeProtection; }
}
