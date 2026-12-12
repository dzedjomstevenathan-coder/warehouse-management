// Author: Dama Steve (Team 2) | Part: dao
package com.team2.steve;

import com.team2.diabel.DataAccessException;
import com.team2.diabel.Database;
import com.team2.cindy.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SqliteTransactionDAO implements TransactionDAO {

    @Override
    public List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        try (Connection c = Database.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM transactions ORDER BY created_at DESC, id DESC")) {
            while (rs.next()) {
                list.add(new Transaction(rs.getInt("id"), rs.getInt("product_id"), rs.getString("product_name"),
                        rs.getString("category"), rs.getString("type"), rs.getInt("quantity"),
                        rs.getDouble("unit_price"), rs.getDouble("unit_cost"),
                        rs.getString("created_at"), rs.getString("username")));
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
        return list;
    }

    @Override
    public void save(Transaction t) {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO transactions(product_id, product_name, category, type, quantity, "
                             + "unit_price, unit_cost, created_at, username) VALUES (?,?,?,?,?,?,?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getProductId());
            ps.setString(2, t.getProductName());
            ps.setString(3, t.getCategory());
            ps.setString(4, t.getType());
            ps.setInt(5, t.getQuantity());
            ps.setDouble(6, t.getUnitPrice());
            ps.setDouble(7, t.getUnitCost());
            ps.setString(8, t.getCreatedAt());
            ps.setString(9, t.getUsername());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
