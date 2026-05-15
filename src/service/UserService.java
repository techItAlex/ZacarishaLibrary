package service;

import dao.UserDAO;
import model.User;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public List<User> getAllUsers() {
        try {
            return userDAO.findAll();
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
            return List.of();
        }
    }

    public User getUserById(int userId) {
        try {
            return userDAO.findById(userId);
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
            return null;
        }
    }

    public boolean removeBan(int userId) {
        try {
            return userDAO.removeBan(userId);
        } catch (SQLException e) {
            System.out.println("❌ Error: " + e.getMessage());
            return false;
        }
    }
}
