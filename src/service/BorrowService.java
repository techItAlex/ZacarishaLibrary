package service;

import dao.BookDAO;
import dao.BorrowRecordDAO;
import dao.UserDAO;
import model.Book;
import model.BorrowRecord;
import model.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BorrowService {
    private BorrowRecordDAO borrowRecordDAO;
    private BookDAO bookDAO;
    private UserDAO userDAO;

    public BorrowService() {
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.bookDAO = new BookDAO();
        this.userDAO = new UserDAO();
    }

    public boolean borrowBook(int userId, int bookId, int days) {
        try {
            // Validation 1: Days range
            if (days < 1 || days > 7) {
                System.out.println("❌ Invalid duration. Must be between 1-7 days.");
                return false;
            }

            // Validation 2: Get user
            User user = userDAO.findById(userId);
            if (user == null) {
                System.out.println("❌ User not found!");
                return false;
            }

            // Validation 3: Check if banned
            if (!user.canBorrow()) {
                if (user.isBanned()) {
                    System.out.println("❌ You are banned until " + user.getBanUntil());
                } else {
                    System.out.println("❌ You have reached the maximum limit of 5 books!");
                }
                return false;
            }

            // Validation 4: Get book
            Book book = bookDAO.findById(bookId);
            if (book == null) {
                System.out.println("❌ Book not found!");
                return false;
            }

            // Validation 5: Check availability
            if (!book.isAvailable()) {
                System.out.println("❌ Book '" + book.getTitle() + "' is already borrowed!");
                return false;
            }

            // Calculate dates and fees
            LocalDate borrowDate = LocalDate.now();
            LocalDate returnDate = borrowDate.plusDays(days);
            double dailyRate = book.isFree() ? 0.0 : book.getRentalFee();

            // Create borrow record
            BorrowRecord record = new BorrowRecord(userId, bookId, borrowDate, returnDate, dailyRate);
            boolean recordSaved = borrowRecordDAO.save(record);

            if (recordSaved) {
                // Update book status
                bookDAO.updateAvailability(bookId, false);
                bookDAO.incrementBorrowCount(bookId);
                
                // Update user active borrows
                userDAO.incrementActiveBorrows(userId);

                System.out.println("✅ Book borrowed successfully!");
                System.out.println("📅 Borrow Date: " + borrowDate);
                System.out.println("📅 Return Date: " + returnDate);
                System.out.println("💰 Fee: " + (dailyRate == 0 ? "FREE" : "$" + record.getFeeAmount()));
                return true;
            }

            return false;

        } catch (SQLException e) {
            System.out.println("❌ Borrowing failed: " + e.getMessage());
            return false;
        }
    }

    public boolean returnBook(int borrowId) {
        try {
            // Get borrow record
            BorrowRecord record = borrowRecordDAO.findById(borrowId);
            
            if (record == null) {
                System.out.println("❌ Borrow record not found!");
                return false;
            }

            if ("RETURNED".equals(record.getStatus())) {
                System.out.println("❌ Book already returned!");
                return false;
            }

            // Calculate if overdue
            LocalDate today = LocalDate.now();
            boolean isOverdue = today.isAfter(record.getReturnDate());
            
            // Update borrow record status
            boolean statusUpdated = borrowRecordDAO.updateStatus(borrowId, "RETURNED");

            if (statusUpdated) {
                // Make book available again
                bookDAO.updateAvailability(record.getBookId(), true);
                
                // Decrement user active borrows
                userDAO.decrementActiveBorrows(record.getUserId());

                // If overdue, apply ban
                if (isOverdue) {
                    long overdueDays = record.getOverdueDays();
                    borrowRecordDAO.markOverdue(borrowId, true);
                    userDAO.applyBan(record.getUserId(), (int)overdueDays);
                    
                    System.out.println("⚠️ Book returned LATE!");
                    System.out.println("📅 Overdue by: " + overdueDays + " days");
                    System.out.println("💰 Overdue fee: $" + record.calculateOverdueFee());
                    System.out.println("🚫 User banned for " + overdueDays + " days");
                } else {
                    System.out.println("✅ Book returned successfully!");
                }

                return true;
            }

            return false;

        } catch (SQLException e) {
            System.out.println("❌ Error returning book: " + e.getMessage());
            return false;
        }
    }

    public boolean rateBook(int borrowId, int rating) {
        try {
            // Validation
            if (rating < 1 || rating > 5) {
                System.out.println("❌ Rating must be between 1 and 5 stars!");
                return false;
            }

            BorrowRecord record = borrowRecordDAO.findById(borrowId);
            
            if (record == null) {
                System.out.println("❌ Borrow record not found!");
                return false;
            }

            if (!"RETURNED".equals(record.getStatus())) {
                System.out.println("❌ Can only rate books after returning them!");
                return false;
            }

            if (record.getUserRating() > 0) {
                System.out.println("❌ You have already rated this book!");
                return false;
            }

            // Update rating
            boolean updated = borrowRecordDAO.updateRating(borrowId, rating);

            if (updated) {
                // Recalculate book's average rating
                double newAverage = borrowRecordDAO.calculateAverageRating(record.getBookId());
                bookDAO.updateRating(record.getBookId(), newAverage);

                System.out.println("✅ Rating submitted successfully!");
                System.out.println("⭐ You rated: " + rating + " stars");
                return true;
            }

            return false;

        } catch (SQLException e) {
            System.out.println("❌ Error rating book: " + e.getMessage());
            return false;
        }
    }

    public List<BorrowRecord> getUserBorrows(int userId) {
        try {
            return borrowRecordDAO.findByUserId(userId);
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
            return List.of();
        }
    }

    public List<BorrowRecord> getUserHistory(int userId) {
        try {
            return borrowRecordDAO.findUserHistory(userId);
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
            return List.of();
        }
    }

    public List<BorrowRecord> getAllBorrows() {
        try {
            return borrowRecordDAO.findAll();
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
            return List.of();
        }
    }

    public List<BorrowRecord> getUnratedReturned(int userId) {
        try {
            return borrowRecordDAO.findReturnedUnrated(userId);
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
            return List.of();
        }
    }

    public double calculateUserTotalFees(int userId) {
        try {
            List<BorrowRecord> records = borrowRecordDAO.findUserHistory(userId);
            double total = 0.0;
            
            for (BorrowRecord record : records) {
                total += record.getTotalFee();
            }
            
            return total;
        } catch (SQLException e) {
            System.out.println("❌ Error calculating fees: " + e.getMessage());
            return 0.0;
        }
    }
}
