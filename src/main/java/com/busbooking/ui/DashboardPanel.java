package com.busbooking.ui;

import com.busbooking.model.User;
import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private final User currentUser;
    private final JTabbedPane tabbedPane;
    
    public DashboardPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        
        // Create welcome label
        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername() + "!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create tabbed pane for different sections
        tabbedPane = new JTabbedPane();
        
        // Add tabs based on user role
        if ("ADMIN".equals(user.getRole())) {
            tabbedPane.addTab("Manage Buses", new ManageBusesPanel());
            tabbedPane.addTab("View Bookings", new ViewBookingsPanel(user));
            tabbedPane.addTab("User Management", new UserManagementPanel());
        } else {
            ViewBookingsPanel myBookingsPanel = new ViewBookingsPanel(user);
            tabbedPane.addTab("Available Buses", new BusListPanel(user, myBookingsPanel::refreshBookings));
            tabbedPane.addTab("My Bookings", myBookingsPanel);
            tabbedPane.addTab("My Profile", new UserProfilePanel(user));
        }
        
        // Create logout button
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        
        // Add components to panel
        add(welcomeLabel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        
        // Create button panel for logout
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(logoutButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Set preferred size
        setPreferredSize(new Dimension(800, 600));
    }
    
    private void logout() {
        // Show confirmation dialog
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            // Get the parent window
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof JFrame) {
                // Remove all components
                ((JFrame) window).getContentPane().removeAll();
                // Add login panel
                ((JFrame) window).getContentPane().add(new LoginPanel());
                // Revalidate and repaint
                window.revalidate();
                window.repaint();
                // Resize to fit login panel
                window.pack();
                window.setLocationRelativeTo(null);
            }
        }
    }
}