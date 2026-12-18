package com.schoolmanagement.gui.panels;

import com.schoolmanagement.gui.components.CrudPanel;
import com.schoolmanagement.gui.dialogs.CourseFormDialog;
import com.schoolmanagement.model.Course;
import com.schoolmanagement.service.CourseService;
import com.schoolmanagement.service.TeacherService;

import java.util.List;

public class CoursesPanel extends CrudPanel {
    private final CourseService service;
    private final TeacherService teacherService;

    public CoursesPanel(CourseService service, TeacherService teacherService) {
        super("Courses", new String[]{"ID", "Course Code", "Course Name", "Assigned Teacher", "Description"});
        this.service = service;
        this.teacherService = teacherService;
        refreshTable();
    }
    @Override protected Object[][] loadRows(String search) {
        List<Course> courses = service.findAll(search);
        Object[][] rows = new Object[courses.size()][5];
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            rows[i] = new Object[]{c.getId(), c.getCode(), c.getName(), c.getTeacherName(), c.getDescription()};
        }
        return rows;
    }
    @Override protected void onAdd() { CourseFormDialog.show(this, service, teacherService, null); }
    @Override protected void onEdit(int id) { CourseFormDialog.show(this, service, teacherService, service.findById(id).orElseThrow()); }
    @Override protected void onDelete(int id) { service.delete(id); }
}
