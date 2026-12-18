package com.schoolmanagement.dao;

import com.schoolmanagement.database.Database;
import com.schoolmanagement.database.DatabaseException;
import com.schoolmanagement.model.MarksRecord;
import com.schoolmanagement.model.StudentResult;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MarksDAO {
    private static final String SELECT = "SELECT m.id,m.student_id,s.name AS student_name,m.course_id,c.name AS course_name, " +
            "m.exam_name,m.obtained_marks,m.total_marks FROM marks m JOIN students s ON m.student_id=s.id " +
            "JOIN courses c ON m.course_id=c.id ";

    public List<MarksRecord> findAll(String search) {
        String sql = SELECT + "WHERE s.name LIKE ? OR c.name LIKE ? OR m.exam_name LIKE ? ORDER BY m.id DESC";
        String term = "%" + (search == null ? "" : search.trim()) + "%";
        List<MarksRecord> records = new ArrayList<>();
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) statement.setString(i, term);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) records.add(map(rs));
            }
            return records;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to load marks records.", exception);
        }
    }

    public Optional<MarksRecord> findById(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE m.id=?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to find marks record.", exception);
        }
    }

    public void save(MarksRecord record) {
        String sql = record.getId() == 0
                ? "INSERT INTO marks(student_id,course_id,exam_name,obtained_marks,total_marks) VALUES(?,?,?,?,?)"
                : "UPDATE marks SET student_id=?,course_id=?,exam_name=?,obtained_marks=?,total_marks=? WHERE id=?";
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, record.getStudentId());
            statement.setInt(2, record.getCourseId());
            statement.setString(3, record.getExamName());
            statement.setDouble(4, record.getObtainedMarks());
            statement.setDouble(5, record.getTotalMarks());
            if (record.getId() != 0) statement.setInt(6, record.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to save marks. A record may already exist for this exam.", exception);
        }
    }

    public void delete(int id) {
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM marks WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to delete marks record.", exception);
        }
    }

    public List<StudentResult> getResultSummary() {
        String sql = "SELECT s.name AS student_name,c.name AS course_name,SUM(m.obtained_marks) AS obtained_total, " +
                "SUM(m.total_marks) AS possible_total FROM marks m JOIN students s ON m.student_id=s.id " +
                "JOIN courses c ON m.course_id=c.id GROUP BY m.student_id,m.course_id ORDER BY s.name,c.name";
        List<StudentResult> results = new ArrayList<>();
        try (Connection connection = Database.getConnection(); Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) results.add(new StudentResult(rs.getString("student_name"), rs.getString("course_name"),
                    rs.getDouble("obtained_total"), rs.getDouble("possible_total")));
            return results;
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to calculate student result summaries.", exception);
        }
    }

    private MarksRecord map(ResultSet rs) throws SQLException {
        return new MarksRecord(rs.getInt("id"), rs.getInt("student_id"), rs.getString("student_name"),
                rs.getInt("course_id"), rs.getString("course_name"), rs.getString("exam_name"),
                rs.getDouble("obtained_marks"), rs.getDouble("total_marks"));
    }
}
