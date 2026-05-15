package dao;

import model.Book;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public boolean save(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author, genre_primary, genre_secondary, genre_thirdary, " +
                    "date_published, is_free, rental_fee) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getGenrePrimary());
            ps.setString(4, book.getGenreSecondary());
            ps.setString(5, book.getGenreThirdary());
            ps.setDate(6, book.getDatePublished() != null ? Date.valueOf(book.getDatePublished()) : null);
            ps.setBoolean(7, book.isFree());
            ps.setDouble(8, book.getRentalFee());
            
            int rows = ps.executeUpdate();
            
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    book.setBookId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public List<Book> findAll() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY book_id DESC";
        
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                books.add(extractBook(rs));
            }
        }
        return books;
    }

    public List<Book> findAvailable() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE availability = TRUE ORDER BY total_borrows DESC";
        
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                books.add(extractBook(rs));
            }
        }
        return books;
    }

    public List<Book> findByGenre(String genre) throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE (genre_primary = ? OR genre_secondary = ? OR genre_thirdary = ?) " +
                    "AND availability = TRUE ORDER BY total_borrows DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, genre);
            ps.setString(2, genre);
            ps.setString(3, genre);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                books.add(extractBook(rs));
            }
        }
        return books;
    }

    public List<Book> findMostBorrowedLast30Days() throws SQLException {
        List<Book> books = new ArrayList<>();
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        
        String sql = "SELECT b.*, COUNT(br.borrow_id) as recent_borrows " +
                    "FROM books b " +
                    "LEFT JOIN borrow_records br ON b.book_id = br.book_id " +
                    "AND br.borrow_date >= ? " +
                    "WHERE b.availability = TRUE " +
                    "GROUP BY b.book_id " +
                    "ORDER BY recent_borrows DESC " +
                    "LIMIT 10";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setDate(1, Date.valueOf(thirtyDaysAgo));
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                books.add(extractBook(rs));
            }
        }
        return books;
    }

    public Book findById(int bookId) throws SQLException {
        String sql = "SELECT * FROM books WHERE book_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return extractBook(rs);
            }
            return null;
        }
    }

    public boolean updateAvailability(int bookId, boolean available) throws SQLException {
        String sql = "UPDATE books SET availability = ? WHERE book_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setBoolean(1, available);
            ps.setInt(2, bookId);
            
            return ps.executeUpdate() > 0;
        }
    }

    public boolean incrementBorrowCount(int bookId) throws SQLException {
        String sql = "UPDATE books SET total_borrows = total_borrows + 1 WHERE book_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateRating(int bookId, double newAverageRating) throws SQLException {
        String sql = "UPDATE books SET average_rating = ? WHERE book_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setDouble(1, newAverageRating);
            ps.setInt(2, bookId);
            
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int bookId) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Book book) throws SQLException {
        String sql = "UPDATE books SET title = ?, author = ?, genre_primary = ?, genre_secondary = ?, " +
                    "genre_thirdary = ?, date_published = ?, is_free = ?, rental_fee = ? WHERE book_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getGenrePrimary());
            ps.setString(4, book.getGenreSecondary());
            ps.setString(5, book.getGenreThirdary());
            ps.setDate(6, book.getDatePublished() != null ? Date.valueOf(book.getDatePublished()) : null);
            ps.setBoolean(7, book.isFree());
            ps.setDouble(8, book.getRentalFee());
            ps.setInt(9, book.getBookId());
            
            return ps.executeUpdate() > 0;
        }
    }

    private Book extractBook(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("book_id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("genre_primary"),
            rs.getString("genre_secondary"),
            rs.getString("genre_thirdary"),
            rs.getDate("date_published") != null ? rs.getDate("date_published").toLocalDate() : null,
            rs.getBoolean("availability"),
            rs.getBoolean("is_free"),
            rs.getDouble("rental_fee"),
            rs.getInt("total_borrows"),
            rs.getDouble("average_rating")
        );
    }
}
