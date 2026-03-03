package com.errorviewerbob2.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing issue folders and their content.
 * Handles CRUD operations including creating, updating, renaming issues,
 * copying log files, and generating summaries.
 */
public class IssueManager {

    /** Default base path for issues directory */
    public static final Path DEFAULT_ISSUES_DIR = Paths.get("issues");

    /**
     * Creates a new issue folder with the given ID and label.
     * @param id The issue ID (1-15 digits or "UNKNOWN")
     * @param label The issue label (< 250 characters)
     * @return A new Issue instance with folder structure created
     * @throws IOException if folder creation fails
     */
    public static com.errorviewerbob2.model.Issue createIssue(
        String id,
        String label
    ) throws IOException {
        return com.errorviewerbob2.model.IssueFactory.createIssue(
            id.trim(),
            label.trim()
        );
    }

    /**
     * Discovers all existing issues in the issues directory.
     * @param issuesDir The base directory to search (default: ./issues)
     * @return List of Issue instances found
     */
    public static List<com.errorviewerbob2.model.Issue> discoverIssues(
        Path issuesDir
    ) {
        return com.errorviewerbob2.model.IssueFactory.discoverIssues(issuesDir);
    }

    /**
     * Discovers all existing issues using the default issues directory.
     * @return List of Issue instances found in ./issues
     */
    public static List<com.errorviewerbob2.model.Issue> discoverAllIssues() {
        return com.errorviewerbob2.model.IssueFactory.discoverAllIssues();
    }

    /**
     * Finds an issue by its folder name.
     * @param folderName The exact folder name to search for
     * @param issuesDir The base directory to search (default: ./issues)
     * @return The Issue if found, null otherwise
     */
    public static com.errorviewerbob2.model.Issue findIssueByName(
        String folderName,
        Path issuesDir
    ) {
        return com.errorviewerbob2.model.IssueFactory.findIssueByName(
            folderName,
            issuesDir
        );
    }

    /**
     * Finds an issue by its folder name using the default issues directory.
     * @param folderName The exact folder name to search for
     * @return The Issue if found, null otherwise
     */
    public static com.errorviewerbob2.model.Issue findIssueByName(
        String folderName
    ) {
        return com.errorviewerbob2.model.IssueFactory.findIssueByName(
            folderName
        );
    }

    /**
     * Checks if an issue folder exists.
     * @param folderName The folder name to check
     * @param issuesDir The base directory (default: ./issues)
     * @return true if the folder exists
     */
    public static boolean issueExists(String folderName, Path issuesDir) {
        return com.errorviewerbob2.model.IssueFactory.issueExists(
            folderName,
            issuesDir
        );
    }

    /**
     * Checks if an issue folder exists using the default issues directory.
     * @param folderName The folder name to check
     * @return true if the folder exists
     */
    public static boolean issueExists(String folderName) {
        return com.errorviewerbob2.model.IssueFactory.issueExists(folderName);
    }

    /**
     * Renames an issue folder by changing its ID.
     * @param oldFolderName The current folder name
     * @param newId The new ID (1-15 digits or "UNKNOWN")
     * @return true if rename was successful, false otherwise
     */
    public static boolean renameIssueById(String oldFolderName, String newId) {
        try {
            com.errorviewerbob2.model.Issue issue = findIssueByName(
                oldFolderName
            );
            if (issue == null) {
                System.err.println("Issue not found: " + oldFolderName);
                return false;
            }

            // Validate new ID
            if (!com.errorviewerbob2.model.IssueFactory.isValidId(newId)) {
                System.err.println("Invalid new ID format: " + newId);
                return false;
            }

            String newLabel = issue.getLabel();
            String newFolderName = sanitizeId(newId) + "_" + newLabel;

            // Check for naming conflict
            if (issueExists(newFolderName)) {
                System.err.println(
                    "Naming conflict: " + newFolderName + " already exists"
                );
                return false;
            }

            Path oldPath = Paths.get("issues", oldFolderName).toAbsolutePath();
            Path newPath = Paths.get("issues", newFolderName).toAbsolutePath();

            Files.move(oldPath, newPath);
            return true;
        } catch (IOException e) {
            System.err.println("Error renaming issue: " + e.getMessage());
            return false;
        }
    }

