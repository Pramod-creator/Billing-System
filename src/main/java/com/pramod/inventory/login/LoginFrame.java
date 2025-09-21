package com.pramod.inventory.login;

import com.pramod.inventory.dashboard.DashboardFrame;
import com.pramod.inventory.ui.BaseFrame;
import com.pramod.inventory.ui.StyleConfig;
import com.pramod.inventory.ui.UIUtils;
import com.pramod.inventory.ui.UIManagerConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends BaseFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginBtn;

    public LoginFrame() {
        super("Login - Inventory Management System");
        initializeFrame();
        initializeComponents();
        setupLayout();
        setVisible(true);
    }

    private void initializeFrame() {
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initializeComponents() {
        usernameField = UIUtils.createStyledTextField(15);
        passwordField = new JPasswordField(15);
        passwordField.setFont(StyleConfig.BODY_FONT);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(5, 8, 5, 8)
        ));

        loginBtn = UIUtils.createStyledButton("Login", StyleConfig.PRIMARY_COLOR);
        loginBtn.setPreferredSize(new Dimension(120, 35));
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        mainPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createFormPanel(), BorderLayout.CENTER);
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        JLabel titleLabel = new JLabel("Inventory Management System", SwingConstants.CENTER);
        titleLabel.setFont(StyleConfig.HEADING_FONT);
        titleLabel.setForeground(StyleConfig.PRIMARY_COLOR);

        JLabel subtitleLabel = new JLabel("Please login to continue", SwingConstants.CENTER);
        subtitleLabel.setFont(StyleConfig.BODY_FONT);
        subtitleLabel.setForeground(StyleConfig.TEXT_LIGHT_COLOR);
        subtitleLabel.setBorder(new EmptyBorder(5, 0, 15, 0));

        // Optional logo
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("/icons/login_icon.png"));
            JLabel logoLabel = new JLabel(new ImageIcon(logoIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH)));
            logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
            logoLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
            JPanel logoPanel = new JPanel(new BorderLayout());
            logoPanel.setBackground(StyleConfig.BACKGROUND_COLOR);
            logoPanel.add(logoLabel, BorderLayout.CENTER);
            headerPanel.add(logoPanel, BorderLayout.NORTH);
        } catch (Exception e) {
            System.out.println("Login icon not found, using text only");
        }

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        return headerPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(StyleConfig.BACKGROUND_COLOR);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(StyleConfig.BOLD_FONT);
        formPanel.add(userLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(StyleConfig.BOLD_FONT);
        formPanel.add(passLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        formPanel.add(passwordField, gbc);

        // Login button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 0, 0, 0);
        formPanel.add(loginBtn, gbc);

        // Action listeners
        loginBtn.addActionListener(e -> performLogin());
        usernameField.addActionListener(e -> performLogin());
        passwordField.addActionListener(e -> performLogin());

        return formPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(StyleConfig.BACKGROUND_COLOR);

        JLabel footerLabel = new JLabel("© 2024 Inventory Management System");
        footerLabel.setFont(StyleConfig.SMALL_FONT);
        footerLabel.setForeground(StyleConfig.TEXT_LIGHT_COLOR);

        footerPanel.add(footerLabel);
        return footerPanel;
    }

    private void performLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }

        loginBtn.setEnabled(false);
        loginBtn.setText("Logging in...");

        Timer timer = new Timer(500, e -> {
            if ("admin".equals(user) && "admin".equals(pass)) {
                dispose();
                new DashboardFrame("admin");
            } else if ("cashier".equals(user) && "cashier".equals(pass)) {
                dispose();
                new DashboardFrame("cashier");
            } else {
                showError("Invalid username or password");
                loginBtn.setEnabled(true);
                loginBtn.setText("Login");
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login Error", JOptionPane.ERROR_MESSAGE);
        passwordField.setText("");
        passwordField.requestFocus();
    }

    public static void main(String[] args) {
        UIManagerConfig.setup();
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
