// Author: Dama Steve (Team 2) | Part: dao
package com.team2.steve;

import com.team2.diabel.DataAccessException;
import com.team2.diabel.Database;
import com.team2.cindy.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SqliteUserDAO implements UserDAO {

    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("full_name"), rs.getString("phone"), rs.getString("role"));
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (Connection c = Database.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users ORDER BY username")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
        return list;
    }

    @Override
    public User findByUsername(String username) {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE LOWER(username) = LOWER(?)")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public void save(User u) {
        try (Connection c = Database.get()) {
            if (u.getId() == 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users(username, password_hash, full_name, phone, role) VALUES (?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, u.getUsername());
                    ps.setString(2, u.getPasswordHash());
                    ps.setString(3, u.getFullName());
                    ps.setString(4, u.getPhone());
                    ps.setString(5, u.getRole());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            u.setId(keys.getInt(1));
                        }
                    }
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE users SET password_hash=?, full_name=?, phone=?, role=? WHERE id=?")) {
                    ps.setString(1, u.getPasswordHash());
                    ps.setString(2, u.getFullName());
                    ps.setString(3, u.getPhone());
                    ps.setString(4, u.getRole());
                    ps.setInt(5, u.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
