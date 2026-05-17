package com.cinebook.gui.customer;

import com.cinebook.dao.BookingDAO;
import com.cinebook.model.Booking;
import com.cinebook.session.SessionManager;
import com.cinebook.gui.MainFrame;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * MyBookingsPanel — Shows all bookings for the logged-in customer.
 *
 * OOP Concepts:
 * - Encapsulation: private fields and methods
 * - Composition: uses BookingDAO
 * - Inheritance: extends JPanel
 */
public class MyBookingsPanel extends JPanel {

    private MainFrame  mainFrame;
    private BookingDAO bookingDAO = new BookingDAO();

    private DefaultTableModel tableModel;
    private JLabel totalBookingsLabel;
    private JLabel totalSpentLabel;

    private static final Color BG      = new Color(15, 15, 25);
    private static final Color CARD_BG = new Color(25, 25, 40);
    private static final Color ACCENT  = new Color(229, 9, 20);

    public MyBookingsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    public void refresh() {
        loadBookings();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTopBar(),   BorderLayout.NORTH);
        add(buildStats(),    BorderLayout.CENTER);
    }

    // ── Top bar ──────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 35));
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("🎟️ My Bookings");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        title.setForeground(new Color(30, 90, 200));

        JButton backBtn = makeButton("← Back", new Color(60, 60, 80));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.CUSTOMER));

        top.add(title,   BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);
        return top;
    }

    // ── Stats + Table ─────────────────────────────────────────
    private JPanel buildStats() {
        JPanel main = new JPanel(new BorderLayout(0, 15));
        main.setBackground(BG);

        // Stat cards
        JPanel statsRow = new JPanel(new GridLayout(1, 2, 15, 0));
        statsRow.setBackground(BG);
        statsRow.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        totalBookingsLabel = new JLabel("0", SwingConstants.CENTER);
        totalSpentLabel    = new JLabel("₱0", SwingConstants.CENTER);

        statsRow.add(buildStatCard("🎟️ Total Bookings",
            totalBookingsLabel, new Color(30, 90, 200)));
        statsRow.add(buildStatCard("💰 Total Spent",
            totalSpentLabel, ACCENT));

        // Table
        JPanel tablePanel = buildTablePanel();

        main.add(statsRow,   BorderLayout.NORTH);
        main.add(tablePanel, BorderLayout.CENTER);

        return main;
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
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(160, 160, 160));
        gbc.gridy = 0;
        card.add(titleLabel, gbc);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(accent);
        gbc.gridy = 1;
        card.add(valueLabel, gbc);

        return card;
    }

    // ── Bookings table ────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);

        JLabel tableTitle = new JLabel("Booking History");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 15));
        tableTitle.setForeground(Color.WHITE);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));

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
        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(new Color(20, 20, 35));
        table.getTableHeader().setForeground(new Color(180, 180, 180));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(50, 50, 80))
        );

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setForeground(Color.WHITE);
                setHorizontalAlignment(col == 0 ? CENTER : LEFT);
                if (!sel) {
                    setBackground(row % 2 == 0
                        ? new Color(20, 20, 35)
                        : new Color(25, 25, 42));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 60)));
        scroll.getViewport().setBackground(new Color(20, 20, 35));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Empty state label
        JLabel emptyLabel = new JLabel(
            "No bookings yet — go book a movie!",
            SwingConstants.CENTER
        );
        emptyLabel.setForeground(new Color(100, 100, 120));
        emptyLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(tableTitle, BorderLayout.NORTH);
        panel.add(scroll,     BorderLayout.CENTER);

        return panel;
    }

    // ── Load bookings for current user ────────────────────────
    private void loadBookings() {
        tableModel.setRowCount(0);

        if (SessionManager.getCurrentUser() == null) return;

        int userId = SessionManager.getCurrentUser().getUserId();
        List<Booking> bookings = bookingDAO.getBookingsByUser(userId);

        double totalSpent = 0;

        for (Booking b : bookings) {
            tableModel.addRow(new Object[]{
                b.getBookingId(),
                b.getMovieTitle(),
                b.getSeatNumber(),
                b.getSeatType(),
                "₱" + (int) b.getTotalPrice(),
                b.getBookingDate()
            });
            totalSpent += b.getTotalPrice();
        }

        totalBookingsLabel.setText(String.valueOf(bookings.size()));
        totalSpentLabel.setText("₱" + String.format("%,.0f", totalSpent));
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