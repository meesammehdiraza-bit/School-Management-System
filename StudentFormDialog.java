package com.schoolmanagement.gui.dialogs;

import com.schoolmanagement.model.Student;
import com.schoolmanagement.service.StudentService;

import javax.swing.*;
import java.awt.*;

public final class StudentFormDialog {
    private StudentFormDialog() { }

    public static void show(Component parent, StudentService service, Student existing) {
        JTextField roll = FormUtils.field(existing == null ? "" : existing.getRollNumber());
        JTextField name = FormUtils.field(existing == null ? "" : existing.getName());
        JTextField className = FormUtils.field(existing == null ? "" : existing.getClassName());
        JTextField phone = FormUtils.field(existing == null ? "" : existing.getPhone());
        JTextField email = FormUtils.field(existing == null ? "" : existing.getEmail());
        JTextField address = FormUtils.field(existing == null ? "" : existing.getAddress());
        JPanel panel = FormUtils.panel();
        FormUtils.add(panel, "Roll number *", roll);
        FormUtils.add(panel, "Full name *", name);
        FormUtils.add(panel, "Class / Grade *", className);
        FormUtils.add(panel, "Phone", phone);
        FormUtils.add(panel, "Email", email);
        FormUtils.add(panel, "Address", address);

        while (true) {
            int answer = JOptionPane.showConfirmDialog(parent, panel,
                    existing == null ? "Add Student" : "Edit Student",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            try {
                Student student = new Student(existing == null ? 0 : existing.getId(), roll.getText(), name.getText(),
                        phone.getText(), email.getText(), className.getText(), address.getText());
                service.save(student);
                JOptionPane.showMessageDialog(parent, "Student record saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            } catch (RuntimeException exception) {
                FormUtils.error(parent, exception);
            }
        }
    }
}
