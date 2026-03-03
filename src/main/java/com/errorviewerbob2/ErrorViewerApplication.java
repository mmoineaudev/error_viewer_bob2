package com.errorviewerbob2;

import com.errorviewerbob2.gui.ErrorViewerFrame;

/**
 * Main entry point for the Error Viewer Bob2 application.
 * Launches the GUI-based issue management system.
 *
 * This application provides a graphical user interface for creating, viewing,
 * searching and managing issue folders that contain documentation and logs.
 * Built entirely with Java Swing (no external libraries required).
 *
 * Usage: Run via Maven package jar or directly from IDE.
 */
public class ErrorViewerApplication {

    /**
     * Main method - entry point for the application.
     * Ensures GUI is created on the Event Dispatch Thread (EDT) as per Swing best practices.
     *
     * @param args Command line arguments (not used in this application)
     */
    public static void main(String[] args) {
        // Launch the application on the Event Dispatch Thread for thread safety
        javax.swing.SwingUtilities.invokeLater(() -> {
            new ErrorViewerFrame().setVisible(true);
        });
    }
}
