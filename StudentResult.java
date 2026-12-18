package com.schoolmanagement.model;

public class StudentResult {
    private final String studentName;
    private final String courseName;
    private final double obtainedTotal;
    private final double possibleTotal;

    public StudentResult(String studentName, String courseName, double obtainedTotal, double possibleTotal) {
        this.studentName = studentName;
        this.courseName = courseName;
        this.obtainedTotal = obtainedTotal;
        this.possibleTotal = possibleTotal;
    }

    public String getStudentName() { return studentName; }
    public String getCourseName() { return courseName; }
    public double getObtainedTotal() { return obtainedTotal; }
    public double getPossibleTotal() { return possibleTotal; }
    public double getPercentage() { return possibleTotal <= 0 ? 0 : obtainedTotal * 100.0 / possibleTotal; }
}
