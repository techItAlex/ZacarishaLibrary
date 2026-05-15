package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BorrowRecord {
    private int borrowId;
    private int userId;
    private int bookId;
    private LocalDate borrowDate;
    private LocalDate returnDate;
    private LocalDate actualReturnDate;
    private String status;
    private int userRating;
    private double feeAmount;
    private boolean isOverdue;
    
    // For display purposes
    private String userName;
    private String bookTitle;
    private double dailyRate;

    // Constructor for creating new borrow
    public BorrowRecord(int userId, int bookId, LocalDate borrowDate, LocalDate returnDate, double dailyRate) {
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.status = "ACTIVE";
        this.userRating = 0;
        this.dailyRate = dailyRate;
        this.feeAmount = calculateFee();
        this.isOverdue = false;
    }

    // Constructor for database retrieval
    public BorrowRecord(int borrowId, int userId, int bookId, LocalDate borrowDate, LocalDate returnDate,
                       LocalDate actualReturnDate, String status, int userRating, double feeAmount, boolean isOverdue) {
        this.borrowId = borrowId;
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.actualReturnDate = actualReturnDate;
        this.status = status;
        this.userRating = userRating;
        this.feeAmount = feeAmount;
        this.isOverdue = isOverdue;
    }

    // Calculate fee based on borrow duration
    private double calculateFee() {
        if (dailyRate == 0) return 0.0; // Free book
        long days = ChronoUnit.DAYS.between(borrowDate, returnDate);
        return days * dailyRate;
    }

    // Calculate overdue fee (double the rate)
    public double calculateOverdueFee() {
        if (actualReturnDate == null || !actualReturnDate.isAfter(returnDate)) {
            return 0.0;
        }
        long overdueDays = ChronoUnit.DAYS.between(returnDate, actualReturnDate);
        return overdueDays * (dailyRate * 2); // Double rate for overdue
    }

    // Get total fee including overdue
    public double getTotalFee() {
        return feeAmount + calculateOverdueFee();
    }

    // Get overdue days count
    public long getOverdueDays() {
        if (actualReturnDate == null) {
            // Check if currently overdue
            if (LocalDate.now().isAfter(returnDate) && "ACTIVE".equals(status)) {
                return ChronoUnit.DAYS.between(returnDate, LocalDate.now());
            }
            return 0;
        }
        if (actualReturnDate.isAfter(returnDate)) {
            return ChronoUnit.DAYS.between(returnDate, actualReturnDate);
        }
        return 0;
    }

    // Check if currently overdue (not yet returned)
    public boolean isCurrentlyOverdue() {
        return "ACTIVE".equals(status) && LocalDate.now().isAfter(returnDate);
    }

    // Getters and Setters
    public int getBorrowId() { return borrowId; }
    public void setBorrowId(int borrowId) { this.borrowId = borrowId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public LocalDate getActualReturnDate() { return actualReturnDate; }
    public void setActualReturnDate(LocalDate actualReturnDate) { this.actualReturnDate = actualReturnDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getUserRating() { return userRating; }
    public void setUserRating(int userRating) { this.userRating = userRating; }

    public double getFeeAmount() { return feeAmount; }
    public void setFeeAmount(double feeAmount) { this.feeAmount = feeAmount; }

    public boolean isOverdue() { return isOverdue; }
    public void setOverdue(boolean overdue) { isOverdue = overdue; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }

    @Override
    public String toString() {
        return "BorrowRecord{" +
                "borrowId=" + borrowId +
                ", userId=" + userId +
                ", bookId=" + bookId +
                ", borrowDate=" + borrowDate +
                ", returnDate=" + returnDate +
                ", status='" + status + '\'' +
                ", fee=$" + String.format("%.2f", getTotalFee()) +
                (isCurrentlyOverdue() ? " (OVERDUE!)" : "") +
                '}';
    }
}
