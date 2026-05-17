package com.cinebook.gui.customer;

import com.cinebook.dao.ScheduleDAO;
import com.cinebook.model.Movie;
import com.cinebook.model.Schedule;
import com.cinebook.gui.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * SchedulePickerDialog — Lets customer pick a schedule before seat selection.
 *
 * OOP Concepts:
 * - Encapsulation: private fields
 * - Composition: uses ScheduleDAO
 */
public class SchedulePickerDialog extends JDialog {

    private Schedule selectedSchedule = null;
    private ScheduleDAO scheduleDAO = new ScheduleDAO();

    public SchedulePickerDialog(JFrame parent, Movie movie) {
        super(parent, "Select Schedule — " + movie.getTitle(), true);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setBackground(new Color(15, 15, 25));
        initComponents(movie);
    }

    private void initComponents(Movie movie) {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(new Color(15, 15, 25));
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel title = new JLabel(
            "Available Schedules — " + movie.getTitle(),
            SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(new Color(229, 9, 20));
        main.add(title, BorderLayout.NORTH);

        // Schedule list
        List<Schedule> schedules = scheduleDAO.getSchedulesByMovie(movie.getMovieId());

        if (schedules.isEmpty()) {
            JLabel empty = new JLabel(
                "No schedules available for this movie.",
                SwingConstants.CENTER
            );
            empty.setForeground(new Color(150, 150, 150));
            empty.setFont(new Font("Arial", Font.PLAIN, 14));
            main.add(empty, BorderLayout.CENTER);
        } else {
            JPanel listPanel = new JPanel(new GridLayout(schedules.size(), 1, 0, 10));
            listPanel.setBackground(new Color(15, 15, 25));
            listPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

            for (Schedule schedule : schedules) {
                JButton schedBtn = new JButton(
                    schedule.getRoom() + "   |   " +
                    schedule.getShowDate() + "   |   " +
                    schedule.getShowTime()
                );
                schedBtn.setBackground(new Color(25, 25, 40));
                schedBtn.setForeground(Color.WHITE);
                schedBtn.setFont(new Font("Arial", Font.PLAIN, 14));
                schedBtn.setFocusPainted(false);
                schedBtn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(30, 90, 200), 1),
                    BorderFactory.createEmptyBorder(12, 20, 12, 20)
                ));
                schedBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                schedBtn.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        schedBtn.setBackground(new Color(30, 90, 200));
                    }
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        schedBtn.setBackground(new Color(25, 25, 40));
                    }
                });

                schedBtn.addActionListener(e -> {
                    selectedSchedule = schedule;
                    dispose();
                });

                listPanel.add(schedBtn);
            }

            JScrollPane scroll = new JScrollPane(listPanel);
            scroll.setBackground(new Color(15, 15, 25));
            scroll.getViewport().setBackground(new Color(15, 15, 25));
            scroll.setBorder(null);
            main.add(scroll, BorderLayout.CENTER);
        }

        // Cancel button
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(60, 60, 80));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dispose());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(15, 15, 25));
        bottomPanel.add(cancelBtn);
        main.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(main);
    }

    public Schedule getSelectedSchedule() {
        return selectedSchedule;
    }
}