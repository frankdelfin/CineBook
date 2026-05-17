package com.cinebook.gui.customer;

import com.cinebook.dao.BookingDAO;
import com.cinebook.dao.SeatDAO;
import com.cinebook.gui.MainFrame;
import com.cinebook.model.Booking;
import com.cinebook.model.Movie;
import com.cinebook.model.Receipt;
import com.cinebook.model.Schedule;
import com.cinebook.model.Seat;
import com.cinebook.payment.*;
import com.cinebook.session.SessionManager;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;

/**
 * PaymentPanel — GUI for selecting and processing payment.
 *
 * OOP Concepts:
 * - Polymorphism: uses Payment reference for all payment types
 * - Loose Coupling: doesn't care which Payment subclass is used
 * - Abstraction: calls payment.executePayment() regardless of type
 * - Interface: Receipt implements Printable
 */
public class PaymentPanel extends JPanel {

    private MainFrame  mainFrame;
    private BookingDAO bookingDAO = new BookingDAO();
    private SeatDAO    seatDAO    = new SeatDAO();

    private Movie        movie;
    private Schedule     schedule;
    private List<Seat>   selectedSeats;
    private double       totalAmount;

    private JLabel    totalLabel;
    private JPanel    methodCardsPanel;
    private JPanel    dynamicFormPanel;
    private CardLayout formCardLayout;
    private JButton   payBtn;
    private String    selectedMethod = "Cash";

    // Cash fields
    private JTextField cashTenderedField;

    // Card fields
    private JTextField cardNumberField;
    private JTextField cardHolderField;
    private JTextField expiryField;

    // GCash fields
    private JTextField    mobileField;
    private JPasswordField pinField;

    private static final Color BG      = new Color(15, 15, 25);
    private static final Color CARD_BG = new Color(25, 25, 40);
    private static final Color ACCENT  = new Color(229, 9, 20);

