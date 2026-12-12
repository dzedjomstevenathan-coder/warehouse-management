// Author: (members to be added) (Team 12) | Part: staff
package com.team12.members_to_add;

import com.team2.steve.UserDAO;
import com.team2.cindy.User;
import com.team6.atimlionel_azehbright.AuthService;
import com.team6.mifongnoel_mbitaserge.PasswordUtil;
import java.util.List;

/** Staff management (requirement 6). Every change needs an admin. */
public class StaffService {
    private final UserDAO userDAO;
    private final AuthService auth;

    public StaffService(UserDAO userDAO, AuthService auth) {
        this.userDAO = userDAO;
        this.auth = auth;
    }

    public List<User> list() {
        return userDAO.findAll();
    }

    public void add(String username, String fullName, String phone, String role, String password) {
        auth.requireAdmin();
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must have at least 4 characters.");
        }
        if (userDAO.findByUsername(username.trim()) != null) {
            throw new IllegalArgumentException("This username already exists.");
        }
        String r = User.ADMIN.equals(role) ? User.ADMIN : User.STAFF;
        userDAO.save(new User(0, username.trim(), PasswordUtil.hash(password), fullName, phone, r));
    }

    public void resetPassword(int userId, String newPassword) {
        auth.requireAdmin();
        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("Password must have at least 4 characters.");
        }
        for (User u : userDAO.findAll()) {
            if (u.getId() == userId) {
                u.setPasswordHash(PasswordUtil.hash(newPassword));
                userDAO.save(u);
                return;
            }
        }
    }

    public void delete(int userId) {
        auth.requireAdmin();
        User me = auth.getCurrentUser();
        if (me != null && me.getId() == userId) {
            throw new IllegalArgumentException("You cannot delete your own account.");
        }
        userDAO.delete(userId);
    }
}
