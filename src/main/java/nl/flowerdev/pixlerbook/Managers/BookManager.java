package nl.flowerdev.pixlerbook.Managers;

import nl.flowerdev.pixlerbook.PixlerBook;
import nl.flowerdev.pixlerbook.Models.BookData;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;

public class BookManager {

    private static PixlerBook plugin;
    private static MiniMessage miniMessage;
    private static Map<String, BookData> books;
    private static File booksFolder;

    public static void init(PixlerBook plugin) {
        BookManager.plugin = plugin;
        miniMessage = MiniMessage.miniMessage();
        books = new HashMap<>();

        File loadBooksFolder = new File(plugin.getDataFolder(), "books");
        if (!loadBooksFolder.exists()) {
            loadBooksFolder.mkdirs();
            plugin.getLogger().info("[BOOK LOADING] ✅ Created 'books' folder");
        }

        booksFolder = loadBooksFolder;
        loadBooks();
    }

    public static void loadBooks() {
        books.clear();

        File[] files = booksFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null || files.length == 0) {
            createExampleBooks();
        }

        files = booksFolder.listFiles((dir, name) -> name.endsWith(".yml"));

        if (files == null) {
            plugin.getLogger().warning("[BOOK LOADING] ❌ Can't find book folder.");
            return;
        }

        for (File file : files) {
            try {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
                String bookId = file.getName().replace(".yml", "");

                String title = config.getString("title", "Unknown Book");
                String author = config.getString("author", "Unknown");
                List<String> pages = config.getStringList("pages");
                boolean premium = config.getBoolean("premium", false);
                String permission = config.getString("permission", "pixlerbook.book." + bookId);

                BookData bookData = new BookData(title, author, pages, premium, permission);
                books.put(bookId, bookData);

                try {
                    Permission perm = new Permission(
                            bookData.permission(),
                            "Access to book: " + bookData.title(),
                            bookData.premium() ? PermissionDefault.FALSE : PermissionDefault.TRUE
                    );

                    if (plugin.getServer().getPluginManager().getPermission(bookData.permission()) == null) {
                        plugin.getServer().getPluginManager().addPermission(perm);
                        plugin.getLogger().info("[BOOK LOADING] ✅ Registered permission: " + bookData.permission());
                    }
                } catch (Exception e) {
                    plugin.getLogger().warning("[BOOK LOADING] ❌ Could not register permission for book " + bookId);
                }

                String premiumTag = premium ? " [PREMIUM]" : "";
                plugin.getLogger().info("[BOOK LOADING] ✅ Loaded book: " + bookId + premiumTag + " (" + file.getName() + ")");
            } catch (Exception e) {
                plugin.getLogger().warning("[BOOK LOADING] ❌ Error on book loading " + file.getName() + ": " + e.getMessage());
            }
        }

