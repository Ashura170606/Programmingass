package com.fitness.controller;

import com.fitness.dao.MemberDAO;
import com.fitness.dao.MembershipTierDAO;
import com.fitness.dao.PackageTypeDAO;
import com.fitness.model.Member;
import com.fitness.model.MembershipTier;
import com.fitness.model.PackageType;
import com.fitness.util.SessionManager;
import com.fitness.view.member.MemberFormDialog;
import com.fitness.view.member.MemberPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Member Controller managing logic and data synchronization for MemberPanel and MemberFormDialog.
 * Fitness Membership & Attendance System
 */
public class MemberController {
    private final MemberPanel view;
    private final MemberDAO memberDAO;
    private final PackageTypeDAO packageTypeDAO;
    private final MembershipTierDAO tierDAO;

    public MemberController(MemberPanel view) {
        this.view = view;
        this.memberDAO = new MemberDAO();
        this.packageTypeDAO = new PackageTypeDAO();
        this.tierDAO = new MembershipTierDAO();
        initController();
    }

    private void initController() {
        view.addAddListener(e -> handleAdd());
        view.addEditListener(e -> handleEdit());
        view.addDeleteListener(e -> handleDelete());
        view.addViewDetailListener(e -> handleViewDetail());
        view.addCheckInListener(e -> handleCheckIn());
        view.addSearchListener(e -> handleSearch());
        view.addRefreshListener(e -> loadAllMembers());

        loadAllMembers();
    }

    public void loadAllMembers() {
        List<Member> members = memberDAO.getAllMembers();
        view.displayMembers(members);
    }

    /**
     * Add a new member
     */
    private void handleAdd() {
        List<PackageType> packages = packageTypeDAO.getAllPackageTypes();
        List<MembershipTier> tiers = tierDAO.getAllTiers();

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(view);
        MemberFormDialog dialog = new MemberFormDialog(parentFrame, "Add New Member", packages, tiers);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Member newMember = dialog.getMemberData();

            // Check duplicate member code
            if (memberDAO.existsByMemberCode(newMember.getMemberCode())) {
                JOptionPane.showMessageDialog(view,
                        "Member Code '" + newMember.getMemberCode() + "' already exists in the system! Please choose a different code.",
                        "Duplicate Member Code", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Record audit creator from current active session
            newMember.setCreatedBy(SessionManager.getInstance().getCurrentUsername());

            if (memberDAO.insertMember(newMember)) {
                JOptionPane.showMessageDialog(view, "Member '" + newMember.getFullName() + "' added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAllMembers();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to add member!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Update/Modify member information based on Member Code
     */
    private void handleEdit() {
        String code = view.getSelectedMemberCode();
        if (code == null) {
            code = JOptionPane.showInputDialog(view, "Please enter the Member Code to update:");
            if (code == null || code.trim().isEmpty()) return;
            code = code.trim();
        }

        Member member = memberDAO.getMemberByCode(code);
        if (member == null) {
            JOptionPane.showMessageDialog(view, "No member found with code: " + code, "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<PackageType> packages = packageTypeDAO.getAllPackageTypes();
        List<MembershipTier> tiers = tierDAO.getAllTiers();

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(view);
        MemberFormDialog dialog = new MemberFormDialog(parentFrame, "Update Member Profile: " + code, packages, tiers);
        dialog.setMemberData(member, true);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Member updated = dialog.getMemberData();
            if (memberDAO.updateMember(updated)) {
                JOptionPane.showMessageDialog(view, "Member profile '" + updated.getMemberCode() + "' updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAllMembers();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to update member profile!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Delete a member profile by Member Code
     */
    private void handleDelete() {
        String code = view.getSelectedMemberCode();
        if (code == null) {
            code = JOptionPane.showInputDialog(view, "Please enter the Member Code to delete:");
            if (code == null || code.trim().isEmpty()) return;
            code = code.trim();
        }

        Member member = memberDAO.getMemberByCode(code);
        if (member == null) {
            JOptionPane.showMessageDialog(view, "No member found with code: " + code, "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view,
                "Are you sure you want to delete member [" + member.getMemberCode() + " - " + member.getFullName() + "]?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (memberDAO.deleteMemberByCode(code)) {
                JOptionPane.showMessageDialog(view, "Member profile '" + code + "' deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAllMembers();
            } else {
                JOptionPane.showMessageDialog(view, "Failed to delete member profile!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * View member details by Member Code
     */
    private void handleViewDetail() {
        String code = view.getSelectedMemberCode();
        if (code == null) {
            code = JOptionPane.showInputDialog(view, "Enter Member Code to view details:");
            if (code == null || code.trim().isEmpty()) return;
            code = code.trim();
        }

        Member member = memberDAO.getMemberByCode(code);
        if (member == null) {
            JOptionPane.showMessageDialog(view, "No member found with code: " + code, "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<PackageType> packages = packageTypeDAO.getAllPackageTypes();
        List<MembershipTier> tiers = tierDAO.getAllTiers();

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(view);
        MemberFormDialog dialog = new MemberFormDialog(parentFrame, "Member Details: " + code, packages, tiers);
        dialog.setMemberData(member, false);
        dialog.setViewOnlyMode();
        dialog.setVisible(true);
    }

    /**
     * Attendance Check-in
     */
    private void handleCheckIn() {
        String code = view.getSelectedMemberCode();
        if (code == null) {
            code = JOptionPane.showInputDialog(view, "Scan or enter Member Code to check-in:");
            if (code == null || code.trim().isEmpty()) return;
            code = code.trim();
        }

        Member member = memberDAO.getMemberByCode(code);
        if (member == null) {
            JOptionPane.showMessageDialog(view, "No member found with code: " + code, "Check-in Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Warning if status is not Active
        if (!"Active".equalsIgnoreCase(member.getActiveStatus())) {
            int proceed = JOptionPane.showConfirmDialog(view,
                    "STATUS WARNING: Member [" + member.getFullName() + "] currently has status: " + member.getActiveStatus() +
                            "\nDo you wish to proceed with check-in?",
                    "Status Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (proceed != JOptionPane.YES_OPTION) return;
        }

        if (memberDAO.incrementCheckIn(code)) {
            Member updated = memberDAO.getMemberByCode(code);
            JOptionPane.showMessageDialog(view,
                    "Check-in successful for member: " + updated.getFullName() +
                            "\nTotal Check-in Count: " + updated.getCheckInCount(),
                    "Check-in Successful", JOptionPane.INFORMATION_MESSAGE);
            loadAllMembers();
        } else {
            JOptionPane.showMessageDialog(view, "Check-in failed!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Search members by keyword
     */
    private void handleSearch() {
        String keyword = view.getSearchKeyword();
        if (keyword.isEmpty()) {
            loadAllMembers();
            return;
        }
        List<Member> results = memberDAO.searchMembers(keyword);
        view.displayMembers(results);
    }
}
