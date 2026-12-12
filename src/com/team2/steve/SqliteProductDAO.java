// Author: Dama Steve (Team 2) | Part: dao
package com.team2.steve;

import com.team2.diabel.DataAccessException;
import com.team2.diabel.Database;
import com.team2.cindy.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Real SQLite version of ProductDAO. */
public class SqliteProductDAO implements ProductDAO {

    // Turns one row of the result into a Product object.
    private Product map(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("id"), rs.getString("name"), rs.getString("category"),
                rs.getInt("quantity"), rs.getDouble("cost_price"), rs.getDouble("price"));
    }

    @Override
    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        try (Connection c = Database.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM products ORDER BY name")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
        return list;
    }

    @Override
    public Product findById(int id) {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public void save(Product p) {
        try (Connection c = Database.get()) {
            if (p.getId() == 0) { // new product -> INSERT
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO products(name, category, quantity, cost_price, price) VALUES (?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, p.getName());
                    ps.setString(2, p.getCategory());
                    ps.setInt(3, p.getQuantity());
                    ps.setDouble(4, p.getCostPrice());
                    ps.setDouble(5, p.getPrice());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            p.setId(keys.getInt(1)); // give the new id back to the object
                        }
                    }
                }
            } else { // existing product -> UPDATE
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE products SET name=?, category=?, quantity=?, cost_price=?, price=? WHERE id=?")) {
                    ps.setString(1, p.getName());
                    ps.setString(2, p.getCategory());
                    ps.setInt(3, p.getQuantity());
                    ps.setDouble(4, p.getCostPrice());
                    ps.setDouble(5, p.getPrice());
                    ps.setInt(6, p.getId());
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
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
