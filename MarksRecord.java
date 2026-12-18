package com.schoolmanagement.model;

public class MarksRecord {
    private int id;
    private int studentId;
    private String studentName;
    private int courseId;
    private String courseName;
    private String examName;
    private double obtainedMarks;
    private double totalMarks;

    public MarksRecord(int id, int studentId, String studentName, int courseId,
                       String courseName, String examName, double obtainedMarks, double totalMarks) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseId = courseId;
        this.courseName = courseName;
        this.examName = examName;
        this.obtainedMarks = obtainedMarks;
        this.totalMarks = totalMarks;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }
    public double getObtainedMarks() { return obtainedMarks; }
    public void setObtainedMarks(double obtainedMarks) { this.obtainedMarks = obtainedMarks; }
    public double getTotalMarks() { return totalMarks; }
    public void setTotalMarks(double totalMarks) { this.totalMarks = totalMarks; }
    public double getPercentage() { return totalMarks <= 0 ? 0 : obtainedMarks * 100.0 / totalMarks; }
}
