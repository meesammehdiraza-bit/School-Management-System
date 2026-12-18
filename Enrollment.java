package com.schoolmanagement.model;

/** Association object linking a student to a course. */
public class Enrollment {
    private final int studentId;
    private final int courseId;

    public Enrollment(int studentId, int courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
    }

    public int getStudentId() { return studentId; }
    public int getCourseId() { return courseId; }
}
