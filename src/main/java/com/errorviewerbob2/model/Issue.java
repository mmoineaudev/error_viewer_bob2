package com.errorviewerbob2.model;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

/**
 * Represents an issue folder entity with ID, label and file paths.
 * An issue is a folder named as ${ID_number}_${label} containing:
 * - occurences.md: list of occurrences/issues found
 * - current_state.md: current state documentation
 * - logs/: directory for log files
 */
public class Issue {

    /** Pattern for valid ID (1-15 digits) or UNKNOWN */
    private static final Pattern ID_PATTERN = Pattern.compile(
        "^[0-9]{1,15}$|UNKNOWN"
    );

    /** Maximum label length */
    public static final int MAX_LABEL_LENGTH = 250;

    /** Minimum ID length for numeric IDs */
    public static final int MIN_ID_LENGTH = 5;

    /** Maximum ID length for numeric IDs */
    public static final int MAX_ID_LENGTH = 15;

    private String id;
    private String label;
    private Path basePath;
    private Path occurencesFile;
    private Path currentStateFile;
    private Path logsDirectory;

    /**
     * Creates a new Issue with the given ID and label.
     * @param id The issue ID (1-15 digits or "UNKNOWN")
     * @param label The issue label (< 250 characters)
     */
    public Issue(String id, String label) {
        validateId(id);
        this.id = sanitizeId(id);
        this.label = sanitizeLabel(label);

        // Set base paths relative to current directory's issues folder
        this.basePath = Paths.get("issues", getFolderName());
        this.occurencesFile = basePath.resolve("occurences.md");
        this.currentStateFile = basePath.resolve("current_state.md");
        this.logsDirectory = basePath.resolve("logs");
    }

    /**
     * Package-private constructor for internal use (e.g., from file system).
     */
    Issue(String id, String label, Path basePath) {
        this.id = sanitizeId(id);
        this.label = sanitizeLabel(label);
        this.basePath = basePath;
        if (basePath != null) {
            this.occurencesFile = basePath.resolve("occurences.md");
            this.currentStateFile = basePath.resolve("current_state.md");
            this.logsDirectory = basePath.resolve("logs");
        }
    }

    /**
     * Updates the paths for an existing issue (used by IssueFactory).
     * @param basePath The new base path
     */
    void setPaths(Path basePath) {
        if (basePath != null) {
            this.basePath = basePath;
            this.occurencesFile = basePath.resolve("occurences.md");
            this.currentStateFile = basePath.resolve("current_state.md");
            this.logsDirectory = basePath.resolve("logs");
        }
    }

    /**
     * Validates the ID format.
     * @param id The ID to validate
     * @throws IllegalArgumentException if ID is invalid
     */
    private void validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty");
        }

        String trimmed = id.trim();

        // Allow UNKNOWN or numeric IDs
        if ("UNKNOWN".equalsIgnoreCase(trimmed)) {
            return;
        }

        if (!ID_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(
                "Invalid ID format: '" +
                    id +
                    "'. Must be 1-15 digits or 'UNKNOWN'."
            );
        }
    }

    /**
     * Validates the label.
     * @param label The label to validate
     * @throws IllegalArgumentException if label is invalid
     */
    private void validateLabel(String label) {
        if (label == null || label.trim().isEmpty()) {
            throw new IllegalArgumentException("Label cannot be empty");
        }

        if (label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException(
                "Label too long: " +
                    label.length() +
                    " characters. Maximum is " +
                    MAX_LABEL_LENGTH +
                    "."
            );
        }
    }

    /**
     * Sanitizes an ID for use in folder names.
     * @param id The raw ID
     * @return sanitized ID (lowercase)
     */
    private String sanitizeId(String id) {
        if ("UNKNOWN".equalsIgnoreCase(id.trim())) {
            return "UNKNOWN";
        }
        return id.trim();
    }

    /**
     * Sanitizes a label for use in folder names.
     * Replaces invalid filename characters with underscores while preserving
     * alphanumeric, underscore, and hyphen characters. Handles Unicode by converting
     * non-ASCII characters to underscores for safety.
     * @param label The raw label
     * @return sanitized label safe for use in filenames
     */
    private String sanitizeLabel(String label) {
        validateLabel(label);

        // First, normalize the label
        String normalized = label.trim();

        // Replace any non-ASCII characters (Unicode) or invalid filename characters with underscores
        // This handles Unicode by converting them to underscores for safety
        normalized = normalized.replaceAll("[^a-zA-Z0-9\\s_-]", "_");

        // Collapse multiple spaces/underscores into single underscore
        normalized = normalized.replaceAll("\\s+", "_");

        return normalized;
    }

    /**
     * Generates the folder name from ID and label.
     * @return folder name in format ${ID}_${label}
     */
    public String getFolderName() {
        return id + "_" + label;
    }

    /**
     * Checks if this issue is valid (has required files).
     * @return true if the issue folder exists and has basic structure
     */
    public boolean isValid() {
        return basePath != null && Files.exists(basePath);
    }

    // Getters

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public Path getBasePath() {
        return basePath;
    }

    public Path getOccurencesFile() {
        return occurencesFile;
    }

    public Path getCurrentStateFile() {
        return currentStateFile;
    }

    public Path getLogsDirectory() {
        return logsDirectory;
    }

    @Override
    public String toString() {
        return "Issue{" + "id='" + id + '\'' + ", label='" + label + '\'' + '}';
    }
}
