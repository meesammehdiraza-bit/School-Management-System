package com.schoolmanagement.service;

import com.schoolmanagement.dao.CourseDAO;
import com.schoolmanagement.model.Course;

import java.util.List;
import java.util.Optional;

public class CourseService {
    private final CourseDAO dao;

    public CourseService(CourseDAO dao) { this.dao = dao; }
    public List<Course> findAll(String search) { return dao.findAll(search); }
    public Optional<Course> findById(int id) { return dao.findById(id); }
    public int count() { return dao.count(); }
    public void save(Course course) {
        course.setCode(Validation.required(course.getCode(), "Course code"));
        course.setName(Validation.required(course.getName(), "Course name"));
        course.setDescription(Validation.optional(course.getDescription()));
        dao.save(course);
    }
    public void delete(int id) { dao.delete(id); }
}
