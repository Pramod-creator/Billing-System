package com.pramod.inventory.reports;

import com.pramod.inventory.dashboard.DashboardFrame;
import com.pramod.inventory.products.Product;
import com.pramod.inventory.products.ProductDAO;
import com.pramod.inventory.ui.StyleConfig;
import com.pramod.inventory.ui.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReportsFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private ProductDAO productDAO;
    private String role;

    public ReportsFrame(String role) {
        this.role = role;

        setTitle("Reports");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        productDAO = new ProductDAO();

        // Table setup
        model = new DefaultTableModel(new String[]{"Product", "Quantity in Stock", "Low Stock Alert"}, 0);
        table = new JTable(model);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom panel with Back button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        JButton backBtn = UIUtils.createStyledButton("Back", StyleConfig.PRIMARY_COLOR);
        backBtn.addActionListener(e -> {
            dispose();
            new DashboardFrame(role);
        });

        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshReport();
        setVisible(true);
    }

    private void refreshReport() {
        model.setRowCount(0);
        List<Product> products = productDAO.getAllProducts();
        for (Product p : products) {
            String alert = p.getQuantity() < 5 ? "LOW STOCK" : "";
            model.addRow(new Object[]{p.getName(), p.getQuantity(), alert});
        }
    }
}
