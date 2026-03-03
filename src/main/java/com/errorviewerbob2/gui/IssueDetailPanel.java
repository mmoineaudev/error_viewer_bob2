package com.errorviewerbob2.gui;

import com.errorviewerbob2.model.Issue;
import com.errorviewerbob2.service.IssueManager;
import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * Panel for displaying and editing details of a selected issue.
 * Shows current state, occurrences, logs list with editor support.
 */
public class IssueDetailPanel extends JPanel {

    /** Label showing issue name header */
    private JLabel nameLabel;

    /** Text area for current state content (editable) */
    private JTextArea currentStateEditor;

    /** Scroll pane for current state editor */
    private JScrollPane currentStateScrollPane;

    /** Text area for occurrences content (editable) */
    private JTextArea occurrencesEditor;

    /** Scroll pane for occurrences editor */
    private JScrollPane occurrencesScrollPane;

    /** List of log file names with selection support */
    private JList<String> logFileList;

    /** Scroll pane for log files list */
    private JScrollPane logFilesScrollPane;

    /** Text area for viewing selected log file content */
    private JTextArea logContentViewer;

    /** Scroll pane for log viewer */
    private JScrollPane logContentViewerPane;

    /** Current displayed issue (if any) */
    private Issue currentIssue;

    /** Buttons panel for actions */
    private JPanel actionButtonsPanel;

    /** Default column width for editors */
    private static final int EDITOR_WIDTH = 400;

