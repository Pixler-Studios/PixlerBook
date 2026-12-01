package nl.flowerdev.pixlerbook;

import nl.flowerdev.pixlerbook.Managers.BookManager;
import nl.flowerdev.pixlerbook.Managers.ConfigManager;
import nl.flowerdev.pixlerbook.Utils.ChatUtils;
import nl.flowerdev.pixlerbook.Utils.DebugUtils;
import nl.flowerdev.pixlerbook.Utils.LoadUtils;
import nl.flowerdev.pixlerbook.Utils.LogsUtils;
import org.bukkit.plugin.java.JavaPlugin;

public class PixlerBook extends JavaPlugin {
    public String prefix;
    public String version;

    @Override
    public void onEnable() {
        version = getDescription().getVersion();
        ConfigManager.init(this);
        ChatUtils.init(this);
        DebugUtils.init(this);
        LoadUtils.init(this);
        LoadUtils.loadFeatures();
        BookManager.init(this);
        LogsUtils.init(this);
        LogsUtils.sendStartupMessage();


        // LogsUtils.sendUpdateMessage(); - Calls ModrinthUpdateChecker.
    }

    @Override
    public void onDisable() {
        LogsUtils.sendShutdownMessage();
    }
}
