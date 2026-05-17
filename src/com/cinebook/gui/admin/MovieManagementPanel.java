package com.cinebook.gui.admin;

import com.cinebook.dao.MovieDAO;
import com.cinebook.enums.Genre;
import com.cinebook.gui.MainFrame;
import com.cinebook.model.Movie;
import java.awt.*;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;

public class MovieManagementPanel extends JPanel {

    private MainFrame mainFrame;
    private MovieDAO movieDAO = new MovieDAO();

    private JTable movieTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private JTextField titleField;
    private JComboBox<Genre> genreBox;
    private JTextField durationField;
    private JComboBox<String> ratingBox;
    private JTextField priceField;
    private JTextField posterField;
    private JLabel posterPreview;

    private JButton addBtn, updateBtn, deleteBtn, clearBtn, backBtn;

    public MovieManagementPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
        loadMovies();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(15, 15, 25));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.EAST);
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 35));
        top.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("🎬 Movie Management");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(229, 9, 20));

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
        searchBtn.addActionListener(e -> searchMovies());
        searchField.addActionListener(e -> searchMovies());

        backBtn = makeButton("← Back", new Color(60, 60, 80));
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

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(15, 15, 25));

        String[] columns = {"ID", "Title", "Genre", "Duration", "Rating", "Price"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        movieTable = new JTable(tableModel);
        movieTable.setBackground(new Color(25, 25, 40));
        movieTable.setForeground(Color.WHITE);
        movieTable.setGridColor(new Color(50, 50, 70));
        movieTable.setSelectionBackground(new Color(229, 9, 20));
        movieTable.setSelectionForeground(Color.WHITE);
        movieTable.setRowHeight(30);
        movieTable.setFont(new Font("Arial", Font.PLAIN, 13));
        movieTable.getTableHeader().setBackground(new Color(20, 20, 35));
        movieTable.getTableHeader().setForeground(Color.WHITE);
        movieTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        movieTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        movieTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        movieTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        movieTable.getColumnModel().getColumn(3).setPreferredWidth(70);
        movieTable.getColumnModel().getColumn(4).setPreferredWidth(60);
        movieTable.getColumnModel().getColumn(5).setPreferredWidth(70);

        movieTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        JScrollPane scroll = new JScrollPane(movieTable);
        scroll.getViewport().setBackground(new Color(25, 25, 40));

        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(20, 20, 35));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 50, 80)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        panel.setPreferredSize(new Dimension(280, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.gridx = 0;

        // Form title
        JLabel formTitle = new JLabel("Movie Details", SwingConstants.CENTER);
        formTitle.setFont(new Font("Arial", Font.BOLD, 16));
        formTitle.setForeground(new Color(229, 9, 20));
        gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(formTitle, gbc);

        // Title
        gbc.gridwidth = 2; gbc.gridy = 1;
        panel.add(makeFormLabel("Title:"), gbc);
        titleField = new JTextField();
        styleField(titleField);
        gbc.gridy = 2;
        panel.add(titleField, gbc);

        // Genre
        gbc.gridy = 3;
        panel.add(makeFormLabel("Genre:"), gbc);
        genreBox = new JComboBox<>(Genre.values());
        styleComboBox(genreBox);
        gbc.gridy = 4;
        panel.add(genreBox, gbc);

        // Duration
        gbc.gridy = 5;
        panel.add(makeFormLabel("Duration (mins):"), gbc);
        durationField = new JTextField();
        styleField(durationField);
        gbc.gridy = 6;
        panel.add(durationField, gbc);

        // Rating
        gbc.gridy = 7;
        panel.add(makeFormLabel("Rating:"), gbc);
        ratingBox = new JComboBox<>(new String[]{"G", "PG", "PG-13", "R", "NC-17"});
        styleComboBox(ratingBox);
        gbc.gridy = 8;
        panel.add(ratingBox, gbc);

        // Price
        gbc.gridy = 9;
        panel.add(makeFormLabel("Price (₱):"), gbc);
        priceField = new JTextField();
        styleField(priceField);
        gbc.gridy = 10;
        panel.add(priceField, gbc);

        // Poster path + browse button
        gbc.gridy = 11;
        panel.add(makeFormLabel("Poster:"), gbc);

        JPanel posterRow = new JPanel(new BorderLayout(5, 0));
        posterRow.setOpaque(false);
        posterField = new JTextField();
        styleField(posterField);
        JButton browseBtn = makeButton("Browse", new Color(60, 60, 100));
        browseBtn.setPreferredSize(new Dimension(70, 30));
        browseBtn.addActionListener(e -> browsePoster());
        posterRow.add(posterField, BorderLayout.CENTER);
        posterRow.add(browseBtn,   BorderLayout.EAST);
        gbc.gridy = 12;
        panel.add(posterRow, gbc);

        // Poster preview
        posterPreview = new JLabel("No poster selected", SwingConstants.CENTER);
        posterPreview.setPreferredSize(new Dimension(240, 120));
        posterPreview.setForeground(new Color(100, 100, 120));
        posterPreview.setFont(new Font("Arial", Font.PLAIN, 11));
        posterPreview.setBackground(new Color(15, 15, 25));
        posterPreview.setOpaque(true);
        posterPreview.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 80)));
        gbc.gridy = 13;
        panel.add(posterPreview, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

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

        gbc.gridy = 14;
        panel.add(btnPanel, gbc);

        return panel;
    }

    // ── Browse for poster ────────────────────────────────────
    private void browsePoster() {
        JFileChooser chooser = new JFileChooser("assets/images");
        chooser.setFileFilter(new FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png"
        ));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            String path = "assets/images/" + file.getName();
            posterField.setText(path);
            updatePosterPreview(path);
        }
    }

    private void updatePosterPreview(String path) {
        if (path == null || path.isEmpty()) {
            posterPreview.setIcon(null);
            posterPreview.setText("No poster selected");
            return;
        }
        File file = new File(path);
        if (file.exists()) {
            ImageIcon icon = new ImageIcon(path);
            Image scaled = icon.getImage().getScaledInstance(
                240, 120, Image.SCALE_SMOOTH
            );
            posterPreview.setIcon(new ImageIcon(scaled));
            posterPreview.setText("");
        } else {
            posterPreview.setIcon(null);
            posterPreview.setText("Image not found");
        }
    }

    // ── CRUD Operations ──────────────────────────────────────
    private void handleAdd() {
        Movie movie = getMovieFromForm();
        if (movie == null) return;

        if (movieDAO.addMovie(movie)) {
            showMessage("Movie added successfully!", true);
            loadMovies();
            clearForm();
        } else {
            showMessage("Failed to add movie.", false);
        }
    }

    private void handleUpdate() {
        int row = movieTable.getSelectedRow();
        if (row < 0) { showMessage("Select a movie to update.", false); return; }

        int movieId = (int) tableModel.getValueAt(row, 0);
        Movie movie = getMovieFromForm();
        if (movie == null) return;
        movie.setMovieId(movieId);

        if (movieDAO.updateMovie(movie)) {
            showMessage("Movie updated successfully!", true);
            loadMovies();
            clearForm();
        } else {
            showMessage("Failed to update movie.", false);
        }
    }

    private void handleDelete() {
        int row = movieTable.getSelectedRow();
        if (row < 0) { showMessage("Select a movie to delete.", false); return; }

        int movieId = (int) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(
            this, "Delete \"" + title + "\"?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (movieDAO.deleteMovie(movieId)) {
                showMessage("Movie deleted.", true);
                loadMovies();
                clearForm();
            }
        }
    }

    // ── Helpers ──────────────────────────────────────────────
    private Movie getMovieFromForm() {
        String title    = titleField.getText().trim();
        Genre genre     = (Genre) genreBox.getSelectedItem();
        String durStr   = durationField.getText().trim();
        String rating   = (String) ratingBox.getSelectedItem();
        String priceStr = priceField.getText().trim();
        String poster   = posterField.getText().trim();

        if (title.isEmpty() || durStr.isEmpty() || priceStr.isEmpty()) {
            showMessage("Please fill Title, Duration and Price.", false);
            return null;
        }
        try {
            int duration = Integer.parseInt(durStr);
            double price = Double.parseDouble(priceStr);
            return new Movie(title, genre, duration, rating, price, poster);
        } catch (NumberFormatException e) {
            showMessage("Duration and Price must be numbers.", false);
            return null;
        }
    }

    private void loadMovies() {
        tableModel.setRowCount(0);
        List<Movie> movies = movieDAO.getAllMovies();
        for (Movie m : movies) {
            tableModel.addRow(new Object[]{
                m.getMovieId(), m.getTitle(), m.getGenre(),
                m.getDuration() + " min", m.getRating(),
                "₱" + String.format("%.2f", m.getPrice())
            });
        }
    }

    private void searchMovies() {
        String keyword = searchField.getText().trim();
        tableModel.setRowCount(0);
        List<Movie> movies = keyword.isEmpty()
            ? movieDAO.getAllMovies()
            : movieDAO.searchMovies(keyword);
        for (Movie m : movies) {
            tableModel.addRow(new Object[]{
                m.getMovieId(), m.getTitle(), m.getGenre(),
                m.getDuration() + " min", m.getRating(),
                "₱" + String.format("%.2f", m.getPrice())
            });
        }
    }

    private void populateForm() {
        int row = movieTable.getSelectedRow();
        if (row < 0) return;

        titleField.setText((String) tableModel.getValueAt(row, 1));

        String genreStr = tableModel.getValueAt(row, 2).toString();
        for (Genre g : Genre.values()) {
            if (g.getLabel().equals(genreStr)) {
                genreBox.setSelectedItem(g); break;
            }
        }

        String dur = tableModel.getValueAt(row, 3).toString().replace(" min", "");
        durationField.setText(dur);
        ratingBox.setSelectedItem(tableModel.getValueAt(row, 4).toString());

        String price = tableModel.getValueAt(row, 5).toString().replace("₱", "");
        priceField.setText(price);

        // Load poster from DB
        List<Movie> all = movieDAO.getAllMovies();
        int movieId = (int) tableModel.getValueAt(row, 0);
        for (Movie m : all) {
            if (m.getMovieId() == movieId) {
                String poster = m.getPoster() != null ? m.getPoster() : "";
                posterField.setText(poster);
                updatePosterPreview(poster);
                break;
            }
        }
    }

    private void clearForm() {
        titleField.setText("");
        genreBox.setSelectedIndex(0);
        durationField.setText("");
        ratingBox.setSelectedIndex(0);
        priceField.setText("");
        posterField.setText("");
        posterPreview.setIcon(null);
        posterPreview.setText("No poster selected");
        movieTable.clearSelection();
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