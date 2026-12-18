package com.schoolmanagement.model;

public class Student extends Person {
    private String rollNumber;
    private String className;
    private String address;

    public Student(int id, String rollNumber, String name, String phone, String email,
                   String className, String address) {
        super(id, name, phone, email);
        this.rollNumber = rollNumber;
        this.className = className;
        this.address = address;
    }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String getRole() { return "Student"; }

    @Override
    public String getProfileSummary() {
        return "Student: " + getName() + " • Roll No. " + rollNumber + " • Class " + className;
    }
}
