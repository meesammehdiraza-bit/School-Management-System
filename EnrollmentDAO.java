package com.schoolmanagement.dao;

import com.schoolmanagement.database.Database;
import com.schoolmanagement.database.DatabaseException;
import com.schoolmanagement.model.Enrollment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Stores the student-course association. Enrollment is created automatically when attendance or marks are entered. */
public class EnrollmentDAO {
    public void ensureEnrolled(Enrollment enrollment) {
        String sql = "INSERT OR IGNORE INTO enrollments(student_id,course_id) VALUES(?,?)";
        try (Connection connection = Database.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrollment.getStudentId());
            statement.setInt(2, enrollment.getCourseId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Unable to create student-course enrollment.", exception);
        }
    }
}
