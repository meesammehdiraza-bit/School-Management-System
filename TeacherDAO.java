package com.schoolmanagement.dao;

import com.schoolmanagement.database.Database;
import com.schoolmanagement.database.DatabaseException;
import com.schoolmanagement.model.Teacher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TeacherDAO {
    public List<Teacher> findAll(String search) {
        String sql = "SELECT * FROM teachers WHERE employee_code LIKE ? OR name LIKE ? OR specialization LIKE ? ORDER BY id DESC";
        String term = "%" + (search == null ? "" : search.trim()) + "%";
        List<Teacher> teachers = new ArrayList<>();
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) statement.setString(i, term);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) teachers.add(map(rs));
            }
            return teachers;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to load teachers.", exception);
        }
    }

    public Optional<Teacher> findById(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement("SELECT * FROM teachers WHERE id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to find teacher.", exception);
        }
    }

    public void save(Teacher teacher) {
        String sql = teacher.getId() == 0
                ? "INSERT INTO teachers(employee_code,name,phone,email,specialization) VALUES(?,?,?,?,?)"
                : "UPDATE teachers SET employee_code=?,name=?,phone=?,email=?,specialization=? WHERE id=?";
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, teacher.getEmployeeCode());
            statement.setString(2, teacher.getName());
            statement.setString(3, teacher.getPhone());
            statement.setString(4, teacher.getEmail());
            statement.setString(5, teacher.getSpecialization());
            if (teacher.getId() != 0) statement.setInt(6, teacher.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to save teacher. Check that the employee code is unique.", exception);
        }
    }

    public void delete(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM teachers WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to delete teacher.", exception);
        }
    }

    public int count() {
        try (Connection connection = Database.getConnection(); Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM teachers")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to count teachers.", exception);
        }
    }

    private Teacher map(ResultSet rs) throws SQLException {
        return new Teacher(rs.getInt("id"), rs.getString("employee_code"), rs.getString("name"),
                rs.getString("phone"), rs.getString("email"), rs.getString("specialization"));
    }
}
