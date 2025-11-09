package com.busbooking.ui;

import com.busbooking.model.User;
import com.busbooking.ui.components.SwingHelper;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final User currentUser;
    private JTabbedPane tabbedPane;
    
    public MainFrame(User user) {
        this.currentUser = user;
        initializeUI();
    }
    
    private void initializeUI() {
        String displayName = currentUser.getFullName() != null && !currentUser.getFullName().isBlank()
            ? currentUser.getFullName()
            : currentUser.getUsername();
        setTitle("Bus Booking System - Welcome " + displayName);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        tabbedPane = new JTabbedPane();
        
        if (currentUser.isAdmin()) {
            tabbedPane.addTab("Manage Buses", new ManageBusesPanel());
            tabbedPane.addTab("User Management", new UserManagementPanel());
            tabbedPane.addTab("View All Bookings", new ViewBookingsPanel(currentUser));
        } else {
            tabbedPane.addTab("Available Buses", new BusListPanel(currentUser));
            tabbedPane.addTab("My Bookings", new ViewBookingsPanel(currentUser));
        }
        tabbedPane.addTab("Profile", new UserProfilePanel(currentUser));
        
        add(tabbedPane, BorderLayout.CENTER);
        
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        logoutItem.addActionListener(e -> handleLogout());
        exitItem.addActionListener(e -> handleExit());
        
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        
        aboutItem.addActionListener(e -> showAboutDialog());
        
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
        
        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
    }
    
    private void handleLogout() {
        if (SwingHelper.showConfirmation(this, "Are you sure you want to logout?")) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
    
    private void handleExit() {
        if (SwingHelper.showConfirmation(this, "Are you sure you want to exit?")) {
            System.exit(0);
        }
    }
    
    private void showAboutDialog() {
        JDialog aboutDialog = new JDialog(this, "About", true);
        aboutDialog.setLayout(new BorderLayout());
        
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JLabel titleLabel = new JLabel("Bus Booking System");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        contentPanel.add(titleLabel, gbc);
        
        contentPanel.add(new JLabel("Version 1.0.0"), gbc);
        contentPanel.add(new JLabel("© 2024 Your Company"), gbc);
        String description = "A comprehensive bus booking management system " +
                           "that allows users to book bus tickets and administrators " +
                           "to manage buses, bookings, and users.";
        
        JTextArea descArea = new JTextArea(description);
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(contentPanel.getBackground());
        descArea.setColumns(30);
        contentPanel.add(descArea, gbc);
        
        aboutDialog.add(contentPanel, BorderLayout.CENTER);
        
        // OK button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> aboutDialog.dispose());
        buttonPanel.add(okButton);
        aboutDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        aboutDialog.pack();
        aboutDialog.setLocationRelativeTo(this);
        aboutDialog.setVisible(true);
    }
}