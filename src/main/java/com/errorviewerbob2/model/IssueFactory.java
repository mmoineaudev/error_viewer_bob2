package com.errorviewerbob2.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Factory class for creating and discovering Issue instances.
 * Handles validation, creation of new issues, and discovery from file system.
 */
public class IssueFactory {

    /** Default base path for issues directory */
    public static final Path DEFAULT_ISSUES_DIR = Paths.get("issues");

    /**
     * Creates a new issue folder with the given ID and label.
     * @param id The issue ID (1-15 digits or "UNKNOWN")
     * @param label The issue label (< 250 characters)
     * @return A new Issue instance with folder structure created
     * @throws IOException if folder creation fails
     */
    public static Issue createIssue(String id, String label)
        throws IOException {
        Issue issue = new Issue(id.trim(), label.trim());

        // Create the folder structure
        Path basePath = Paths.get("issues", issue.getFolderName());

        // Create directories (including parents)
        Files.createDirectories(basePath);
        Files.createDirectories(basePath.resolve("logs"));

        // Create empty markdown files if they don't exist
        if (!Files.exists(basePath.resolve("occurences.md"))) {
            Files.createFile(basePath.resolve("occurences.md"));
        }
        if (!Files.exists(basePath.resolve("current_state.md"))) {
            Files.createFile(basePath.resolve("current_state.md"));
        }

        // Re-initialize paths to ensure they point to the created files
        issue.setPaths(basePath);

        return issue;
    }

    /**
     * Discovers all existing issues in the issues directory.
     * @param issuesDir The base directory to search (default: ./issues)
     * @return List of Issue instances found
     */
    public static List<Issue> discoverIssues(Path issuesDir) {
        List<Issue> issues = new ArrayList<>();

        if (issuesDir == null) {
            issuesDir = DEFAULT_ISSUES_DIR;
        }

        try (Stream<Path> paths = Files.list(issuesDir)) {
            paths
                .filter(Files::isDirectory)
                .forEach(dir -> {
                    Path basePath = dir.toAbsolutePath();
                    String folderName = basePath.getFileName().toString();

                    // Extract ID and label from folder name
                    int underscoreIndex = folderName.indexOf('_');
                    if (underscoreIndex > 0) {
                        String id = folderName.substring(0, underscoreIndex);
                        String label = folderName.substring(
                            underscoreIndex + 1
                        );

                        Issue issue = new Issue(id, label, basePath);
                        issues.add(issue);
                    }
                });
        } catch (IOException e) {
            System.err.println("Error discovering issues: " + e.getMessage());
        }

        return issues;
    }

    /**
     * Discovers all existing issues using the default issues directory.
     * @return List of Issue instances found in ./issues
     */
    public static List<Issue> discoverAllIssues() {
        return discoverIssues(null);
    }

    /**
     * Finds an issue by its folder name.
     * @param folderName The exact folder name to search for
     * @param issuesDir The base directory to search (default: ./issues)
     * @return The Issue if found, null otherwise
     */
    public static Issue findIssueByName(String folderName, Path issuesDir) {
        if (issuesDir == null) {
            issuesDir = DEFAULT_ISSUES_DIR;
        }

        Path issuePath = issuesDir.resolve(folderName).toAbsolutePath();
        if (Files.exists(issuePath) && Files.isDirectory(issuePath)) {
            String folderNameActual = issuePath.getFileName().toString();
            int underscoreIndex = folderNameActual.indexOf('_');
            if (underscoreIndex > 0) {
                String id = folderNameActual.substring(0, underscoreIndex);
                String label = folderNameActual.substring(underscoreIndex + 1);
                return new Issue(id, label, issuePath);
            }
        }

        return null;
    }

    /**
     * Finds an issue by its folder name using the default issues directory.
     * @param folderName The exact folder name to search for
     * @return The Issue if found, null otherwise
     */
    public static Issue findIssueByName(String folderName) {
        return findIssueByName(folderName, null);
    }

    /**
     * Checks if an issue folder exists.
     * @param folderName The folder name to check
     * @param issuesDir The base directory (default: ./issues)
     * @return true if the folder exists
     */
    public static boolean issueExists(String folderName, Path issuesDir) {
        if (issuesDir == null) {
            issuesDir = DEFAULT_ISSUES_DIR;
        }

        try {
            return Files.exists(issuesDir.resolve(folderName).toAbsolutePath());
        } catch (Exception e) {
            System.err.println(
                "Error checking issue existence: " + e.getMessage()
            );
            return false;
        }
    }

    /**
     * Checks if an issue folder exists using the default issues directory.
     * @param folderName The folder name to check
     * @return true if the folder exists
     */
    public static boolean issueExists(String folderName) {
        return issueExists(folderName, null);
    }

    /**
     * Validates an ID format.
     * @param id The ID to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }

        String trimmed = id.trim();
        if ("UNKNOWN".equalsIgnoreCase(trimmed)) {
            return true;
        }

        return Pattern.matches("^[0-9]{1,15}$", trimmed);
    }

    /**
     * Validates a label.
     * @param label The label to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidLabel(String label) {
        if (label == null || label.trim().isEmpty()) {
            return false;
        }

        return label.length() <= Issue.MAX_LABEL_LENGTH;
    }
}
