package com.pramod.inventory.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class UIUtils {

    public static JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(StyleConfig.BODY_FONT);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(StyleConfig.BUTTON_SIZE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(darkenColor(color, 0.2));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    public static void configureTable(JTable table) {
        table.setFont(StyleConfig.BODY_FONT);
        table.setRowHeight(25);
        table.setSelectionBackground(StyleConfig.PRIMARY_COLOR);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);

        // Configure table header
        JTableHeader header = table.getTableHeader();
        header.setFont(StyleConfig.BOLD_FONT);
        header.setBackground(StyleConfig.SECONDARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        // Center align all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Right align price columns
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        if (table.getColumnCount() >= 3) {
            table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer); // Price column
        }
        if (table.getColumnCount() >= 5) {
            table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer); // Total column
        }
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(StyleConfig.CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                new EmptyBorder(StyleConfig.PADDING, StyleConfig.PADDING,
                        StyleConfig.PADDING, StyleConfig.PADDING)
        ));
        return panel;
    }

    public static JTextField createStyledTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(StyleConfig.BODY_FONT);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return textField;
    }

    private static Color darkenColor(Color color, double factor) {
        int r = Math.max((int)(color.getRed() * (1 - factor)), 0);
        int g = Math.max((int)(color.getGreen() * (1 - factor)), 0);
        int b = Math.max((int)(color.getBlue() * (1 - factor)), 0);
        return new Color(r, g, b);
    }

    public static JButton createLargeStyledButton(String text, Color color) {
        JButton button = createStyledButton(text, color);
        button.setPreferredSize(StyleConfig.LARGE_BUTTON_SIZE);
        button.setFont(StyleConfig.MEDIUM_FONT);
        return button;
    }

    public static JPanel createHeaderPanel(String title) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(StyleConfig.BACKGROUND_COLOR);

        JLabel label = new JLabel(title);
        label.setFont(StyleConfig.HEADING_FONT);
        label.setForeground(StyleConfig.PRIMARY_COLOR);

        panel.add(label);
        return panel;
    }

    public static JPanel createCardPanel(String title, Component content) {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(10, 10));

        if (title != null) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(StyleConfig.BOLD_FONT);
            titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
            card.add(titleLabel, BorderLayout.NORTH);
        }

        card.add(content, BorderLayout.CENTER);
        return card;
    }
    // Add this method to your existing UIUtils class
    public static JPasswordField createStyledPasswordField(int columns) {
        JPasswordField passwordField = new JPasswordField(columns);
        passwordField.setFont(StyleConfig.BODY_FONT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return passwordField;
    }
}