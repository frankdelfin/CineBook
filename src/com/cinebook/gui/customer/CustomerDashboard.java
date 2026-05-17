package com.cinebook.gui.customer;

import com.cinebook.dao.MovieDAO;
import com.cinebook.gui.MainFrame;
import com.cinebook.model.Movie;
import com.cinebook.session.SessionManager;
import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * CustomerDashboard — Main panel for logged-in customers.
 *
 * OOP Concepts:
 * - Encapsulation: private fields and methods
 * - Composition: composed of carousel, cards, top/bottom bars
 * - Inheritance: extends JPanel
 */
public class CustomerDashboard extends JPanel {

    private MainFrame    mainFrame;
    private MovieDAO     movieDAO = new MovieDAO();
    private JLabel       welcomeLabel;
    private JLabel       welcomeTitle;
    private MovieCarousel carousel;
    private JPanel       carouselContainer;

    public CustomerDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    public void refresh() {
        if (SessionManager.getCurrentUser() != null) {
            String name = SessionManager.getCurrentUser().getName();
            welcomeLabel.setText("👤 " + name);
            welcomeTitle.setText("Welcome back, " + name + "!");
        }
        refreshCarousel();
    }

    private void refreshCarousel() {
        if (carouselContainer == null) return;
        carouselContainer.removeAll();
        if (carousel != null) carousel.stopCarousel();

        List<Movie> movies = movieDAO.getAllMovies();
        if (!movies.isEmpty()) {
            carousel = new MovieCarousel(movies);
            carouselContainer.add(carousel, BorderLayout.CENTER);
        }
        carouselContainer.revalidate();
        carouselContainer.repaint();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(15, 15, 25));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildMainArea(),  BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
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
        JPanel main = new JPanel(new BorderLayout(0, 15));
        main.setBackground(new Color(15, 15, 25));
        main.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Welcome header
        welcomeTitle = new JLabel("Welcome back!", SwingConstants.CENTER);
        welcomeTitle.setFont(new Font("Arial", Font.BOLD, 22));
        welcomeTitle.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "What would you like to do today?",
            SwingConstants.CENTER
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(150, 150, 150));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        headerPanel.setOpaque(false);
        headerPanel.add(welcomeTitle);
        headerPanel.add(subtitle);

        // Carousel container
        carouselContainer = new JPanel(new BorderLayout());
        carouselContainer.setBackground(new Color(15, 15, 25));
        carouselContainer.setBorder(
            BorderFactory.createEmptyBorder(15, 0, 15, 0)
        );

        // Menu cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsPanel.setOpaque(false);

        cardsPanel.add(buildMenuCard("🎥", "Browse Movies",
            "See what's showing now",
            new Color(229, 9, 20),
            () -> mainFrame.showPanel(MainFrame.BROWSE_MOVIES)));

        cardsPanel.add(buildMenuCard("🎟️", "My Bookings",
            "View your ticket history",
            new Color(30, 90, 200),
            () -> mainFrame.showPanel(MainFrame.MY_BOOKINGS)));

        cardsPanel.add(buildMenuCard("👤", "My Profile",
            "Manage your account",
            new Color(40, 160, 80),
            () -> mainFrame.showPanel(MainFrame.MY_PROFILE)));

        main.add(headerPanel,       BorderLayout.NORTH);
        main.add(carouselContainer, BorderLayout.CENTER);
        main.add(cardsPanel,        BorderLayout.SOUTH);

        return main;
    }

    private JPanel buildMenuCard(String icon, String title,
                                  String desc, Color accent,
                                  Runnable onClick) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(25, 25, 40));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1),
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 32));
        gbc.gridy = 0; card.add(iconLabel, gbc);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 1; card.add(titleLabel, gbc);

        JLabel descLabel = new JLabel(
            "<html><div style='text-align:center'>" + desc + "</div></html>",
            SwingConstants.CENTER
        );
        descLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        descLabel.setForeground(new Color(150, 150, 150));
        gbc.gridy = 2; card.add(descLabel, gbc);

        // Hover + click
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                onClick.run();
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(35, 35, 55));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(accent, 2),
                    BorderFactory.createEmptyBorder(20, 15, 20, 15)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(25, 25, 40));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(accent, 1),
                    BorderFactory.createEmptyBorder(20, 15, 20, 15)
                ));
            }
        });

        return card;
    }

    private JPanel buildBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(new Color(20, 20, 35));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JLabel status = new JLabel(
            "CineBook v1.0  •  Logged in as Customer"
        );
        status.setForeground(new Color(100, 100, 120));
        status.setFont(new Font("Arial", Font.PLAIN, 11));
        bottom.add(status);
        return bottom;
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this, "Are you sure you want to logout?",
            "Logout", JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (carousel != null) carousel.stopCarousel();
            SessionManager.logout();
            mainFrame.showPanel(MainFrame.LOGIN);
        }
    }
}