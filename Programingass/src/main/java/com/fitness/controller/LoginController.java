package com.fitness.controller;

import com.fitness.dao.StaffDAO;
import com.fitness.model.Staff;
import com.fitness.util.SessionManager;
import com.fitness.view.login.LoginFrame;

import javax.swing.*;

/**
 * Staff Login Controller (LoginController)
 * Handles authentication events from LoginFrame, verifies credentials via StaffDAO,
 * stores active session in SessionManager, and transitions to MainFrame.
 */
public class LoginController {
    private final LoginFrame loginFrame;
    private final StaffDAO staffDAO;

    public LoginController(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        this.staffDAO = new StaffDAO();
        initController();
    }

    private void initController() {
        loginFrame.addLoginListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = loginFrame.getUsername();
        String password = loginFrame.getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            loginFrame.setErrorMessage("Please enter both username and password!");
            return;
        }

        Staff staff = staffDAO.authenticate(username, password);

        if (staff != null) {
            SessionManager.getInstance().login(staff);
            loginFrame.setErrorMessage(" ");
            loginFrame.setVisible(false);

            SwingUtilities.invokeLater(() -> {
                MainController mainController = new MainController();
                mainController.showMainFrame();
            });
        } else {
            loginFrame.setErrorMessage("Invalid username or password!");
        }
    }

    public void showLoginFrame() {
        loginFrame.clearFields();
        loginFrame.setVisible(true);
    }
}
