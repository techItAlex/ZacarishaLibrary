package model;

import java.time.LocalDate;

public class User {
    private int userId;
    private String name;
    private int age;
    private String email;
    private String password;
    private boolean isBanned;
    private LocalDate banUntil;
    private int activeBorrows;

    // Constructor for creating new user
    public User(String name, int age, String email, String password) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.password = password;
        this.isBanned = false;
        this.banUntil = null;
        this.activeBorrows = 0;
    }

    // Constructor for database retrieval
    public User(int userId, String name, int age, String email, String password) {
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.email = email;
        this.password = password;
        this.isBanned = false;
        this.banUntil = null;
        this.activeBorrows = 0;
    }

    // Full constructor
    public User(int userId, String name, int age, String email, String password, 
                boolean isBanned, LocalDate banUntil, int activeBorrows) {
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.email = email;
        this.password = password;
        this.isBanned = isBanned;
        this.banUntil = banUntil;
        this.activeBorrows = activeBorrows;
    }

    // Check if user can borrow
    public boolean canBorrow() {
        // Check if banned
        if (isBanned && banUntil != null) {
            if (LocalDate.now().isBefore(banUntil)) {
                return false; // Still banned
            } else {
                // Ban expired, can borrow again
                isBanned = false;
                banUntil = null;
            }
        }
        // Check borrow limit (max 5 books)
        return activeBorrows < 5;
    }

    // Apply ban
    public void applyBan(int days) {
        this.isBanned = true;
        this.banUntil = LocalDate.now().plusDays(days);
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isBanned() { return isBanned; }
    public void setBanned(boolean banned) { isBanned = banned; }

    public LocalDate getBanUntil() { return banUntil; }
    public void setBanUntil(LocalDate banUntil) { this.banUntil = banUntil; }

    public int getActiveBorrows() { return activeBorrows; }
    public void setActiveBorrows(int activeBorrows) { this.activeBorrows = activeBorrows; }

    public void incrementActiveBorrows() { this.activeBorrows++; }
    public void decrementActiveBorrows() { if (activeBorrows > 0) this.activeBorrows--; }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", activeBorrows=" + activeBorrows + "/5" +
                (isBanned ? " (BANNED until " + banUntil + ")" : "") +
                '}';
    }
}
