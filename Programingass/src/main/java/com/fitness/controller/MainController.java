package com.fitness.controller;

import com.fitness.model.Staff;
import com.fitness.util.SessionManager;
import com.fitness.view.login.LoginFrame;
import com.fitness.view.main.MainFrame;

import javax.swing.*;

/**
 * Main Controller coordinating application views and sub-controllers.
 * Fitness Membership & Attendance System
 */
public class MainController {
    private final MainFrame mainFrame;
    private MemberController memberController;
    private AnalyticsController analyticsController;
    private PackageTypeController packageTypeController;
    private MembershipTierController membershipTierController;

    public MainController() {
        this.mainFrame = new MainFrame();
        initSubControllers();
        initEvents();
    }

    private void initSubControllers() {
        this.memberController = new MemberController(mainFrame.getMemberPanel());
        this.analyticsController = new AnalyticsController(mainFrame.getAnalyticsPanel());
        this.packageTypeController = new PackageTypeController(mainFrame.getPackageTypePanel());
        this.membershipTierController = new MembershipTierController(mainFrame.getMembershipTierPanel());

        Staff currentStaff = SessionManager.getInstance().getCurrentStaff();
        if (currentStaff != null) {
            mainFrame.setCurrentUserBadge(currentStaff.getFullName(), currentStaff.getRole());
            mainFrame.applyRolePermissions(currentStaff.isAdmin());
        }
    }

    private void initEvents() {
        mainFrame.addLogoutListener(e -> handleLogout());

        // Automatically refresh view data when switching between tabs
        mainFrame.setOnCardChange(cardName -> {
            if (MainFrame.CARD_MEMBER.equals(cardName)) {
                memberController.loadAllMembers();
            } else if (MainFrame.CARD_ANALYTICS.equals(cardName)) {
                analyticsController.refreshPackageFilterList();
                analyticsController.loadAllData();
            } else if (MainFrame.CARD_PACKAGE.equals(cardName)) {
                packageTypeController.loadData();
            } else if (MainFrame.CARD_TIER.equals(cardName)) {
                membershipTierController.loadData();
            }
        });
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Are you sure you want to log out of the system?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().logout();
            mainFrame.dispose();

            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                LoginController loginController = new LoginController(loginFrame);
                loginController.showLoginFrame();
            });
        }
    }

    public void showMainFrame() {
        mainFrame.setVisible(true);
    }
}
