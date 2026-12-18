package com.schoolmanagement.dao;

import com.schoolmanagement.database.Database;
import com.schoolmanagement.database.DatabaseException;
import com.schoolmanagement.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAO {
    public List<Student> findAll(String search) {
        String sql = "SELECT * FROM students WHERE CAST(id AS TEXT) LIKE ? OR roll_number LIKE ? OR name LIKE ? OR class_name LIKE ? ORDER BY id DESC";
        List<Student> students = new ArrayList<>();
        String term = "%" + (search == null ? "" : search.trim()) + "%";
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) statement.setString(i, term);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) students.add(map(rs));
            }
            return students;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to load students.", exception);
        }
    }

    public Optional<Student> findById(int id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM students WHERE id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to find student.", exception);
        }
    }

    public void save(Student student) {
        String sql = student.getId() == 0
                ? "INSERT INTO students(roll_number,name,phone,email,class_name,address) VALUES(?,?,?,?,?,?)"
                : "UPDATE students SET roll_number=?,name=?,phone=?,email=?,class_name=?,address=? WHERE id=?";
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getRollNumber());
            statement.setString(2, student.getName());
            statement.setString(3, student.getPhone());
            statement.setString(4, student.getEmail());
            statement.setString(5, student.getClassName());
            statement.setString(6, student.getAddress());
            if (student.getId() != 0) statement.setInt(7, student.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to save student. Check that the roll number is unique.", exception);
        }
    }

    public void delete(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM students WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to delete student.", exception);
        }
    }

    public int count() {
        return countRows("students");
    }

    private int countRows(String table) {
        try (Connection connection = Database.getConnection(); Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to count students.", exception);
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("id"), rs.getString("roll_number"), rs.getString("name"),
                rs.getString("phone"), rs.getString("email"), rs.getString("class_name"), rs.getString("address"));
    }
}
