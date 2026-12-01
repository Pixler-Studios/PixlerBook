package nl.flowerdev.pixlerbook.Commands;

import nl.flowerdev.pixlerbook.Managers.BookManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PixlerBookTabCompleter implements TabCompleter {

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,String @NonNull[] args) {
        List<String> completions = new ArrayList<>();

        // Primer argumento: subcomandos
        if (args.length == 1) {
            if (sender.hasPermission("pixlerbook.reload") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                completions.add("reload");
            }
            if (sender.hasPermission("pixlerbook.help") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                completions.add("help");
            }
            if (sender.hasPermission("pixlerbook.create") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                completions.add("create");
            }
            if (sender.hasPermission("pixlerbook.list") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                completions.add("list");
            }
            if (sender.hasPermission("pixlerbook.open") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                completions.add("open");
            }
            if (sender.hasPermission("pixlerbook.give") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                completions.add("give");
            }
            if (sender.hasPermission("pixlerbook.delete") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                completions.add("delete");
            }
            if (sender.hasPermission("pixlerbook.info") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                completions.add("info");
            }

            return completions.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String subcommand = args[0].toLowerCase();

            switch (subcommand) {
                case "create" -> {
                    if (sender.hasPermission("pixlerbook.create") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                        completions.add("<book_id>");
                    }
                }
                case "open" -> {
                    if (sender.hasPermission("pixlerbook.open") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                        completions.addAll(BookManager.getAllBooks().keySet());
                    }
                }
                case "give" -> {
                    if (sender.hasPermission("pixlerbook.give") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                        completions.addAll(BookManager.getAllBooks().keySet());
                    }
                }
                case "delete" -> {
                    if (sender.hasPermission("pixlerbook.delete") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                        completions.addAll(BookManager.getAllBooks().keySet());
                    }
                }
            }

            return completions.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 3) {
            String subcommand = args[0].toLowerCase();

            switch (subcommand) {
                case "create" -> {
                    if (sender.hasPermission("pixlerbook.create") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                        completions.add("\"Title Here\"");
                    }
                }
                case "open" -> {
                    if (sender.hasPermission("pixlerbook.open") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                        completions.add("*");
                        completions.addAll(Bukkit.getOnlinePlayers().stream()
                                .map(Player::getName)
                                .toList());
                    }
                }
                case "give" -> {
                    if (sender.hasPermission("pixlerbook.give") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                        completions.add("*");
                        completions.addAll(Bukkit.getOnlinePlayers().stream()
                                .map(Player::getName)
                                .toList());
                    }
                }
            }

            return completions.stream()
                    .filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Cuarto argumento
        if (args.length == 4) {
            String subcommand = args[0].toLowerCase();

            if (subcommand.equals("create")) {
                if (sender.hasPermission("pixlerbook.create") || sender.hasPermission("pixlerbook.admin") || sender.isOp()) {
                    completions.add("\"Author Name\"");
                }
            }

            return completions;
        }

        return completions;
    }
}