package nl.flowerdev.pixlerbook.Listeners;

import nl.flowerdev.pixlerbook.Managers.BookManager;
import nl.flowerdev.pixlerbook.PixlerBook;
import nl.flowerdev.pixlerbook.Models.BookData;
import net.kyori.adventure.inventory.Book;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerListener implements Listener {
    private final PixlerBook plugin;

    public PlayerListener(PixlerBook plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String welcomeBook = plugin.getConfig().getString("settings.welcome_book", "none");

        if (welcomeBook.equalsIgnoreCase("none")) return;
        welcomeBook = welcomeBook.toLowerCase();

        if (!BookManager.bookExists(welcomeBook)) {
            plugin.getLogger().warning("[WELCOME BOOK] ❌ Book " + welcomeBook + " does not exist.");
            return;
        }

        BookData bookData = BookManager.getBookData(welcomeBook);

        if (bookData.premium()) {
            if (dontHavePermission(player, bookData.permission())) return;
        }

        if (havePermission(player)) return;

        Book book = BookManager.createBook(welcomeBook, player);

        assert book != null;
        player.openBook(book);

    }

    private boolean dontHavePermission(CommandSender sender, String perm) {
        return !sender.hasPermission(perm) && !sender.hasPermission("pixlerbook.admin") && !sender.isOp();
    }

    private boolean havePermission(CommandSender sender) {
        return sender.hasPermission("pixlerbook.bypass_welcome") || sender.hasPermission("pixlerbook.admin") || sender.isOp();
    }
}
