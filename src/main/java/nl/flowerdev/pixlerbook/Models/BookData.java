package nl.flowerdev.pixlerbook.Models;

import java.util.List;

public record BookData(String title, String author, List<String> pages, boolean premium, String permission) {
}