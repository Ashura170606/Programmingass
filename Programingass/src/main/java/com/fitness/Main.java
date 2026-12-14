package com.fitness;

import com.fitness.controller.LoginController;
import com.fitness.util.DatabaseHelper;
import com.fitness.view.login.LoginFrame;

import javax.swing.*;

/**
 * Main application entry point for Fitness Membership & Attendance System.
 * Sets up modern Look and Feel (FlatLaf), verifies database connection,
 * and launches the login window.
 */
public class Main {
    public static void main(String[] args) {
        // 1. Configure modern UI Look and Feel
        setupLookAndFeel();

        // 2. Launch application in Swing Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Check database connectivity
            boolean dbConnected = DatabaseHelper.getInstance().testConnection();
            if (!dbConnected) {
                int option = JOptionPane.showOptionDialog(
                        null,
                        "WARNING: Unable to connect to MySQL Server at 127.0.0.1:3306!\n\n" +
                                "Possible reasons:\n" +
                                "1. MySQL service is not started in Laragon or XAMPP.\n" +
                                "2. Root credentials or port differ from src/main/resources/db.properties.\n\n" +
                                "Do you want to continue opening the application anyway?",
                        "Database Connection Warning",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        new String[]{"Continue", "Exit"},
                        "Continue"
                );
                if (option != 0) {
                    System.exit(0);
                    return;
                }
            }

            // Open login screen
            LoginFrame loginFrame = new LoginFrame();
            LoginController loginController = new LoginController(loginFrame);
            loginController.showLoginFrame();
        });
    }

    private static void setupLookAndFeel() {
        try {
            // Load FlatLaf modern light theme
            Class<?> flatLafClass = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            LookAndFeel laf = (LookAndFeel) flatLafClass.getDeclaredConstructor().newInstance();
            UIManager.setLookAndFeel(laf);
        } catch (Exception e) {
            // Fallback to native system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // Keep default Swing look and feel
            }
        }
    }
}