    public PaymentPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initComponents();
    }

    public void loadPayment(Movie movie, Schedule schedule,
                             List<Seat> seats, double total) {
        this.movie         = movie;
        this.schedule      = schedule;
        this.selectedSeats = seats;
        this.totalAmount   = total;

        totalLabel.setText("Total to Pay: ₱" + (int) total);
        payBtn.setText("PAY NOW  ₱" + (int) total);
        payBtn.setEnabled(true);
        payBtn.setBackground(ACCENT);
        cashTenderedField.setText(String.valueOf((int) total));
        selectedMethod = "Cash";
        highlightMethod("Cash");
        formCardLayout.show(dynamicFormPanel, "Cash");
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 35));
        top.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("💳 Payment");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(ACCENT);

        JButton backBtn = makeButton("← Back", new Color(60, 60, 80));
        backBtn.addActionListener(e -> mainFrame.showPanel(MainFrame.SEATS));

        top.add(title,   BorderLayout.WEST);
        top.add(backBtn, BorderLayout.EAST);
        return top;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(BG);

        totalLabel = new JLabel("Total to Pay: ₱0", SwingConstants.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 22));
        totalLabel.setForeground(ACCENT);
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        methodCardsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        methodCardsPanel.setBackground(BG);
        methodCardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        methodCardsPanel.add(buildMethodCard("💵", "Cash"));
        methodCardsPanel.add(buildMethodCard("💳", "Card"));
        methodCardsPanel.add(buildMethodCard("📱", "GCash"));

        formCardLayout   = new CardLayout();
        dynamicFormPanel = new JPanel(formCardLayout);
        dynamicFormPanel.setBackground(BG);
        dynamicFormPanel.add(buildCashForm(),  "Cash");
        dynamicFormPanel.add(buildCardForm(),  "Card");
        dynamicFormPanel.add(buildGCashForm(), "GCash");

        center.add(totalLabel,       BorderLayout.NORTH);
        center.add(methodCardsPanel, BorderLayout.CENTER);
        center.add(dynamicFormPanel, BorderLayout.SOUTH);
        return center;
    }

    private JPanel buildMethodCard(String icon, String method) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setName(method);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 80), 1),
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        ));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 30));
        gbc.gridy = 0; card.add(iconLabel, gbc);

        JLabel nameLabel = new JLabel(method, SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(Color.WHITE);
        gbc.gridy = 1; card.add(nameLabel, gbc);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectedMethod = method;
                highlightMethod(method);
                formCardLayout.show(dynamicFormPanel, method);
            }
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!method.equals(selectedMethod))
                    card.setBackground(new Color(35, 35, 55));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (!method.equals(selectedMethod))
                    card.setBackground(CARD_BG);
            }
        });

        return card;
    }

    private void highlightMethod(String method) {
        for (Component c : methodCardsPanel.getComponents()) {
            if (c instanceof JPanel p) {
                boolean active = p.getName().equals(method);
                p.setBackground(active ? new Color(40, 20, 20) : CARD_BG);
                p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        active ? ACCENT : new Color(60, 60, 80),
                        active ? 2 : 1),
                    BorderFactory.createEmptyBorder(20, 10, 20, 10)
                ));
            }
        }
    }

    private JPanel buildCashForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0;

        gbc.gridy = 0; form.add(makeFormLabel("Amount Tendered (₱):"), gbc);
        cashTenderedField = new JTextField();
        styleField(cashTenderedField);
        gbc.gridy = 1; form.add(cashTenderedField, gbc);
        return form;
    }

    private JPanel buildCardForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0;

        gbc.gridy = 0; form.add(makeFormLabel("Card Number (16 digits):"), gbc);
        cardNumberField = new JTextField();
        styleField(cardNumberField);
        gbc.gridy = 1; form.add(cardNumberField, gbc);

        gbc.gridy = 2; form.add(makeFormLabel("Card Holder Name:"), gbc);
        cardHolderField = new JTextField();
        styleField(cardHolderField);
        gbc.gridy = 3; form.add(cardHolderField, gbc);

        gbc.gridy = 4; form.add(makeFormLabel("Expiry Date (MM/YY):"), gbc);
        expiryField = new JTextField();
        styleField(expiryField);
        gbc.gridy = 5; form.add(expiryField, gbc);
        return form;
    }

    private JPanel buildGCashForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0;

        gbc.gridy = 0; form.add(makeFormLabel("GCash Number (09XXXXXXXXX):"), gbc);
        mobileField = new JTextField();
        styleField(mobileField);
        gbc.gridy = 1; form.add(mobileField, gbc);

        gbc.gridy = 2; form.add(makeFormLabel("GCash PIN (4 digits):"), gbc);
        pinField = new JPasswordField();
        styleField(pinField);
        gbc.gridy = 3; form.add(pinField, gbc);
        return form;
    }

    private JPanel buildBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(new Color(20, 20, 35));
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        payBtn = makeButton("PAY NOW  ₱0", ACCENT);
        payBtn.setPreferredSize(new Dimension(220, 45));
        payBtn.setFont(new Font("Arial", Font.BOLD, 15));
        payBtn.addActionListener(e -> handlePayment());

        bottom.add(payBtn);
        return bottom;
    }

    // ── Payment processing ───────────────────────────────────
    private void handlePayment() {
        Payment payment = buildPayment();
        if (payment == null) return;

        payBtn.setText("Processing...");
        payBtn.setEnabled(false);
        payBtn.setBackground(new Color(80, 80, 80));

        Timer timer = new Timer(800, e -> {
            String result = payment.executePayment();

            if (result.equals("SUCCESS")) {
                saveBookings(payment);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Payment failed. Please check your details.",
                    "Payment Failed", JOptionPane.ERROR_MESSAGE);
                payBtn.setText("PAY NOW  ₱" + (int) totalAmount);
                payBtn.setEnabled(true);
                payBtn.setBackground(ACCENT);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    // ── Save bookings to DB after payment succeeds ───────────
    private void saveBookings(Payment payment) {
        String bookingDate = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        int userId = SessionManager.getCurrentUser().getUserId();

        int saved = 0;
        for (Seat seat : selectedSeats) {
            Booking booking = new Booking(
                userId,
                schedule.getScheduleId(),
                seat.getSeatId(),
                movie.getTitle(),
                seat.getSeatNumber(),
                seat.getSeatType().name(),
               seat.getSeatType().calculatePrice(movie.getPrice()),
                bookingDate
            );
            if (bookingDAO.addBooking(booking) &&
                seatDAO.takeSeat(seat.getSeatId())) {
                saved++;
            }
        }

        if (saved > 0) {
            // Build and show receipt
            String customerName = SessionManager.getCurrentUser().getName();
            Receipt receipt = new Receipt(
                customerName, movie, schedule,
                selectedSeats, payment, bookingDate
            );

            // Print to console (implements Printable)
            receipt.printReceipt();

            // Show receipt dialog
            JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
            ReceiptDialog dialog = new ReceiptDialog(parent, receipt);
            dialog.setVisible(true);

            // After dialog closes — go back to customer dashboard
            mainFrame.showPanel(MainFrame.CUSTOMER);

        } else {
            JOptionPane.showMessageDialog(this,
                "Booking save failed. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
            payBtn.setText("PAY NOW  ₱" + (int) totalAmount);
            payBtn.setEnabled(true);
            payBtn.setBackground(ACCENT);
        }
    }

    // ── Build correct Payment subclass — Polymorphism ────────
    private Payment buildPayment() {
        switch (selectedMethod) {
            case "Cash" -> {
                String tenderedStr = cashTenderedField.getText().trim();
                if (tenderedStr.isEmpty()) {
                    showError("Please enter amount tendered.");
                    return null;
                }
                try {
                    double tendered = Double.parseDouble(tenderedStr);
                    if (tendered < totalAmount) {
                        showError("Amount tendered is less than total.");
                        return null;
                    }
                    return new CashPayment(totalAmount, tendered);
                } catch (NumberFormatException ex) {
                    showError("Invalid amount entered.");
                    return null;
                }
            }
            case "Card" -> {
                String num    = cardNumberField.getText().trim();
                String holder = cardHolderField.getText().trim();
                String expiry = expiryField.getText().trim();
                if (num.isEmpty() || holder.isEmpty() || expiry.isEmpty()) {
                    showError("Please fill all card details.");
                    return null;
                }
                return new CardPayment(totalAmount, num, holder, expiry);
            }
            case "GCash" -> {
                String mobile = mobileField.getText().trim();
                String pin    = new String(pinField.getPassword()).trim();
                if (mobile.isEmpty() || pin.isEmpty()) {
                    showError("Please fill GCash details.");
                    return null;
                }
                return new GCashPayment(totalAmount, mobile, pin);
            }
            default -> { return null; }
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg,
            "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JLabel makeFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(180, 180, 180));
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        return label;
    }

    private void styleField(JTextField field) {
        field.setBackground(new Color(30, 30, 50));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 120)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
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