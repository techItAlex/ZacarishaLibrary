package model;

import java.time.LocalDate;

public class Book {
    private int bookId;
    private String title;
    private String author;
    private String genrePrimary;
    private String genreSecondary;
    private String genreThirdary;
    private LocalDate datePublished;
    private boolean availability;
    private boolean isFree;
    private double rentalFee;
    private int totalBorrows;
    private double averageRating;

    // Constructor for creating new book
    public Book(String title, String author, String genrePrimary, String genreSecondary, 
                String genreThirdary, LocalDate datePublished, boolean isFree, double rentalFee) {
        this.title = title;
        this.author = author;
        this.genrePrimary = genrePrimary;
        this.genreSecondary = genreSecondary;
        this.genreThirdary = genreThirdary;
        this.datePublished = datePublished;
        this.availability = true;
        this.isFree = isFree;
        this.rentalFee = rentalFee;
        this.totalBorrows = 0;
        this.averageRating = 0.0;
    }

    // Constructor for database retrieval
    public Book(int bookId, String title, String author, String genrePrimary, String genreSecondary,
                String genreThirdary, LocalDate datePublished, boolean availability, boolean isFree,
                double rentalFee, int totalBorrows, double averageRating) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.genrePrimary = genrePrimary;
        this.genreSecondary = genreSecondary;
        this.genreThirdary = genreThirdary;
        this.datePublished = datePublished;
        this.availability = availability;
        this.isFree = isFree;
        this.rentalFee = rentalFee;
        this.totalBorrows = totalBorrows;
        this.averageRating = averageRating;
    }

    // Getters and Setters
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenrePrimary() { return genrePrimary; }
    public void setGenrePrimary(String genrePrimary) { this.genrePrimary = genrePrimary; }

    public String getGenreSecondary() { return genreSecondary; }
    public void setGenreSecondary(String genreSecondary) { this.genreSecondary = genreSecondary; }

    public String getGenreThirdary() { return genreThirdary; }
    public void setGenreThirdary(String genreThirdary) { this.genreThirdary = genreThirdary; }

    public LocalDate getDatePublished() { return datePublished; }
    public void setDatePublished(LocalDate datePublished) { this.datePublished = datePublished; }

    public boolean isAvailable() { return availability; }
    public void setAvailability(boolean availability) { this.availability = availability; }

    public boolean isFree() { return isFree; }
    public void setFree(boolean free) { isFree = free; }

    public double getRentalFee() { return rentalFee; }
    public void setRentalFee(double rentalFee) { this.rentalFee = rentalFee; }

    public int getTotalBorrows() { return totalBorrows; }
    public void setTotalBorrows(int totalBorrows) { this.totalBorrows = totalBorrows; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public void incrementBorrows() {
        this.totalBorrows++;
    }

    @Override
    public String toString() {
        return "Book{" +
                "bookId=" + bookId +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", genres=[" + genrePrimary + 
                (genreSecondary != null ? ", " + genreSecondary : "") +
                (genreThirdary != null ? ", " + genreThirdary : "") + "]" +
                ", " + (isFree ? "FREE" : "$" + rentalFee + "/day") +
                ", rating=" + String.format("%.1f", averageRating) +
                '}';
    }
}
