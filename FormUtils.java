package com.schoolmanagement.gui.dialogs;

import javax.swing.*;
import java.awt.*;

final class FormUtils {
    private FormUtils() { }

    static JPanel panel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 9));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.setPreferredSize(new Dimension(430, 0));
        return panel;
    }

    static JTextField field(String value) {
        JTextField field = new JTextField(value == null ? "" : value, 22);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return field;
    }

    static void add(JPanel panel, String label, JComponent field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    static void error(Component parent, RuntimeException exception) {
        String message = exception.getMessage() == null ? "Please check the entered information." : exception.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Invalid Information", JOptionPane.ERROR_MESSAGE);
    }
}
