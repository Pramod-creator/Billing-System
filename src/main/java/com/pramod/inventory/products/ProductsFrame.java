package com.pramod.inventory.products;

import com.pramod.inventory.dashboard.DashboardFrame;
import com.pramod.inventory.ui.BaseFrame;
import com.pramod.inventory.ui.StyleConfig;
import com.pramod.inventory.ui.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class ProductsFrame extends BaseFrame {
    private JTable table;
    private DefaultTableModel model;
    private ProductDAO dao;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JButton addBtn, editBtn, deleteBtn, searchBtn, backBtn;
    private String role;

    public ProductsFrame(String role) {
        super("Products Management");
        this.role = role;
        initializeFrame();
        initializeComponents();
        setupLayout();
        setVisible(true);
    }

    private void initializeFrame() {
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void initializeComponents() {
        dao = new ProductDAO();

        addBtn = UIUtils.createStyledButton("Add Product", StyleConfig.SUCCESS_COLOR);
        editBtn = UIUtils.createStyledButton("Edit Product", StyleConfig.PRIMARY_COLOR);
        deleteBtn = UIUtils.createStyledButton("Delete Product", StyleConfig.DANGER_COLOR);
        searchBtn = UIUtils.createStyledButton("Search", StyleConfig.INFO_COLOR);
        backBtn = UIUtils.createStyledButton("Back", StyleConfig.DANGER_COLOR);

        searchField = UIUtils.createStyledTextField(20);

        categoryFilter = new JComboBox<>();
        categoryFilter.setFont(StyleConfig.BODY_FONT);

        model = new DefaultTableModel(new Object[]{"ID", "Name", "Category", "Price", "Quantity"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return Double.class;
                if (columnIndex == 4) return Integer.class;
                return String.class;
            }
        };

        table = new JTable(model);
        UIUtils.configureTable(table);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createTopPanel(), BorderLayout.NORTH);
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        refreshCategoryFilter();
        refreshTable("", "All Categories");

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        JLabel titleLabel = new JLabel("Products Management", JLabel.CENTER);
        titleLabel.setFont(StyleConfig.HEADING_FONT);
        titleLabel.setForeground(StyleConfig.PRIMARY_COLOR);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        return headerPanel;
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        topPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        searchPanel.setBackground(StyleConfig.BACKGROUND_COLOR);
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(StyleConfig.BOLD_FONT);
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        filterPanel.setBackground(StyleConfig.BACKGROUND_COLOR);
        JLabel filterLabel = new JLabel("Category:");
        filterLabel.setFont(StyleConfig.BOLD_FONT);
        filterPanel.add(filterLabel);
        filterPanel.add(categoryFilter);

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(StyleConfig.BACKGROUND_COLOR);
        leftPanel.add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
            new DashboardFrame(role);
        });

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(StyleConfig.BACKGROUND_COLOR);
        container.add(leftPanel, BorderLayout.WEST);
        container.add(searchPanel, BorderLayout.CENTER);
        container.add(filterPanel, BorderLayout.EAST);

        topPanel.add(container, BorderLayout.CENTER);
        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = UIUtils.createCardPanel("Products List", new JScrollPane(table));
        tablePanel.setLayout(new BorderLayout());
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        return tablePanel;
    }

    private JPanel createButtonPanel() {
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        try {
            addBtn.setIcon(new ImageIcon(getClass().getResource("/icons/add_icon.png")));
            editBtn.setIcon(new ImageIcon(getClass().getResource("/icons/edit_icon.png")));
            deleteBtn.setIcon(new ImageIcon(getClass().getResource("/icons/delete_icon.png")));
        } catch (Exception e) {
            System.out.println("Button icons not found");
        }

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);

        addBtn.addActionListener(e -> addProduct());
        editBtn.addActionListener(e -> editProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());
        categoryFilter.addActionListener(e -> doSearch());

        return btnPanel;
    }

    private void refreshCategoryFilter() {
        Set<String> categories = new TreeSet<>();
        categories.add("All Categories");
        for (Product p : dao.getAllProducts()) categories.add(p.getCategory());
        categoryFilter.removeAllItems();
        for (String c : categories) categoryFilter.addItem(c);
    }

    private void refreshTable(String search, String category) {
        model.setRowCount(0);
        for (Product p : dao.getAllProducts()) {
            if (!category.equals("All Categories") && !p.getCategory().equals(category)) continue;
            if (!search.isEmpty() && !p.getName().toLowerCase().contains(search.toLowerCase())) continue;
            model.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getQuantity()});
        }
    }

    private void doSearch() {
        String searchText = searchField.getText().trim();
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        refreshTable(searchText, selectedCategory);
    }

    private void addProduct() {
        Product p = showProductDialog(null);
        if (p != null) {
            dao.insertProduct(p);
            refreshCategoryFilter();
            refreshTable("", "All Categories");
        }
    }

    private void editProduct() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);

        Product p = getProductById(id);
        if (p == null) return;

        Product updated = showProductDialog(p);
        if (updated != null) {
            dao.updateProduct(updated);
            refreshCategoryFilter();
            refreshTable("", "All Categories");
        }
    }

    private Product getProductById(int id) {
        for (Product p : dao.getAllProducts()) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected product?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dao.deleteProduct(id);
            refreshCategoryFilter();
            refreshTable("", "All Categories");
        }
    }

    private Product showProductDialog(Product product) {
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField qtyField = new JTextField();

        if (product != null) {
            nameField.setText(product.getName());
            categoryField.setText(product.getCategory());
            priceField.setText(String.valueOf(product.getPrice()));
            qtyField.setText(String.valueOf(product.getQuantity()));
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Name:")); panel.add(nameField);
        panel.add(new JLabel("Category:")); panel.add(categoryField);
        panel.add(new JLabel("Price:")); panel.add(priceField);
        panel.add(new JLabel("Quantity:")); panel.add(qtyField);

        int result = JOptionPane.showConfirmDialog(this, panel, product == null ? "Add Product" : "Edit Product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                String category = categoryField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int qty = Integer.parseInt(qtyField.getText().trim());

                if (name.isEmpty() || category.isEmpty())
                    throw new Exception("Fields cannot be empty");
                if (price < 0 || qty < 0)
                    throw new Exception("Price and Quantity cannot be negative");

                return new Product(
                        product != null ? product.getId() : 0,
                        name,
                        price,
                        qty,
                        category
                );
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return null;
    }
}
