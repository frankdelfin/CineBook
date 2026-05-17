package com.cinebook.gui;

import java.awt.*;
import javax.swing.*;

/**
 * LoadingScreen — Animated splash screen on startup.
 */
public class LoadingScreen extends JFrame {

    private int        progress = 0;
    private JProgressBar progressBar;
    private JLabel       statusLabel;
    private Timer        animTimer;

    private static final Color BG   = new Color(10, 10, 20);
    private static final Color RED  = new Color(229, 9, 20);
    private static final Color GRAY = new Color(120, 120, 140);

    public LoadingScreen() {
        setUndecorated(true);
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(BG);
        main.setBorder(BorderFactory.createLineBorder(RED, 2));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx  = 0;
        gbc.fill   = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 60, 10, 60);

        // Logo
        JLabel logo = new JLabel("🎬 CineBook", SwingConstants.CENTER);
        logo.setFont(new Font("Arial", Font.BOLD, 42));
        logo.setForeground(RED);
        gbc.gridy = 0;
        main.add(logo, gbc);

        // Tagline
        JLabel tagline = new JLabel(
            "Cinema Ticket Booking System",
            SwingConstants.CENTER
        );
        tagline.setFont(new Font("Arial", Font.PLAIN, 14));
        tagline.setForeground(GRAY);
        gbc.gridy = 1;
        main.add(tagline, gbc);

        // Spacer
        gbc.gridy = 2;
        main.add(Box.createVerticalStrut(15), gbc);

        // Progress bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setBackground(new Color(30, 30, 50));
        progressBar.setForeground(RED);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(0, 8));
        gbc.gridy = 3;
        main.add(progressBar, gbc);

        // Status
        statusLabel = new JLabel("Initializing...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(GRAY);
        gbc.gridy = 4;
        main.add(statusLabel, gbc);

        // Version
        JLabel version = new JLabel(
            "v1.0  •  Built with Java Swing + SQLite",
            SwingConstants.CENTER
        );
        version.setFont(new Font("Arial", Font.PLAIN, 11));
        version.setForeground(new Color(60, 60, 80));
        gbc.gridy = 5;
        gbc.insets = new Insets(20, 60, 10, 60);
        main.add(version, gbc);

        setContentPane(main);
    }

    public void startProgress() {
        String[] statuses = {
            "Connecting to database...",
            "Loading movies...",
            "Preparing schedules...",
            "Setting up seats...",
            "Almost ready..."
        };

        animTimer = new Timer(30, null);
        animTimer.addActionListener(e -> {
            progress += 2;
            progressBar.setValue(progress);
            int idx = Math.min(progress / 20, statuses.length - 1);
            statusLabel.setText(statuses[idx]);
            if (progress >= 100) {
                animTimer.stop();
            }
        });
        animTimer.start();
    }
}