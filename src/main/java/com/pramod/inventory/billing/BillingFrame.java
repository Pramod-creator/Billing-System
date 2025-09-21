package com.pramod.inventory.billing;

import com.pramod.inventory.dashboard.DashboardFrame;
import com.pramod.inventory.products.Product;
import com.pramod.inventory.products.ProductDAO;
import com.pramod.inventory.ui.BaseFrame;
import com.pramod.inventory.ui.StyleConfig;
import com.pramod.inventory.ui.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BillingFrame extends BaseFrame {
    private JTable productsTable;
    private JTable cartTable;
    private DefaultTableModel productsModel;
    private DefaultTableModel cartModel;
    private List<Product> cart;
    private ProductDAO productDAO;
    private JTextField discountField;
    private JLabel totalLabel;
    private String role;
    private JButton backBtn;

    public BillingFrame(String role) {
        super("Billing System");
        this.role = role;
        initializeFrame();
        initializeComponents();
        setupLayout();
        setVisible(true);
    }

    private void initializeFrame() {
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void initializeComponents() {
        productDAO = new ProductDAO();
        cart = new ArrayList<>();

        // Products table model
        productsModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Quantity"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) return Double.class;
                if (columnIndex == 3) return Integer.class;
                return String.class;
            }
        };
        productsTable = new JTable(productsModel);
        UIUtils.configureTable(productsTable);

        // Cart table model
        cartModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Qty", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) return Double.class;
                if (columnIndex == 3 || columnIndex == 4) return Double.class;
                return String.class;
            }
        };
        cartTable = new JTable(cartModel);
        UIUtils.configureTable(cartTable);

        // Discount & total label
        discountField = new JTextField("0", 5);
        discountField.setFont(StyleConfig.BODY_FONT);

        totalLabel = new JLabel("Total: 0.00");
        totalLabel.setFont(StyleConfig.BOLD_FONT);
        totalLabel.setForeground(StyleConfig.PRIMARY_COLOR);
    }

    private void setupLayout() {
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        // Header (Back + Title)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(StyleConfig.BACKGROUND_COLOR);

        // Back button on left
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftHeader.setBackground(StyleConfig.BACKGROUND_COLOR);
        backBtn = UIUtils.createStyledButton("Back", StyleConfig.DANGER_COLOR);
        leftHeader.add(backBtn);
        backBtn.addActionListener(e -> {
            dispose();
            new DashboardFrame(role);
        });

        // Title center
        JLabel titleLabel = new JLabel("Billing System", JLabel.CENTER);
        titleLabel.setFont(StyleConfig.HEADING_FONT);
        titleLabel.setForeground(StyleConfig.PRIMARY_COLOR);

        header.add(leftHeader, BorderLayout.WEST);
        header.add(titleLabel, BorderLayout.CENTER);

        mainPanel.add(header, BorderLayout.NORTH);

        // Split pane (products | cart)
        refreshProductsTable();
        refreshCartTable();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(productsTable),
                new JScrollPane(cartTable));
        split.setDividerLocation(500);
        split.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        mainPanel.add(split, BorderLayout.CENTER);

        // Bottom controls
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottom.setBackground(StyleConfig.BACKGROUND_COLOR);

        JButton addToCartBtn = UIUtils.createStyledButton("Add to Cart", StyleConfig.PRIMARY_COLOR);
        JButton removeBtn = UIUtils.createStyledButton("Remove", StyleConfig.ACCENT_COLOR);
        JButton payCashBtn = UIUtils.createStyledButton("Pay Cash", StyleConfig.SUCCESS_COLOR);
        JButton payCardBtn = UIUtils.createStyledButton("Pay Card", StyleConfig.INFO_COLOR);

        bottom.add(new JLabel("Discount %:"));
        bottom.add(discountField);
        bottom.add(addToCartBtn);
        bottom.add(removeBtn);
        bottom.add(payCashBtn);
        bottom.add(payCardBtn);
        bottom.add(totalLabel);

        mainPanel.add(bottom, BorderLayout.SOUTH);

        // Actions
        addToCartBtn.addActionListener(e -> addToCart());
        removeBtn.addActionListener(e -> removeFromCart());
        payCashBtn.addActionListener(e -> payCash());
        payCardBtn.addActionListener(e -> payCard());
        discountField.addActionListener(e -> refreshCartTable());

        add(mainPanel);
    }

    private void refreshProductsTable() {
        productsModel.setRowCount(0);
        List<Product> products = productDAO.getAllProducts();
        for (Product p : products) {
            productsModel.addRow(new Object[]{p.getId(), p.getName(), p.getPrice(), p.getQuantity()});
        }

        // adjust column widths (optional)
        try {
            productsTable.getColumnModel().getColumn(0).setPreferredWidth(60);
            productsTable.getColumnModel().getColumn(1).setPreferredWidth(260);
            productsTable.getColumnModel().getColumn(2).setPreferredWidth(100);
            productsTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        } catch (Exception ignored) {}
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        double total = 0;
        for (Product p : cart) {
            double lineTotal = p.getPrice() * p.getQuantity();
            total += lineTotal;
            cartModel.addRow(new Object[]{p.getId(), p.getName(), p.getPrice(), p.getQuantity(), lineTotal});
        }
        try {
            double discount = Double.parseDouble(discountField.getText());
            total = total - (total * discount / 100);
        } catch (Exception ignored) {}
        totalLabel.setText(String.format("Total: %.2f", total));
    }

    private void addToCart() {
        int row = productsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) productsModel.getValueAt(row, 0);
        String name = String.valueOf(productsModel.getValueAt(row, 1));
        double price = ((Number) productsModel.getValueAt(row, 2)).doubleValue();
        int stockQty = ((Number) productsModel.getValueAt(row, 3)).intValue();

        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (qtyStr == null) return;

        try {
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be positive", "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check existing quantity in cart for this product
            int alreadyInCart = 0;
            for (Product p : cart) if (p.getId() == id) alreadyInCart += p.getQuantity();

            if (qty + alreadyInCart > stockQty) {
                JOptionPane.showMessageDialog(this,
                        "Not enough stock available! Stock left: " + (stockQty - alreadyInCart),
                        "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
                return;
            }

            cart.add(new Product(id, name, price, qty));
            refreshCartTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item in cart to remove", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        cart.remove(row);
        refreshCartTable();
    }

    private void payCash() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty", "Empty Cart", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!validateStockBeforePayment()) return;

        updateStock();
        generateReceipt("Cash");
        cart.clear();
        refreshCartTable();
        refreshProductsTable();
    }

    private void payCard() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty", "Empty Cart", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!validateStockBeforePayment()) return;

        String cardNumber = JOptionPane.showInputDialog(this, "Enter card number (16 digits):");
        if (cardNumber == null) return;

        if (!cardNumber.matches("\\d{16}")) {
            JOptionPane.showMessageDialog(this, "Invalid card number", "Card Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        updateStock();
        generateReceipt("Card");
        cart.clear();
        refreshCartTable();
        refreshProductsTable();
    }

    private boolean validateStockBeforePayment() {
        List<Product> products = productDAO.getAllProducts();
        for (Product cartP : cart) {
            for (Product dbP : products) {
                if (dbP.getId() == cartP.getId()) {
                    if (cartP.getQuantity() > dbP.getQuantity()) {
                        JOptionPane.showMessageDialog(this,
                                "Not enough stock for " + cartP.getName() + ". Available: " + dbP.getQuantity(),
                                "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void updateStock() {
        for (Product p : cart) {
            ProductDAO dao = new ProductDAO();
            List<Product> products = dao.getAllProducts();
            for (Product dbP : products) {
                if (dbP.getId() == p.getId()) {
                    dbP.setQuantity(dbP.getQuantity() - p.getQuantity());
                    dao.updateProduct(dbP);
                    break;
                }
            }
        }
    }

    private void generateReceipt(String paymentMethod) {
        StringBuilder sb = new StringBuilder();
        sb.append("***** INVENTORY BILLING RECEIPT *****\n");
        sb.append("Payment Method: ").append(paymentMethod).append("\n");
        sb.append("Date: ").append(java.time.LocalDateTime.now()).append("\n\n");

        double total = 0;
        for (Product p : cart) {
            double lineTotal = p.getPrice() * p.getQuantity();
            sb.append(p.getName()).append(" x ").append(p.getQuantity())
                    .append(" = ").append(String.format("%.2f", lineTotal)).append("\n");
            total += lineTotal;
        }

        try {
            double discount = Double.parseDouble(discountField.getText());
            total = total - (total * discount / 100);
            sb.append("\nDiscount: ").append(discount).append("%\n");
        } catch (Exception ignored) {}

        sb.append("\nTotal: ").append(String.format("%.2f", total)).append("\n");
        sb.append("**************************************");

        // Show popup
        JOptionPane.showMessageDialog(this, sb.toString(), "Receipt", JOptionPane.INFORMATION_MESSAGE);

        // Save PDF (simple)
        saveReceiptAsPDF(sb.toString());
    }

    private void saveReceiptAsPDF(String content) {
        try (org.apache.pdfbox.pdmodel.PDDocument doc = new org.apache.pdfbox.pdmodel.PDDocument()) {
            org.apache.pdfbox.pdmodel.PDPage page = new org.apache.pdfbox.pdmodel.PDPage();
            doc.addPage(page);

            org.apache.pdfbox.pdmodel.PDPageContentStream contentStream =
                    new org.apache.pdfbox.pdmodel.PDPageContentStream(doc, page);

            contentStream.setFont(org.apache.pdfbox.pdmodel.font.PDType1Font.HELVETICA, 11);
            contentStream.beginText();
            contentStream.setLeading(14.0f);
            contentStream.newLineAtOffset(50, 700);

            for (String line : content.split("\n")) {
                contentStream.showText(line);
                contentStream.newLine();
            }

            contentStream.endText();
            contentStream.close();

            String fileName = "Receipt_" + System.currentTimeMillis() + ".pdf";
            doc.save(fileName);
            JOptionPane.showMessageDialog(this, "Receipt saved as " + fileName, "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to generate PDF receipt", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
