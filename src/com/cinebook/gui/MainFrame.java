package com.cinebook.gui;

import com.cinebook.gui.admin.AdminDashboard;
import com.cinebook.gui.admin.ManageUsersPanel;
import com.cinebook.gui.admin.MovieManagementPanel;
import com.cinebook.gui.admin.ReportsPanel;
import com.cinebook.gui.admin.ScheduleManagementPanel;
import com.cinebook.gui.auth.LoginPanel;
import com.cinebook.gui.auth.SignupPanel;
import com.cinebook.gui.customer.BrowseMoviesPanel;
import com.cinebook.gui.customer.CustomerDashboard;
import com.cinebook.gui.customer.MyBookingsPanel;
import com.cinebook.gui.customer.MyProfilePanel;
import com.cinebook.gui.customer.PaymentPanel;
import com.cinebook.gui.customer.SeatSelectionPanel;
import com.cinebook.model.Movie;
import com.cinebook.model.Schedule;
import java.awt.*;
import javax.swing.*;

/**
 * MainFrame — Single application window using CardLayout.
 *
 * OOP Concepts:
 * - Encapsulation: panels managed internally
 * - Composition: MainFrame is composed of multiple panels
 * - Loose Coupling: panels navigate via MainFrame methods
 */
public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private CustomerDashboard customerDashboard;
    private AdminDashboard adminDashboard;
    private MovieManagementPanel moviePanel;
    private BrowseMoviesPanel browseMoviesPanel;
    private ScheduleManagementPanel schedulePanel;
    private SeatSelectionPanel seatSelectionPanel;
    private PaymentPanel paymentPanel;
    private ReportsPanel reportsPanel;
    private MyBookingsPanel myBookingsPanel;
    private MyProfilePanel myProfilePanel;
    private ManageUsersPanel manageUsersPanel;

    // Panel name constants
    public static final String LOGIN    = "LOGIN";
    public static final String SIGNUP   = "SIGNUP";
    public static final String ADMIN    = "ADMIN";
    public static final String CUSTOMER = "CUSTOMER";
    public static final String MOVIES = "MOVIES";
    public static final String BROWSE_MOVIES = "BROWSE_MOVIES";
    public static final String SCHEDULES = "SCHEDULES";
    public static final String SEATS = "SEATS";
    public static final String PAYMENT = "PAYMENT";
    public static final String REPORTS = "REPORTS";
    public static final String MY_BOOKINGS = "MY_BOOKINGS";
    public static final String MY_PROFILE = "MY_PROFILE";
    public static final String MANAGE_USERS = "MANAGE_USERS";

    private LoginPanel loginPanel;
    private SignupPanel signupPanel;

    public MainFrame() {
        initFrame();
        initPanels();
        showPanel(LOGIN);
    }

    private void initFrame() {
        setTitle("CineBook — Cinema Ticket Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void initPanels() {
        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);

        loginPanel  = new LoginPanel(this);
        signupPanel = new SignupPanel(this);

        customerDashboard = new CustomerDashboard(this);
        adminDashboard = new AdminDashboard(this);
        moviePanel = new MovieManagementPanel(this);
        browseMoviesPanel = new BrowseMoviesPanel(this);
        schedulePanel = new ScheduleManagementPanel(this);
        seatSelectionPanel = new SeatSelectionPanel(this);
        paymentPanel = new PaymentPanel(this);
        reportsPanel = new ReportsPanel(this);
        myBookingsPanel = new MyBookingsPanel(this);
        myProfilePanel = new MyProfilePanel(this);
        manageUsersPanel = new ManageUsersPanel(this);
        mainPanel.add(manageUsersPanel, MANAGE_USERS);
        mainPanel.add(myProfilePanel, MY_PROFILE);
        mainPanel.add(myBookingsPanel, MY_BOOKINGS);
        mainPanel.add(reportsPanel, REPORTS);
        mainPanel.add(paymentPanel, PAYMENT);
        mainPanel.add(seatSelectionPanel, SEATS);
        mainPanel.add(schedulePanel, SCHEDULES);
        mainPanel.add(browseMoviesPanel, BROWSE_MOVIES);
        mainPanel.add(moviePanel, MOVIES);
        mainPanel.add(adminDashboard, ADMIN);
        mainPanel.add(loginPanel,         LOGIN);
        mainPanel.add(signupPanel,        SIGNUP);
        mainPanel.add(customerDashboard,  CUSTOMER);

        add(mainPanel);
    }

        public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);

        if (panelName.equals(LOGIN))    loginPanel.clearFields();
        if (panelName.equals(SIGNUP))   signupPanel.clearFields();
        if (panelName.equals(CUSTOMER)) customerDashboard.refresh();
        if (panelName.equals(ADMIN)) adminDashboard.refresh();
        if (panelName.equals(BROWSE_MOVIES)) browseMoviesPanel.refresh();
        if (panelName.equals(SCHEDULES)) schedulePanel.refresh();
        if (panelName.equals(REPORTS)) reportsPanel.refresh();
        if (panelName.equals(MY_BOOKINGS)) myBookingsPanel.refresh();
        if (panelName.equals(MY_PROFILE)) myProfilePanel.refresh();
        if (panelName.equals(MANAGE_USERS)) manageUsersPanel.refresh();
    }

        public void addPanel(JPanel panel, String name) {
            mainPanel.add(panel, name);
        }

        public void showSeatSelection(com.cinebook.model.Schedule schedule,
                                com.cinebook.model.Movie movie) {
        seatSelectionPanel.loadSchedule(schedule, movie);
        showPanel(SEATS);
    }

        public void showPayment(Movie movie, Schedule schedule,
                            java.util.List<com.cinebook.model.Seat> seats,
                            double total) {
        paymentPanel.loadPayment(movie, schedule, seats, total);
        showPanel(PAYMENT);
    }
}