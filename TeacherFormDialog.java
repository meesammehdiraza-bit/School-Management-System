package com.schoolmanagement.gui.dialogs;

import com.schoolmanagement.model.Teacher;
import com.schoolmanagement.service.TeacherService;

import javax.swing.*;
import java.awt.*;

public final class TeacherFormDialog {
    private TeacherFormDialog() { }

    public static void show(Component parent, TeacherService service, Teacher existing) {
        JTextField code = FormUtils.field(existing == null ? "" : existing.getEmployeeCode());
        JTextField name = FormUtils.field(existing == null ? "" : existing.getName());
        JTextField specialization = FormUtils.field(existing == null ? "" : existing.getSpecialization());
        JTextField phone = FormUtils.field(existing == null ? "" : existing.getPhone());
        JTextField email = FormUtils.field(existing == null ? "" : existing.getEmail());
        JPanel panel = FormUtils.panel();
        FormUtils.add(panel, "Employee code *", code);
        FormUtils.add(panel, "Full name *", name);
        FormUtils.add(panel, "Specialization *", specialization);
        FormUtils.add(panel, "Phone", phone);
        FormUtils.add(panel, "Email", email);

        while (true) {
            int answer = JOptionPane.showConfirmDialog(parent, panel,
                    existing == null ? "Add Teacher" : "Edit Teacher",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            try {
                Teacher teacher = new Teacher(existing == null ? 0 : existing.getId(), code.getText(), name.getText(),
                        phone.getText(), email.getText(), specialization.getText());
                service.save(teacher);
                JOptionPane.showMessageDialog(parent, "Teacher record saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            } catch (RuntimeException exception) {
                FormUtils.error(parent, exception);
            }
        }
    }
}
