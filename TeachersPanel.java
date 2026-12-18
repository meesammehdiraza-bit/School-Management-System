package com.schoolmanagement.gui.panels;

import com.schoolmanagement.gui.components.CrudPanel;
import com.schoolmanagement.gui.dialogs.TeacherFormDialog;
import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.service.TeacherService;

import java.util.List;

public class TeachersPanel extends CrudPanel {
    private final TeacherService service;

    public TeachersPanel(TeacherService service) {
        super("Teachers", new String[]{"ID", "Employee Code", "Teacher Name", "Specialization", "Phone", "Email"});
        this.service = service;
        refreshTable();
    }
    @Override protected Object[][] loadRows(String search) {
        List<Teacher> teachers = service.findAll(search);
        Object[][] rows = new Object[teachers.size()][6];
        for (int i = 0; i < teachers.size(); i++) {
            Teacher t = teachers.get(i);
            rows[i] = new Object[]{t.getId(), t.getEmployeeCode(), t.getName(), t.getSpecialization(), t.getPhone(), t.getEmail()};
        }
        return rows;
    }
    @Override protected void onAdd() { TeacherFormDialog.show(this, service, null); }
    @Override protected void onEdit(int id) { TeacherFormDialog.show(this, service, service.findById(id).orElseThrow()); }
    @Override protected void onDelete(int id) { service.delete(id); }
}
