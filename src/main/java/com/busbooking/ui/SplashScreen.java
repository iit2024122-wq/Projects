package com.busbooking.ui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class SplashScreen extends JWindow {
    private static final int WIDTH = 500;
    private static final int HEIGHT = 300;
    private static final int DISPLAY_TIME = 3000; // 3 seconds

    public SplashScreen() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);

        URL imageLocation = getClass().getResource("/images/bus-logo.png");
        JLabel imageLabel;
        if (imageLocation != null) {
            imageLabel = new JLabel(new ImageIcon(imageLocation));
        } else {
            imageLabel = new JLabel("BusBooking", JLabel.CENTER);
            imageLabel.setFont(new Font("Arial", Font.BOLD, 48));
        }
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        content.add(imageLabel, BorderLayout.CENTER);

        // Add title
        JLabel titleLabel = new JLabel("Bus Booking System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        content.add(titleLabel, BorderLayout.NORTH);

        // Add loading text
        JLabel loadingLabel = new JLabel("Loading...", JLabel.CENTER);
        loadingLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        content.add(loadingLabel, BorderLayout.SOUTH);

        // Set content pane
        setContentPane(content);

        // Center on screen
        pack();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setBounds((screenSize.width - WIDTH) / 2, (screenSize.height - HEIGHT) / 2, WIDTH, HEIGHT);
    }

    public void showSplash() {
        setVisible(true);
        try {
            Thread.sleep(DISPLAY_TIME);
        } catch (InterruptedException e) {
            // Handle interrupt
        }
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SplashScreen splash = new SplashScreen();
            splash.showSplash();
            // After splash screen, create and show main application window
            new LoginFrame().setVisible(true);
        });
    }
}