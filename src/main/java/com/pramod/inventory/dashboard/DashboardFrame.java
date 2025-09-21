package com.pramod.inventory.dashboard;

import com.pramod.inventory.billing.BillingFrame;
import com.pramod.inventory.products.ProductsFrame;
import com.pramod.inventory.reports.ReportsFrame;
import com.pramod.inventory.ui.BaseFrame;
import com.pramod.inventory.ui.StyleConfig;
import com.pramod.inventory.ui.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardFrame extends BaseFrame {
    private String role;

    public DashboardFrame(String role) {
        super("Inventory Management System - " + role.toUpperCase());
        this.role = role;
        initializeFrame();
        initializeComponents();
        setupLayout();
        setVisible(true);
    }

    private void initializeFrame() {
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initializeComponents() {
        // Components will be created in setupLayout
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createButtonPanel(), BorderLayout.CENTER);
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        JLabel titleLabel = new JLabel("Inventory Management System", SwingConstants.CENTER);
        titleLabel.setFont(StyleConfig.HEADING_FONT);
        titleLabel.setForeground(StyleConfig.PRIMARY_COLOR);

        JLabel roleLabel = new JLabel("Logged in as: " + role.toUpperCase(), SwingConstants.CENTER);
        roleLabel.setFont(StyleConfig.BOLD_FONT);
        roleLabel.setForeground(StyleConfig.TEXT_LIGHT_COLOR);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(roleLabel, BorderLayout.SOUTH);

        return headerPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 15, 15));
        buttonPanel.setBackground(StyleConfig.BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(20, 50, 20, 50));

        JButton productsBtn = UIUtils.createStyledButton("Manage Products", StyleConfig.PRIMARY_COLOR);
        JButton billingBtn = UIUtils.createStyledButton("Billing", StyleConfig.SUCCESS_COLOR);
        JButton reportsBtn = UIUtils.createStyledButton("Reports", StyleConfig.INFO_COLOR);

        try {
            ImageIcon productsIcon = new ImageIcon(getClass().getResource("/icons/products_icon.png"));
            productsBtn.setIcon(new ImageIcon(productsIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));

            ImageIcon billingIcon = new ImageIcon(getClass().getResource("/icons/billing_icon.png"));
            billingBtn.setIcon(new ImageIcon(billingIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));

            ImageIcon reportsIcon = new ImageIcon(getClass().getResource("/icons/reports_icon.png"));
            reportsBtn.setIcon(new ImageIcon(reportsIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            System.out.println("Icons not found, using text-only buttons");
        }

        // Role-based access
        if ("cashier".equalsIgnoreCase(role)) {
            productsBtn.setEnabled(false);
            productsBtn.setBackground(StyleConfig.TEXT_LIGHT_COLOR);
            reportsBtn.setEnabled(false);
            reportsBtn.setBackground(StyleConfig.TEXT_LIGHT_COLOR);
        }

        // Open frames with role
        productsBtn.addActionListener(e -> {
            new ProductsFrame(role);
            dispose();
        });

        billingBtn.addActionListener(e -> {
            new BillingFrame(role);
            dispose();
        });

        reportsBtn.addActionListener(e -> {
            new ReportsFrame(role);
            dispose();
        });

        buttonPanel.add(productsBtn);
        buttonPanel.add(billingBtn);
        buttonPanel.add(reportsBtn);

        return buttonPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        JButton logoutBtn = UIUtils.createStyledButton("Logout", StyleConfig.DANGER_COLOR);
        logoutBtn.setPreferredSize(new Dimension(100, 30));

        try {
            ImageIcon logoutIcon = new ImageIcon(getClass().getResource("/icons/logout_icon.png"));
            logoutBtn.setIcon(new ImageIcon(logoutIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        } catch (Exception ignored) {}

        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                // Replace this with actual LoginFrame when ready
                JOptionPane.showMessageDialog(this, "Logout successful!");
            }
        });

        footerPanel.add(logoutBtn);
        return footerPanel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardFrame("admin"));
    }
}
