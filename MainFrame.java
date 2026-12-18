package com.schoolmanagement.gui;

import com.schoolmanagement.dao.*;
import com.schoolmanagement.database.Database;
import com.schoolmanagement.gui.components.CrudPanel;
import com.schoolmanagement.gui.components.UiTheme;
import com.schoolmanagement.gui.panels.*;
import com.schoolmanagement.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private DashboardPanel dashboardPanel;
    private String activeScreen = "dashboard";

    public MainFrame() {
        super("School Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setSize(1280, 790);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        StudentDAO studentDAO = new StudentDAO();
        TeacherDAO teacherDAO = new TeacherDAO();
        CourseDAO courseDAO = new CourseDAO();
        AttendanceDAO attendanceDAO = new AttendanceDAO();
        MarksDAO marksDAO = new MarksDAO();
        EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

        StudentService studentService = new StudentService(studentDAO);
        TeacherService teacherService = new TeacherService(teacherDAO);
        CourseService courseService = new CourseService(courseDAO);
        AttendanceService attendanceService = new AttendanceService(attendanceDAO, enrollmentDAO);
        MarksService marksService = new MarksService(marksDAO, enrollmentDAO);
        DashboardService dashboardService = new DashboardService(new DashboardDAO());
        PeopleService peopleService = new PeopleService(studentDAO, teacherDAO);

        dashboardPanel = new DashboardPanel(dashboardService, peopleService, this::showScreen);
        content.add(dashboardPanel, "dashboard");
        content.add(new StudentsPanel(studentService), "students");
        content.add(new TeachersPanel(teacherService), "teachers");
        content.add(new CoursesPanel(courseService, teacherService), "courses");
        content.add(new AttendancePanel(attendanceService, studentService, courseService), "attendance");
        content.add(new MarksPanel(marksService, studentService, courseService), "marks");

        add(createSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
        showScreen("dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UiTheme.NAVY);
        sidebar.setPreferredSize(new Dimension(228, 0));
        sidebar.setBorder(new EmptyBorder(22, 14, 18, 14));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel mark = new JLabel("SMS");
        mark.setFont(new Font("SansSerif", Font.BOLD, 25));
        mark.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("SCHOOL ADMINISTRATION");
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 9));
        subtitle.setForeground(new Color(178, 194, 219));
        brand.add(mark);
        brand.add(Box.createVerticalStrut(4));
        brand.add(subtitle);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(32, 0, 0, 0));
        addNavButton(menu, "Dashboard", "dashboard");
        addNavButton(menu, "Students", "students");
        addNavButton(menu, "Teachers", "teachers");
        addNavButton(menu, "Courses", "courses");
        addNavButton(menu, "Attendance", "attendance");
        addNavButton(menu, "Marks & Results", "marks");
        sidebar.add(menu, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        JLabel version = new JLabel("JAVA 17  •  SQLITE");
        version.setForeground(new Color(153, 171, 199));
        version.setFont(new Font("SansSerif", Font.BOLD, 10));
        footer.add(version);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel menu, String label, String key) {
        JButton button = new JButton(label);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setForeground(new Color(222, 230, 241));
        button.setBackground(UiTheme.NAVY);
        button.setBorder(new EmptyBorder(10, 14, 10, 10));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> showScreen(key));
        navigationButtons.put(key, button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(5));
    }

    private JPanel createStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBackground(Color.WHITE);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER), new EmptyBorder(7, 14, 7, 14)));
        JLabel left = new JLabel("School Management System  |  Local desktop application");
        left.setFont(new Font("SansSerif", Font.PLAIN, 11));
        left.setForeground(UiTheme.MUTED);
        JLabel right = new JLabel("Database: " + Database.getDatabaseLocation());
        right.setFont(new Font("SansSerif", Font.PLAIN, 10));
        right.setForeground(UiTheme.MUTED);
        status.add(left, BorderLayout.WEST);
        status.add(right, BorderLayout.EAST);
        return status;
    }

    private void showScreen(String key) {
        activeScreen = key;
        cardLayout.show(content, key);
        navigationButtons.forEach((screen, button) -> {
            boolean selected = screen.equals(key);
            button.setBackground(selected ? UiTheme.NAVY_LIGHT : UiTheme.NAVY);
            button.setForeground(selected ? Color.WHITE : new Color(222, 230, 241));
            button.setFont(new Font("SansSerif", selected ? Font.BOLD : Font.PLAIN, 14));
        });
        Component active = findCard(key);
        if (active instanceof CrudPanel crudPanel) crudPanel.reload();
        if (active instanceof DashboardPanel panel) panel.refreshData();
    }

    private Component findCard(String key) {
        for (Component component : content.getComponents()) {
            if (component.getName() != null && component.getName().equals(key)) return component;
        }
        // Components are added in the same order as the screen keys.
        String[] keys = {"dashboard", "students", "teachers", "courses", "attendance", "marks"};
        for (int i = 0; i < keys.length; i++) if (keys[i].equals(key)) return content.getComponent(i);
        return null;
    }
}
