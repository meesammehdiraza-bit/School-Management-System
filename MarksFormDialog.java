package com.schoolmanagement.gui.dialogs;

import com.schoolmanagement.gui.components.ComboItem;
import com.schoolmanagement.model.Course;
import com.schoolmanagement.model.MarksRecord;
import com.schoolmanagement.model.Student;
import com.schoolmanagement.service.CourseService;
import com.schoolmanagement.service.MarksService;
import com.schoolmanagement.service.StudentService;

import javax.swing.*;
import java.awt.*;

public final class MarksFormDialog {
    private MarksFormDialog() { }

    public static void show(Component parent, MarksService service, StudentService studentService,
                            CourseService courseService, MarksRecord existing) {
        JComboBox<ComboItem> students = new JComboBox<>();
        JComboBox<ComboItem> courses = new JComboBox<>();
        for (Student student : studentService.findAll("")) students.addItem(new ComboItem(student.getId(), student.getName() + " (" + student.getRollNumber() + ")"));
        for (Course course : courseService.findAll("")) courses.addItem(new ComboItem(course.getId(), course.getName() + " (" + course.getCode() + ")"));
        if (students.getItemCount() == 0 || courses.getItemCount() == 0) {
            JOptionPane.showMessageDialog(parent, "Add at least one student and one course before entering marks.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField exam = FormUtils.field(existing == null ? "" : existing.getExamName());
        JTextField obtained = FormUtils.field(existing == null ? "" : String.valueOf(existing.getObtainedMarks()));
        JTextField total = FormUtils.field(existing == null ? "100" : String.valueOf(existing.getTotalMarks()));
        if (existing != null) {
            select(students, existing.getStudentId());
            select(courses, existing.getCourseId());
        }
        JPanel panel = FormUtils.panel();
        FormUtils.add(panel, "Student *", students);
        FormUtils.add(panel, "Course *", courses);
        FormUtils.add(panel, "Exam name *", exam);
        FormUtils.add(panel, "Obtained marks *", obtained);
        FormUtils.add(panel, "Total marks *", total);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(parent, panel,
                    existing == null ? "Add Student Marks" : "Edit Student Marks",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) return;
            try {
                ComboItem student = (ComboItem) students.getSelectedItem();
                ComboItem course = (ComboItem) courses.getSelectedItem();
                MarksRecord record = new MarksRecord(existing == null ? 0 : existing.getId(), student.getId(),
                        student.toString(), course.getId(), course.toString(), exam.getText(),
                        Double.parseDouble(obtained.getText().trim()), Double.parseDouble(total.getText().trim()));
                service.save(record);
                JOptionPane.showMessageDialog(parent, "Marks saved successfully. Percentage: " + String.format("%.2f%%", record.getPercentage()),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                return;
            } catch (NumberFormatException exception) {
                FormUtils.error(parent, new IllegalArgumentException("Obtained and total marks must be valid numbers."));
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
