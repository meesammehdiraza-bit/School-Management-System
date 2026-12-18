package com.schoolmanagement.dao;

import com.schoolmanagement.database.Database;
import com.schoolmanagement.database.DatabaseException;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DashboardDAO {
    public int count(String tableName) {
        if (!tableName.matches("students|teachers|courses")) throw new IllegalArgumentException("Unsupported table.");
        try (Connection connection = Database.getConnection(); Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to load dashboard statistics.", exception);
        }
    }
}
