package com.pramod.inventory.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Enumeration;
import javax.swing.plaf.FontUIResource;

public class UIManagerConfig {

    public static void setup() {
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Customize UI defaults
            UIManager.put("Button.background", StyleConfig.PRIMARY_COLOR);
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.font", StyleConfig.BODY_FONT);
            UIManager.put("Button.focus", new Color(0, 0, 0, 0));

            UIManager.put("Label.font", StyleConfig.BODY_FONT);
            UIManager.put("TextField.font", StyleConfig.BODY_FONT);
            UIManager.put("PasswordField.font", StyleConfig.BODY_FONT);
            UIManager.put("TextArea.font", StyleConfig.BODY_FONT);
            UIManager.put("ComboBox.font", StyleConfig.BODY_FONT);

            UIManager.put("Table.font", StyleConfig.BODY_FONT);
            UIManager.put("TableHeader.font", StyleConfig.BOLD_FONT);
            UIManager.put("Table.selectionBackground", StyleConfig.PRIMARY_COLOR);
            UIManager.put("Table.selectionForeground", Color.WHITE);

            UIManager.put("Panel.background", StyleConfig.BACKGROUND_COLOR);
            UIManager.put("ScrollPane.background", StyleConfig.BACKGROUND_COLOR);

            // Login-specific settings
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("PasswordField.background", Color.WHITE);
            UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    new EmptyBorder(5, 8, 5, 8)
            ));
            UIManager.put("PasswordField.border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    new EmptyBorder(5, 8, 5, 8)
            ));

            // Update all components
            updateAllUIManagerDefaults();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void updateAllUIManagerDefaults() {
        // Update fonts for all components
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, StyleConfig.BODY_FONT);
            }
        }
    }
}