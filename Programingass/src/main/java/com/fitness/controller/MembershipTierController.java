package com.fitness.controller;

import com.fitness.dao.MembershipTierDAO;
import com.fitness.model.MembershipTier;
import com.fitness.view.category.MembershipTierPanel;

import javax.swing.*;
import java.util.List;

/**
 * Membership Tier Controller managing CRUD operations for membership tiers.
 * Fitness Membership & Attendance System
 */
public class MembershipTierController {
    private final MembershipTierPanel view;
    private final MembershipTierDAO tierDAO;

    public MembershipTierController(MembershipTierPanel view) {
        this.view = view;
        this.tierDAO = new MembershipTierDAO();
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
        List<MembershipTier> list = tierDAO.getAllTiers();
        view.displayTiers(list);
    }

    private void handleAdd() {
        JTextField txtName = new JTextField();
        JTextField txtDiscount = new JTextField("0");
        JTextArea txtBenefits = new JTextArea(3, 20);

        Object[] message = {
                "Tier Name (e.g., Standard, Premium, Elite):", txtName,
                "Discount Percentage (%):", txtDiscount,
                "Benefits & Privileges:", new JScrollPane(txtBenefits)
        };

        int option = JOptionPane.showConfirmDialog(view, message, "Add New Membership Tier", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Tier Name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double discount = Double.parseDouble(txtDiscount.getText().trim());
                MembershipTier tier = new MembershipTier(name, discount, txtBenefits.getText().trim());
                if (tierDAO.insert(tier)) {
                    JOptionPane.showMessageDialog(view, "Membership Tier added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to add tier (name might already exist)!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Discount value must be a valid number!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleEdit() {
        Integer selectedId = view.getSelectedId();
        if (selectedId == null) {
            JOptionPane.showMessageDialog(view, "Please select a tier row to edit!", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MembershipTier tier = tierDAO.getById(selectedId);
        if (tier == null) return;

        JTextField txtName = new JTextField(tier.getTierName());
        JTextField txtDiscount = new JTextField(String.valueOf(tier.getDiscountPercent()));
        JTextArea txtBenefits = new JTextArea(tier.getBenefits(), 3, 20);

        Object[] message = {
                "Tier Name:", txtName,
                "Discount Percentage (%):", txtDiscount,
                "Benefits & Privileges:", new JScrollPane(txtBenefits)
        };

        int option = JOptionPane.showConfirmDialog(view, message, "Edit Membership Tier", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                tier.setTierName(txtName.getText().trim());
                tier.setDiscountPercent(Double.parseDouble(txtDiscount.getText().trim()));
                tier.setBenefits(txtBenefits.getText().trim());

                if (tierDAO.update(tier)) {
                    JOptionPane.showMessageDialog(view, "Membership Tier updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(view, "Failed to update tier!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(view, "Invalid numeric input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDelete() {
        Integer selectedId = view.getSelectedId();
        if (selectedId == null) {
            JOptionPane.showMessageDialog(view, "Please select a tier row to delete!", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view, "Are you sure you want to delete this membership tier?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (tierDAO.delete(selectedId)) {
                JOptionPane.showMessageDialog(view, "Membership Tier deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(view, "Cannot delete membership tier (it is currently linked to existing members)!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
