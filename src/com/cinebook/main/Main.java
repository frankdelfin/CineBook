package com.cinebook.main;

import com.cinebook.gui.LoadingScreen;
import com.cinebook.gui.MainFrame;
import com.cinebook.utils.DBConnection;
import com.cinebook.utils.DataSeeder;
import com.cinebook.utils.DatabaseInitializer;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        // Initialize database before GUI starts
        DBConnection.getConnection();
        DatabaseInitializer.initialize();
        DataSeeder.seed();

        SwingUtilities.invokeLater(() -> {

            // Show loading screen
            LoadingScreen loading = new LoadingScreen();
            loading.setVisible(true);
            loading.startProgress();

            // After 3 seconds — hide loading, show login
            Timer showMain = new Timer(3000, e -> {
                loading.setVisible(false);
                loading.dispose();

                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            });
            showMain.setRepeats(false);
            showMain.start();
        });
    }
}

