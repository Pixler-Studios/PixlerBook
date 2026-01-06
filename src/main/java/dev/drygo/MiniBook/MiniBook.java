package dev.drygo.MiniBook;

import dev.drygo.MiniBook.Managers.BookManager;
import dev.drygo.MiniBook.Managers.ConfigManager;
import dev.drygo.MiniBook.Utils.ChatUtils;
import dev.drygo.MiniBook.Utils.DebugUtils;
import dev.drygo.MiniBook.Utils.LoadUtils;
import dev.drygo.MiniBook.Utils.LogsUtils;
import org.bukkit.plugin.java.JavaPlugin;

public class MiniBook extends JavaPlugin {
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
        LogsUtils.sendUpdateMessage();
    }

    @Override
    public void onDisable() {
        LogsUtils.sendShutdownMessage();
    }
}
