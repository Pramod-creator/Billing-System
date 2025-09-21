package com.pramod.inventory;

import com.pramod.inventory.login.LoginFrame;
import com.pramod.inventory.ui.UIManagerConfig;

import javax.swing.*;

public class InventoryApplication {
    public static void main(String[] args) {
        // Set up UI configuration first
        UIManagerConfig.setup();

        // Start the application on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Create and show the login frame
                new LoginFrame();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Error starting application: " + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}