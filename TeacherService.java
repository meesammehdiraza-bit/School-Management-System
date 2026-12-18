package com.schoolmanagement.service;

import com.schoolmanagement.dao.TeacherDAO;
import com.schoolmanagement.model.Teacher;

import java.util.List;
import java.util.Optional;

public class TeacherService {
    private final TeacherDAO dao;

    public TeacherService(TeacherDAO dao) { this.dao = dao; }
    public List<Teacher> findAll(String search) { return dao.findAll(search); }
    public Optional<Teacher> findById(int id) { return dao.findById(id); }
    public int count() { return dao.count(); }
    public void save(Teacher teacher) {
        teacher.setEmployeeCode(Validation.required(teacher.getEmployeeCode(), "Employee code"));
        teacher.setName(Validation.required(teacher.getName(), "Teacher name"));
        teacher.setSpecialization(Validation.required(teacher.getSpecialization(), "Specialization"));
        teacher.setPhone(Validation.optional(teacher.getPhone()));
        teacher.setEmail(Validation.optional(teacher.getEmail()));
        Validation.validEmail(teacher.getEmail());
        dao.save(teacher);
    }
    public void delete(int id) { dao.delete(id); }
}
