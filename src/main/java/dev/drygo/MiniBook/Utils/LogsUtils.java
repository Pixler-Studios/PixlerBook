package dev.drygo.MiniBook.Utils;

import dev.drygo.MiniBook.MiniBook;
import dev.drygo.MiniBook.UpdateChecker.ModrinthUpdateChecker;
import org.bukkit.Bukkit;

public class LogsUtils {
    private static MiniBook plugin;

    public static void init(MiniBook plugin) {
        LogsUtils.plugin = plugin;
    }

    public static void sendStartupMessage() {
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&c&lM&e&li&a&ln&9&li&r&lBook #a0ff72plugin enabled!"));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.version));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ffe94fDeveloped by: #ffffff" + String.join(", ", plugin.getDescription().getAuthors())));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
    }
    public static void sendShutdownMessage() {
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&c&lM&e&li&a&ln&9&li&r&lBook #ff7272plugin disabled!"));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.version));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ffe94fDeveloped by: #ffffff" + String.join(", ", plugin.getDescription().getAuthors())));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
    }

    public static void sendUpdateMessage() {
        String latestVersion = ModrinthUpdateChecker.isUpdateAvailable( plugin.version);

        if (!latestVersion.equals("false")) {
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&c&lM&e&li&a&ln&9&li&r&lBook &eNew Update Available!"));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&cCurrent Version: &f" + plugin.version));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&aLatest Version: &f" + latestVersion));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&e&lYou can download it at: &fhttps://modrinth.com/plugin/minibook"));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
        }
    }
}
