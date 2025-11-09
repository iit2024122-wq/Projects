package com.busbooking;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;

public class TestDriver {
    public static void main(String[] args) {
        try {
            // Set look and feel
            FlatLightLaf.setup();
            UIManager.setLookAndFeel(new FlatLightLaf());
            
            // Show test frame
            SwingUtilities.invokeLater(() -> {
                JFrame frame = new JFrame("Test Driver");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(300, 200);
                frame.setLocationRelativeTo(null);
                
                JPanel panel = new JPanel();
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                
                JButton testDbButton = new JButton("Test Database Connection");
                testDbButton.addActionListener(e -> testDatabaseConnection());
                panel.add(testDbButton);
                
                frame.add(panel);
                frame.setVisible(true);
            });
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Error starting test driver: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private static void testDatabaseConnection() {
        try {
            com.busbooking.db.DatabaseConnection.getInstance().getConnection();
            JOptionPane.showMessageDialog(null,
                "Database connection successful!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Database connection failed: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}