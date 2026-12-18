package com.schoolmanagement.model;

public class Teacher extends Person {
    private String employeeCode;
    private String specialization;

    public Teacher(int id, String employeeCode, String name, String phone, String email,
                   String specialization) {
        super(id, name, phone, email);
        this.employeeCode = employeeCode;
        this.specialization = specialization;
    }

    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    @Override
    public String getRole() { return "Teacher"; }

    @Override
    public String getProfileSummary() {
        return "Teacher: " + getName() + " • " + specialization + " • Code " + employeeCode;
    }
}