    /**
     * Renames an issue folder by changing its label.
     * @param oldFolderName The current folder name
     * @param newLabel The new label (< 250 characters)
     * @return true if rename was successful, false otherwise
     */
    public static boolean renameIssueByLabel(
        String oldFolderName,
        String newLabel
    ) {
        try {
            com.errorviewerbob2.model.Issue issue = findIssueByName(
                oldFolderName
            );
            if (issue == null) {
                System.err.println("Issue not found: " + oldFolderName);
                return false;
            }

            // Validate new label
            if (
                !com.errorviewerbob2.model.IssueFactory.isValidLabel(newLabel)
            ) {
                System.err.println("Invalid label");
                return false;
            }

            String id = issue.getId();
            String newFolderName = id + "_" + sanitizeLabel(newLabel);

            // Check for naming conflict
            if (issueExists(newFolderName)) {
                System.err.println(
                    "Naming conflict: " + newFolderName + " already exists"
                );
                return false;
            }

            Path oldPath = Paths.get("issues", oldFolderName).toAbsolutePath();
            Path newPath = Paths.get("issues", newFolderName).toAbsolutePath();

            Files.move(oldPath, newPath);
            return true;
        } catch (IOException e) {
            System.err.println("Error renaming issue: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sanitizes an ID for use in folder names.
     */
    private static String sanitizeId(String id) {
        if ("UNKNOWN".equalsIgnoreCase(id.trim())) {
            return "UNKNOWN";
        }
        return id.trim();
    }

    /**
     * Sanitizes a label for use in folder names.
     */
    private static String sanitizeLabel(String label) {
        return label
            .trim()
            .replaceAll("[^a-zA-Z0-9\\s_-]", "_")
            .replaceAll("\\s+", "_");
    }

    /**
     * Reads the content of current_state.md file.
     * @param issue The Issue to read from
     * @return Content as a list of lines, or empty list if file doesn't exist
     */
    public static List<String> readCurrentState(
        com.errorviewerbob2.model.Issue issue
    ) {
        return readFileContent(issue.getCurrentStateFile());
    }

    /**
     * Writes content to current_state.md file.
     * @param issue The Issue to write to
     * @param lines Content to write (list of lines)
     * @return true if successful, false otherwise
     */
    public static boolean writeCurrentState(
        com.errorviewerbob2.model.Issue issue,
        List<String> lines
    ) {
        return writeFileContent(issue.getCurrentStateFile(), lines);
    }

    /**
     * Reads the content of occurences.md file.
     * @param issue The Issue to read from
     * @return Content as a list of non-empty lines
     */
    public static List<String> readOccurrences(
        com.errorviewerbob2.model.Issue issue
    ) {
        if (issue == null || !Files.exists(issue.getOccurencesFile())) {
            return new ArrayList<>();
        }

        try {
            return Files.lines(
                issue.getOccurencesFile(),
                StandardCharsets.UTF_8
            )
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Error reading occurrences: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Writes content to occurences.md file.
     * @param issue The Issue to write to
     * @param lines Content to write (list of lines)
     * @return true if successful, false otherwise
     */
    public static boolean writeOccurrences(
        com.errorviewerbob2.model.Issue issue,
        List<String> lines
    ) {
        return writeFileContent(issue.getOccurencesFile(), lines);
    }

    /**
     * Lists all log files in an issue's logs directory.
     * @param issue The Issue to list logs for
     * @return List of log file names (relative paths from logs dir)
     */
    public static List<String> listLogs(com.errorviewerbob2.model.Issue issue) {
        if (issue == null || !Files.exists(issue.getLogsDirectory())) {
            return new ArrayList<>();
        }

        try {
            return Files.list(issue.getLogsDirectory())
                .map(path -> path.getFileName().toString())
                .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Error listing logs: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Copies a file to an issue's logs directory.
     * @param sourcePath Path to the source file
     * @param issue The Issue to copy logs to
     * @return true if successful, false otherwise
     */
    public static boolean addLog(
        Path sourcePath,
        com.errorviewerbob2.model.Issue issue
    ) {
        if (sourcePath == null || !Files.exists(sourcePath)) {
            System.err.println("Source file not found: " + sourcePath);
            return false;
        }

        if (issue == null || !Files.exists(issue.getLogsDirectory())) {
            System.err.println("Issue logs directory does not exist");
            return false;
        }

        try {
            String fileName = sourcePath.getFileName().toString();
            Path targetPath = issue.getLogsDirectory().resolve(fileName);

            // Handle naming conflicts by appending timestamp to filename
            if (Files.exists(targetPath)) {
                long timestamp = System.currentTimeMillis();
                String baseName = fileName.substring(
                    0,
                    fileName.lastIndexOf('.')
                );
                String extension = fileName.endsWith(".log") ? ".log" : "";
                targetPath = issue
                    .getLogsDirectory()
                    .resolve(baseName + "_" + timestamp + extension);
            }

            Files.copy(sourcePath, targetPath);
            return true;
        } catch (IOException e) {
            System.err.println("Error copying log file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Reads the content of a text file.
     * @param filePath Path to the file
     * @return Content as a list of lines, or empty list if file doesn't exist
     */
    private static List<String> readFileContent(Path filePath) {
        if (filePath == null || !Files.exists(filePath)) {
            return new ArrayList<>();
        }

        try {
            return Files.readAllLines(filePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Writes content to a text file.
     * @param filePath Path to the file
     * @param lines Content to write (list of lines)
     * @return true if successful, false otherwise
     */
    private static boolean writeFileContent(Path filePath, List<String> lines) {
        if (filePath == null || lines == null) {
            System.err.println("Invalid file path or content");
            return false;
        }

        try {
            Files.write(filePath, lines, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing file: " + e.getMessage());
            return false;
        }
    }
}
