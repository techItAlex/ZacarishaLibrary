package dao;

import model.BorrowRecord;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordDAO {

    public boolean save(BorrowRecord record) throws SQLException {
        String sql = "INSERT INTO borrow_records (user_id, book_id, borrow_date, return_date, status, fee_amount) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, record.getUserId());
            ps.setInt(2, record.getBookId());
            ps.setDate(3, Date.valueOf(record.getBorrowDate()));
            ps.setDate(4, Date.valueOf(record.getReturnDate()));
            ps.setString(5, record.getStatus());
            ps.setDouble(6, record.getFeeAmount());
            
            int rows = ps.executeUpdate();
            
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    record.setBorrowId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public List<BorrowRecord> findByUserId(int userId) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT br.*, b.title, b.rental_fee, u.name " +
                    "FROM borrow_records br " +
                    "JOIN books b ON br.book_id = b.book_id " +
                    "JOIN users u ON br.user_id = u.user_id " +
                    "WHERE br.user_id = ? AND br.status = 'ACTIVE' " +
                    "ORDER BY br.borrow_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                BorrowRecord record = extractBorrowRecord(rs);
                record.setBookTitle(rs.getString("title"));
                record.setUserName(rs.getString("name"));
                record.setDailyRate(rs.getDouble("rental_fee"));
                records.add(record);
            }
        }
        return records;
    }

    public List<BorrowRecord> findUserHistory(int userId) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT br.*, b.title, b.rental_fee, u.name " +
                    "FROM borrow_records br " +
                    "JOIN books b ON br.book_id = b.book_id " +
                    "JOIN users u ON br.user_id = u.user_id " +
                    "WHERE br.user_id = ? " +
                    "ORDER BY br.borrow_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                BorrowRecord record = extractBorrowRecord(rs);
                record.setBookTitle(rs.getString("title"));
                record.setUserName(rs.getString("name"));
                record.setDailyRate(rs.getDouble("rental_fee"));
                records.add(record);
            }
        }
        return records;
    }

    public List<BorrowRecord> findAll() throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT br.*, u.name, b.title, b.rental_fee " +
                    "FROM borrow_records br " +
                    "JOIN users u ON br.user_id = u.user_id " +
                    "JOIN books b ON br.book_id = b.book_id " +
                    "ORDER BY br.borrow_id DESC";
        
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                BorrowRecord record = extractBorrowRecord(rs);
                record.setUserName(rs.getString("name"));
                record.setBookTitle(rs.getString("title"));
                record.setDailyRate(rs.getDouble("rental_fee"));
                records.add(record);
            }
        }
        return records;
    }

    public BorrowRecord findById(int borrowId) throws SQLException {
        String sql = "SELECT br.*, b.rental_fee FROM borrow_records br " +
                    "JOIN books b ON br.book_id = b.book_id WHERE br.borrow_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, borrowId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                BorrowRecord record = extractBorrowRecord(rs);
                record.setDailyRate(rs.getDouble("rental_fee"));
                return record;
            }
            return null;
        }
    }

    public boolean updateStatus(int borrowId, String status) throws SQLException {
        String sql = "UPDATE borrow_records SET status = ?, actual_return_date = ? WHERE borrow_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, status);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.setInt(3, borrowId);
            
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateRating(int borrowId, int rating) throws SQLException {
        String sql = "UPDATE borrow_records SET user_rating = ? WHERE borrow_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, rating);
            ps.setInt(2, borrowId);
            
            return ps.executeUpdate() > 0;
        }
    }

    public boolean markOverdue(int borrowId, boolean isOverdue) throws SQLException {
        String sql = "UPDATE borrow_records SET is_overdue = ? WHERE borrow_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setBoolean(1, isOverdue);
            ps.setInt(2, borrowId);
            
            return ps.executeUpdate() > 0;
        }
    }

    public List<BorrowRecord> findReturnedUnrated(int userId) throws SQLException {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT br.*, b.title, b.rental_fee FROM borrow_records br " +
                    "JOIN books b ON br.book_id = b.book_id " +
                    "WHERE br.user_id = ? AND br.status = 'RETURNED' AND br.user_rating = 0 " +
                    "ORDER BY br.actual_return_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                BorrowRecord record = extractBorrowRecord(rs);
                record.setBookTitle(rs.getString("title"));
                record.setDailyRate(rs.getDouble("rental_fee"));
                records.add(record);
            }
        }
        return records;
    }

    public double calculateAverageRating(int bookId) throws SQLException {
        String sql = "SELECT AVG(user_rating) as avg_rating FROM borrow_records " +
                    "WHERE book_id = ? AND user_rating > 0";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("avg_rating");
            }
            return 0.0;
        }
    }

    private BorrowRecord extractBorrowRecord(ResultSet rs) throws SQLException {
        LocalDate actualReturn = rs.getDate("actual_return_date") != null ?
                                rs.getDate("actual_return_date").toLocalDate() : null;
        
        return new BorrowRecord(
            rs.getInt("borrow_id"),
            rs.getInt("user_id"),
            rs.getInt("book_id"),
            rs.getDate("borrow_date").toLocalDate(),
            rs.getDate("return_date").toLocalDate(),
            actualReturn,
            rs.getString("status"),
            rs.getInt("user_rating"),
            rs.getDouble("fee_amount"),
            rs.getBoolean("is_overdue")
        );
    }
}
