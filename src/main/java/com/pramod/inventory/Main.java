package com.pramod.inventory;

import com.pramod.inventory.login.LoginFrame;
import com.pramod.inventory.ui.UIManagerConfig;

import javax.swing.*;import com.pramod.inventory.login.LoginFrame;
import com.pramod.inventory.ui.UIManagerConfig;

import javax.swing.*;
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
