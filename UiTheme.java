package com.schoolmanagement.gui.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class UiTheme {
    public static final Color NAVY = new Color(23, 37, 64);
    public static final Color NAVY_LIGHT = new Color(35, 54, 88);
    public static final Color ACCENT = new Color(49, 104, 190);
    public static final Color BACKGROUND = new Color(244, 247, 251);
    public static final Color TEXT = new Color(35, 45, 60);
    public static final Color MUTED = new Color(112, 124, 140);
    public static final Color BORDER = new Color(225, 231, 239);

    private UiTheme() { }

    public static void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        button.setBackground(primary ? ACCENT : Color.WHITE);
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setOpaque(true);
        button.setBorderPainted(!primary);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(222, 235, 252));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(238, 242, 248));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);
    }

    public static JLabel heading(String value) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        label.setForeground(TEXT);
        return label;
    }
}
