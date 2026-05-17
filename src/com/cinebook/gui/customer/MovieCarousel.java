package com.cinebook.gui.customer;

import com.cinebook.model.Movie;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

/**
 * MovieCarousel — Auto-scrolling movie highlight banner.
 *
 * OOP Concepts:
 * - Encapsulation: private animation state
 * - Composition: contains Movie data
 * - Inheritance: extends JPanel
 */
public class MovieCarousel extends JPanel {

    private List<Movie> movies;
    private int currentIndex = 0;
    private float fadeAlpha  = 1.0f;
    private boolean fadingOut = false;

    private Timer carouselTimer;
    private Timer fadeTimer;

    private JLabel titleLabel;
    private JLabel genreLabel;
    private JLabel priceLabel;
    private JPanel dotsPanel;

    private static final Color BG    = new Color(20, 10, 30);
    private static final Color RED   = new Color(229, 9, 20);
    private static final Color WHITE = Color.WHITE;
    private static final Color GRAY  = new Color(160, 160, 180);

    public MovieCarousel(List<Movie> movies) {
        this.movies = movies;
        initComponents();
        if (!movies.isEmpty()) {
            startCarousel();
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(0, 160));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(RED, 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));

        // Left — film strip decoration
        JPanel leftPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(229, 9, 20, 40));
                for (int y = 10; y < getHeight(); y += 25) {
                    g2.fillRoundRect(5, y, 18, 15, 3, 3);
                }
            }
        };
        leftPanel.setBackground(new Color(15, 5, 25));
        leftPanel.setPreferredSize(new Dimension(35, 0));

        JLabel filmIcon = new JLabel("🎬");
        filmIcon.setFont(new Font("Arial", Font.PLAIN, 18));
        leftPanel.add(filmIcon);

        // Center — movie info
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 20, 4, 20);

        JLabel nowLabel = new JLabel("NOW SHOWING", SwingConstants.CENTER);
        nowLabel.setFont(new Font("Arial", Font.BOLD, 10));
        nowLabel.setForeground(RED);
       
        gbc.gridy = 0;
        centerPanel.add(nowLabel, gbc);

        titleLabel = new JLabel("", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(WHITE);
        gbc.gridy = 1;
        centerPanel.add(titleLabel, gbc);

        genreLabel = new JLabel("", SwingConstants.CENTER);
        genreLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        genreLabel.setForeground(GRAY);
        gbc.gridy = 2;
        centerPanel.add(genreLabel, gbc);

        priceLabel = new JLabel("", SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        priceLabel.setForeground(RED);
        gbc.gridy = 3;
        centerPanel.add(priceLabel, gbc);

        // Dots
        dotsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        dotsPanel.setOpaque(false);
        gbc.gridy = 4;
        gbc.insets = new Insets(8, 20, 4, 20);
        centerPanel.add(dotsPanel, gbc);

        // Right — film strip
        JPanel rightPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(229, 9, 20, 40));
                for (int y = 10; y < getHeight(); y += 25) {
                    g2.fillRoundRect(7, y, 18, 15, 3, 3);
                }
            }
        };
        rightPanel.setBackground(new Color(15, 5, 25));
        rightPanel.setPreferredSize(new Dimension(35, 0));

        add(leftPanel,   BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel,  BorderLayout.EAST);

        updateDisplay();
    }

    private void updateDisplay() {
        if (movies == null || movies.isEmpty()) return;

        Movie movie = movies.get(currentIndex);
        titleLabel.setText(movie.getTitle());
        genreLabel.setText(movie.getGenre() + "  •  " +
            movie.getDuration() + " min  •  " + movie.getRating());
        priceLabel.setText("Starting at ₱" + (int) movie.getPrice());

        // Update dots
        dotsPanel.removeAll();
        for (int i = 0; i < movies.size(); i++) {
            JLabel dot = new JLabel("●");
            dot.setFont(new Font("Arial", Font.PLAIN, i == currentIndex ? 14 : 10));
            dot.setForeground(i == currentIndex ? RED : new Color(80, 80, 100));
            dotsPanel.add(dot);
        }
        dotsPanel.revalidate();
        dotsPanel.repaint();
    }

    private void startCarousel() {
        // Auto-advance every 3 seconds
        carouselTimer = new Timer(3000, e -> startFade());
        carouselTimer.start();
    }

    private void startFade() {
        fadingOut = true;
        fadeTimer = new Timer(50, null);
        fadeTimer.addActionListener(e -> {
            if (fadingOut) {
                fadeAlpha -= 0.1f;
                if (fadeAlpha <= 0f) {
                    fadeAlpha = 0f;
                    fadingOut = false;
                    currentIndex = (currentIndex + 1) % movies.size();
                    updateDisplay();
                }
            } else {
                fadeAlpha += 0.1f;
                if (fadeAlpha >= 1f) {
                    fadeAlpha = 1f;
                    fadeTimer.stop();
                }
            }
            titleLabel.setForeground(new Color(255, 255, 255, Math.max(0,
                Math.min(255, (int)(fadeAlpha * 255)))));
            genreLabel.setForeground(new Color(160, 160, 180, Math.max(0,
                Math.min(255, (int)(fadeAlpha * 255)))));
            priceLabel.setForeground(new Color(229, 9, 20, Math.max(0,
                Math.min(255, (int)(fadeAlpha * 255)))));
        });
        fadeTimer.start();
    }

    public void stopCarousel() {
        if (carouselTimer != null) carouselTimer.stop();
        if (fadeTimer != null)     fadeTimer.stop();
    }
}