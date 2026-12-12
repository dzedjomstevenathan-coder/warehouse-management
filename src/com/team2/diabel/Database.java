// Author: Mohammed Diabel (Team 2) | Part: database
package com.team2.diabel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens the SQLite file and creates the tables the first time. */
public class Database {
    private static String url;

    /** Call once at start-up with the path of the .db file. */
    public static void init(String dbPath) {
        url = "jdbc:sqlite:" + dbPath;
        try {
            Class.forName("org.sqlite.JDBC"); // load the SQLite driver
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite driver not found. Keep lib/sqlite-jdbc.jar next to the app.", e);
        }
        try (Connection c = get(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS products ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "category TEXT NOT NULL,"
                    + "quantity INTEGER NOT NULL,"
                    + "cost_price REAL NOT NULL,"
                    + "price REAL NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "username TEXT NOT NULL UNIQUE,"
                    + "password_hash TEXT NOT NULL,"
                    + "full_name TEXT,"
                    + "phone TEXT,"
                    + "role TEXT NOT NULL)");
            s.execute("CREATE TABLE IF NOT EXISTS transactions ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "product_id INTEGER,"
                    + "product_name TEXT NOT NULL,"
                    + "category TEXT,"
                    + "type TEXT NOT NULL,"
                    + "quantity INTEGER NOT NULL,"
                    + "unit_price REAL NOT NULL,"
                    + "unit_cost REAL NOT NULL,"
                    + "created_at TEXT NOT NULL,"
                    + "username TEXT)");
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** A fresh connection. DAOs open one per operation and close it right after. */
    public static Connection get() throws SQLException {
        Connection c = DriverManager.getConnection(url);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA busy_timeout = 5000"); // wait up to 5s if the file is busy
        }
        return c;
    }
}
