package com.schoolmanagement.gui.dialogs;

import com.schoolmanagement.gui.components.ComboItem;
import com.schoolmanagement.model.Course;
import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.service.CourseService;
import com.schoolmanagement.service.TeacherService;

import javax.swing.*;
import java.awt.*;

public final class CourseFormDialog {
    private CourseFormDialog() { }

    public static void show(Component parent, CourseService service, TeacherService teacherService, Course existing) {
        JTextField code = FormUtils.field(existing == null ? "" : existing.getCode());
        JTextField name = FormUtils.field(existing == null ? "" : existing.getName());
        JTextField description = FormUtils.field(existing == null ? "" : existing.getDescription());
        JComboBox<ComboItem> teacher = new JComboBox<>();
        teacher.addItem(new ComboItem(0, "No teacher assigned"));
        for (Teacher item : teacherService.findAll("")) teacher.addItem(new ComboItem(item.getId(), item.getName() + " (" + item.getEmployeeCode() + ")"));
        if (existing != null && existing.getTeacherId() != null) select(teacher, existing.getTeacherId());

        JPanel panel = FormUtils.panel();
        FormUtils.add(panel, "Course code *", code);
        FormUtils.add(panel, "Course name *", name);
        FormUtils.add(panel, "Description", description);
        FormUtils.add(panel, "Assigned teacher", teacher);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(parent, panel,
                    existing == null ? "Add Course" : "Edit Course",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            try {
                ComboItem selected = (ComboItem) teacher.getSelectedItem();
                Teacher assigned = selected == null || selected.getId() == 0
                        ? null : teacherService.findById(selected.getId()).orElseThrow();
                Course course = new Course(existing == null ? 0 : existing.getId(), code.getText(), name.getText(), description.getText(), assigned);
                service.save(course);
                JOptionPane.showMessageDialog(parent, "Course record saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            } catch (RuntimeException exception) {
                FormUtils.error(parent, exception);
            }
        }
    }

    private static void select(JComboBox<ComboItem> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) { combo.setSelectedIndex(i); return; }
        }
    }
}
