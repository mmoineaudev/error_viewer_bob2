package com.errorviewerbob2.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Theme class for the Error Viewer application.
 * Defines color scheme, fonts, and styling constants for consistent UI appearance.
 */
public class Theme {

    // Color Palette - Modern Gradient-Ready Colors
    public static final Color PRIMARY_COLOR = new Color(79, 134, 253); // Blue
    public static final Color STATUSBAR_COLOR = new Color(230, 232, 235); // Light gray for status bar
    public static final Color SECONDARY_COLOR = new Color(63, 94, 251); // Darker Blue
    public static final Color ACCENT_COLOR = new Color(0, 198, 172); // Teal/Green

    public static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    public static final Color PANEL_BACKGROUND = Color.WHITE;

    public static final Color TEXT_PRIMARY = new Color(44, 62, 80);
    public static final Color TEXT_SECONDARY = new Color(127, 140, 141);
    public static final Color TEXT_LIGHT = Color.WHITE;

    public static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    public static final Color WARNING_COLOR = new Color(243, 156, 18);
    public static final Color ERROR_COLOR = new Color(192, 57, 43);

    // UI Constants
    public static final int MAIN_BORDER_RADIUS = 15;
    public static final int COMPONENT_BORDER_RADIUS = 8;

    // Fonts
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font SUBHEADING_FONT = new Font(
        "Segoe UI",
        Font.BOLD,
        14
    );
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font MONO_FONT = new Font("Consolas", Font.PLAIN, 13);

    // Gradients
    public static final Color[] PRIMARY_GRADIENT = {
        new Color(79, 134, 253),
        new Color(63, 94, 251),
    };

    public static final Color[] SECONDARY_GRADIENT = {
        new Color(63, 94, 251),
        new Color(48, 79, 224),
    };

    // UI Component Styles
    public static Border createRoundedBorder(Color color) {
        return BorderFactory.createLineBorder(color, 2);
    }

    public static Border createPaddingBorder(
        int top,
        int left,
        int bottom,
        int right
    ) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /**
     * Creates a gradient panel for headers and main areas.
     */
    public static JPanel createGradientPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2d.setPaint(
                    new GradientPaint(
                        0,
                        0,
                        PRIMARY_COLOR,
                        0,
                        getHeight(),
                        SECONDARY_COLOR
                    )
                );
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(100, 40));
        return panel;
    }

    /**
     * Creates a rounded panel with background color.
     */
    public static JPanel createRoundedPanel(Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2d.setColor(bgColor != null ? bgColor : PANEL_BACKGROUND);
                g2d.fillRoundRect(
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    COMPONENT_BORDER_RADIUS,
                    COMPONENT_BORDER_RADIUS
                );
                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    /**
     * Creates a custom primary button with gradient styling.
     */
    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);

        // Set button appearance - ensure readable colors
        button.setForeground(TEXT_LIGHT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Set background color to ensure readability (blue gradient effect)
        button.setBackground(PRIMARY_COLOR);
        button.setOpaque(true);

        return button;
    }

    /**
     * Creates a secondary style button with white background.
     */
    public static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);

        // Set button appearance - ensure readable colors
        button.setForeground(TEXT_PRIMARY);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Set background color and border for secondary buttons
        button.setBackground(Color.WHITE);
        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
            )
        );

        return button;
    }

    /**
     * Creates a styled text field with rounded corners.
     */
    public static JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);

        // Set basic styling
        field.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        field.setBackground(PANEL_BACKGROUND);
        field.setFont(BODY_FONT);
        field.setEditable(true);

        return field;
    }

    /**
     * Creates a styled label with custom rendering.
     */
    public static JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setFont(BODY_FONT);

        return label;
    }

    /**
     * Creates a styled panel border with title.
     */
    public static Border createSectionBorder(String title) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(220, 223, 230), 1),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            SUBHEADING_FONT,
            TEXT_PRIMARY
        );
    }

    // Private constructor to prevent instantiation
    private Theme() {}
}
