package com.schoolmanagement.service;

import com.schoolmanagement.dao.StudentDAO;
import com.schoolmanagement.dao.TeacherDAO;
import com.schoolmanagement.model.Person;

import java.util.ArrayList;
import java.util.List;

/** Combines Student and Teacher objects as Person references to demonstrate runtime polymorphism. */
public class PeopleService {
    private final StudentDAO studentDAO;
    private final TeacherDAO teacherDAO;

    public PeopleService(StudentDAO studentDAO, TeacherDAO teacherDAO) {
        this.studentDAO = studentDAO;
        this.teacherDAO = teacherDAO;
    }

    public List<String> getPeopleSummaries() {
        List<Person> people = new ArrayList<>();
        people.addAll(studentDAO.findAll(""));
        people.addAll(teacherDAO.findAll(""));
        List<String> summaries = new ArrayList<>();
        for (Person person : people) {
            // The overridden method selected depends on the object's real class at runtime.
            summaries.add(person.getProfileSummary());
        }
        return summaries;
    }
}
