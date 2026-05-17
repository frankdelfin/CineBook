package com.cinebook.gui.admin;

import com.cinebook.dao.MovieDAO;
import com.cinebook.dao.ScheduleDAO;
import com.cinebook.model.Movie;
import com.cinebook.model.Schedule;
import com.cinebook.gui.MainFrame;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * ScheduleManagementPanel — Admin CRUD interface for schedules.
 *
 * OOP Concepts:
 * - Encapsulation: private fields and methods
 * - Composition: uses ScheduleDAO and MovieDAO
 * - Aggregation: Schedule references Movie
 */
public class ScheduleManagementPanel extends JPanel {

    private MainFrame mainFrame;
    private ScheduleDAO scheduleDAO = new ScheduleDAO();
    private MovieDAO movieDAO       = new MovieDAO();

    private JTable scheduleTable;
    private DefaultTableModel tableModel;

    private JComboBox<Movie> movieBox;
    private JComboBox<String> roomBox;
    private JTextField dateField;
    private JComboBox<String> timeBox;

    private JButton addBtn, updateBtn, deleteBtn, clearBtn;

    public ScheduleManagementPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
        loadSchedules();
    }

    public void refresh() {
        loadMovieComboBox();
        loadSchedules();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(15, 15, 25));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.EAST);
    }

    // ── Top bar ──────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 35));
        top.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("🗓️ Schedule Management");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(30, 90, 200));

        JButton backBtn = makeButton("← Back", new Color(60, 60, 80));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.ADMIN));

        top.add(title,   BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);

        return top;
    }

    // ── Table panel ──────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(15, 15, 25));

        String[] columns = {"ID", "Movie", "Room", "Date", "Time"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        scheduleTable = new JTable(tableModel);
        scheduleTable.setBackground(new Color(25, 25, 40));
        scheduleTable.setForeground(Color.WHITE);
        scheduleTable.setGridColor(new Color(50, 50, 70));
        scheduleTable.setSelectionBackground(new Color(30, 90, 200));
        scheduleTable.setSelectionForeground(Color.WHITE);
        scheduleTable.setRowHeight(30);
        scheduleTable.setFont(new Font("Arial", Font.PLAIN, 13));
        scheduleTable.getTableHeader().setBackground(new Color(20, 20, 35));
        scheduleTable.getTableHeader().setForeground(Color.WHITE);
        scheduleTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        scheduleTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        scheduleTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        scheduleTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        scheduleTable.getColumnModel().getColumn(4).setPreferredWidth(80);

        scheduleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        JScrollPane scroll = new JScrollPane(scheduleTable);
        scroll.getViewport().setBackground(new Color(25, 25, 40));

        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Form panel ───────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(20, 20, 35));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(30, 90, 200)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        panel.setPreferredSize(new Dimension(280, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.gridx = 0;

        JLabel formTitle = new JLabel("Schedule Details", SwingConstants.CENTER);
        formTitle.setFont(new Font("Arial", Font.BOLD, 16));
        formTitle.setForeground(new Color(30, 90, 200));
        gbc.gridy = 0;
        panel.add(formTitle, gbc);

        // Movie dropdown
        gbc.gridy = 1;
        panel.add(makeFormLabel("Movie:"), gbc);
        movieBox = new JComboBox<>();
        styleComboBox(movieBox);
        loadMovieComboBox();
        gbc.gridy = 2;
        panel.add(movieBox, gbc);

        // Room dropdown
        gbc.gridy = 3;
        panel.add(makeFormLabel("Cinema Room:"), gbc);
        roomBox = new JComboBox<>(new String[]{
            "Cinema 1", "Cinema 2", "Cinema 3",
            "Cinema 4", "Cinema 5"
        });
        styleComboBox(roomBox);
        gbc.gridy = 4;
        panel.add(roomBox, gbc);

        // Date field
        gbc.gridy = 5;
        panel.add(makeFormLabel("Show Date (YYYY-MM-DD):"), gbc);
        dateField = new JTextField();
        styleField(dateField);
        dateField.setText(java.time.LocalDate.now().toString());
        gbc.gridy = 6;
        panel.add(dateField, gbc);

        // Time dropdown
        gbc.gridy = 7;
        panel.add(makeFormLabel("Show Time:"), gbc);
        timeBox = new JComboBox<>(new String[]{
            "09:00 AM", "11:00 AM", "01:00 PM",
            "03:00 PM", "05:00 PM", "07:00 PM",
            "09:00 PM"
        });
        styleComboBox(timeBox);
        gbc.gridy = 8;
        panel.add(timeBox, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        addBtn    = makeButton("Add",    new Color(40, 160, 80));
        updateBtn = makeButton("Update", new Color(30, 90, 200));
        deleteBtn = makeButton("Delete", new Color(229, 9, 20));
        clearBtn  = makeButton("Clear",  new Color(60, 60, 80));

        addBtn.addActionListener(e    -> handleAdd());
        updateBtn.addActionListener(e -> handleUpdate());
        deleteBtn.addActionListener(e -> handleDelete());
        clearBtn.addActionListener(e  -> clearForm());

        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(clearBtn);

        gbc.gridy = 9;
        panel.add(btnPanel, gbc);

        return panel;
    }

    // ── CRUD Operations ──────────────────────────────────────
    private void handleAdd() {
        Schedule schedule = getScheduleFromForm();
        if (schedule == null) return;

        if (scheduleDAO.addSchedule(schedule)) {
            showMessage("Schedule added successfully!", true);
            loadSchedules();
            clearForm();
        } else {
            showMessage("Failed to add schedule.", false);
        }
    }

    private void handleUpdate() {
        int row = scheduleTable.getSelectedRow();
        if (row < 0) { showMessage("Select a schedule to update.", false); return; }

        int scheduleId = (int) tableModel.getValueAt(row, 0);
        Schedule schedule = getScheduleFromForm();
        if (schedule == null) return;
        schedule.setScheduleId(scheduleId);

        if (scheduleDAO.updateSchedule(schedule)) {
            showMessage("Schedule updated successfully!", true);
            loadSchedules();
            clearForm();
        } else {
            showMessage("Failed to update schedule.", false);
        }
    }

    private void handleDelete() {
        int row = scheduleTable.getSelectedRow();
        if (row < 0) { showMessage("Select a schedule to delete.", false); return; }

        int scheduleId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(
            this, "Delete this schedule?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (scheduleDAO.deleteSchedule(scheduleId)) {
                showMessage("Schedule deleted.", true);
                loadSchedules();
                clearForm();
            }
        }
    }

    // ── Helpers ──────────────────────────────────────────────
    private Schedule getScheduleFromForm() {
        Movie movie = (Movie) movieBox.getSelectedItem();
        String room = (String) roomBox.getSelectedItem();
        String date = dateField.getText().trim();
        String time = (String) timeBox.getSelectedItem();

        if (movie == null || date.isEmpty()) {
            showMessage("Please fill all fields.", false);
            return null;
        }
        return new Schedule(movie.getMovieId(), room, date, time);
    }

    private void loadMovieComboBox() {
        movieBox.removeAllItems();
        List<Movie> movies = movieDAO.getAllMovies();
        for (Movie m : movies) {
            movieBox.addItem(m);
        }
    }

    private void loadSchedules() {
        tableModel.setRowCount(0);
        List<Schedule> schedules = scheduleDAO.getAllSchedules();
        for (Schedule s : schedules) {
            tableModel.addRow(new Object[]{
                s.getScheduleId(),
                s.getMovieTitle(),
                s.getRoom(),
                s.getShowDate(),
                s.getShowTime()
            });
        }
    }

    private void populateForm() {
        int row = scheduleTable.getSelectedRow();
        if (row < 0) return;

        String movieTitle = (String) tableModel.getValueAt(row, 1);
        for (int i = 0; i < movieBox.getItemCount(); i++) {
            if (movieBox.getItemAt(i).getTitle().equals(movieTitle)) {
                movieBox.setSelectedIndex(i);
                break;
            }
        }
        roomBox.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        dateField.setText(tableModel.getValueAt(row, 3).toString());
        timeBox.setSelectedItem(tableModel.getValueAt(row, 4).toString());
    }

    private void clearForm() {
        if (movieBox.getItemCount() > 0) movieBox.setSelectedIndex(0);
        roomBox.setSelectedIndex(0);
        dateField.setText(java.time.LocalDate.now().toString());
        timeBox.setSelectedIndex(0);
        scheduleTable.clearSelection();
    }

    private void showMessage(String msg, boolean success) {
        JOptionPane.showMessageDialog(this, msg, "CineBook",
            success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private JLabel makeFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(180, 180, 180));
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        return label;
    }

    private void styleField(JTextField field) {
        field.setBackground(new Color(30, 30, 50));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 120)),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    private void styleComboBox(JComboBox<?> box) {
        box.setBackground(new Color(30, 30, 50));
        box.setForeground(Color.WHITE);
        box.setFont(new Font("Arial", Font.PLAIN, 13));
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