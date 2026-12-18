package com.schoolmanagement.dao;

import com.schoolmanagement.database.Database;
import com.schoolmanagement.database.DatabaseException;
import com.schoolmanagement.model.AttendanceRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AttendanceDAO {
    private static final String SELECT = "SELECT a.id,a.student_id,s.name AS student_name,a.course_id,c.name AS course_name, " +
            "a.attendance_date,a.status FROM attendance a JOIN students s ON a.student_id=s.id " +
            "JOIN courses c ON a.course_id=c.id ";

    public List<AttendanceRecord> findAll(String search) {
        String sql = SELECT + "WHERE s.name LIKE ? OR c.name LIKE ? OR a.attendance_date LIKE ? OR a.status LIKE ? ORDER BY a.attendance_date DESC,a.id DESC";
        String term = "%" + (search == null ? "" : search.trim()) + "%";
        List<AttendanceRecord> records = new ArrayList<>();
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) statement.setString(i, term);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) records.add(map(rs));
            }
            return records;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to load attendance records.", exception);
        }
    }

    public Optional<AttendanceRecord> findById(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE a.id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to find attendance record.", exception);
        }
    }

    public void save(AttendanceRecord record) {
        String sql = record.getId() == 0
                ? "INSERT INTO attendance(student_id,course_id,attendance_date,status) VALUES(?,?,?,?)"
                : "UPDATE attendance SET student_id=?,course_id=?,attendance_date=?,status=? WHERE id=?";
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, record.getStudentId());
            statement.setInt(2, record.getCourseId());
            statement.setString(3, record.getDate());
            statement.setString(4, record.getStatus());
            if (record.getId() != 0) statement.setInt(5, record.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to save attendance. A record may already exist for this student, course and date.", exception);
        }
    }

    public void delete(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM attendance WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to delete attendance record.", exception);
        }
    }

    private AttendanceRecord map(ResultSet rs) throws SQLException {
        return new AttendanceRecord(rs.getInt("id"), rs.getInt("student_id"), rs.getString("student_name"),
                rs.getInt("course_id"), rs.getString("course_name"), rs.getString("attendance_date"), rs.getString("status"));
    }
}
