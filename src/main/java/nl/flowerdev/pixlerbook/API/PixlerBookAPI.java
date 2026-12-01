package nl.flowerdev.pixlerbook.API;

import nl.flowerdev.pixlerbook.Managers.BookManager;
import nl.flowerdev.pixlerbook.Models.BookData;
import net.kyori.adventure.inventory.Book;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * PixlerBookAPI
 * Public API class for managing custom books in the PixlerBook plugin.
 * Allows creating, deleting, opening, and querying books in a simple and consistent way.
 */
public class PixlerBookAPI {

    /**
     * Opens a book for a player.
     *
     * @param bookId The ID of the book to open.
     * @param player The player who will receive the book.
     * @return true if the book exists and was successfully opened, false if the book does not exist.
     */
    public static boolean openBook(String bookId, Player player) {
        Book book = BookManager.createBook(bookId, player);
        if (book == null) {
            return false;
        }
        player.openBook(book);
        return true;
    }

    /**
     * Creates a new book and saves it to the configuration files.
     *
     * @param bookId     Unique ID of the book.
     * @param title      The title of the book.
     * @param author     The author of the book.
     * @param premium    (Optional) Whether the book is premium. If null, defaults to false.
     * @param permission (Optional) Permission required to access the book. If null, a default permission is generated.
     * @param pages      Pages of the book as varargs strings (MiniMessage formatting supported).
     * @return true if the book was successfully created, false if a book with the same ID already exists.
     */
    public static boolean createBook(
            String bookId,
            String title,
            String author,
            Boolean premium,
            String permission,
            String... pages
    ) {
        if (BookManager.bookExists(bookId)) return false;
        return BookManager.createNewBook(bookId, title, author, premium, permission, List.of(pages));
    }

    /**
     * Deletes an existing book.
     *
     * @param bookId The ID of the book to delete.
     * @return true if the book existed and was deleted, false if the book does not exist.
     */
    public static boolean deleteBook(String bookId) {
        if (!BookManager.bookExists(bookId)) return false;
        return BookManager.deleteBook(bookId);
    }

    /**
     * Retrieves all loaded books as complete objects (BookData).
     *
     * @return A list of BookData representing all books.
     */
    public static List<BookData> getBooks() {
        return new ArrayList<>(BookManager.getAllBooks().values());
    }

    /**
     * Retrieves the IDs of all loaded books.
     *
     * @return A list of book IDs.
     */
    public static List<String> getBookIds() {
        return new ArrayList<>(BookManager.getAllBooks().keySet());
    }

    /**
     * Retrieves the data of a specific book.
     *
     * @param bookId The ID of the book to retrieve.
     * @return The BookData of the book, or null if the book does not exist.
     */
    public static BookData getBook(String bookId) {
        if (!BookManager.bookExists(bookId)) return null;
        return BookManager.getBookData(bookId);
    }

    /**
     * Retrieves the ItemStack of a specific book.
     *
     * @param bookId The ID of the book to retrieve as ItemStack.
     * @return The ItemStack of the book, or null if the book does not exist.
     */
    public static ItemStack getBookItem(String bookId) {
        if (!BookManager.bookExists(bookId)) return null;
        return BookManager.getBookItemStack(bookId);
    }

    /**
     * Checks if a book exists.
     *
     * @param bookId The ID of the book to check.
     * @return true if the book exists, false otherwise.
     */
    public static boolean bookExists(String bookId) {
        return BookManager.bookExists(bookId);
    }
}
