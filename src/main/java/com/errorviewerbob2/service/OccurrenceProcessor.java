package com.errorviewerbob2.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for processing occurrences files.
 * Handles reading, writing, deduplication and searching of occurrence data.
 */
public class OccurrenceProcessor {

    /**
     * Reads all lines from an occurrences file.
     * @param filePath Path to the occurrences.md file
     * @return List of all non-empty lines
     * @throws IOException if reading fails
     */
    public static List<String> readOccurrences(Path filePath) throws IOException {
        if (filePath == null || !Files.exists(filePath)) {
            return new ArrayList<>();
        }

        try (var lines = Files.lines(filePath, StandardCharsets.UTF_8)) {
            return lines
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());
        }
    }

    /**
     * Writes all occurrences to a file.
     * @param filePath Path to the occurrences.md file
     * @param occurrences List of occurrence lines
     * @throws IOException if writing fails
     */
    public static void writeOccurrences(Path filePath, List<String> occurrences) throws IOException {
        if (filePath == null || occurrences == null) {
            throw new IllegalArgumentException("File path and occurrences cannot be null");
        }

        Files.write(filePath, occurrences, StandardCharsets.UTF_8);
    }

    /**
     * Removes duplicate lines from occurrences while preserving order.
     * @param occurrences List of occurrence lines (may contain duplicates)
     * @return Deduplicated list with original order preserved
     */
    public static int deduplicateOccurrences(List<String> occurrences) {
        if (occurrences == null || occurrences.isEmpty()) {
            return 0;
        }

        // Use LinkedHashSet to preserve insertion order while removing duplicates
        List<String> unique = new ArrayList<>(new java.util.LinkedHashSet<>(occurrences));

        int removed = occurrences.size() - unique.size();

        if (removed > 0) {
            occurrences.clear();
            occurrences.addAll(unique);
        }

        return removed;
    }

    /**
     * Deduplicates and saves an occurrences file.
     * @param filePath Path to the occurrences.md file
     * @return Number of duplicates removed, or -1 if error occurred
     */
    public static int deduplicateOccurrencesFile(Path filePath) {
        try {
            List<String> occurrences = readOccurrences(filePath);
            int removed = deduplicateOccurrences(occurrences);
            writeOccurrences(filePath, occurrences);
            return removed;
        } catch (IOException e) {
            System.err.println("Error processing occurrences file: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Searches for a term in occurrences across multiple files.
     * @param filePath Path to the occurrences.md file
     * @param searchTerm The term to search for (case-insensitive)
     * @return List of matching lines with context
     */
    public static List<String> searchOccurrences(Path filePath, String searchTerm) {
        if (filePath == null || !Files.exists(filePath)) {
            return new ArrayList<>();
        }

        try {
            List<String> occurrences = readOccurrences(filePath);
            return occurrences.stream()
                .filter(line -> line.toLowerCase().contains(searchTerm.toLowerCase()))
                .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Error searching occurrences: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Searches for a term across all occurrences files in an issues directory.
     * @param issuesDir Base directory containing issue folders
     * @param searchTerm The term to search for (case-insensitive)
     * @return Map of folder names to matching lines
     */
    public static java.util.Map<String, List<String>> searchAllOccurrences(
        Path issuesDir, String searchTerm
    ) {
        if (issuesDir == null || !Files.exists(issuesDir)) {
            return new java.util.HashMap<>();
        }

        var results = new java.util.HashMap<String, List<String>>();

        try (var paths = Files.list(issuesDir)) {
            paths.filter(Files::isDirectory).forEach(dir -> {
                Path occurrencesFile = dir.resolve("occurences.md");
                if (Files.exists(occurrencesFile)) {
                    var matches = searchOccurrences(occurrencesFile, searchTerm);
                    if (!matches.isEmpty()) {
                        results.put(dir.getFileName().toString(), matches);
                    }
                }
            });
        } catch (IOException e) {
            System.err.println("Error searching all occurrences: " + e.getMessage());
        }

        return results;
    }
}
