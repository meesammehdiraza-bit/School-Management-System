package com.schoolmanagement.service;

import com.schoolmanagement.dao.AttendanceDAO;
import com.schoolmanagement.dao.EnrollmentDAO;
import com.schoolmanagement.model.AttendanceRecord;
import com.schoolmanagement.model.Enrollment;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class AttendanceService {
    private static final Set<String> ALLOWED_STATUSES = Set.of("Present", "Absent");
    private final AttendanceDAO dao;
    private final EnrollmentDAO enrollmentDAO;

    public AttendanceService(AttendanceDAO dao, EnrollmentDAO enrollmentDAO) {
        this.dao = dao;
        this.enrollmentDAO = enrollmentDAO;
    }
    public List<AttendanceRecord> findAll(String search) { return dao.findAll(search); }
    public Optional<AttendanceRecord> findById(int id) { return dao.findById(id); }
    public void save(AttendanceRecord record) {
        if (record.getStudentId() <= 0 || record.getCourseId() <= 0)
            throw new IllegalArgumentException("Select a student and a course.");
        Validation.validDate(record.getDate());
        if (!ALLOWED_STATUSES.contains(record.getStatus()))
            throw new IllegalArgumentException("Attendance status must be Present or Absent.");
        enrollmentDAO.ensureEnrolled(new Enrollment(record.getStudentId(), record.getCourseId()));
        dao.save(record);
    }
    public void delete(int id) { dao.delete(id); }
}
