package com.cinebook.gui.auth;

import com.cinebook.dao.UserDAO;
import com.cinebook.gui.MainFrame;
import com.cinebook.model.Admin;
import com.cinebook.model.User;
import com.cinebook.session.SessionManager;
import java.awt.*;
import javax.swing.*;

public class LoginPanel extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton signupButton;
    private JLabel messageLabel;

    private UserDAO userDAO = new UserDAO();
    private MainFrame mainFrame;

    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(15, 15, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("🎬 CineBook", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(229, 9, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titleLabel, gbc);

        JLabel subtitleLabel = new JLabel("Cinema Ticket Booking System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(180, 180, 180));
        gbc.gridy = 1;
        add(subtitleLabel, gbc);

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 2; gbc.gridwidth = 1; gbc.gridx = 0;
        add(usernameLabel, gbc);

        usernameField = new JTextField(20);
        styleTextField(usernameField);
        gbc.gridx = 1;
        add(usernameField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(Color.WHITE);
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 3; gbc.gridx = 0;
        add(passwordLabel, gbc);

        passwordField = new JPasswordField(20);
        styleTextField(passwordField);
        gbc.gridx = 1;
        add(passwordField, gbc);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setForeground(new Color(229, 9, 20));
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        add(messageLabel, gbc);

        loginButton = new JButton("LOGIN");
        styleButton(loginButton, new Color(229, 9, 20));
        gbc.gridy = 5;
        add(loginButton, gbc);

        signupButton = new JButton("Create Account");
        styleButton(signupButton, new Color(40, 40, 60));
        gbc.gridy = 6;
        add(signupButton, gbc);

        loginButton.addActionListener(e -> handleLogin());
        signupButton.addActionListener(e -> mainFrame.showPanel(MainFrame.SIGNUP));
        passwordField.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Please enter username and password.", false);
            return;
        }

        User user = userDAO.login(username, password);

        if (user != null) {
            SessionManager.login(user);
            showMessage("Welcome, " + user.getName() + "!", true);

            // Navigate based on role
            if (user instanceof Admin) {
                mainFrame.showPanel(MainFrame.ADMIN);
            } else {
                mainFrame.showPanel(MainFrame.CUSTOMER);
            }
        } else {
            showMessage("Invalid username or password.", false);
        }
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

    private void showMessage(String msg, boolean success) {
        messageLabel.setForeground(success ? new Color(0, 200, 100) : new Color(229, 9, 20));
        messageLabel.setText(msg);
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        messageLabel.setText("");
    }
}