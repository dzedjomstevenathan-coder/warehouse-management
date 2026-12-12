// Author: Atim Lionel, Azeh Bright (Team 6) | Part: access
package com.team6.atimlionel_azehbright;

import com.team6.mifongnoel_mbitaserge.PasswordUtil;

import com.team2.steve.UserDAO;
import com.team2.cindy.User;

/** Login, logout and role checks (requirement 5: access management for the admin). */
public class AuthService {
    private final UserDAO userDAO;
    private User currentUser;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /** Returns the user if username + password are right, otherwise null. */
    public User login(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty()) {
            return null;
        }
        User u = userDAO.findByUsername(username.trim());
        if (u != null && PasswordUtil.matches(password, u.getPasswordHash())) {
            currentUser = u;
            return u;
        }
        return null;
    }

    public void logout() { currentUser = null; }
    public User getCurrentUser() { return currentUser; }
    public String currentUsername() { return currentUser == null ? "unknown" : currentUser.getUsername(); }
    public boolean isLoggedIn() { return currentUser != null; }
    public boolean isAdmin() { return currentUser != null && currentUser.isAdmin(); }

    /** Throws if the logged-in user is not an admin. Services call this before admin-only actions. */
    public void requireAdmin() {
        if (!isAdmin()) {
            throw new SecurityException("Only an administrator can do this.");
        }
    }
}
