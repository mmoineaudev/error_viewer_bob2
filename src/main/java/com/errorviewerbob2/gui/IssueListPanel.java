package com.errorviewerbob2.gui;

import com.errorviewerbob2.model.Issue;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Panel for displaying and selecting issues from a list.
 * Uses a table to show ID, label, folder name with selection support.
 */
public class IssueListPanel
    extends JPanel
    implements ActionListener, KeyListener
{

    /** Reference to the main frame for callbacks */
    private final ErrorViewerFrame parentFrame;

    /** Table model for displaying issue data */
    private DefaultTableModel tableModel;

    /** Table displaying issues */
    private JTable issueTable;

    /** Combo box for filtering by ID prefix */
    private JTextField filterField;

    /** Label showing filtered count */
    private JLabel statusLabel;

    /** All current issues (for filtering) */
    private List<Issue> allIssues;

    /** Default column names for the table */
    private static final String[] COLUMN_NAMES = {
        "#",
        "ID",
        "Label",
        "Folder Name",
    };

    /** Column widths for the table */
    private static final int[] COLUMN_WIDTHS = { 50, 80, 150, 200 };

    /**
     * Creates a new IssueListPanel with the given parent frame.
     * @param parentFrame The main ErrorViewerFrame instance
     */
    public IssueListPanel(ErrorViewerFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        initializeUI();
    }

    /**
     * Initializes the UI components.
     */
    private void initializeUI() {
        // Top panel with filter and status
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));

        JLabel filterLabel = new JLabel("Filter by ID:");
        filterField = new JTextField(15);
        filterField.addKeyListener(this);
        topPanel.add(filterLabel);
        topPanel.add(filterField);

        statusLabel = new JLabel("Loaded 0 issues");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        topPanel.add(statusLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Table with scroll pane
        issueTable = new JTable();
        issueTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        issueTable.setRowHeight(22);

        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table is read-only
            }
        };

        issueTable.setModel(tableModel);

        // Set column widths
        for (
            int i = 0;
            i < COLUMN_WIDTHS.length && i < COLUMN_NAMES.length;
            i++
        ) {
            issueTable
                .getColumnModel()
                .getColumn(i)
                .setMaxWidth(COLUMN_WIDTHS[i]);
            if (i == 1) {
                issueTable.getColumnModel().getColumn(i).setMinWidth(60);
            }
        }

        // Selection listener
        issueTable
            .getSelectionModel()
            .addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    onIssueSelected();
                }
            });

        JScrollPane scrollPane = new JScrollPane(issueTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Sets the list of issues to display.
     * @param issues List of Issue objects to show (null for empty)
     */
    public void setIssues(List<Issue> issues) {
        this.allIssues = issues;
        refreshTable();
    }

    /**
     * Refreshes the table with current issue data, applying filter.
     */
    private void refreshTable() {
        tableModel.setRowCount(0);

        if (allIssues == null || allIssues.isEmpty()) {
            statusLabel.setText("Loaded 0 issues");
            return;
        }

        String filterText = filterField.getText().trim().toLowerCase();
        int displayedCount = 0;

        for (int i = 0; i < allIssues.size(); i++) {
            Issue issue = allIssues.get(i);

            // Apply filter if present
            if (!filterText.isEmpty()) {
                String idLower = issue.getId().toLowerCase();
                String labelLower = issue.getLabel().toLowerCase();
                if (
                    !idLower.contains(filterText) &&
                    !labelLower.contains(filterText)
                ) {
                    continue;
                }
            }

            // Add row to table
            Object[] row = new Object[] {
                i + 1,
                issue.getId(),
                issue.getLabel(),
                issue.getFolderName(),
            };
            tableModel.addRow(row);
            displayedCount++;
        }

        statusLabel.setText(
            "Loaded " +
                allIssues.size() +
                " issues (" +
                displayedCount +
                " shown)"
        );
    }

    /**
     * Called when an issue is selected in the table.
     */
    private void onIssueSelected() {
        int selectedIndex = issueTable.getSelectedRow();
        if (selectedIndex >= 0 && allIssues != null && !allIssues.isEmpty()) {
            // Map back to original issue list considering filter
            String filterText = filterField.getText().trim().toLowerCase();
            int actualIndex = 0;

            for (int i = 0; i < allIssues.size(); i++) {
                Issue issue = allIssues.get(i);
                boolean matchesFilter =
                    filterText.isEmpty() ||
                    issue.getId().toLowerCase().contains(filterText) ||
                    issue.getLabel().toLowerCase().contains(filterText);

                if (matchesFilter && actualIndex == selectedIndex) {
                    parentFrame.setCurrentIssue(issue);
                    return;
                }

                if (matchesFilter) {
                    actualIndex++;
                }
            }
        } else {
            parentFrame.setCurrentIssue(null);
        }
    }

    /**
     * Selects the first item in the list.
     */
    public void selectFirstItem() {
        if (allIssues != null && !allIssues.isEmpty()) {
            issueTable.setRowSelectionInterval(0, 0);
            onIssueSelected();
        }
    }

    /**
     * Gets the currently selected index in the table.
     * @return Optional containing index, or empty if nothing selected
     */
    public java.util.OptionalInt getSelectedIndex() {
        int selectedIndex = issueTable.getSelectedRow();
        return selectedIndex >= 0
            ? java.util.OptionalInt.of(selectedIndex)
            : java.util.OptionalInt.empty();
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        if (
            e.getKeyCode() == KeyEvent.VK_ENTER ||
            e.getKeyCode() == KeyEvent.VK_DOWN
        ) {
            onIssueSelected();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // Handle filter updates when user types
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            filterField.setText("");
            refreshTable();
        }
    }

    /**
     * Called when an issue is selected from the list.
     */
    public void clearSelection() {
        issueTable.clearSelection();
    }

    // ActionListener implementation for filter text changes
    @Override
    public void actionPerformed(ActionEvent e) {
        refreshTable();
    }
}
