package com.schoolmanagement.service;

import com.schoolmanagement.dao.EnrollmentDAO;
import com.schoolmanagement.dao.MarksDAO;
import com.schoolmanagement.model.Enrollment;
import com.schoolmanagement.model.MarksRecord;
import com.schoolmanagement.model.StudentResult;

import java.util.List;
import java.util.Optional;

public class MarksService {
    private final MarksDAO dao;
    private final EnrollmentDAO enrollmentDAO;

    public MarksService(MarksDAO dao, EnrollmentDAO enrollmentDAO) {
        this.dao = dao;
        this.enrollmentDAO = enrollmentDAO;
    }
    public List<MarksRecord> findAll(String search) { return dao.findAll(search); }
    public Optional<MarksRecord> findById(int id) { return dao.findById(id); }
    public List<StudentResult> getResultSummary() { return dao.getResultSummary(); }
    public void save(MarksRecord record) {
        if (record.getStudentId() <= 0 || record.getCourseId() <= 0)
            throw new IllegalArgumentException("Select a student and a course.");
        record.setExamName(Validation.required(record.getExamName(), "Exam name"));
        if (!Double.isFinite(record.getTotalMarks()) || record.getTotalMarks() <= 0)
            throw new IllegalArgumentException("Total marks must be a valid number greater than zero.");
        if (!Double.isFinite(record.getObtainedMarks()) || record.getObtainedMarks() < 0)
            throw new IllegalArgumentException("Obtained marks must be a valid number and cannot be negative.");
        if (record.getObtainedMarks() > record.getTotalMarks())
            throw new IllegalArgumentException("Obtained marks cannot be greater than total marks.");
        enrollmentDAO.ensureEnrolled(new Enrollment(record.getStudentId(), record.getCourseId()));
        dao.save(record);
    }
    public void delete(int id) { dao.delete(id); }
}
