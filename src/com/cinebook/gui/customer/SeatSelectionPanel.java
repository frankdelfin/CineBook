package com.cinebook.gui.customer;

import com.cinebook.dao.BookingDAO;
import com.cinebook.dao.SeatDAO;
import com.cinebook.enums.SeatType;
import com.cinebook.gui.MainFrame;
import com.cinebook.model.Movie;
import com.cinebook.model.Schedule;
import com.cinebook.model.Seat;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class SeatSelectionPanel extends JPanel {

    private MainFrame mainFrame;
    private SeatDAO seatDAO       = new SeatDAO();
    private BookingDAO bookingDAO = new BookingDAO();

    private Schedule schedule;
    private Movie movie;
    private List<Seat> seats;
    private List<Seat> selectedSeats = new ArrayList<>();
    private List<JButton> seatButtons = new ArrayList<>();

    private JLabel movieLabel;
    private JLabel scheduleLabel;
    private JLabel selectedLabel;
    private JLabel totalLabel;
    private JButton confirmBtn;
    private JPanel seatsPanel;

    private static final Color BG          = new Color(15, 15, 25);
    private static final Color AVAILABLE   = new Color(30, 90, 200);
    private static final Color TAKEN       = new Color(60, 60, 80);
    private static final Color SELECTED    = new Color(40, 180, 80);
    private static final Color VIP_COLOR   = new Color(160, 60, 180);
    private static final Color VIP_SELECTED= new Color(200, 100, 220);
    private static final Color HOVER_REG   = new Color(60, 120, 230);
    private static final Color HOVER_VIP   = new Color(190, 90, 210);

    public SeatSelectionPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    public void loadSchedule(Schedule schedule, Movie movie) {
        this.schedule = schedule;
        this.movie    = movie;
        this.selectedSeats.clear();

        seatDAO.generateSeatsForSchedule(schedule.getScheduleId());
        this.seats = seatDAO.getSeatsBySchedule(schedule.getScheduleId());

        updateInfoLabels();
        buildSeatGrid();
        updateSummary();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenterArea(), BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 35));
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("🎟️ Select Your Seats");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(229, 9, 20));

        JButton backBtn = makeButton("← Back", new Color(60, 60, 80));
        backBtn.addActionListener(e -> {
            selectedSeats.clear();
            mainFrame.showPanel(MainFrame.BROWSE_MOVIES);
        });

        top.add(title,   BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);
        return top;
    }

    private JPanel buildCenterArea() {
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(BG);

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        infoPanel.setBackground(new Color(20, 20, 35));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        movieLabel = new JLabel("Movie: ", SwingConstants.CENTER);
        movieLabel.setFont(new Font("Arial", Font.BOLD, 15));
        movieLabel.setForeground(Color.WHITE);

        scheduleLabel = new JLabel("Schedule: ", SwingConstants.CENTER);
        scheduleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        scheduleLabel.setForeground(new Color(180, 180, 180));

        infoPanel.add(movieLabel);
        infoPanel.add(scheduleLabel);

        JPanel screenPanel = new JPanel(new BorderLayout());
        screenPanel.setBackground(BG);
        screenPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 5, 40));

        JLabel screenLabel = new JLabel(
            "▬▬▬▬▬▬▬  SCREEN  ▬▬▬▬▬▬▬",
            SwingConstants.CENTER
        );
        screenLabel.setFont(new Font("Arial", Font.BOLD, 13));
        screenLabel.setForeground(new Color(200, 200, 150));
        screenLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        screenPanel.add(screenLabel, BorderLayout.CENTER);

        seatsPanel = new JPanel();
        seatsPanel.setBackground(BG);

        JScrollPane scroll = new JScrollPane(seatsPanel);
        scroll.setBackground(BG);
        scroll.getViewport().setBackground(BG);
        scroll.setBorder(null);

        JPanel legend = buildLegend();

        JPanel mainArea = new JPanel(new BorderLayout(0, 10));
        mainArea.setBackground(BG);
        mainArea.add(screenPanel, BorderLayout.NORTH);
        mainArea.add(scroll,      BorderLayout.CENTER);
        mainArea.add(legend,      BorderLayout.SOUTH);

        center.add(infoPanel, BorderLayout.NORTH);
        center.add(mainArea,  BorderLayout.CENTER);

        return center;
    }

    private JPanel buildLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        legend.setBackground(new Color(20, 20, 35));

        String regularPrice = movie != null
            ? "Regular ×1.0  ₱" + (int) movie.getPrice()
            : "Regular ×1.0";
        String vipPrice = movie != null
            ? "VIP ×1.5  ₱" + (int)(movie.getPrice() * 1.5)
            : "VIP ×1.5";

        legend.add(makeLegendItem(AVAILABLE, regularPrice));
        legend.add(makeLegendItem(VIP_COLOR, vipPrice));
        legend.add(makeLegendItem(SELECTED,  "Selected"));
        legend.add(makeLegendItem(TAKEN,     "Taken"));

        return legend;
    }

    private JPanel makeLegendItem(Color color, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setBackground(new Color(20, 20, 35));

        JPanel box = new JPanel();
        box.setPreferredSize(new Dimension(18, 18));
        box.setBackground(color);

        JLabel label = new JLabel(text);
        label.setForeground(new Color(180, 180, 180));
        label.setFont(new Font("Arial", Font.PLAIN, 12));

        item.add(box);
        item.add(label);
        return item;
    }

    private JPanel buildBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(20, 20, 35));
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel leftInfo = new JPanel(new GridLayout(2, 1, 0, 4));
        leftInfo.setBackground(new Color(20, 20, 35));

        selectedLabel = new JLabel("Selected: none");
        selectedLabel.setForeground(Color.WHITE);
        selectedLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        totalLabel = new JLabel("Total: ₱0");
        totalLabel.setForeground(new Color(229, 9, 20));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));

        leftInfo.add(selectedLabel);
        leftInfo.add(totalLabel);

        confirmBtn = makeButton("CONFIRM BOOKING", new Color(229, 9, 20));
        confirmBtn.setPreferredSize(new Dimension(200, 45));
        confirmBtn.setFont(new Font("Arial", Font.BOLD, 15));
        confirmBtn.addActionListener(e -> handleConfirm());

        bottom.add(leftInfo,   BorderLayout.WEST);
        bottom.add(confirmBtn, BorderLayout.EAST);
        return bottom;
    }

    private void buildSeatGrid() {
        seatsPanel.removeAll();
        seatButtons.clear();

        if (seats == null || seats.isEmpty()) {
            seatsPanel.add(new JLabel("No seats available."));
            return;
        }

        String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H"};
        int seatsPerRow = 8;

        seatsPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);

        for (int r = 0; r < rows.length; r++) {
            gbc.gridx = 0; gbc.gridy = r;
            JLabel rowLabel = new JLabel(rows[r]);
            rowLabel.setForeground(new Color(150, 150, 150));
            rowLabel.setFont(new Font("Arial", Font.BOLD, 12));
            rowLabel.setPreferredSize(new Dimension(20, 36));
            seatsPanel.add(rowLabel, gbc);

            for (int s = 1; s <= seatsPerRow; s++) {
                String seatNum = rows[r] + s;
                Seat seat = findSeat(seatNum);
                if (seat == null) continue;

                JButton btn = createSeatButton(seat);
                seatButtons.add(btn);

                gbc.gridx = s; gbc.gridy = r;
                seatsPanel.add(btn, gbc);
            }
        }

        seatsPanel.revalidate();
        seatsPanel.repaint();
    }

    private JButton createSeatButton(Seat seat) {
        JButton btn = new JButton(seat.getSeatNumber());
        btn.setPreferredSize(new Dimension(48, 36));
        btn.setFont(new Font("Arial", Font.BOLD, 10));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        boolean isVip = seat.getSeatType() == SeatType.VIP;

        if (seat.isTaken()) {
            btn.setBackground(TAKEN);
            btn.setForeground(new Color(120, 120, 120));
            btn.setEnabled(false);
            btn.setToolTipText("Seat " + seat.getSeatNumber() + " — Taken");
        } else {
            Color normalColor = isVip ? VIP_COLOR : AVAILABLE;
            Color hoverColor  = isVip ? HOVER_VIP : HOVER_REG;

            btn.setBackground(normalColor);
            btn.setForeground(Color.WHITE);
            btn.setToolTipText(seat.getSeatNumber() + " — " +
            seat.getSeatType().getLabel() +
            " ₱" + (int) seat.getSeatType().calculatePrice(movie.getPrice()));
            
            btn.addMouseListener(new MouseAdapter() {   
                public void mouseEntered(MouseEvent e) {
                    if (!selectedSeats.contains(seat)) {
                        btn.setBackground(hoverColor);
                    }
                }
                public void mouseExited(MouseEvent e) {
                    if (!selectedSeats.contains(seat)) {
                        btn.setBackground(normalColor);
                    }
                }
            });

            btn.addActionListener(e -> {
                if (selectedSeats.contains(seat)) {
                    selectedSeats.remove(seat);
                    btn.setBackground(normalColor);
                } else {
                    selectedSeats.add(seat);
                    btn.setBackground(isVip ? VIP_SELECTED : SELECTED);
                }
                updateSummary();
            });
        }

        return btn;
    }

    // ── Confirm booking — saves to database ──────────────────
    private void handleConfirm() {
        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select at least one seat.",
                "No Seat Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double total = selectedSeats.stream()
            .mapToDouble(s -> s.getSeatType().calculatePrice(movie.getPrice()))
            .sum();

        // Navigate to payment panel instead of booking directly
        mainFrame.showPayment(movie, schedule,
            new java.util.ArrayList<>(selectedSeats), total);
    }

    private Seat findSeat(String seatNumber) {
        for (Seat s : seats) {
            if (s.getSeatNumber().equals(seatNumber)) return s;
        }
        return null;
    }

    private void updateInfoLabels() {
        if (movie != null && schedule != null) {
            movieLabel.setText("🎬 " + movie.getTitle());
            scheduleLabel.setText(
                schedule.getRoom() + "  •  " +
                schedule.getShowDate() + "  •  " +
                schedule.getShowTime()
            );
        }
    }

    private void updateSummary() {
        if (selectedSeats.isEmpty()) {
            selectedLabel.setText("Selected: None");
            totalLabel.setText("Total: ₱0");
            return;
        }

        StringBuilder names = new StringBuilder("Selected: ");
        double total = 0;

        for (Seat seat : selectedSeats) {
            names.append(seat.getSeatNumber()).append(" ");
            total += seat.getSeatType().calculatePrice(movie.getPrice());
        }

        selectedLabel.setText(names.toString().trim());
        totalLabel.setText("Total: ₱" + (int) total);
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