package com.travelportfolio.qa.db;

import com.travelportfolio.qa.config.ConfigReader;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Database-layer verification for the "given user" flow:
 *   1. Confirm the user exists in the main table (db.main.table).
 *   2. Walk every configured linked/child table (db.linked.tables) and
 *      report what rows -- if any -- reference that user.
 *
 * All queries use PreparedStatement, never string concatenation, so the
 * framework doesn't itself introduce a SQL-injection example while testing
 * for one.
 */
public class DatabaseManager implements AutoCloseable {

    private Connection connection;

    public DatabaseManager connect() {
        try {
            Class.forName(ConfigReader.get("db.driver"));
            connection = DriverManager.getConnection(
                    ConfigReader.get("db.url"),
                    ConfigReader.get("db.username"),
                    ConfigReader.get("db.password"));
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Failed to connect to database", e);
        }
        return this;
    }

    /**
     * Looks up the given username in the configured "main" table
     * (db.main.table / db.main.usernameColumn). Returns the row as a
     * column-name -> value map, or empty if no such user exists.
     */
    public Optional<Map<String, Object>> getMainUserRecord(String username) {
        String table = ConfigReader.get("db.main.table");
        String usernameColumn = ConfigReader.get("db.main.usernameColumn");
        String sql = "SELECT * FROM " + table + " WHERE " + usernameColumn + " = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rowToMap(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Query against " + table + " failed", e);
        }
    }

    /**
     * For every table configured in db.linked.tables (e.g. bookings,
     * payments, reviews), fetch all rows whose foreign key column matches
     * the given user's primary key. Returns a map of table name -> rows,
     * so a test can assert on total counts, per-table counts, or specific
     * field values.
     */
    public Map<String, List<Map<String, Object>>> getLinkedRecords(Object userPrimaryKey) {
        Map<String, List<Map<String, Object>>> results = new LinkedHashMap<>();

        for (String[] mapping : ConfigReader.getLinkedTableMappings()) {
            String table = mapping[0];
            String fkColumn = mapping[1];
            String sql = "SELECT * FROM " + table + " WHERE " + fkColumn + " = ?";

            List<Map<String, Object>> rows = new ArrayList<>();
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setObject(1, userPrimaryKey);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(rowToMap(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Query against linked table " + table + " failed", e);
            }
            results.put(table, rows);
        }
        return results;
    }

    private Map<String, Object> rowToMap(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            row.put(meta.getColumnLabel(i), rs.getObject(i));
        }
        return row;
    }

    @Override
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                // Log and swallow -- a failure to close shouldn't fail the test itself.
                System.err.println("Warning: failed to close DB connection cleanly: " + e.getMessage());
            }
        }
    }
}
