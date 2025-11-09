package com.busbooking.ui;

import com.busbooking.model.User;
import com.busbooking.service.UserService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class UserProfilePanel extends JPanel {
    private final User currentUser;
    private final UserService userService;
    
    private JTextField usernameField;
    private JTextField emailField;
    private JTextField fullNameField;
    private JTextField phoneField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    
    public UserProfilePanel(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        
        setLayout(new BorderLayout());
        
        // Create form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setText(currentUser.getUsername());
        usernameField.setEditable(false);
        formPanel.add(usernameField, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
    emailField = new JTextField(20);
    emailField.setText(defaultString(currentUser.getEmail()));
        formPanel.add(emailField, gbc);
        
        // Full Name
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
    fullNameField = new JTextField(20);
    fullNameField.setText(defaultString(currentUser.getFullName()));
        formPanel.add(fullNameField, gbc);
        
        // Phone
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
    phoneField = new JTextField(20);
    phoneField.setText(defaultString(currentUser.getPhoneNumber()));
        formPanel.add(phoneField, gbc);
        
        // New Password
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);
        
        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);
        
        add(formPanel, BorderLayout.CENTER);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton updateButton = new JButton("Update Profile");
        updateButton.addActionListener(this::handleUpdateProfile);
        buttonsPanel.add(updateButton);
        
        add(buttonsPanel, BorderLayout.SOUTH);
    }
    
    private void handleUpdateProfile(ActionEvent e) {
        // Validate passwords if they are provided
        String newPassword = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (!newPassword.isEmpty() && !newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                "Passwords do not match!",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            currentUser.setEmail(emailField.getText().trim());
            currentUser.setFullName(fullNameField.getText().trim());
            currentUser.setPhoneNumber(phoneField.getText().trim());
            
            if (!newPassword.isEmpty()) {
                currentUser.setPassword(newPassword);
            }
            
            if (userService.updateUser(currentUser)) {
                JOptionPane.showMessageDialog(this,
                    "Profile updated successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Clear password fields
                passwordField.setText("");
                confirmPasswordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to update profile",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error updating profile: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }
}