package com.schoolmanagement.service;

import com.schoolmanagement.dao.StudentDAO;
import com.schoolmanagement.model.Student;

import java.util.List;
import java.util.Optional;

public class StudentService {
    private final StudentDAO dao;

    public StudentService(StudentDAO dao) { this.dao = dao; }
    public List<Student> findAll(String search) { return dao.findAll(search); }
    public Optional<Student> findById(int id) { return dao.findById(id); }
    public int count() { return dao.count(); }
    public void save(Student student) {
        student.setRollNumber(Validation.required(student.getRollNumber(), "Roll number"));
        student.setName(Validation.required(student.getName(), "Student name"));
        student.setClassName(Validation.required(student.getClassName(), "Class"));
        student.setPhone(Validation.optional(student.getPhone()));
        student.setEmail(Validation.optional(student.getEmail()));
        student.setAddress(Validation.optional(student.getAddress()));
        Validation.validEmail(student.getEmail());
        dao.save(student);
    }
    public void delete(int id) { dao.delete(id); }
}
