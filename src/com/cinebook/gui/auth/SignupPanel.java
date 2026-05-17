package com.cinebook.gui.auth;

import com.cinebook.gui.MainFrame;
import com.cinebook.utils.DBConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class SignupPanel extends JPanel {

    private JTextField nameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton signupButton;
    private JButton backButton;
    private JLabel messageLabel;

    private MainFrame mainFrame;

    public SignupPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(15, 15, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Create Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(new Color(229, 9, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Join CineBook today", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(180, 180, 180));
        gbc.gridy = 1;
        add(subtitleLabel, gbc);

        gbc.gridy = 2; gbc.gridwidth = 1; gbc.gridx = 0;
        add(makeLabel("Full Name:"), gbc);
        nameField = new JTextField(20);
        styleTextField(nameField);
        gbc.gridx = 1; add(nameField, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        add(makeLabel("Username:"), gbc);
        usernameField = new JTextField(20);
        styleTextField(usernameField);
        gbc.gridx = 1; add(usernameField, gbc);

        gbc.gridy = 4; gbc.gridx = 0;
        add(makeLabel("Password:"), gbc);
        passwordField = new JPasswordField(20);
        styleTextField(passwordField);
        gbc.gridx = 1; add(passwordField, gbc);

        gbc.gridy = 5; gbc.gridx = 0;
        add(makeLabel("Confirm Password:"), gbc);
        confirmPasswordField = new JPasswordField(20);
        styleTextField(confirmPasswordField);
        gbc.gridx = 1; add(confirmPasswordField, gbc);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setForeground(new Color(229, 9, 20));
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 2;
        add(messageLabel, gbc);

        signupButton = new JButton("CREATE ACCOUNT");
        styleButton(signupButton, new Color(229, 9, 20));
        gbc.gridy = 7; add(signupButton, gbc);

        backButton = new JButton("Back to Login");
        styleButton(backButton, new Color(40, 40, 60));
        gbc.gridy = 8; add(backButton, gbc);

        signupButton.addActionListener(e -> handleSignup());
        backButton.addActionListener(e -> mainFrame.showPanel(MainFrame.LOGIN));
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        return label;
    }

    private void styleTextField(JTextField field) {
        field.setBackground(new Color(30, 30, 50));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 120), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 40));
    }

    private void handleSignup() {
        String name     = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm  = new String(confirmPasswordField.getPassword()).trim();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showMessage("All fields are required.", false); return;
        }
        if (username.length() < 4) {
            showMessage("Username must be at least 4 characters.", false); return;
        }
        if (password.length() < 6) {
            showMessage("Password must be at least 6 characters.", false); return;
        }
        if (!password.equals(confirm)) {
            showMessage("Passwords do not match.", false); return;
        }

        String sql = "INSERT INTO users (name, username, password, role) VALUES (?, ?, ?, 'CUSTOMER')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, username);
            pstmt.setString(3, password);
            pstmt.executeUpdate();
            showMessage("Account created! Redirecting to login...", true);
            clearFields();
            Timer timer = new Timer(1500, e -> mainFrame.showPanel(MainFrame.LOGIN));
            timer.setRepeats(false);
            timer.start();
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                showMessage("Username already taken.", false);
            } else {
                showMessage("Error: " + e.getMessage(), false);
            }
        }
    }

    private void showMessage(String msg, boolean success) {
        messageLabel.setForeground(success ? new Color(0, 200, 100) : new Color(229, 9, 20));
        messageLabel.setText(msg);
    }

    public void clearFields() {
        nameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }
}