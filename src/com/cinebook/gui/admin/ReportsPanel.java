package com.cinebook.gui.admin;

import com.cinebook.dao.BookingDAO;
import com.cinebook.dao.MovieDAO;
import com.cinebook.model.Booking;
import com.cinebook.model.Movie;
import com.cinebook.gui.MainFrame;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * ReportsPanel — Admin analytics and reports dashboard.
 *
 * OOP Concepts:
 * - Encapsulation: private fields and methods
 * - Composition: uses BookingDAO and MovieDAO
 * - Single Responsibility: only handles reporting
 */
public class ReportsPanel extends JPanel {

    private MainFrame  mainFrame;
    private BookingDAO bookingDAO = new BookingDAO();
    private MovieDAO   movieDAO   = new MovieDAO();

    // Stat cards
    private JLabel totalRevenueLabel;
    private JLabel totalBookingsLabel;
    private JLabel totalMoviesLabel;
    private JLabel avgRevenueLabel;

    // Table
    private DefaultTableModel tableModel;

    private static final Color BG       = new Color(15, 15, 25);
    private static final Color CARD_BG  = new Color(25, 25, 40);
    private static final Color ACCENT   = new Color(229, 9, 20);

    public ReportsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    public void refresh() {
        loadStats();
        loadRecentBookings();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTopBar(),     BorderLayout.NORTH);
        add(buildMainArea(),   BorderLayout.CENTER);
    }

    // ── Top bar ──────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 35));
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("📊 Reports & Analytics");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(40, 160, 80));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        JButton refreshBtn = makeButton("🔄 Refresh", new Color(30, 90, 200));
        refreshBtn.addActionListener(e -> refresh());

        JButton backBtn = makeButton("← Back", new Color(60, 60, 80));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.ADMIN));

        rightPanel.add(refreshBtn);
        rightPanel.add(backBtn);

        top.add(title,      BorderLayout.WEST);
        top.add(rightPanel, BorderLayout.EAST);
        return top;
    }

    // ── Main area ─────────────────────────────────────────────
    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout(0, 15));
        main.setBackground(BG);

        main.add(buildStatCards(),      BorderLayout.NORTH);
        main.add(buildBottomSection(),  BorderLayout.CENTER);

        return main;
    }

    // ── Stat cards row ────────────────────────────────────────
    private JPanel buildStatCards() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setBackground(BG);
        cards.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        totalRevenueLabel  = new JLabel("₱0",        SwingConstants.CENTER);
        totalBookingsLabel = new JLabel("0",          SwingConstants.CENTER);
        totalMoviesLabel   = new JLabel("0",          SwingConstants.CENTER);
        avgRevenueLabel    = new JLabel("₱0",         SwingConstants.CENTER);

        cards.add(buildStatCard("💰 Total Revenue",
            totalRevenueLabel,  new Color(229, 9, 20)));
        cards.add(buildStatCard("🎟️ Total Bookings",
            totalBookingsLabel, new Color(30, 90, 200)));
        cards.add(buildStatCard("🎬 Movies Listed",
            totalMoviesLabel,   new Color(40, 160, 80)));
        cards.add(buildStatCard("📈 Avg per Booking",
            avgRevenueLabel,    new Color(180, 120, 0)));

        return cards;
    }

    private JPanel buildStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1),
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(160, 160, 160));
        gbc.gridy = 0;
        card.add(titleLabel, gbc);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(accent);
        gbc.gridy = 1;
        card.add(valueLabel, gbc);

        return card;
    }

    // ── Bottom section: popular movies + recent bookings ──────
    private JPanel buildBottomSection() {
        JPanel bottom = new JPanel(new GridLayout(1, 2, 15, 0));
        bottom.setBackground(BG);

        bottom.add(buildPopularMoviesPanel());
        bottom.add(buildRecentBookingsPanel());

        return bottom;
    }

    // ── Popular movies panel ──────────────────────────────────
    private JPanel buildPopularMoviesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(40, 160, 80), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("🏆 Most Booked Movies", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setForeground(new Color(40, 160, 80));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Build popular movies from bookings
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(CARD_BG);

        List<Booking> allBookings = bookingDAO.getAllBookings();
        Map<String, Integer> movieCount = new LinkedHashMap<>();

        for (Booking b : allBookings) {
            movieCount.merge(b.getMovieTitle(), 1, Integer::sum);
        }

        // Sort by count descending
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(movieCount.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        if (sorted.isEmpty()) {
            JLabel empty = new JLabel("No bookings yet.", SwingConstants.CENTER);
            empty.setForeground(new Color(120, 120, 120));
            empty.setFont(new Font("Arial", Font.PLAIN, 13));
            listPanel.add(empty);
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : sorted) {
                if (rank > 5) break;
                JPanel row = buildMovieRankRow(rank, entry.getKey(), entry.getValue());
                listPanel.add(row);
                listPanel.add(Box.createVerticalStrut(8));
                rank++;
            }
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CARD_BG);

        panel.add(title,  BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMovieRankRow(int rank, String title, int count) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(new Color(30, 30, 50));
        row.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        String medal = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : rank + ".";
        JLabel rankLabel = new JLabel(medal);
        rankLabel.setFont(new Font("Arial", Font.BOLD, 14));
        rankLabel.setForeground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        titleLabel.setForeground(Color.WHITE);

        JLabel countLabel = new JLabel(count + " bookings");
        countLabel.setFont(new Font("Arial", Font.BOLD, 12));
        countLabel.setForeground(new Color(40, 160, 80));

        row.add(rankLabel,  BorderLayout.WEST);
        row.add(titleLabel, BorderLayout.CENTER);
        row.add(countLabel, BorderLayout.EAST);
        return row;
    }

    // ── Recent bookings table ─────────────────────────────────
    private JPanel buildRecentBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(30, 90, 200), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("📋 Recent Bookings", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setForeground(new Color(30, 90, 200));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        String[] columns = {"#", "Movie", "Seat", "Type", "Price", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setBackground(new Color(20, 20, 35));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(40, 40, 60));
        table.setSelectionBackground(new Color(30, 90, 200));
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setBackground(new Color(20, 20, 35));
        table.getTableHeader().setForeground(new Color(180, 180, 180));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(45);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(50);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(20, 20, 35));

        panel.add(title,  BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Load data ─────────────────────────────────────────────
    private void loadStats() {
        double revenue      = bookingDAO.getTotalRevenue();
        int    bookings     = bookingDAO.getTotalBookings();
        int    moviesCount  = movieDAO.getAllMovies().size();
        double avg          = bookings > 0 ? revenue / bookings : 0;

        totalRevenueLabel.setText("₱" + String.format("%,.0f", revenue));
        totalBookingsLabel.setText(String.valueOf(bookings));
        totalMoviesLabel.setText(String.valueOf(moviesCount));
        avgRevenueLabel.setText("₱" + String.format("%,.0f", avg));
    }

    private void loadRecentBookings() {
        tableModel.setRowCount(0);
        List<Booking> bookings = bookingDAO.getAllBookings();

        // Show most recent 20
        int limit = Math.min(bookings.size(), 20);
        for (int i = 0; i < limit; i++) {
            Booking b = bookings.get(i);
            tableModel.addRow(new Object[]{
                b.getBookingId(),
                b.getMovieTitle(),
                b.getSeatNumber(),
                b.getSeatType(),
                "₱" + (int) b.getTotalPrice(),
                b.getBookingDate().substring(0, 10)
            });
        }
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}