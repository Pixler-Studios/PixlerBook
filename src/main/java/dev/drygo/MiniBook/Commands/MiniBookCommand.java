package dev.drygo.MiniBook.Commands;

import dev.drygo.MiniBook.Managers.BookManager;
import dev.drygo.MiniBook.Managers.ConfigManager;
import dev.drygo.MiniBook.MiniBook;
import dev.drygo.MiniBook.Models.BookData;
import dev.drygo.MiniBook.Utils.ChatUtils;
import dev.drygo.MiniBook.Utils.LoadUtils;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MiniBookCommand  implements CommandExecutor {

    private final MiniBook plugin;

    public MiniBookCommand(MiniBook plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (args.length > 0) {
            switch (args[0]) {
                case "reload" -> {
                    if (dontHavePermission(sender, "minibook.reload")) {
                        sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
                        return true;
                    }
                    handleReload(sender);
                    return true;
                }
                case "help" -> {
                    if (dontHavePermission(sender, "minibook.help")) {
                        sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
                        return true;
                    }
                    List<String> helpMessage = ConfigManager.getMessageConfig().getStringList("commands.help");

                    for (String line : helpMessage) {
                        line = ChatUtils.formatColor(line);
                        sender.sendMessage(line);
                    }
                    return true;
                }
                case "info" -> {
                    if (dontHavePermission(sender, "minibook.info")) {
                        sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
                        return true;
                    }
                    handleInfo(sender);
                    return true;
                }
                case "create" -> {
                    if (dontHavePermission(sender, "minibook.create")) {
                        sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
                        return true;
                    }
                    handleCreate(sender, args);
                    return true;
                }
                case "delete" -> {
                    if (dontHavePermission(sender, "minibook.delete")) {
                        sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
                        return true;
                    }
                    handleDelete(sender, args);
                    return true;
                }
                case "list" -> {
                    if (dontHavePermission(sender, "minibook.list")) {
                        sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
                        return true;
                    }
                    handleList(sender);
                    return true;
                }
                case "open" -> {
                    if (dontHavePermission(sender, "minibook.open")) {
                        sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
                        return true;
                    }
                    handleOpen(sender, args);
                }
                case "give" -> {
                    if (dontHavePermission(sender, "minibook.give")) {
                        sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
                        return true;
                    }
                    handleGive(sender, args);
                }
                default -> {
                    sender.sendMessage(ChatUtils.getMessage("error.invalid_command", null));
                    return true;
                }
            }
        }
        return false;
    }

    private void handleDelete(@NotNull CommandSender sender, String[] args) {
        String bookId = args[1];
        if (!BookManager.bookExists(bookId)) {
            sender.sendMessage(ChatUtils.getMessage("commands.delete.book_not_found", null));
            return;
        }
        BookManager.deleteBook(bookId);
        sender.sendMessage(ChatUtils.getMessage("commands.delete.success", null)
                .replace("%book%", bookId));
    }

    private void handleGive(@NotNull CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatUtils.getMessage("commands.give.insufficient_args", null));
            return;
        }
        String bookId = args[1];
        if (dontHavePermission(sender, "minibook.give")) {
            sender.sendMessage(ChatUtils.getMessage("error.no_permission", null));
            return;
        }
        if (!BookManager.bookExists(bookId)) {
            sender.sendMessage(ChatUtils.getMessage("commands.give.book_not_found", null)
                    .replace("%book%", bookId));
            return;
        }

        BookData bookData = BookManager.getBookData(bookId);
        if (bookData.premium()) {
            if (dontHavePermission(sender, bookData.permission())) {
                sender.sendMessage(ChatUtils.getMessage("commands.give.premium", null)
                        .replace("%book%", bookId)
                        .replace("%permission%", bookData.permission()));
                return;
            }
        }

        ItemStack book = BookManager.getBookItemStack(bookId);
        if (book == null) {
            sender.sendMessage(ChatUtils.getMessage("commands.give.failed", null));
            return;
        }

        if (args.length > 2) {
            String targetName = args[2];
            boolean isAll = targetName.equalsIgnoreCase("*");
            if (isAll) {
                for (Player o : Bukkit.getOnlinePlayers()) {
                    o.getInventory().addItem(book);
                    sender.sendMessage(ChatUtils.getMessage("commands.give.success.all", null)
                            .replace("%book%", bookId));
                }
            } else {
                Player t =  Bukkit.getPlayer(targetName);
                if (t == null) {
                    sender.sendMessage(ChatUtils.getMessage("commands.give.target_not_found", null)
                            .replace("%target%", targetName)
                    );
                    return;
                }
                sender.sendMessage(ChatUtils.getMessage("commands.give.success.target", null)
                        .replace("%target%", t.getName())
                        .replace("%book%", bookId));
                t.getInventory().addItem(book);
            }
        } else {
            if (!(sender instanceof Player p)) {
                sender.sendMessage(ChatUtils.getMessage("commands.give.only_players", null));
                return;
            }
            p.getInventory().addItem(book);
            sender.sendMessage(ChatUtils.getMessage("commands.give.success.self", null)
                    .replace("%book%", bookId));
        }
    }

    private void handleOpen(@NotNull CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatUtils.getMessage("commands.open.insufficient_args", null));
            return;
        }
        String bookId = args[1];

        if (!BookManager.bookExists(bookId)) {
            sender.sendMessage(ChatUtils.getMessage("commands.open.book_not_found", null)
                    .replace("%book%", bookId));
            return;
        }

        BookData bookData = BookManager.getBookData(bookId);
        if (bookData.premium()) {
            if (dontHavePermission(sender, bookData.permission())) {
                sender.sendMessage(ChatUtils.getMessage("commands.open.premium", null)
                        .replace("%book%", bookId)
                        .replace("%permission%", bookData.permission()));
                return;
            }
        }

        if (args.length > 2) {
            String targetName = args[2];
            boolean isAll = targetName.equalsIgnoreCase("*");
            if (isAll) {
                for (Player o : Bukkit.getOnlinePlayers()) {

                    Book book = BookManager.createBook(bookId, o);
                    if (book == null) {
                        sender.sendMessage(ChatUtils.getMessage("commands.open.failed", null));
                        return;
                    }
                    o.openBook(book);
                    sender.sendMessage(ChatUtils.getMessage("commands.open.success.all", null)
                            .replace("%book%", bookId));
                }
            } else {
                Player t =  Bukkit.getPlayer(targetName);
                if (t == null) {
                    sender.sendMessage(ChatUtils.getMessage("commands.open.target_not_found", null)
                            .replace("%target%", targetName)
                    );
                    return;
                }

                Book book = BookManager.createBook(bookId, t);
                if (book == null) {
                    sender.sendMessage(ChatUtils.getMessage("commands.open.failed", null));
                    return;
                }
                sender.sendMessage(ChatUtils.getMessage("commands.open.success.target", null)
                        .replace("%target%", t.getName())
                        .replace("%book%", bookId));
                t.openBook(book);
            }
        } else {
            if (!(sender instanceof Player p)) {
                sender.sendMessage(ChatUtils.getMessage("commands.open.only_players", null));
                return;
            }

            Book book = BookManager.createBook(bookId, p);
            if (book == null) {
                sender.sendMessage(ChatUtils.getMessage("commands.open.failed", null));
                return;
            }
            p.openBook(book);
            sender.sendMessage(ChatUtils.getMessage("commands.open.success.self", null)
                    .replace("%book%", bookId));
        }
    }

    private void handleCreate(@NotNull CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage(ChatUtils.getMessage("commands.create.insufficient_args", null));
            return;
        }

        String bookId = args[1];

        String fullArgs = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));

        java.util.List<String> parsedArgs = parseQuotedArgs(fullArgs);

        if (parsedArgs.size() < 2) {
            sender.sendMessage(ChatUtils.getMessage("commands.create.insufficient_args", null));
            return;
        }

        String title = parsedArgs.get(0);
        String author = parsedArgs.get(1);

        if (BookManager.bookExists(bookId)) {
            sender.sendMessage(ChatUtils.getMessage("commands.create.already_exist", null)
                    .replace("%book%", bookId));
            return;
        }

        boolean success = BookManager.createTemplateBook(bookId, title, author);

        if (success) {
            sender.sendMessage(ChatUtils.getMessage("commands.create.success.first", null)
                    .replace("%book%", bookId)
            );
            sender.sendMessage(ChatUtils.getMessage("commands.create.success.second", null)
                    .replace("%book%", bookId)
            );
        } else {
            sender.sendMessage(ChatUtils.getMessage("commands.create.failed", null)
                    .replace("%book%", bookId)
            );
        }
    }

    private java.util.List<String> parseQuotedArgs(String input) {
        java.util.List<String> result = new java.util.ArrayList<>();
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\"([^\"]*)\"").matcher(input);

        while (matcher.find()) {
            result.add(matcher.group(1));
        }

        return result;
    }

    private void handleList(@NotNull CommandSender sender) {
        if (BookManager.getAllBooks().isEmpty()) {
            sender.sendMessage(ChatUtils.getMessage("commands.list.no_books", null));
            return;
        }

        sender.sendMessage(ChatUtils.getMessage("commands.list.header", null));
        for (String bookId : BookManager.getAllBooks().keySet()) {
            BookData data = BookManager.getAllBooks().get(bookId);
            sender.sendMessage(ChatUtils.getMiniMessage("commands.list.row", null,
                            Placeholder.parsed("book", bookId),
                            Placeholder.parsed("title", data.title()),
                            Placeholder.parsed("author", data.author())));
        }
    }

    private void handleReload(CommandSender sender) {
        Player target = (sender instanceof Player) ? (Player) sender : null;
        try {
            LoadUtils.loadFiles();
            BookManager.loadBooks();
        } catch (Exception e) {
            sender.sendMessage(ChatUtils.getMessage("commands.reload.error", target));
            return;
        }
        sender.sendMessage(ChatUtils.getMessage("commands.reload.success", target));
    }

    private void handleInfo(CommandSender sender) {
        sender.sendMessage(ChatUtils.formatColor("&7"));
        sender.sendMessage(ChatUtils.formatColor("&7"));
        sender.sendMessage(ChatUtils.formatColor("&8                             #FF4545&lM#FFE645&li#7BFF59&ln#6161FF&li&r&lBook &8» &r&fInfo"));
        sender.sendMessage(ChatUtils.formatColor("&7"));
        sender.sendMessage(ChatUtils.formatColor("#fff18d&l                           ᴍᴀᴅᴇ ʙʏ"));
        sender.sendMessage(ChatUtils.formatColor("&f                   Drygo #707070» &7&o(@33drygo / drygo.dev)"));
        sender.sendMessage(ChatUtils.formatColor("&7"));
        sender.sendMessage(ChatUtils.formatColor("#fff18d&l                  ʀᴜɴɴɪɴɢ ᴘʟᴜɢɪɴ ᴠᴇʀꜱɪᴏɴ"));
        sender.sendMessage(ChatUtils.formatColor("&f                                    " + plugin.version));
        sender.sendMessage(ChatUtils.formatColor("&7"));
        sender.sendMessage(ChatUtils.formatColor("#fff18d&l                      ᴠᴇʀꜱɪᴏɴ ᴄʜᴀɴɢᴇꜱ"));
        sender.sendMessage(ChatUtils.formatColor("&f            #7070701. #FFFAABAdded open, delete, list commands."));
        sender.sendMessage(ChatUtils.formatColor("&f            #7070702. #FFFAABAdded premium books."));
        sender.sendMessage(ChatUtils.formatColor("&f            #7070703. #FFFAABAdded support to minimessage."));
        sender.sendMessage(ChatUtils.formatColor("&7"));
        sender.sendMessage(ChatUtils.formatColor("#fff18d&l               ᴅʀʏɢᴏ'ꜱ ɴᴏᴛᴇ ᴏꜰ ᴛʜᴇ ᴠᴇʀꜱɪᴏɴ"));
        sender.sendMessage(ChatUtils.formatColor("&f  #FFFAAB        This is a plugin I made for other project, and it"));
        sender.sendMessage(ChatUtils.formatColor("&f  #FFFAAB           was fun,  if you enjoy this try the others!"));
        sender.sendMessage(ChatUtils.formatColor("&7"));
        sender.sendMessage(ChatUtils.formatColor("&7"));
    }

    private boolean dontHavePermission(CommandSender sender, String perm) {
        return !sender.hasPermission(perm) && !sender.hasPermission("minibook.admin") && !sender.isOp();
    }
}