    /**
     * Creates a new IssueDetailPanel with initialized UI components.
     */
    public IssueDetailPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BACKGROUND_COLOR);

        initializeUI();
    }

    /**
     * Initializes all UI components.
     */
    private void initializeUI() {
        // Name header with gradient background
        nameLabel = new JLabel("No issue selected");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setForeground(Theme.PRIMARY_COLOR);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Theme.PANEL_BACKGROUND);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        headerPanel.add(nameLabel);

        add(headerPanel, BorderLayout.NORTH);

        // Create main container with BorderLayout for scrollable content
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(Theme.BACKGROUND_COLOR);

        // Scrollable content panel with sections (Current State + Occurrences)
        JPanel scrollableContent = new JPanel(new GridLayout(2, 1, 0, 18));
        scrollableContent.setBackground(Theme.BACKGROUND_COLOR);

        // Current State Section
        JPanel currentStateSection = createCurrentStateSection();
        scrollableContent.add(currentStateSection);

        // Occurrences Section
        JPanel occurrencesSection = createOccurrencesSection();
        scrollableContent.add(occurrencesSection);

        JScrollPane contentScrollPane = new JScrollPane(scrollableContent);
        contentScrollPane.setBorder(null);
        mainContainer.add(contentScrollPane, BorderLayout.CENTER);

        add(mainContainer, BorderLayout.CENTER);

        // Logs Section - OUTSIDE scroll area (fixed height)
        JPanel logsSection = createLogsSection();

        // Action buttons panel - BELOW everything, always visible
        actionButtonsPanel = createActionButtons();

        // Create a south container to hold both logs and action buttons
        JPanel southContainer = new JPanel(new BorderLayout(0, 12));
        southContainer.setBackground(Theme.BACKGROUND_COLOR);
        southContainer.add(logsSection, BorderLayout.NORTH);
        southContainer.add(actionButtonsPanel, BorderLayout.SOUTH);

        add(southContainer, BorderLayout.SOUTH);
    }

    /**
     * Creates the current state editor section.
     */
    private JPanel createCurrentStateSection() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Theme.BACKGROUND_COLOR);

        // Section header with gradient
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Theme.PANEL_BACKGROUND);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JLabel sectionLabel = new JLabel("Current State");
        sectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sectionLabel.setForeground(Theme.PRIMARY_COLOR);
        headerPanel.add(sectionLabel);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Editor area with rounded styling
        currentStateEditor = new JTextArea();
        currentStateEditor.setFont(new Font("Consolas", Font.PLAIN, 13));
        currentStateEditor.setLineWrap(true);
        currentStateEditor.setWrapStyleWord(true);
        currentStateEditor.setEditable(true);
        currentStateEditor.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        currentStateScrollPane = new JScrollPane(currentStateEditor);
        currentStateScrollPane.setPreferredSize(
            new Dimension(EDITOR_WIDTH, 120)
        );
        currentStateScrollPane.setBorder(null);
        currentStateScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(currentStateScrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates the occurrences editor section.
     */
    private JPanel createOccurrencesSection() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Theme.BACKGROUND_COLOR);

        // Section header with gradient
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Theme.PANEL_BACKGROUND);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JLabel sectionLabel = new JLabel("Occurrences");
        sectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sectionLabel.setForeground(Theme.PRIMARY_COLOR);
        headerPanel.add(sectionLabel);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Editor area with rounded styling
        occurrencesEditor = new JTextArea();
        occurrencesEditor.setFont(new Font("Consolas", Font.PLAIN, 13));
        occurrencesEditor.setLineWrap(true);
        occurrencesEditor.setWrapStyleWord(true);
        occurrencesEditor.setEditable(true);
        occurrencesEditor.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        occurrencesScrollPane = new JScrollPane(occurrencesEditor);
        occurrencesScrollPane.setPreferredSize(
            new Dimension(EDITOR_WIDTH, 180)
        );
        occurrencesScrollPane.setBorder(null);
        occurrencesScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(occurrencesScrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates the logs section with file list and viewer.
     */
    private JPanel createLogsSection() {
        // Main panel using BorderLayout - log files on left, viewer on right
        JPanel mainPanel = new JPanel(new BorderLayout(15, 0));
        mainPanel.setBackground(Theme.BACKGROUND_COLOR);

        // Left side: Log files list with fixed height (no scrolling)
        JPanel leftSide = new JPanel(new BorderLayout());
        leftSide.setBackground(Theme.PANEL_BACKGROUND);
        leftSide.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JLabel sectionLabel = new JLabel("Log Files");
        sectionLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sectionLabel.setForeground(Theme.PRIMARY_COLOR);

        JPanel labelContainer = new JPanel();
        labelContainer.add(sectionLabel);
        leftSide.add(labelContainer, BorderLayout.NORTH);

        logFileList = new JList<>();
        logFileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        logFileList.setCellRenderer(new LogFileRenderer());
        logFileList.setLayoutOrientation(JList.VERTICAL_WRAP);
        logFileList.setVisibleRowCount(-1);
        logFileList.addListSelectionListener(e -> onLogFileSelected());

        logFilesScrollPane = new JScrollPane(logFileList);
        logFilesScrollPane.setPreferredSize(new Dimension(200, 250));
        leftSide.add(logFilesScrollPane, BorderLayout.CENTER);

        // Right side: Log content viewer with fixed height (no scrolling)
        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.setBackground(Theme.BACKGROUND_COLOR);

        logContentViewer = new JTextArea();
        logContentViewer.setFont(new Font("Consolas", Font.PLAIN, 13));
        logContentViewer.setEditable(false);
        logContentViewer.setLineWrap(true);
        logContentViewer.setWrapStyleWord(true);
        logContentViewer.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        logContentViewerPane = new JScrollPane(logContentViewer);
        logContentViewerPane.setPreferredSize(
            new Dimension(EDITOR_WIDTH - 250, 250)
        );
        rightSide.add(logContentViewerPane, BorderLayout.CENTER);

        mainPanel.add(leftSide, BorderLayout.WEST);
        mainPanel.add(rightSide, BorderLayout.CENTER);

        return mainPanel;
    }

    /**
     * Creates action buttons for the detail panel (outside scroll area).
     */
    private JPanel createActionButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));

        JButton saveStateBtn = Theme.createSecondaryButton(
            "Save Current State"
        );
        saveStateBtn.addActionListener(e -> saveCurrentState());
        panel.add(saveStateBtn);

        JButton saveOccurrencesBtn = Theme.createSecondaryButton(
            "Save Occurrences & Deduplicate"
        );
        saveOccurrencesBtn.addActionListener(e ->
            saveAndDeduplicateOccurrences()
        );
        panel.add(saveOccurrencesBtn);

        JButton viewLogBtn = Theme.createSecondaryButton("View Log File");
        viewLogBtn.addActionListener(e -> onViewLogFileSelected());
        panel.add(viewLogBtn);

        return panel;
    }

    /**
     * Sets the issue to display.
     * @param issue The Issue to show (null to clear)
     */
    public void setIssue(Issue issue) {
        this.currentIssue = issue;

        if (issue == null) {
            clear();
            return;
        }

        // Update name label with gradient effect
        nameLabel.setText("Issue: " + issue.getFolderName());

        // Load current state
        List<String> currentState = IssueManager.readCurrentState(issue);
        currentStateEditor.setText(String.join("\n", currentState));

        // Load occurrences
        List<String> occurrences = IssueManager.readOccurrences(issue);
        occurrencesEditor.setText(String.join("\n", occurrences));

        // Load log files list
        List<String> logs = IssueManager.listLogs(issue);
        logFileList.setListData(logs.stream().toArray(String[]::new));

        // Clear log viewer
        logContentViewer.setText("");
    }

    /**
     * Clears all content from the panel.
     */
    public void clear() {
        currentIssue = null;
        nameLabel.setText("No issue selected");
        currentStateEditor.setText("");
        occurrencesEditor.setText("");
        logFileList.setListData(new String[0]);
        logContentViewer.setText("");
    }

    /**
     * Saves the current state content to file.
     */
    private void saveCurrentState() {
        if (currentIssue == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an issue first.",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String content = currentStateEditor.getText();
        List<String> lines = java.util.Arrays.asList(content.split("\n"));

        if (IssueManager.writeCurrentState(currentIssue, lines)) {
            JOptionPane.showMessageDialog(
                this,
                "<html><div style='font-family: Segoe UI; font-size: 12px;'>Current state saved successfully!</div></html>",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            showError("Failed to save current state.");
        }
    }

    /**
     * Saves occurrences and deduplicates them.
     */
    private void saveAndDeduplicateOccurrences() {
        if (currentIssue == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an issue first.",
                "Warning",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String content = occurrencesEditor.getText();
        List<String> lines = java.util.Arrays.asList(content.split("\n"));

        // Deduplicate
        int removed =
            com.errorviewerbob2.service.OccurrenceProcessor.deduplicateOccurrences(
                lines
            );

        if (IssueManager.writeOccurrences(currentIssue, lines)) {
            String message = "Occurrences saved successfully.";
            if (removed > 0) {
                message += "\nRemoved " + removed + " duplicate line(s).";
            } else {
                System.out.println("No duplicates found.");
            }
            JOptionPane.showMessageDialog(
                this,
                "<html><div style='font-family: Segoe UI; font-size: 12px;'>Success!<br>" +
                    (removed > 0
                        ? "Removed <strong style='color: #E74C3C;'>" +
                          removed +
                          "</strong> duplicate(s)."
                        : "") +
                    "</div></html>",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            showError("Failed to save occurrences.");
        }
    }

    /**
     * Called when a log file in the list is selected.
     */
    private void onLogFileSelected() {
        int selectedIndex = logFileList.getSelectedIndex();
        if (selectedIndex >= 0 && currentIssue != null) {
            String fileName = logFileList.getSelectedValue();
            if (fileName != null) {
                viewLogContent(fileName);
            }
        } else {
            logContentViewer.setText("");
        }
    }

    /**
     * Shows the currently selected log file content.
     */
    /**
     * Alias for onLogFileSelected - kept for API compatibility.
     */
    @Deprecated
    private void onViewLogFileSelected() {
        onLogFileSelected();
    }

    /**
     * Views the content of a specific log file.
     * @param fileName The name of the log file to view
     */
    private void viewLogContent(String fileName) {
        if (
            currentIssue == null ||
            !java.nio.file.Files.exists(
                currentIssue.getLogsDirectory().resolve(fileName)
            )
        ) {
            logContentViewer.setText("File not found: " + fileName);
            return;
        }

        try {
            List<String> content = java.nio.file.Files.readAllLines(
                currentIssue.getLogsDirectory().resolve(fileName),
                java.nio.charset.StandardCharsets.UTF_8
            );
            logContentViewer.setText(String.join("\n", content));
        } catch (Exception e) {
            logContentViewer.setText("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Shows an error message dialog.
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            "<html><div style='font-family: Segoe UI; font-size: 12px;'>Error: " +
                message +
                "</div></html>",
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    /** Custom renderer for log file list with icons and styling. */
    private class LogFileRenderer implements ListCellRenderer<String> {

        @Override
        public Component getListCellRendererComponent(
            JList<? extends String> list,
            String value,
            int index,
            boolean isSelected,
            boolean cellHasFocus
        ) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(
                isSelected ? Theme.PRIMARY_COLOR : Theme.PANEL_BACKGROUND
            );

            JLabel label = new JLabel(value);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            if (isSelected) {
                label.setForeground(Theme.TEXT_LIGHT);
            } else {
                label.setForeground(Theme.TEXT_PRIMARY);
            }

            // Add icon for .log files
            if (value.toLowerCase().endsWith(".log")) {
                Icon logIcon = new javax.swing.ImageIcon(
                    getClass().getResource("/icons/log_file.png")
                );
                if (logIcon != null) {
                    label.setIcon(logIcon);
                } else {
                    // Fallback icon using text
                    String iconText = value.toLowerCase().endsWith(".log")
                        ? "📄"
                        : "📁";
                    JLabel iconLabel = new JLabel(iconText);
                    iconLabel.setFont(
                        new Font("Segoe UI Emoji", Font.PLAIN, 14)
                    );
                    panel.add(iconLabel, BorderLayout.WEST);
                }
            }

            if (isSelected) {
                label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            } else {
                label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            }

            panel.add(label, BorderLayout.CENTER);

            return panel;
        }
    }
}
