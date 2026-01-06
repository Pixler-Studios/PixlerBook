package dev.drygo.MiniBook.Utils;

import dev.drygo.MiniBook.Commands.MiniBookCommand;
import dev.drygo.MiniBook.Commands.MiniBookTabCompleter;
import dev.drygo.MiniBook.Listeners.PlayerListener;
import dev.drygo.MiniBook.Managers.ConfigManager;
import dev.drygo.MiniBook.MiniBook;

import java.util.Objects;

public class LoadUtils {

    private static MiniBook plugin;

    public static void init(MiniBook plugin) {
        LoadUtils.plugin = plugin;
    }

    public static void loadFeatures() {
        loadFiles();
        loadCommands();
        loadListeners();
    }

    public static void loadFiles() {
        ConfigManager.loadConfig();
        ConfigManager.reloadMessages();
        ConfigManager.setPrefix(ConfigManager.getMessageConfig().getString("prefix"));
    }

    private static void loadListeners() {
        plugin.getServer().getPluginManager().registerEvents(new PlayerListener(plugin), plugin);
    }

    private static void loadCommands() {
        if (plugin.getCommand("minibook") == null) {
            plugin.getLogger().severe("❌ Error: /minibook command is not registered in plugin.yml");
        } else {
            Objects.requireNonNull(plugin.getCommand("minibook")).setExecutor(new MiniBookCommand(plugin));
            Objects.requireNonNull(plugin.getCommand("minibook")).setTabCompleter(new MiniBookTabCompleter());
            plugin.getLogger().info("✅ /minibook command was successfully loaded.");
        }
    }
}
