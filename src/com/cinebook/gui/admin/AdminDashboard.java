package com.cinebook.gui.admin;

import com.cinebook.gui.MainFrame;
import com.cinebook.session.SessionManager;
import java.awt.*;
import javax.swing.*;

public class AdminDashboard extends JPanel {

    private MainFrame mainFrame;
    private JLabel welcomeLabel;
    private JLabel welcomeTitle;

    public AdminDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(15, 15, 25));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildMainArea(),  BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
    }

    public void refresh() {
        if (SessionManager.getCurrentUser() != null) {
            String name = SessionManager.getCurrentUser().getName();
            welcomeLabel.setText("👤 " + name);
            welcomeTitle.setText("Welcome, Admin " + name + "!");
        }
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(20, 20, 35));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel logo = new JLabel("🎬 CineBook");
        logo.setFont(new Font("Arial", Font.BOLD, 22));
        logo.setForeground(new Color(229, 9, 20));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        welcomeLabel = new JLabel("👤 ");
        welcomeLabel.setForeground(new Color(180, 180, 180));
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(229, 9, 20));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> handleLogout());

        rightPanel.add(welcomeLabel);
        rightPanel.add(logoutBtn);

        topBar.add(logo,       BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(15, 15, 25));
        main.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        welcomeTitle = new JLabel("Welcome, Admin!", SwingConstants.CENTER);
        welcomeTitle.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeTitle.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Manage your cinema system below.",
            SwingConstants.CENTER
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(150, 150, 150));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        headerPanel.setOpaque(false);
        headerPanel.add(welcomeTitle);
        headerPanel.add(subtitle);

        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        cardsPanel.add(buildClickableCard("🎬", "Manage Movies",
            "Add, edit, delete movies", new Color(229, 9, 20),
            () -> mainFrame.showPanel(MainFrame.MOVIES)));

        cardsPanel.add(buildClickableCard("🗓️", "Manage Schedules",
            "Set showtimes and rooms", new Color(30, 90, 200),
            () -> mainFrame.showPanel(MainFrame.SCHEDULES)));

        cardsPanel.add(buildClickableCard("📊", "Reports",
            "Sales and analytics", new Color(40, 160, 80),
            () -> mainFrame.showPanel(MainFrame.REPORTS)));

        cardsPanel.add(buildClickableCard("👥", "Manage Users",
            "View registered customers", new Color(160, 80, 200),
            () -> mainFrame.showPanel(MainFrame.MANAGE_USERS)));

        main.add(headerPanel, BorderLayout.NORTH);
        main.add(cardsPanel,  BorderLayout.CENTER);

        return main;
    }

    private JPanel buildClickableCard(String icon, String title,
                                    String desc, Color accentColor,
                                    Runnable onClick) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(25, 25, 40));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor, 1),
            BorderFactory.createEmptyBorder(25, 15, 25, 15)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        gbc.gridy = 0;
        card.add(iconLabel, gbc);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1;
        card.add(titleLabel, gbc);

        JLabel descLabel = new JLabel(
            "<html><div style='text-align:center'>" + desc + "</div></html>",
            SwingConstants.CENTER
        );
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setForeground(new Color(150, 150, 150));
        gbc.gridy = 2;
        card.add(descLabel, gbc);

        // Single MouseAdapter handles hover AND click
        java.awt.event.MouseAdapter adapter = new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(35, 35, 55));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(accentColor, 2),
                    BorderFactory.createEmptyBorder(25, 15, 25, 15)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(25, 25, 40));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(accentColor, 1),
                    BorderFactory.createEmptyBorder(25, 15, 25, 15)
                ));
            }
            public void mouseClicked(java.awt.event.MouseEvent e) {
                onClick.run();
            }
        };

        // Add listener to card AND all its children
        card.addMouseListener(adapter);
        for (Component child : card.getComponents()) {
            child.addMouseListener(adapter);
        }

        return card;
    }

    private JPanel buildBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(new Color(20, 20, 35));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JLabel status = new JLabel("CineBook v1.0  •  Logged in as Admin");
        status.setForeground(new Color(100, 100, 120));
        status.setFont(new Font("Arial", Font.PLAIN, 11));

        bottom.add(status);
        return bottom;
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            mainFrame.showPanel(MainFrame.LOGIN);
        }
    }
}