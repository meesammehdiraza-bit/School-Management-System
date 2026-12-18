package com.schoolmanagement.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates and manages the local SQLite database used by the application. */
public final class Database {
    private static final Path DATABASE_DIRECTORY = Path.of(
            System.getProperty("user.home"), ".school-management-system");
    private static final Path DATABASE_FILE = DATABASE_DIRECTORY.resolve("school_management.db");
    private static final String URL = "jdbc:sqlite:" + DATABASE_FILE.toAbsolutePath();

    private Database() { }

    public static Connection getConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection connection = DriverManager.getConnection(URL);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute("PRAGMA busy_timeout = 5000");
            }
            return connection;
        } catch (ClassNotFoundException | SQLException exception) {
            throw new DatabaseException("Could not connect to the SQLite database. " +
                    "Check that the application was started with its Maven dependencies.", exception);
        }
    }

    public static void initialize() {
        try {
            Files.createDirectories(DATABASE_DIRECTORY);
        } catch (IOException exception) {
            throw new DatabaseException("Could not create the application data directory.", exception);
        }

        String[] statements = {
            "CREATE TABLE IF NOT EXISTS students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "roll_number TEXT NOT NULL UNIQUE, name TEXT NOT NULL, phone TEXT, email TEXT, " +
                "class_name TEXT NOT NULL, address TEXT)",
            "CREATE TABLE IF NOT EXISTS teachers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "employee_code TEXT NOT NULL UNIQUE, name TEXT NOT NULL, phone TEXT, email TEXT, " +
                "specialization TEXT NOT NULL)",
            "CREATE TABLE IF NOT EXISTS courses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, code TEXT NOT NULL UNIQUE, name TEXT NOT NULL, " +
                "description TEXT, teacher_id INTEGER, " +
                "FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE SET NULL)",
            "CREATE TABLE IF NOT EXISTS enrollments (" +
                "student_id INTEGER NOT NULL, course_id INTEGER NOT NULL, " +
                "created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "PRIMARY KEY (student_id, course_id), " +
                "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS attendance (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER NOT NULL, " +
                "course_id INTEGER NOT NULL, attendance_date TEXT NOT NULL, status TEXT NOT NULL " +
                "CHECK (status IN ('Present','Absent')), " +
                "UNIQUE(student_id, course_id, attendance_date), " +
                "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE)",
            "CREATE TABLE IF NOT EXISTS marks (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER NOT NULL, " +
                "course_id INTEGER NOT NULL, exam_name TEXT NOT NULL, obtained_marks REAL NOT NULL " +
                "CHECK (obtained_marks >= 0), total_marks REAL NOT NULL CHECK (total_marks > 0), " +
                "UNIQUE(student_id, course_id, exam_name), " +
                "FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE)",
            "CREATE INDEX IF NOT EXISTS idx_students_name ON students(name)",
            "CREATE INDEX IF NOT EXISTS idx_teachers_name ON teachers(name)",
            "CREATE INDEX IF NOT EXISTS idx_attendance_date ON attendance(attendance_date)"
        };

        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Could not initialize database tables.", exception);
        }
    }

    public static String getDatabaseLocation() {
        return DATABASE_FILE.toAbsolutePath().toString();
    }
}
