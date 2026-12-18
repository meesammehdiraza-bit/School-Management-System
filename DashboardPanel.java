package com.schoolmanagement.gui.panels;

import com.schoolmanagement.gui.components.UiTheme;
import com.schoolmanagement.service.DashboardService;
import com.schoolmanagement.service.PeopleService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel {
    private final DashboardService dashboardService;
    private final PeopleService peopleService;
    private final JLabel studentsValue = new JLabel("0");
    private final JLabel teachersValue = new JLabel("0");
    private final JLabel coursesValue = new JLabel("0");
    private final DefaultListModel<String> peopleModel = new DefaultListModel<>();

    public DashboardPanel(DashboardService dashboardService, PeopleService peopleService, Consumer<String> navigate) {
        this.dashboardService = dashboardService;
        this.peopleService = peopleService;
        setLayout(new BorderLayout(0, 22));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(24, 26, 24, 26));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(UiTheme.heading("Dashboard"));
        JLabel subtitle = new JLabel("A quick overview of your school administration.");
        subtitle.setForeground(UiTheme.MUTED);
        titleBlock.add(Box.createVerticalStrut(5));
        titleBlock.add(subtitle);
        JButton refresh = new JButton("Refresh Overview");
        UiTheme.styleButton(refresh, false);
        refresh.addActionListener(event -> refreshData());
        heading.add(titleBlock, BorderLayout.WEST);
        heading.add(refresh, BorderLayout.EAST);
        add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.add(statCard("TOTAL STUDENTS", studentsValue, new Color(232, 241, 255)));
        stats.add(statCard("TOTAL TEACHERS", teachersValue, new Color(234, 247, 241)));
        stats.add(statCard("TOTAL COURSES", coursesValue, new Color(250, 243, 229)));
        center.add(stats, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setOpaque(false);
        lower.add(quickLinks(navigate));
        lower.add(peopleOverview());
        center.add(lower, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        refreshData();
    }

    private JPanel statCard(String title, JLabel value, Color tint) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER), new EmptyBorder(18, 20, 18, 20)));
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(UiTheme.MUTED);
        value.setFont(new Font("SansSerif", Font.BOLD, 34));
        value.setForeground(UiTheme.TEXT);
        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setBackground(tint);
        iconBox.setPreferredSize(new Dimension(46, 46));
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("SansSerif", Font.BOLD, 17));
        dot.setForeground(UiTheme.ACCENT);
        iconBox.add(dot);
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(iconBox, BorderLayout.EAST);
        return card;
    }

    private JPanel quickLinks(Consumer<String> navigate) {
        JPanel panel = sectionPanel("Quick Navigation");
        JPanel links = new JPanel(new GridLayout(0, 2, 10, 10));
        links.setOpaque(false);
        addNavigationButton(links, "Students", "students", navigate);
        addNavigationButton(links, "Teachers", "teachers", navigate);
        addNavigationButton(links, "Courses", "courses", navigate);
        addNavigationButton(links, "Attendance", "attendance", navigate);
        addNavigationButton(links, "Marks & Results", "marks", navigate);
        panel.add(links, BorderLayout.CENTER);
        return panel;
    }

    private void addNavigationButton(JPanel parent, String label, String key, Consumer<String> navigate) {
        JButton button = new JButton(label + "  →");
        UiTheme.styleButton(button, false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.addActionListener(event -> navigate.accept(key));
        parent.add(button);
    }

    private JPanel peopleOverview() {
        JPanel panel = sectionPanel("People Directory • OOP Demo");
        JLabel note = new JLabel("Student and Teacher profiles shown through a shared Person reference.");
        note.setForeground(UiTheme.MUTED);
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JList<String> list = new JList<>(peopleModel);
        list.setFont(new Font("SansSerif", Font.PLAIN, 12));
        list.setFixedCellHeight(27);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        JPanel inner = new JPanel(new BorderLayout(0, 8));
        inner.setOpaque(false);
        inner.add(note, BorderLayout.NORTH);
        inner.add(scroll, BorderLayout.CENTER);
        panel.add(inner, BorderLayout.CENTER);
        return panel;
    }

    private JPanel sectionPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER), new EmptyBorder(17, 18, 17, 18)));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 15));
        heading.setForeground(UiTheme.TEXT);
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    public void refreshData() {
        try {
            studentsValue.setText(String.valueOf(dashboardService.getStudentCount()));
            teachersValue.setText(String.valueOf(dashboardService.getTeacherCount()));
            coursesValue.setText(String.valueOf(dashboardService.getCourseCount()));
            peopleModel.clear();
            List<String> summaries = peopleService.getPeopleSummaries();
            for (String summary : summaries) peopleModel.addElement(summary);
            if (summaries.isEmpty()) peopleModel.addElement("No students or teachers have been added yet.");
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Dashboard Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
