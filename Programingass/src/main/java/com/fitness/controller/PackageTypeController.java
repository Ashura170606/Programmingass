package com.fitness.controller;

import com.fitness.dao.PackageTypeDAO;
import com.fitness.model.PackageType;
import com.fitness.view.category.PackageTypePanel;

import javax.swing.*;
import java.util.List;

/**
 * Package Type Controller managing CRUD operations for package types.
 * Fitness Membership & Attendance System
 */
public class PackageTypeController {
    private final PackageTypePanel view;
    private final PackageTypeDAO packageTypeDAO;

    public PackageTypeController(PackageTypePanel view) {
        this.view = view;
        this.packageTypeDAO = new PackageTypeDAO();
        initController();
    }

    private void initController() {
        view.addAddListener(e -> handleAdd());
        view.addEditListener(e -> handleEdit());
        view.addDeleteListener(e -> handleDelete());
        view.addRefreshListener(e -> loadData());
        loadData();
    }

    public void loadData() {
        List<PackageType> list = packageTypeDAO.getAllPackageTypes();
        view.displayPackageTypes(list);
    }

    private void handleAdd() {
        JTextField txtName = new JTextField();
        JTextField txtPrice = new JTextField("0.0");
        JTextField txtDuration = new JTextField("1");
        JTextArea txtDesc = new JTextArea(3, 20);

        Object[] message = {
                "Package Name (e.g., Daily, Monthly, Yearly, VIP):", txtName,
                "Default Price ($):", txtPrice,
                "Default Duration (Months):", txtDuration,
                "Description:", new JScrollPane(txtDesc)
        };

        int option = JOptionPane.showConfirmDialog(view, message, "Add New Package Type", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Package Name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double price = Double.parseDouble(txtPrice.getText().trim());
                int duration = Integer.parseInt(txtDuration.getText().trim());
                PackageType pt = new PackageType(name, price, duration, txtDesc.getText().trim());
                if (packageTypeDAO.insert(pt)) {
                    JOptionPane.showMessageDialog(view, "Package Type added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to add package (name might already exist)!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Price or duration value is invalid!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleEdit() {
        Integer selectedId = view.getSelectedId();
        if (selectedId == null) {
            JOptionPane.showMessageDialog(view, "Please select a package row to edit!", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PackageType pt = packageTypeDAO.getById(selectedId);
        if (pt == null) return;

        JTextField txtName = new JTextField(pt.getTypeName());
        JTextField txtPrice = new JTextField(String.valueOf(pt.getDefaultPrice()));
        JTextField txtDuration = new JTextField(String.valueOf(pt.getDefaultDuration()));
        JTextArea txtDesc = new JTextArea(pt.getDescription(), 3, 20);

        Object[] message = {
                "Package Name:", txtName,
                "Default Price ($):", txtPrice,
                "Default Duration (Months):", txtDuration,
                "Description:", new JScrollPane(txtDesc)
        };

        int option = JOptionPane.showConfirmDialog(view, message, "Edit Package Type", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                pt.setTypeName(txtName.getText().trim());
                pt.setDefaultPrice(Double.parseDouble(txtPrice.getText().trim()));
                pt.setDefaultDuration(Integer.parseInt(txtDuration.getText().trim()));
                pt.setDescription(txtDesc.getText().trim());

                if (packageTypeDAO.update(pt)) {
                    JOptionPane.showMessageDialog(view, "Package Type updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to update package!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Invalid numeric input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDelete() {
        Integer selectedId = view.getSelectedId();
        if (selectedId == null) {
            JOptionPane.showMessageDialog(view, "Please select a package row to delete!", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view, "Are you sure you want to delete this package type?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (packageTypeDAO.delete(selectedId)) {
                JOptionPane.showMessageDialog(view, "Package Type deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(view, "Cannot delete package type (it is currently linked to existing members)!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
