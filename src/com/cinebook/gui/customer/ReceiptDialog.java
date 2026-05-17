package com.cinebook.gui.customer;

import com.cinebook.model.Receipt;
import java.awt.*;
import javax.swing.*;

/**
 * ReceiptDialog — Displays a formatted receipt after payment.
 *
 * OOP Concepts:
 * - Uses Printable interface via Receipt
 * - Encapsulation: receipt display logic isolated here
 */
public class ReceiptDialog extends JDialog {

    public ReceiptDialog(JFrame parent, Receipt receipt) {
        super(parent, "Your Receipt — CineBook", true);
        setSize(480, 560);
        setLocationRelativeTo(parent);
        setResizable(false);
        initComponents(receipt);
    }

    private void initComponents(Receipt receipt) {
        JPanel main = new JPanel(new BorderLayout(0, 10));
        main.setBackground(new Color(15, 15, 25));
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel title = new JLabel("🎬 Booking Receipt", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(229, 9, 20));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Receipt text area
        JTextArea receiptArea = new JTextArea(receipt.generateReceipt());
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setBackground(new Color(20, 20, 35));
        receiptArea.setForeground(new Color(220, 220, 220));
        receiptArea.setEditable(false);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        receiptArea.setCaretColor(new Color(20, 20, 35));

        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 9, 20), 1));
        scroll.getViewport().setBackground(new Color(20, 20, 35));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        btnPanel.setBackground(new Color(15, 15, 25));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton printBtn = makeButton("🖨️  Print Receipt", new Color(30, 90, 200));
        JButton closeBtn = makeButton("✅  Done", new Color(40, 160, 80));

        printBtn.addActionListener(e -> printToFile(receipt));

        closeBtn.addActionListener(e -> dispose());

        btnPanel.add(printBtn);
        btnPanel.add(closeBtn);

        main.add(title,    BorderLayout.NORTH);
        main.add(scroll,   BorderLayout.CENTER);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private JButton makeButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 42));
        return btn;
    }

    private void printToFile(Receipt receipt) {
        // Create receipts folder if it doesn't exist
        java.io.File folder = new java.io.File("receipts");
        if (!folder.exists()) folder.mkdirs();

        // Generate filename from reference number
        String filename = "receipts/" +
            receipt.getReferenceNumber().replace(":", "-") + ".txt";

        try (java.io.FileWriter fw = new java.io.FileWriter(filename);
            java.io.BufferedWriter bw = new java.io.BufferedWriter(fw)) {

            bw.write(receipt.generateReceipt());
            bw.flush();

            JOptionPane.showMessageDialog(this,
                "Receipt saved successfully!\n\nFile: " + filename,
                "Receipt Saved",
                JOptionPane.INFORMATION_MESSAGE);

            // Ask if they want to open the file
            int open = JOptionPane.showConfirmDialog(this,
                "Would you like to open the receipt file?",
                "Open File",
                JOptionPane.YES_NO_OPTION);

            if (open == JOptionPane.YES_OPTION) {
                try {
                    java.awt.Desktop.getDesktop().open(new java.io.File(filename));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                        "Could not open file automatically.\n" +
                        "Please open it manually from:\n" + filename,
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                }
            }

        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Failed to save receipt: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}