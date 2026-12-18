package com.schoolmanagement.dao;

import com.schoolmanagement.database.Database;
import com.schoolmanagement.database.DatabaseException;
import com.schoolmanagement.model.Course;
import com.schoolmanagement.model.Teacher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourseDAO {
    private static final String SELECT = "SELECT c.id,c.code,c.name,c.description, " +
            "t.id AS t_id,t.employee_code AS t_code,t.name AS t_name,t.phone AS t_phone, " +
            "t.email AS t_email,t.specialization AS t_specialization " +
            "FROM courses c LEFT JOIN teachers t ON c.teacher_id=t.id ";

    public List<Course> findAll(String search) {
        String sql = SELECT + "WHERE c.code LIKE ? OR c.name LIKE ? OR COALESCE(t.name,'') LIKE ? ORDER BY c.id DESC";
        String term = "%" + (search == null ? "" : search.trim()) + "%";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) statement.setString(i, term);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) courses.add(map(rs));
            }
            return courses;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to load courses.", exception);
        }
    }

    public Optional<Course> findById(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE c.id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to find course.", exception);
        }
    }

    public void save(Course course) {
        String sql = course.getId() == 0
                ? "INSERT INTO courses(code,name,description,teacher_id) VALUES(?,?,?,?)"
                : "UPDATE courses SET code=?,name=?,description=?,teacher_id=? WHERE id=?";
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, course.getCode());
            statement.setString(2, course.getName());
            statement.setString(3, course.getDescription());
            if (course.getTeacherId() == null) statement.setNull(4, Types.INTEGER);
            else statement.setInt(4, course.getTeacherId());
            if (course.getId() != 0) statement.setInt(5, course.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to save course. Check that the course code is unique.", exception);
        }
    }

    public void delete(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM courses WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to delete course.", exception);
        }
    }

    public int count() {
        try (Connection connection = Database.getConnection(); Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM courses")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to count courses.", exception);
        }
    }

    private Course map(ResultSet rs) throws SQLException {
        Teacher teacher = null;
        int teacherId = rs.getInt("t_id");
        if (!rs.wasNull()) {
            teacher = new Teacher(teacherId, rs.getString("t_code"), rs.getString("t_name"),
                    rs.getString("t_phone"), rs.getString("t_email"), rs.getString("t_specialization"));
        }
        return new Course(rs.getInt("id"), rs.getString("code"), rs.getString("name"),
                rs.getString("description"), teacher);
    }
}
