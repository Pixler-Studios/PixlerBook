package nl.flowerdev.pixlerbook.Utils;

import nl.flowerdev.pixlerbook.PixlerBook;
import nl.flowerdev.pixlerbook.UpdateChecker.ModrinthUpdateChecker;
import org.bukkit.Bukkit;

public class LogsUtils {
    private static PixlerBook plugin;

    public static void init(PixlerBook plugin) {
        LogsUtils.plugin = plugin;
    }

    public static void sendStartupMessage() {
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ff0000P#e58d2ai#c9e22ax#44d666l#2f3ad7e#b16dd4r#ffffffBook plugin enabled!"));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.version));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ffe94fDeveloped by: #ffffff" + String.join(", ", plugin.getDescription().getAuthors())));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
    }
    public static void sendShutdownMessage() {
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ff0000P#e58d2ai#c9e22ax#44d666l#2f3ad7e#b16dd4r#ffffffBook #ff7272plugin disabled!"));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.version));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ffe94fDeveloped by: #ffffff" + String.join(", ", plugin.getDescription().getAuthors())));
        Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
    }

    public static void sendUpdateMessage() {
        // String latestVersion = ModrinthUpdateChecker.isUpdateAvailable(plugin.version);
        String latestVersion = plugin.version;

        if (!latestVersion.equals("false")) {
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("#ff0000P#e58d2ai#c9e22ax#44d666l#2f3ad7e#b16dd4r#ffffffBook &eNew Update Available!"));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&cCurrent Version: &f" + plugin.version));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&aLatest Version: &f" + latestVersion));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor("&e&lYou can download it at: https://github.com/Pixler-Studios/PixlerBook/releases"));
            Bukkit.getConsoleSender().sendMessage(ChatUtils.formatColor(" "));
        }
    }
}
