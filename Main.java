package com.schoolmanagement;

import com.schoolmanagement.database.Database;
import com.schoolmanagement.gui.MainFrame;

import javax.swing.*;
import java.awt.*;

public class Main {
    private Main() { }

    public static void main(String[] args) {
        try {
            Database.initialize();
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Swing's cross-platform look and feel is a safe fallback.
            }
            if (GraphicsEnvironment.isHeadless()) {
                System.err.println("A graphical desktop is required to run the School Management System.");
                return;
            }
            SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "The application could not start.\n" + exception.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
