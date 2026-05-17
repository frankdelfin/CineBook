package com.cinebook.gui.admin;

import com.cinebook.utils.DBConnection;
import com.cinebook.gui.MainFrame;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ManageUsersPanel — Admin view for managing registered users.
 *
 * OOP Concepts:
 * - Encapsulation: private fields and methods
 * - Composition: uses DBConnection directly
 * - Inheritance: extends JPanel
 */
public class ManageUsersPanel extends JPanel {

    private MainFrame mainFrame;
    private DefaultTableModel tableModel;
    private JLabel totalUsersLabel;
    private JLabel totalCustomersLabel;
    private JLabel totalAdminsLabel;
    private JTextField searchField;

    private static final Color BG      = new Color(15, 15, 25);
    private static final Color CARD_BG = new Color(25, 25, 40);
    private static final Color ACCENT  = new Color(160, 80, 200);

    public ManageUsersPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    public void refresh() {
        loadUsers("");
        loadStats();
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

        JLabel title = new JLabel("👥 Manage Users");
        title.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        title.setForeground(ACCENT);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        searchField = new JTextField(15);
        searchField.setBackground(new Color(30, 30, 50));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 120)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        JButton searchBtn = makeButton("Search", new Color(30, 90, 200));
        searchBtn.addActionListener(e -> loadUsers(searchField.getText().trim()));
        searchField.addActionListener(e -> loadUsers(searchField.getText().trim()));

        JButton backBtn = makeButton("← Back", new Color(60, 60, 80));
        backBtn.setPreferredSize(new Dimension(100, 35));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.ADMIN));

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

    // ── Center ────────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(BG);

        center.add(buildStatCards(), BorderLayout.NORTH);
        center.add(buildTablePanel(), BorderLayout.CENTER);

        return center;
    }

    // ── Stat cards ────────────────────────────────────────────
    private JPanel buildStatCards() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 0));
        cards.setBackground(BG);
        cards.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        totalUsersLabel     = new JLabel("0", SwingConstants.CENTER);
        totalCustomersLabel = new JLabel("0", SwingConstants.CENTER);
        totalAdminsLabel    = new JLabel("0", SwingConstants.CENTER);

        cards.add(buildStatCard("👥 Total Users",
            totalUsersLabel,     ACCENT));
        cards.add(buildStatCard("🎬 Customers",
            totalCustomersLabel, new Color(30, 90, 200)));
        cards.add(buildStatCard("🔑 Admins",
            totalAdminsLabel,    new Color(229, 9, 20)));

        return cards;
    }

    private JPanel buildStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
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

    // ── Users table ───────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);

        JLabel tableTitle = new JLabel("Registered Users");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 15));
        tableTitle.setForeground(Color.WHITE);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));

        String[] columns = {"ID", "Full Name", "Username", "Role", "Action"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setBackground(new Color(20, 20, 35));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(40, 40, 60));
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(new Color(20, 20, 35));
        table.getTableHeader().setForeground(new Color(180, 180, 180));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);

        // Role color renderer
        table.getColumnModel().getColumn(3).setCellRenderer(
            new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t,
                        Object val, boolean sel, boolean foc, int row, int col) {
                    super.getTableCellRendererComponent(
                        t, val, sel, foc, row, col);
                    setHorizontalAlignment(CENTER);
                    setForeground(val != null &&
                        val.toString().equals("ADMIN")
                        ? new Color(229, 9, 20)
                        : new Color(30, 150, 255));
                    setBackground(sel ? ACCENT : new Color(20, 20, 35));
                    return this;
                }
            }
        );

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(
                    t, val, sel, foc, row, col);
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

        // Delete on row click
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                String role = tableModel.getValueAt(row, 3).toString();
                if (role.equals("ADMIN")) {
                    table.clearSelection();
                }
            }
        });

        // Delete button column behavior
        JButton deleteBtn = makeButton("Delete User", new Color(229, 9, 20));
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,
                    "Please select a user to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String role = tableModel.getValueAt(row, 3).toString();
            if (role.equals("ADMIN")) {
                JOptionPane.showMessageDialog(this,
                    "Admin accounts cannot be deleted.",
                    "Not Allowed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String name = tableModel.getValueAt(row, 1).toString();
            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete user \"" + name + "\"?\nThis will also delete their bookings.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                int userId = (int) tableModel.getValueAt(row, 0);
                deleteUser(userId);
                loadUsers("");
                loadStats();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 60)));
        scroll.getViewport().setBackground(new Color(20, 20, 35));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(BG);
        bottomPanel.add(deleteBtn);

        panel.add(tableTitle,  BorderLayout.NORTH);
        panel.add(scroll,      BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ── Load users ────────────────────────────────────────────
    private void loadUsers(String keyword) {
        tableModel.setRowCount(0);

        String sql = keyword.isEmpty()
            ? "SELECT user_id, name, username, role FROM users ORDER BY role, name"
            : "SELECT user_id, name, username, role FROM users " +
              "WHERE name LIKE ? OR username LIKE ? ORDER BY role, name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (!keyword.isEmpty()) {
                pstmt.setString(1, "%" + keyword + "%");
                pstmt.setString(2, "%" + keyword + "%");
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("role").equals("ADMIN") ? "—" : "Delete"
                });
            }
        } catch (SQLException e) {
            System.err.println("[ManageUsers ERROR] " + e.getMessage());
        }
    }

    // ── Load stats ────────────────────────────────────────────
    private void loadStats() {
        String sql = "SELECT role, COUNT(*) as count FROM users GROUP BY role";
        int total = 0, customers = 0, admins = 0;

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int count = rs.getInt("count");
                total += count;
                if (rs.getString("role").equals("CUSTOMER")) customers = count;
                if (rs.getString("role").equals("ADMIN"))    admins    = count;
            }
        } catch (SQLException e) {
            System.err.println("[ManageUsers ERROR] " + e.getMessage());
        }

        totalUsersLabel.setText(String.valueOf(total));
        totalCustomersLabel.setText(String.valueOf(customers));
        totalAdminsLabel.setText(String.valueOf(admins));
    }

    // ── Delete user ───────────────────────────────────────────
    private void deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ManageUsers ERROR] " + e.getMessage());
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
        btn.setPreferredSize(new Dimension(130, 35));
        return btn;
    }
}