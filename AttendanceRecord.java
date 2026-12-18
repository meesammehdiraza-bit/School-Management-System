package com.schoolmanagement.model;

public class AttendanceRecord {
    private int id;
    private int studentId;
    private String studentName;
    private int courseId;
    private String courseName;
    private String date;
    private String status;

    public AttendanceRecord(int id, int studentId, String studentName, int courseId,
                            String courseName, String date, String status) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseId = courseId;
        this.courseName = courseName;
        this.date = date;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
}
