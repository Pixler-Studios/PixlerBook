package dev.drygo.MiniBook.Models;

import java.util.List;

public record BookData(String title, String author, List<String> pages, boolean premium, String permission) {
}