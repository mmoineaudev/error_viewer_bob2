package com.errorviewerbob2.gui;

import com.errorviewerbob2.model.Issue;
import com.errorviewerbob2.model.IssueFactory;
import com.errorviewerbob2.service.IssueManager;
import com.errorviewerbob2.service.SummaryGenerator;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.*;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Main application window for the Error Viewer.
 */
public class ErrorViewerFrame extends JFrame {

    private static final String WINDOW_TITLE = "Error Viewer Bob2";
    private static final Dimension DEFAULT_SIZE = new Dimension(1200, 800);

    private IssueListPanel issueListPanel;
    private IssueDetailPanel detailPanel;
    // Removed unused field - replaced with inline panel creation
    private JComboBox<String> logModeComboBox;
    private JLabel statusBarLabel;
    private com.errorviewerbob2.model.Issue currentIssue;
    private List<com.errorviewerbob2.model.Issue> allIssues;

    public ErrorViewerFrame() {
        super(WINDOW_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(DEFAULT_SIZE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 600));

        initializeUI();
        refreshIssueList();
    }

    private void initializeUI() {
        // Set application theme
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        JMenuBar menuBar = createMenuBar();
        setJMenuBar(menuBar);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Theme.BACKGROUND_COLOR);

        issueListPanel = new IssueListPanel(this);
        detailPanel = new IssueDetailPanel();

        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setPreferredSize(new Dimension(400, 0));
        leftPanel.add(createControlPanel(), BorderLayout.NORTH);
        leftPanel.add(issueListPanel, BorderLayout.CENTER);

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(detailPanel, BorderLayout.CENTER);

