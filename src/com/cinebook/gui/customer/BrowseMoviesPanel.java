package com.cinebook.gui.customer;

import com.cinebook.dao.MovieDAO;
import com.cinebook.gui.MainFrame;
import com.cinebook.model.Movie;
import com.cinebook.model.Schedule;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;
import javax.swing.*;

/**
 * BrowseMoviesPanel — Customer view for browsing movies.
 *
 * OOP Concepts:
 * - Encapsulation: private fields and methods
 * - Composition: uses MovieDAO
 * - Inheritance: extends JPanel
 */
public class BrowseMoviesPanel extends JPanel {

    private MainFrame mainFrame;
    private MovieDAO movieDAO = new MovieDAO();
    private JPanel cardsContainer;
    private JTextField searchField;

    public BrowseMoviesPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    public void refresh() {
        loadMovieCards("");
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(15, 15, 25));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCardsArea(), BorderLayout.CENTER);
    }

    // ── Top bar ──────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 35));
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("🎬 Now Showing");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(229, 9, 20));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        searchField = new JTextField(15);
        searchField.setBackground(new Color(30, 30, 50));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 120)),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JButton searchBtn = makeButton("Search", new Color(229, 9, 20));
        searchBtn.addActionListener(e -> loadMovieCards(searchField.getText().trim()));
        searchField.addActionListener(e -> loadMovieCards(searchField.getText().trim()));

        JButton backBtn = makeButton("← Back", new Color(60, 60, 80));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.CUSTOMER));

        JLabel searchLabel = new JLabel("Search: ");
        searchLabel.setForeground(Color.WHITE);

        rightPanel.add(searchLabel);
        rightPanel.add(searchField);
        rightPanel.add(searchBtn);
        rightPanel.add(backBtn);

        top.add(title,      BorderLayout.WEST);
        top.add(rightPanel, BorderLayout.EAST);

        return top;
    }

    // ── Cards scrollable area ────────────────────────────────
    private JScrollPane buildCardsArea() {
        cardsContainer = new JPanel();
        cardsContainer.setBackground(new Color(15, 15, 25));
        cardsContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JScrollPane scroll = new JScrollPane(cardsContainer);
        scroll.setBackground(new Color(15, 15, 25));
        scroll.getViewport().setBackground(new Color(15, 15, 25));
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        return scroll;
    }

    // ── Load and display movie cards ─────────────────────────
    private void loadMovieCards(String keyword) {
        cardsContainer.removeAll();

        List<Movie> movies = keyword.isEmpty()
            ? movieDAO.getAllMovies()
            : movieDAO.searchMovies(keyword);

        if (movies.isEmpty()) {
            JLabel empty = new JLabel("No movies found.", SwingConstants.CENTER);
            empty.setForeground(new Color(150, 150, 150));
            empty.setFont(new Font("Arial", Font.PLAIN, 16));
            cardsContainer.setLayout(new BorderLayout());
            cardsContainer.add(empty, BorderLayout.CENTER);
        } else {
            // Responsive grid — 3 cards per row
            int cols = 3;
            int rows = (int) Math.ceil((double) movies.size() / cols);
            cardsContainer.setLayout(new GridLayout(rows, cols, 20, 20));
            for (Movie movie : movies) {
                cardsContainer.add(buildMovieCard(movie));
            }
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    // ── Individual movie card ────────────────────────────────
    private JPanel buildMovieCard(Movie movie) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(25, 25, 40));
        card.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 80), 1));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(220, 380));

        // ── Poster ──
        JLabel posterLabel = new JLabel("", SwingConstants.CENTER);
        posterLabel.setPreferredSize(new Dimension(220, 280));
        posterLabel.setBackground(new Color(15, 15, 25));
        posterLabel.setOpaque(true);

        String posterPath = movie.getPoster();
        if (posterPath != null && !posterPath.isEmpty() && new File(posterPath).exists()) {
            ImageIcon icon = new ImageIcon(posterPath);
            Image scaled = icon.getImage().getScaledInstance(220, 280, Image.SCALE_SMOOTH);
            posterLabel.setIcon(new ImageIcon(scaled));
        } else {
            posterLabel.setText("🎬");
            posterLabel.setFont(new Font("Arial", Font.PLAIN, 48));
            posterLabel.setForeground(new Color(229, 9, 20));
        }

        // ── Info panel ──
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(new Color(25, 25, 40));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 0, 2, 0);

        JLabel titleLabel = new JLabel(movie.getTitle(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 0;
        infoPanel.add(titleLabel, gbc);

        JLabel genreLabel = new JLabel(
            movie.getGenre() + " • " + movie.getRating(),
            SwingConstants.CENTER
        );
        genreLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        genreLabel.setForeground(new Color(150, 150, 150));
        gbc.gridy = 1;
        infoPanel.add(genreLabel, gbc);

        JLabel priceLabel = new JLabel(
            "₱" + String.format("%.0f", movie.getPrice()),
            SwingConstants.CENTER
        );
        priceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        priceLabel.setForeground(new Color(229, 9, 20));
        gbc.gridy = 2;
        infoPanel.add(priceLabel, gbc);

        // Book button
        JButton bookBtn = new JButton("BOOK NOW");
        bookBtn.setBackground(new Color(229, 9, 20));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFont(new Font("Arial", Font.BOLD, 12));
        bookBtn.setFocusPainted(false);
        bookBtn.setBorderPainted(false);
        bookBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bookBtn.addActionListener(e -> handleBooking(movie));
        gbc.gridy = 3;
        gbc.insets = new Insets(6, 0, 2, 0);
        infoPanel.add(bookBtn, gbc);

        card.add(posterLabel, BorderLayout.CENTER);
        card.add(infoPanel,   BorderLayout.SOUTH);

        // ── Hover effect ──
        Color normalBg  = new Color(25, 25, 40);
        Color hoverBg   = new Color(35, 35, 60);
        Color normalBorder = new Color(50, 50, 80);
        Color hoverBorder  = new Color(229, 9, 20);

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(hoverBg);
                infoPanel.setBackground(hoverBg);
                card.setBorder(BorderFactory.createLineBorder(hoverBorder, 2));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(normalBg);
                infoPanel.setBackground(normalBg);
                card.setBorder(BorderFactory.createLineBorder(normalBorder, 1));
            }
        });

        return card;
    }

    // ── Booking handler ──────────────────────────────────────
    private void handleBooking(Movie movie) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        SchedulePickerDialog dialog = new SchedulePickerDialog(parent, movie);
        dialog.setVisible(true);

        Schedule selected = dialog.getSelectedSchedule();
        if (selected != null) {
            mainFrame.showSeatSelection(selected, movie);
        }
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}