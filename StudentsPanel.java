package com.schoolmanagement.gui.panels;

import com.schoolmanagement.gui.components.CrudPanel;
import com.schoolmanagement.gui.dialogs.StudentFormDialog;
import com.schoolmanagement.model.Student;
import com.schoolmanagement.service.StudentService;

import java.util.List;

public class StudentsPanel extends CrudPanel {
    private final StudentService service;

    public StudentsPanel(StudentService service) {
        super("Students", new String[]{"ID", "Roll Number", "Student Name", "Class", "Phone", "Email"});
        this.service = service;
        refreshTable();
    }

    @Override protected Object[][] loadRows(String search) {
        List<Student> students = service.findAll(search);
        Object[][] rows = new Object[students.size()][6];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            rows[i] = new Object[]{s.getId(), s.getRollNumber(), s.getName(), s.getClassName(), s.getPhone(), s.getEmail()};
        }
        return rows;
    }
    @Override protected void onAdd() { StudentFormDialog.show(this, service, null); }
    @Override protected void onEdit(int id) { StudentFormDialog.show(this, service, service.findById(id).orElseThrow()); }
    @Override protected void onDelete(int id) { service.delete(id); }
}
