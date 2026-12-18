package com.schoolmanagement.model;

/** A course is associated with one teacher; the teacher can be unassigned. */
public class Course {
    private int id;
    private String code;
    private String name;
    private String description;
    private Teacher teacher;

    public Course(int id, String code, String name, String description, Teacher teacher) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.teacher = teacher;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Teacher getTeacher() { return teacher; }
    public void setTeacher(Teacher teacher) { this.teacher = teacher; }
    public Integer getTeacherId() { return teacher == null ? null : teacher.getId(); }
    public String getTeacherName() { return teacher == null ? "Not assigned" : teacher.getName(); }
}