        // Status bar
        statusBarLabel = new JLabel("Ready");
        statusBarLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        JPanel statusContainer = new JPanel(new BorderLayout());
        statusContainer.setBackground(Theme.STATUSBAR_COLOR);
        statusContainer.setBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200))
        );
        statusContainer.add(statusBarLabel);

        mainPanel.add(statusContainer, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JMenuItem newItemItem = new JMenuItem("New Issue...");
        newItemItem.addActionListener(e -> showCreateIssueDialog());
        newItemItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        fileMenu.add(newItemItem);

        JMenuItem generateSummaryItem = new JMenuItem("Generate Summary");
        generateSummaryItem.addActionListener(e ->
            generateSummaryForSelected()
        );
        generateSummaryItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        fileMenu.add(generateSummaryItem);

        menuBar.add(fileMenu);

        JMenu editMenu = new JMenu("Edit");
        editMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JMenuItem searchItem = new JMenuItem("Search Occurrences...");
        searchItem.addActionListener(e -> showSearchDialog());
        searchItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        editMenu.add(searchItem);

        menuBar.add(editMenu);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JMenuItem aboutItem = new JMenuItem("About...");
        aboutItem.addActionListener(e -> showAboutDialog());
        aboutItem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        helpMenu.add(aboutItem);

        menuBar.add(helpMenu);

        return menuBar;
    }

    private JPanel createControlPanel() {
        JPanel mainControlPanel = new JPanel(new BorderLayout(10, 5));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        buttonRow.setBackground(Theme.PANEL_BACKGROUND);

        JButton createBtn = Theme.createPrimaryButton("Create New Issue");
        createBtn.addActionListener(e -> showCreateIssueDialog());
        buttonRow.add(createBtn);

        JButton searchBtn = Theme.createSecondaryButton("Search Occurrences");
        searchBtn.addActionListener(e -> showSearchDialog());
        buttonRow.add(searchBtn);

        JButton summaryBtn = Theme.createSecondaryButton("Generate Summary");
        summaryBtn.addActionListener(e -> generateSummaryForSelected());
        buttonRow.add(summaryBtn);

        JButton refreshBtn = Theme.createSecondaryButton("Refresh List");
        refreshBtn.addActionListener(e -> refreshIssueList());
        buttonRow.add(refreshBtn);

        mainControlPanel.add(buttonRow, BorderLayout.NORTH);

        JPanel logManagementRow = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 6)
        );
        logManagementRow.setBackground(Theme.PANEL_BACKGROUND);

        JButton chooseFileBtn = Theme.createSecondaryButton("Choose Log File");
        chooseFileBtn.addActionListener(e -> showFileChooser());
        logManagementRow.add(chooseFileBtn);

        JLabel dragLabel = new JLabel(
            "(or drag & drop files onto the panels below)"
        );
        dragLabel.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        dragLabel.setForeground(new Color(127, 140, 141));
        logManagementRow.add(dragLabel);

        logModeComboBox = new JComboBox<>(
            new String[] {
                SummaryGenerator.MODE_NAMES,
                SummaryGenerator.MODE_CONTENT,
            }
        );
        logModeComboBox.setSelectedIndex(0);
        logModeComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logModeComboBox.setPreferredSize(new Dimension(150, 28));

        JLabel logModeLabel = new JLabel("Log Mode:");
        logModeLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        logManagementRow.add(logModeLabel);
        logManagementRow.add(logModeComboBox);

        mainControlPanel.add(logManagementRow, BorderLayout.CENTER);

        JPanel infoRow = new JPanel();
        infoRow.setBackground(Theme.PANEL_BACKGROUND);
        JLabel infoLabel = new JLabel(
            "Tip: Select an issue first before uploading logs or generating summaries"
        );
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        infoLabel.setForeground(new Color(127, 140, 141));
        infoRow.add(infoLabel);
        mainControlPanel.add(infoRow, BorderLayout.SOUTH);

        return mainControlPanel;
    }

    private void showCreateIssueDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel idLabel = new JLabel("ID:");
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JTextField idField = Theme.createStyledTextField(30);

        JLabel labelLabel = new JLabel("Label:");
        labelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JTextField labelField = Theme.createStyledTextField(50);

        panel.add(idLabel);
        panel.add(idField);
        panel.add(labelLabel);
        panel.add(labelField);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Create New Issue",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String label = labelField.getText().trim();

            if (id.isEmpty()) {
                showError("Please enter an issue ID.");
                return;
            }

            try {
                IssueFactory.createIssue(id, label);
                refreshIssueList();
                JOptionPane.showMessageDialog(
                    this,
                    "Issue created successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception e) {
                showError("Failed to create issue: " + e.getMessage());
            }
        }
    }

    private void showSearchDialog() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel searchLabel = new JLabel("Search term:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JTextField searchField = Theme.createStyledTextField(30);

        panel.add(searchLabel);
        panel.add(searchField);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Search Occurrences",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String searchTerm = searchField.getText().trim();
            if (searchTerm.isEmpty()) {
                showError("Please enter a search term.");
                return;
            }

            showSearchResults(searchTerm);
        }
    }

    private void showSearchResults(String searchTerm) {
        var results = SummaryGenerator.searchAllOccurrences(searchTerm);

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No matches found for: \"" + searchTerm + "\"",
                "Search Results",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        StringBuilder message = new StringBuilder();
        message.append(
            "<html><div style='font-family: Segoe UI; font-size: 12px;'>"
        );
        message
            .append("<h3 style='color: #4D75CC;'>Search results for '")
            .append(searchTerm)
            .append("':</h3>");
        message.append(
            "<ul style='list-style-position: inside; padding-left: 0;'>"
        );

        var sortedKeys = results
            .keySet()
            .stream()
            .sorted()
            .collect(java.util.stream.Collectors.toList());

        for (String folderName : sortedKeys) {
            message
                .append("<li><strong>")
                .append(folderName)
                .append("</strong><br>");
            message.append(
                "<ul style='margin-top: 5px; margin-bottom: 10px;'>"
            );
            for (String match : results.get(folderName)) {
                String escaped = match
                    .replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;");
                message.append("<li>").append(escaped).append("</li>");
            }
            message.append("</ul></li>");
        }

        message.append("</ul></div></html>");

        JOptionPane.showMessageDialog(
            this,
            message.toString(),
            "Search Results",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void generateSummaryForSelected() {
        if (currentIssue == null) {
            showError("Please select an issue first.");
            return;
        }

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel modeLabel = new JLabel("Log Inclusion Mode:");
        modeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JComboBox<String> modeCombo = new JComboBox<>(
            new String[] {
                SummaryGenerator.MODE_NAMES,
                SummaryGenerator.MODE_CONTENT,
            }
        );
        modeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(modeLabel);
        panel.add(modeCombo);

        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Generate Summary",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String logMode = modeCombo.getSelectedItem().toString();
            Path summaryPath = SummaryGenerator.generateSummary(
                currentIssue,
                logMode
            );
            if (summaryPath != null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Summary generated: " + summaryPath.toAbsolutePath(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                showError("Failed to generate summary.");
            }
        }
    }

    public void refreshIssueList() {
        allIssues = IssueManager.discoverAllIssues();
        issueListPanel.setIssues(allIssues);
        statusBarLabel.setText("Loaded " + allIssues.size() + " issue(s)");
    }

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

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(
            this,
            "<html>" +
                "<div style='font-family: Segoe UI; padding: 20px;'>" +
                "<h1 style='color: #4D75CC; margin-bottom: 10px;'>Error Viewer Bob2 v1.0.0</h1>" +
                "<p>A Java GUI application for managing issue folders with documentation and logs.</p>" +
                "<div style='background-color: #F5F7FA; padding: 15px; border-radius: 8px; margin-top: 15px;'>" +
                "<h3 style='color: #2C3E50; margin-top: 0;'>Features:</h3>" +
                "<ul style='margin-top: 10px;'>" +
                "<li>Create, read, update issues</li>" +
                "<li>Search occurrences across all issues</li>" +
                "<li>Generate summary reports</li>" +
                "<li>Log file viewer with drag-and-drop support</li>" +
                "</ul>" +
                "</div>" +
                "<p style='margin-top: 15px; color: #7F8C8D;'>Built with Java Swing - No external dependencies!</p>" +
                "</div></html>",
            "About Error Viewer Bob2",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showFileChooser() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Log File");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedPath = fileChooser.getSelectedFile();
            uploadLogFiles(new File[] { selectedPath });
        }
    }

    private void uploadLogFiles(java.io.File[] files) {
        int count = 0;
        for (java.io.File file : files) {
            if (!file.exists()) {
                showError("Source file not found: " + file.getAbsolutePath());
                continue;
            }

            try {
                IssueManager.addLog(file.toPath(), currentIssue);
                count++;
            } catch (Exception e) {
                showError("Failed to upload log: " + e.getMessage());
            }
        }

        if (count > 0) {
            JOptionPane.showMessageDialog(
                this,
                "<html><div style='font-family: Segoe UI; font-size: 12px;'>Successfully uploaded <strong>" +
                    count +
                    "</strong> log file(s).</div></html>",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            showError("No files were successfully uploaded.");
        }
    }

    private class DragDropLogUploader extends TransferHandler {

        @Override
        public boolean canImport(TransferSupport support) {
            return (
                support.getTransferable() != null &&
                support
                    .getTransferable()
                    .isDataFlavorSupported(DataFlavor.javaFileListFlavor)
            );
        }

        @Override
        public boolean importData(TransferSupport support) {
            try {
                java.util.List<java.io.File> files = (List<
                    java.io.File
                >) support
                    .getTransferable()
                    .getTransferData(DataFlavor.javaFileListFlavor);

                if (!files.isEmpty()) {
                    uploadLogFiles(files.toArray(new java.io.File[0]));
                    return true;
                }
            } catch (Exception e) {
                showError("Failed to import files: " + e.getMessage());
            }
            return false;
        }
    }

    public void setCurrentIssue(com.errorviewerbob2.model.Issue issue) {
        currentIssue = issue;
        detailPanel.setIssue(issue);
        statusBarLabel.setText(
            "Selected: " + (issue != null ? issue.getFolderName() : "None")
        );
    }

    public com.errorviewerbob2.model.Issue getCurrentIssue() {
        return currentIssue;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new ErrorViewerFrame().setVisible(true)
        );
    }
}
