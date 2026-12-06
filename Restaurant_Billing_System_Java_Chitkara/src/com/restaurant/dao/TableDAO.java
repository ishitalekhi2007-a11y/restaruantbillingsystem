package com.restaurant.dao;

import com.restaurant.config.DBConnection;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.model.Table;
import com.restaurant.model.enums.TableStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TableDAO - Data Access Object for Dining Tables.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - JDBC: Connection, Statement, PreparedStatement
 * - CRUD: Create, Read, Update, Delete
 * - executeQuery() for SELECT, executeUpdate() for DML
 * - ResultSet traversal and resource closing in finally/try-with-resources
 */
public class TableDAO {

    /**
     * CREATE: Inserts a new table into MySQL.
     */
    public boolean addTable(Table table) throws DatabaseOperationException {
        String sql = "INSERT INTO tables (table_number, capacity, status) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, table.getTableNumber());
            pstmt.setInt(2, table.getCapacity());
            pstmt.setString(3, table.getStatus().name());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        table.setTableId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to add table #" + table.getTableNumber() + " to database", e);
        }
    }

    /**
     * READ: Retrieves all tables from the database using Statement and executeQuery.
     */
    public List<Table> getAllTables() throws DatabaseOperationException {
        List<Table> tables = new ArrayList<>();
        String sql = "SELECT table_id, table_number, capacity, status FROM tables ORDER BY table_number ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("table_id");
                int number = rs.getInt("table_number");
                int capacity = rs.getInt("capacity");
                String statusStr = rs.getString("status");

                TableStatus status = TableStatus.valueOf(statusStr.toUpperCase());
                tables.add(new Table(id, number, capacity, status));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to fetch tables from database", e);
        }
        return tables;
    }

    /**
     * READ: Fetches a table by table number using PreparedStatement.
     */
    public Table getTableByNumber(int tableNumber) throws DatabaseOperationException {
        String sql = "SELECT table_id, table_number, capacity, status FROM tables WHERE table_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, tableNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Table(
                            rs.getInt("table_id"),
                            rs.getInt("table_number"),
                            rs.getInt("capacity"),
                            TableStatus.valueOf(rs.getString("status").toUpperCase())
                    );
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching table #" + tableNumber, e);
        }
        return null;
    }

    /**
     * UPDATE: Updates table status (e.g., AVAILABLE <-> OCCUPIED).
     */
    public boolean updateTableStatus(int tableNumber, TableStatus status) throws DatabaseOperationException {
        String sql = "UPDATE tables SET status = ? WHERE table_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            pstmt.setInt(2, tableNumber);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update status for table #" + tableNumber, e);
        }
    }

    /**
     * DELETE: Removes a table from the system.
     */
    public boolean deleteTable(int tableNumber) throws DatabaseOperationException {
        String sql = "DELETE FROM tables WHERE table_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, tableNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to delete table #" + tableNumber, e);
        }
    }
}
