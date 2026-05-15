package service;

import dao.BookDAO;
import model.Book;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BookService {
    private BookDAO bookDAO;

    public BookService() {
        this.bookDAO = new BookDAO();
    }

    public boolean addBook(String title, String author, String genrePrimary, String genreSecondary,
                          String genreThirdary, String datePublishedStr, boolean isFree, double rentalFee) {
        try {
            if (title == null || title.trim().isEmpty()) {
                System.out.println("❌ Title is required!");
                return false;
            }

            if (author == null || author.trim().isEmpty()) {
                System.out.println("❌ Author is required!");
                return false;
            }

            if (genrePrimary == null || genrePrimary.trim().isEmpty()) {
                System.out.println("❌ At least one genre is required!");
                return false;
            }

            if (!isFree && rentalFee <= 0) {
                System.out.println("❌ Rental fee must be greater than 0 for paid books!");
                return false;
            }

            LocalDate datePublished = null;
            if (datePublishedStr != null && !datePublishedStr.trim().isEmpty()) {
                try {
                    datePublished = LocalDate.parse(datePublishedStr);
                } catch (Exception e) {
                    System.out.println("⚠️ Invalid date format. Book will be added without date.");
                }
            }

            Book book = new Book(title, author, genrePrimary, genreSecondary, genreThirdary,
                                datePublished, isFree, rentalFee);
            boolean success = bookDAO.save(book);

            if (success) {
                System.out.println("✅ Book added successfully!");
            }

            return success;

        } catch (SQLException e) {
            System.out.println("❌ Error adding book: " + e.getMessage());
            return false;
        }
    }

    public List<Book> getAllBooks() {
        try {
            return bookDAO.findAll();
        } catch (SQLException e) {
            System.out.println("❌ Error fetching books: " + e.getMessage());
            return List.of();
        }
    }

    public List<Book> getAvailableBooks() {
        try {
            return bookDAO.findAvailable();
        } catch (SQLException e) {
            System.out.println("❌ Error fetching books: " + e.getMessage());
            return List.of();
        }
    }

    public List<Book> getBooksByGenre(String genre) {
        try {
            return bookDAO.findByGenre(genre);
        } catch (SQLException e) {
            System.out.println("❌ Error fetching books: " + e.getMessage());
            return List.of();
        }
    }

    public List<Book> getMostBorrowedLast30Days() {
        try {
            return bookDAO.findMostBorrowedLast30Days();
        } catch (SQLException e) {
            System.out.println("❌ Error fetching most borrowed books: " + e.getMessage());
            return List.of();
        }
    }

    public Book getBookById(int bookId) {
        try {
            return bookDAO.findById(bookId);
        } catch (SQLException e) {
            System.out.println("❌ Error finding book: " + e.getMessage());
            return null;
        }
    }

    public boolean deleteBook(int bookId) {
        try {
            Book book = bookDAO.findById(bookId);

            if (book == null) {
                System.out.println("❌ Book not found!");
                return false;
            }

            boolean success = bookDAO.delete(bookId);

            if (success) {
                System.out.println("✅ Book deleted successfully!");
            }

            return success;

        } catch (SQLException e) {
            System.out.println("❌ Error deleting book: " + e.getMessage());
            return false;
        }
    }

    public boolean updateBook(Book book) {
        try {
            boolean success = bookDAO.update(book);
            if (success) {
                System.out.println("✅ Book updated successfully!");
            }
            return success;
        } catch (SQLException e) {
            System.out.println("❌ Error updating book: " + e.getMessage());
            return false;
        }
    }

    public boolean updateRating(int bookId, double newAverageRating) {
        try {
            return bookDAO.updateRating(bookId, newAverageRating);
        } catch (SQLException e) {
            System.out.println("❌ Error updating rating: " + e.getMessage());
            return false;
        }
    }
}
