package nl.flowerdev.pixlerbook.Utils;

import nl.flowerdev.pixlerbook.Commands.PixlerBookCommand;
import nl.flowerdev.pixlerbook.Commands.PixlerBookTabCompleter;
import nl.flowerdev.pixlerbook.Listeners.PlayerListener;
import nl.flowerdev.pixlerbook.Managers.ConfigManager;
import nl.flowerdev.pixlerbook.PixlerBook;

import java.util.Objects;

public class LoadUtils {

    private static PixlerBook plugin;

    public static void init(PixlerBook plugin) {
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
        if (plugin.getCommand("pixlerbook") == null) {
            plugin.getLogger().severe("❌ Error: /pixlerbook command is not registered in plugin.yml");
        } else {
            Objects.requireNonNull(plugin.getCommand("pixlerbook")).setExecutor(new PixlerBookCommand(plugin));
            Objects.requireNonNull(plugin.getCommand("pixlerbook")).setTabCompleter(new PixlerBookTabCompleter());
            plugin.getLogger().info("✅ /pixlerbook command was successfully loaded.");
        }
    }
}
