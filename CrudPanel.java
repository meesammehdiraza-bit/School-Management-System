package com.schoolmanagement.gui.components;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Shared table, search and CRUD toolbar used by the management screens. */
public abstract class CrudPanel extends JPanel {
    protected final JTable table;
    protected final DefaultTableModel tableModel;
    protected final JTextField searchField;
    private final String screenTitle;

    protected CrudPanel(String screenTitle, String[] columns) {
        this.screenTitle = screenTitle;
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setOpaque(false);
        JLabel heading = UiTheme.heading(screenTitle);
        JLabel subtitle = new JLabel("Manage and maintain school " + screenTitle.toLowerCase() + " records.");
        subtitle.setForeground(UiTheme.MUTED);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(heading);
        titles.add(Box.createVerticalStrut(5));
        titles.add(subtitle);

        searchField = new JTextField(22);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setToolTipText("Search by name, code, or other visible details");
        searchField.setPreferredSize(new Dimension(250, 38));
        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchWrap.setOpaque(false);
        searchWrap.add(searchField);
        header.add(titles, BorderLayout.WEST);
        header.add(searchWrap, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        JButton addButton = new JButton("+ Add New");
        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");
        UiTheme.styleButton(addButton, true);
        UiTheme.styleButton(editButton, false);
        UiTheme.styleButton(deleteButton, false);
        UiTheme.styleButton(refreshButton, false);
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        toolbar.add(refreshButton);
        addExtraToolbarButtons(toolbar);
        body.add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true);
        UiTheme.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);
        body.add(scrollPane, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        addButton.addActionListener(event -> runAction(this::onAdd));
        editButton.addActionListener(event -> {
            Integer id = selectedId();
            if (id == null) { showInfo("Select a record to edit."); return; }
            runAction(() -> onEdit(id));
        });
        deleteButton.addActionListener(event -> {
            Integer id = selectedId();
            if (id == null) { showInfo("Select a record to delete."); return; }
            int answer = JOptionPane.showConfirmDialog(this,
                    "Delete the selected " + screenTitle.toLowerCase().replaceAll("s$", "") + " record? This cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) runAction(() -> onDelete(id));
        });
        refreshButton.addActionListener(event -> refreshTable());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
    }

    protected void addExtraToolbarButtons(JPanel toolbar) { }
    protected abstract Object[][] loadRows(String search);
    protected abstract void onAdd();
    protected abstract void onEdit(int id);
    protected abstract void onDelete(int id);

    public void reload() { refreshTable(); }

    protected void refreshTable() {
        try {
            tableModel.setRowCount(0);
            Object[][] rows = loadRows(searchField.getText());
            for (Object[] row : rows) tableModel.addRow(row);
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private Integer selectedId() {
        int selected = table.getSelectedRow();
        if (selected < 0) return null;
        int modelRow = table.convertRowIndexToModel(selected);
        return Integer.parseInt(String.valueOf(tableModel.getValueAt(modelRow, 0)));
    }

    private void runAction(Runnable action) {
        try {
            action.run();
            refreshTable();
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    protected void showError(Throwable exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) message = exception.getClass().getSimpleName();
        JOptionPane.showMessageDialog(this, message, "Operation Failed", JOptionPane.ERROR_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}
