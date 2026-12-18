package com.schoolmanagement.gui.dialogs;

import com.schoolmanagement.gui.components.ComboItem;
import com.schoolmanagement.model.AttendanceRecord;
import com.schoolmanagement.model.Course;
import com.schoolmanagement.model.Student;
import com.schoolmanagement.service.AttendanceService;
import com.schoolmanagement.service.CourseService;
import com.schoolmanagement.service.StudentService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public final class AttendanceFormDialog {
    private AttendanceFormDialog() { }

    public static void show(Component parent, AttendanceService service, StudentService studentService,
                            CourseService courseService, AttendanceRecord existing) {
        JComboBox<ComboItem> students = new JComboBox<>();
        JComboBox<ComboItem> courses = new JComboBox<>();
        for (Student student : studentService.findAll("")) students.addItem(new ComboItem(student.getId(), student.getName() + " (" + student.getRollNumber() + ")"));
        for (Course course : courseService.findAll("")) courses.addItem(new ComboItem(course.getId(), course.getName() + " (" + course.getCode() + ")"));
        if (students.getItemCount() == 0 || courses.getItemCount() == 0) {
            JOptionPane.showMessageDialog(parent, "Add at least one student and one course before recording attendance.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField date = FormUtils.field(existing == null ? LocalDate.now().toString() : existing.getDate());
        JComboBox<String> status = new JComboBox<>(new String[]{"Present", "Absent"});
        if (existing != null) {
            select(students, existing.getStudentId());
            select(courses, existing.getCourseId());
            status.setSelectedItem(existing.getStatus());
        }

        JPanel panel = FormUtils.panel();
        FormUtils.add(panel, "Student *", students);
        FormUtils.add(panel, "Course *", courses);
        FormUtils.add(panel, "Date (YYYY-MM-DD) *", date);
        FormUtils.add(panel, "Attendance status *", status);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(parent, panel,
                    existing == null ? "Mark Attendance" : "Edit Attendance",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            try {
                ComboItem student = (ComboItem) students.getSelectedItem();
                ComboItem course = (ComboItem) courses.getSelectedItem();
                AttendanceRecord record = new AttendanceRecord(existing == null ? 0 : existing.getId(),
                        student.getId(), student.toString(), course.getId(), course.toString(), date.getText(), (String) status.getSelectedItem());
                service.save(record);
                JOptionPane.showMessageDialog(parent, "Attendance saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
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