        plugin.getLogger().info("[BOOK LOADING] ✅ Loaded " + books.size() + " book(s)");
    }

    private static void createExampleBooks() {
        plugin.getLogger().info("[BOOK LOADING] Loading example books...");

        createExampleBook("welcome.yml");
        createExampleBook("tutorial.yml");
        createExampleBook("vip.yml");
    }

    private static void createExampleBook(String fileName) {
        File bookFile = new File(booksFolder, fileName);
        if (!bookFile.exists()) {
            try (InputStream in = plugin.getResource("books/" + fileName)) {
                if (in != null) {
                    Files.copy(in, bookFile.toPath());
                    plugin.getLogger().info("[BOOK LOADING] ✅ Creating example book: " + fileName);
                }
            } catch (IOException e) {
                plugin.getLogger().warning("[BOOK LOADING] ❌ Failed on creating book " + fileName + ": " + e.getMessage());
            }
        }
    }

    public static boolean createTemplateBook(String bookId, String title, String author) {
        File bookFile = new File(booksFolder, bookId + ".yml");

        if (bookFile.exists()) {
            return false;
        }

        YamlConfiguration config = new YamlConfiguration();
        config.set("title", title);
        config.set("author", author);
        config.set("premium", false);
        config.set("permission", "pixlerbook.book." + bookId);
        config.set("pages", List.of(
                "<center><bold>" + title + "</bold>\n\n<gray>This is the first page.</gray>",
                "<center>Second page</center>\n\nEdit this file in:\n<gold>plugins/PixlerBook/books/" + bookId + ".yml</gold>"
        ));

        try {
            config.save(bookFile);
            loadBooks();
            return true;
        } catch (IOException e) {
            plugin.getLogger().warning("[BOOK LOADING] ❌ Error on loading book " + bookId + ": " + e.getMessage());
            return false;
        }
    }

    public static boolean createNewBook(
            String bookId,
            String title,
            String author,
            Boolean premium,
            String permission,
            List<String> pages
    ) {
        File bookFile = new File(booksFolder, bookId + ".yml");

        if (bookFile.exists()) {
            return false;
        }

        YamlConfiguration config = new YamlConfiguration();
        config.set("title", title);
        config.set("author", author);
        config.set("premium", premium);

        config.set("premium", Objects.requireNonNullElse(premium, false));
        config.set("permission", Objects.requireNonNullElseGet(permission, () -> "pixlerbok.book." + bookId));

        if (pages == null || pages.isEmpty()) {
            pages = List.of(
                    "<bold>" + title + "</bold></center>\n\n<gray>This book has no pages.</gray>"
            );
        }

        config.set("pages", pages);

        try {
            config.save(bookFile);
            loadBooks();
            return true;
        } catch (IOException e) {
            plugin.getLogger().warning(
                    "[BOOK LOADING] ❌ Error on loading book " + bookId + ": " + e.getMessage()
            );
            return false;
        }
    }

    public static net.kyori.adventure.inventory.Book createBook(String bookId, Player player) {
        BookData bookData = books.get(bookId);

        if (bookData == null) {
            return null;
        }

        boolean usePlaceholders = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;

        String parsedTitle = usePlaceholders ?
                PlaceholderAPI.setPlaceholders(player, bookData.title()) : bookData.title();
        Component titleComponent = miniMessage.deserialize(parsedTitle);

        String parsedAuthor = usePlaceholders ?
                PlaceholderAPI.setPlaceholders(player, bookData.author()) : bookData.author();
        Component authorComponent = miniMessage.deserialize(parsedAuthor);

        List<Component> pageComponents = new ArrayList<>();
        for (String page : bookData.pages()) {
            String parsedPage = usePlaceholders ?
                    PlaceholderAPI.setPlaceholders(player, page) : page;
            Component pageComponent = miniMessage.deserialize(parsedPage);
            pageComponents.add(pageComponent);
        }

        return net.kyori.adventure.inventory.Book.builder()
                .title(titleComponent)
                .author(authorComponent)
                .pages(pageComponents)
                .build();
    }

    public static ItemStack getBookItemStack(String bookId) {
        BookData bookData = books.get(bookId);
        if (bookData == null) return null;

        MiniMessage miniMessage = MiniMessage.miniMessage();

        Component titleComponent = miniMessage.deserialize(bookData.title());
        Component authorComponent = miniMessage.deserialize(bookData.author());

        List<Component> pageComponents = new ArrayList<>();
        for (String page : bookData.pages()) {
            pageComponents.add(miniMessage.deserialize(page));
        }

        ItemStack item = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) item.getItemMeta();
        if (meta == null) return null;

        meta.displayName(titleComponent);
        meta.author(authorComponent);
        meta.pages(pageComponents);

        item.setItemMeta(meta);
        return item;
    }

    public static boolean deleteBook(String bookId) {
        BookData bookData = books.get(bookId);
        if (bookData == null) {
            return false;
        }

        File bookFile = new File(booksFolder, bookId + ".yml");
        if (bookFile.exists() && !bookFile.delete()) {
            plugin.getLogger().warning("[BOOK DELETE] ❌ Could not delete file: " + bookFile.getName());
            return false;
        }

        try {
            Permission perm = plugin.getServer()
                    .getPluginManager()
                    .getPermission(bookData.permission());

            if (perm != null) {
                plugin.getServer().getPluginManager().removePermission(perm);
                plugin.getLogger().info("[BOOK DELETE] 🗑️ Removed permission: " + perm.getName());
            }
        } catch (Exception e) {
            plugin.getLogger().warning("[BOOK DELETE] ❌ Failed to remove permission for book " + bookId);
        }

        books.remove(bookId);
        loadBooks();

        plugin.getLogger().info("[BOOK DELETE] ✅ Deleted book: " + bookId);
        return true;
    }

    public static BookData getBookData(String bookId) {
        return books.get(bookId);
    }

    public static Map<String, BookData> getAllBooks() {
        return books;
    }

    public static boolean bookExists(String bookId) {
        return books.containsKey(bookId);
    }

}