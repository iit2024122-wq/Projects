package com.busbooking;

import com.busbooking.db.DatabaseInitializer;
import com.busbooking.ui.LoginFrame;
import com.busbooking.ui.SplashScreen;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            FlatLightLaf.setup();
            UIManager.setLookAndFeel(new FlatLightLaf());

            DatabaseInitializer.initializeDatabase();

            SwingUtilities.invokeLater(() -> {
                SplashScreen splash = new SplashScreen();
                splash.showSplash();
                new LoginFrame().setVisible(true);
            });

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error starting application: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}