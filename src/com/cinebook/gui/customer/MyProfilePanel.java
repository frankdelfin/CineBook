package com.cinebook.gui.customer;

import com.cinebook.dao.UserDAO;
import com.cinebook.model.User;
import com.cinebook.session.SessionManager;
import com.cinebook.gui.MainFrame;
import com.cinebook.utils.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * MyProfilePanel — Lets customer view and update their profile.
 *
 * OOP Concepts:
 * - Encapsulation: private fields and methods
 * - Composition: uses SessionManager and DBConnection
 * - Inheritance: extends JPanel
 */
public class MyProfilePanel extends JPanel {

    private MainFrame mainFrame;

    private JLabel    usernameValueLabel;
    private JLabel    roleValueLabel;
    private JTextField nameField;
    private JPasswordField currentPassField;
    private JPasswordField newPassField;
    private JPasswordField confirmPassField;
    private JLabel    messageLabel;

    private static final Color BG      = new Color(15, 15, 25);
    private static final Color CARD_BG = new Color(25, 25, 40);
    private static final Color ACCENT  = new Color(40, 160, 80);

    public MyProfilePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    public void refresh() {
        loadProfile();
        messageLabel.setText("");
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTopBar(),   BorderLayout.NORTH);
        add(buildCenter(),   BorderLayout.CENTER);
    }

    // ── Top bar ──────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 35));
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("👤 My Profile");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        title.setForeground(ACCENT);

        JButton backBtn = new JButton("← Back");
        backBtn.setBackground(new Color(60, 60, 80));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(new Font("Arial", Font.BOLD, 13));
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setPreferredSize(new Dimension(100, 35));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.CUSTOMER));

        top.add(title,   BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);
        return top;
    }

    // ── Center — two cards side by side ──────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new GridLayout(1, 2, 20, 0));
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        center.add(buildInfoCard());
        center.add(buildPasswordCard());

        return center;
    }

    // ── Account info card ─────────────────────────────────────
    private JPanel buildInfoCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // Card title
        JLabel cardTitle = new JLabel("Account Information", SwingConstants.CENTER);
        cardTitle.setFont(new Font("Arial", Font.BOLD, 16));
        cardTitle.setForeground(ACCENT);
        gbc.gridy = 0;
        card.add(cardTitle, gbc);

        // Avatar
        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        avatar.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        gbc.gridy = 1;
        card.add(avatar, gbc);

        // Username (read only)
        gbc.gridy = 2;
        card.add(makeInfoLabel("Username:"), gbc);
        usernameValueLabel = new JLabel("", SwingConstants.CENTER);
        usernameValueLabel.setFont(new Font("Arial", Font.BOLD, 15));
        usernameValueLabel.setForeground(Color.WHITE);
        gbc.gridy = 3;
        card.add(usernameValueLabel, gbc);

        // Role (read only)
        gbc.gridy = 4;
        card.add(makeInfoLabel("Role:"), gbc);
        roleValueLabel = new JLabel("", SwingConstants.CENTER);
        roleValueLabel.setFont(new Font("Arial", Font.BOLD, 14));
        roleValueLabel.setForeground(new Color(30, 90, 200));
        gbc.gridy = 5;
        card.add(roleValueLabel, gbc);

        // Name (editable)
        gbc.gridy = 6;
        card.add(makeInfoLabel("Full Name:"), gbc);
        nameField = new JTextField();
        styleField(nameField);
        gbc.gridy = 7;
        card.add(nameField, gbc);

        // Save name button
        JButton saveNameBtn = makeButton("Save Name", ACCENT);
        saveNameBtn.addActionListener(e -> handleSaveName());
        gbc.gridy = 8;
        gbc.insets = new Insets(15, 0, 8, 0);
        card.add(saveNameBtn, gbc);

        return card;
    }

    // ── Change password card ──────────────────────────────────
    private JPanel buildPasswordCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(30, 90, 200), 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // Card title
        JLabel cardTitle = new JLabel("Change Password", SwingConstants.CENTER);
        cardTitle.setFont(new Font("Arial", Font.BOLD, 16));
        cardTitle.setForeground(new Color(30, 90, 200));
        gbc.gridy = 0;
        card.add(cardTitle, gbc);

        // Lock icon
        JLabel lockIcon = new JLabel("🔒", SwingConstants.CENTER);
        lockIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        lockIcon.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        gbc.gridy = 1;
        card.add(lockIcon, gbc);

        // Current password
        gbc.gridy = 2;
        card.add(makeInfoLabel("Current Password:"), gbc);
        currentPassField = new JPasswordField();
        styleField(currentPassField);
        gbc.gridy = 3;
        card.add(currentPassField, gbc);

        // New password
        gbc.gridy = 4;
        card.add(makeInfoLabel("New Password:"), gbc);
        newPassField = new JPasswordField();
        styleField(newPassField);
        gbc.gridy = 5;
        card.add(newPassField, gbc);

        // Confirm password
        gbc.gridy = 6;
        card.add(makeInfoLabel("Confirm New Password:"), gbc);
        confirmPassField = new JPasswordField();
        styleField(confirmPassField);
        gbc.gridy = 7;
        card.add(confirmPassField, gbc);

        // Message label
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        messageLabel.setForeground(new Color(229, 9, 20));
        gbc.gridy = 8;
        card.add(messageLabel, gbc);

        // Change password button
        JButton changePassBtn = makeButton("Change Password",
            new Color(30, 90, 200));
        changePassBtn.addActionListener(e -> handleChangePassword());
        gbc.gridy = 9;
        gbc.insets = new Insets(15, 0, 8, 0);
        card.add(changePassBtn, gbc);

        return card;
    }

    // ── Load profile data ─────────────────────────────────────
    private void loadProfile() {
        User user = SessionManager.getCurrentUser();
        if (user == null) return;

        usernameValueLabel.setText(user.getUsername());
        roleValueLabel.setText(user.getRole());
        nameField.setText(user.getName());
        currentPassField.setText("");
        newPassField.setText("");
        confirmPassField.setText("");
    }

    // ── Save name ─────────────────────────────────────────────
    private void handleSaveName() {
        String newName = nameField.getText().trim();
        if (newName.isEmpty()) {
            showMessage("Name cannot be empty.", false);
            return;
        }

        User user = SessionManager.getCurrentUser();
        String sql = "UPDATE users SET name = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newName);
            pstmt.setInt(2, user.getUserId());
            pstmt.executeUpdate();
            user.setName(newName);
            showMessage("Name updated successfully!", true);
        } catch (SQLException e) {
            showMessage("Error: " + e.getMessage(), false);
        }
    }

    // ── Change password ───────────────────────────────────────
    private void handleChangePassword() {
        String current = new String(currentPassField.getPassword()).trim();
        String newPass = new String(newPassField.getPassword()).trim();
        String confirm = new String(confirmPassField.getPassword()).trim();

        User user = SessionManager.getCurrentUser();

        if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
            showMessage("All password fields are required.", false);
            return;
        }
        if (!current.equals(user.getPassword())) {
            showMessage("Current password is incorrect.", false);
            return;
        }
        if (newPass.length() < 6) {
            showMessage("New password must be at least 6 characters.", false);
            return;
        }
        if (!newPass.equals(confirm)) {
            showMessage("Passwords do not match.", false);
            return;
        }

        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPass);
            pstmt.setInt(2, user.getUserId());
            pstmt.executeUpdate();
            user.setPassword(newPass);
            currentPassField.setText("");
            newPassField.setText("");
            confirmPassField.setText("");
            showMessage("Password changed successfully!", true);
        } catch (SQLException e) {
            showMessage("Error: " + e.getMessage(), false);
        }
    }

    // ── Helpers ──────────────────────────────────────────────
    private void showMessage(String msg, boolean success) {
        messageLabel.setForeground(success
            ? new Color(40, 160, 80)
            : new Color(229, 9, 20));
        messageLabel.setText(msg);
    }

    private JLabel makeInfoLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(new Color(150, 150, 150));
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        return label;
    }

    private void styleField(JTextField field) {
        field.setBackground(new Color(30, 30, 50));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 120)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 40));
        return btn;
    }
}