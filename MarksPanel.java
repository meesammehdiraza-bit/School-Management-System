package com.schoolmanagement.gui.panels;

import com.schoolmanagement.gui.components.CrudPanel;
import com.schoolmanagement.gui.components.UiTheme;
import com.schoolmanagement.gui.dialogs.MarksFormDialog;
import com.schoolmanagement.model.MarksRecord;
import com.schoolmanagement.model.StudentResult;
import com.schoolmanagement.service.CourseService;
import com.schoolmanagement.service.MarksService;
import com.schoolmanagement.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MarksPanel extends CrudPanel {
    private final MarksService service;
    private final StudentService studentService;
    private final CourseService courseService;

    public MarksPanel(MarksService service, StudentService studentService, CourseService courseService) {
        super("Marks", new String[]{"ID", "Student", "Course", "Exam", "Obtained", "Total", "Percentage"});
        this.service = service;
        this.studentService = studentService;
        this.courseService = courseService;
        refreshTable();
    }

    @Override protected void addExtraToolbarButtons(JPanel toolbar) {
        JButton summary = new JButton("Result Summary");
        UiTheme.styleButton(summary, false);
        summary.addActionListener(event -> showSummary());
        toolbar.add(summary);
    }

    @Override protected Object[][] loadRows(String search) {
        List<MarksRecord> records = service.findAll(search);
        Object[][] rows = new Object[records.size()][7];
        for (int i = 0; i < records.size(); i++) {
            MarksRecord r = records.get(i);
            rows[i] = new Object[]{r.getId(), r.getStudentName(), r.getCourseName(), r.getExamName(),
                    format(r.getObtainedMarks()), format(r.getTotalMarks()), String.format("%.2f%%", r.getPercentage())};
        }
        return rows;
    }
    @Override protected void onAdd() { MarksFormDialog.show(this, service, studentService, courseService, null); }
    @Override protected void onEdit(int id) { MarksFormDialog.show(this, service, studentService, courseService, service.findById(id).orElseThrow()); }
    @Override protected void onDelete(int id) { service.delete(id); }

    private void showSummary() {
        try {
            List<StudentResult> results = service.getResultSummary();
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No marks have been entered yet.", "Result Summary", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String[] columns = {"Student", "Course", "Total Obtained", "Total Marks", "Percentage"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override public boolean isCellEditable(int row, int column) { return false; }
            };
            for (StudentResult result : results) {
                model.addRow(new Object[]{result.getStudentName(), result.getCourseName(), format(result.getObtainedTotal()),
                        format(result.getPossibleTotal()), String.format("%.2f%%", result.getPercentage())});
            }
            JTable resultTable = new JTable(model);
            resultTable.setAutoCreateRowSorter(true);
            UiTheme.styleTable(resultTable);
            JScrollPane scroll = new JScrollPane(resultTable);
            scroll.setPreferredSize(new Dimension(700, 320));
            JOptionPane.showMessageDialog(this, scroll, "Student Result Summary", JOptionPane.PLAIN_MESSAGE);
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.format("%.2f", value);
    }
}
