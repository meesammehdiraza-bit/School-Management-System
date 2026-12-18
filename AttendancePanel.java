package com.schoolmanagement.gui.panels;

import com.schoolmanagement.gui.components.CrudPanel;
import com.schoolmanagement.gui.dialogs.AttendanceFormDialog;
import com.schoolmanagement.model.AttendanceRecord;
import com.schoolmanagement.service.AttendanceService;
import com.schoolmanagement.service.CourseService;
import com.schoolmanagement.service.StudentService;

import java.util.List;

public class AttendancePanel extends CrudPanel {
    private final AttendanceService service;
    private final StudentService studentService;
    private final CourseService courseService;

    public AttendancePanel(AttendanceService service, StudentService studentService, CourseService courseService) {
        super("Attendance", new String[]{"ID", "Student", "Course", "Date", "Status"});
        this.service = service;
        this.studentService = studentService;
        this.courseService = courseService;
        refreshTable();
    }
    @Override protected Object[][] loadRows(String search) {
        List<AttendanceRecord> records = service.findAll(search);
        Object[][] rows = new Object[records.size()][5];
        for (int i = 0; i < records.size(); i++) {
            AttendanceRecord r = records.get(i);
            rows[i] = new Object[]{r.getId(), r.getStudentName(), r.getCourseName(), r.getDate(), r.getStatus()};
        }
        return rows;
    }
    @Override protected void onAdd() { AttendanceFormDialog.show(this, service, studentService, courseService, null); }
    @Override protected void onEdit(int id) { AttendanceFormDialog.show(this, service, studentService, courseService, service.findById(id).orElseThrow()); }
    @Override protected void onDelete(int id) { service.delete(id); }
}
