package service;

import dao.UserDAO;
import model.User;

import java.sql.SQLException;
import java.time.LocalDate;

public class AuthService {
    private UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public boolean signup(String name, int age, String email, String password) {
        try {
            if (name == null || name.trim().isEmpty()) {
                System.out.println("❌ Name is required!");
                return false;
            }

            if (age < 1) {
                System.out.println("❌ Age must be at least 1!");
                return false;
            }

            if (email == null || email.trim().isEmpty()) {
                System.out.println("❌ Email is required!");
                return false;
            }

            if (password == null || password.trim().isEmpty()) {
                System.out.println("❌ Password is required!");
                return false;
            }

            if (userDAO.emailExists(email)) {
                System.out.println("❌ Email already registered!");
                return false;
            }

            User user = new User(name, age, email, password);
            boolean success = userDAO.save(user);

            if (success) {
                System.out.println("✅ Account created successfully!");
            }

            return success;

        } catch (SQLException e) {
            System.out.println("❌ Signup error: " + e.getMessage());
            return false;
        }
    }

    public User login(String email, String password) {
        try {
            if (email == null || email.trim().isEmpty()) {
                System.out.println("❌ Email is required!");
                return null;
            }

            if (password == null || password.trim().isEmpty()) {
                System.out.println("❌ Password is required!");
                return null;
            }

            User user = userDAO.findByEmailAndPassword(email, password);

            if (user != null) {
                // Check if ban has expired
                if (user.isBanned() && user.getBanUntil() != null) {
                    if (LocalDate.now().isAfter(user.getBanUntil())) {
                        // Ban expired, remove it
                        userDAO.removeBan(user.getUserId());
                        user.setBanned(false);
                        user.setBanUntil(null);
                    }
                }
                
                System.out.println("✅ Login successful! Welcome, " + user.getName());
                return user;
            } else {
                System.out.println("❌ Invalid email or password.");
                return null;
            }

        } catch (SQLException e) {
            System.out.println("❌ Login error: " + e.getMessage());
            return null;
        }
    }

    public User adminLogin(String email, String password) {
        if ("admin.mode".equals(email) && "admin.pass".equals(password)) {
            System.out.println("✅ Admin login successful! Welcome, Administrator");
            return new User(0, "Administrator", 0, "admin.mode", "");
        } else {
            System.out.println("❌ Invalid admin credentials.");
            return null;
        }
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        try {
            if (newPassword == null || newPassword.trim().isEmpty()) {
                System.out.println("❌ New password is required!");
                return false;
            }

            if (newPassword.length() < 6) {
                System.out.println("❌ Password must be at least 6 characters!");
                return false;
            }

            User user = userDAO.findById(userId);
            if (user == null) {
                System.out.println("❌ User not found!");
                return false;
            }

            if (!user.getPassword().equals(oldPassword)) {
                System.out.println("❌ Current password is incorrect!");
                return false;
            }

            boolean success = userDAO.updatePassword(userId, newPassword);

            if (success) {
                System.out.println("✅ Password changed successfully!");
            }

            return success;

        } catch (SQLException e) {
            System.out.println("❌ Error changing password: " + e.getMessage());
            return false;
        }
    }
}
