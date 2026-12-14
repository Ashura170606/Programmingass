package com.fitness.view.member;

import com.fitness.model.Member;
import com.fitness.model.MembershipTier;
import com.fitness.model.PackageType;
import com.fitness.view.components.ComboBoxItemRenderer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Member Profile Form Dialog (Add / Edit / View Details)
 * Fitness Membership & Attendance System
 */
public class MemberFormDialog extends JDialog {
    private JTextField txtMemberCode;
    private JTextField txtFullName;
    private JComboBox<String> cmbGender;
    private JTextField txtPhone;
    private JComboBox<PackageType> cmbPackageType;
    private JComboBox<MembershipTier> cmbMembershipTier;
    private JTextField txtPrice;
    private JSpinner spnDuration;
    private JComboBox<String> cmbStatus;
    private JSpinner spnCheckIn;

    private JButton btnSave;
    private JButton btnCancel;

    private boolean saved = false;
    private boolean isEditMode = false;
    private Member currentMember;

    public MemberFormDialog(Frame parent, String title, List<PackageType> packageTypes, List<MembershipTier> tiers) {
        super(parent, title, true);
        initComponents(packageTypes, tiers);
    }

    private void initComponents(List<PackageType> packageTypes, List<MembershipTier> tiers) {
        setSize(520, 560);
        setResizable(false);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Fields
        txtMemberCode = new JTextField(15);
        txtFullName = new JTextField(20);

        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});

        txtPhone = new JTextField(15);

        cmbPackageType = new JComboBox<>();
        cmbPackageType.setRenderer(new ComboBoxItemRenderer());
        if (packageTypes != null) {
            for (PackageType pt : packageTypes) {
                cmbPackageType.addItem(pt);
            }
        }

        cmbMembershipTier = new JComboBox<>();
        cmbMembershipTier.setRenderer(new ComboBoxItemRenderer());
        if (tiers != null) {
            for (MembershipTier mt : tiers) {
                cmbMembershipTier.addItem(mt);
            }
        }

        txtPrice = new JTextField("0.0", 10);
        spnDuration = new JSpinner(new SpinnerNumberModel(1, 1, 120, 1));

        cmbStatus = new JComboBox<>(new String[]{"Active", "Expired", "Frozen"});

        spnCheckIn = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));

        // Auto-fill price and duration defaults when package changes
        cmbPackageType.addActionListener(e -> {
            PackageType selected = (PackageType) cmbPackageType.getSelectedItem();
            if (selected != null && !isEditMode) {
                txtPrice.setText(String.valueOf(selected.getDefaultPrice()));
                spnDuration.setValue(selected.getDefaultDuration() > 0 ? selected.getDefaultDuration() : 1);
            }
        });

        // Add components to GridBagLayout
        int row = 0;
        addFormRow(formPanel, gbc, row++, "Member Code*:", txtMemberCode);
        addFormRow(formPanel, gbc, row++, "Full Name*:", txtFullName);
        addFormRow(formPanel, gbc, row++, "Gender:", cmbGender);
        addFormRow(formPanel, gbc, row++, "Phone Number:", txtPhone);
        addFormRow(formPanel, gbc, row++, "Package Type*:", cmbPackageType);
        addFormRow(formPanel, gbc, row++, "Membership Tier*:", cmbMembershipTier);
        addFormRow(formPanel, gbc, row++, "Package Price ($/mo)*:", txtPrice);
        addFormRow(formPanel, gbc, row++, "Duration (Months)*:", spnDuration);
        addFormRow(formPanel, gbc, row++, "Active Status:", cmbStatus);
        addFormRow(formPanel, gbc, row++, "Check-in Count:", spnCheckIn);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        btnSave = new JButton("Save Profile");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.setBackground(new Color(46, 125, 50));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnCancel.setFocusPainted(false);

        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);

        btnCancel.addActionListener(e -> {
            saved = false;
            dispose();
        });

        btnSave.addActionListener(e -> handleSave());

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private void handleSave() {
        // Validate inputs
        String code = txtMemberCode.getText().trim();
        String name = txtFullName.getText().trim();
        String phone = txtPhone.getText().trim();

        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Member Code!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            txtMemberCode.requestFocus();
            return;
        }

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Full Name!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            txtFullName.requestFocus();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(txtPrice.getText().trim());
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Package price cannot be negative!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                txtPrice.requestFocus();
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Package price must be a valid number!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            txtPrice.requestFocus();
            return;
        }

        int duration = (int) spnDuration.getValue();
        if (duration <= 0) {
            JOptionPane.showMessageDialog(this, "Duration must be at least 1 month!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (currentMember == null) {
            currentMember = new Member();
        }

        currentMember.setMemberCode(code);
        currentMember.setFullName(name);
        currentMember.setGender((String) cmbGender.getSelectedItem());
        currentMember.setPhoneNumber(phone);
        currentMember.setPackageType((PackageType) cmbPackageType.getSelectedItem());
        currentMember.setMembershipTier((MembershipTier) cmbMembershipTier.getSelectedItem());
        currentMember.setPrice(price);
        currentMember.setDuration(duration);
        currentMember.setActiveStatus((String) cmbStatus.getSelectedItem());
        currentMember.setCheckInCount((int) spnCheckIn.getValue());

        saved = true;
        dispose();
    }

    public void setMemberData(Member m, boolean isEdit) {
        this.currentMember = m;
        this.isEditMode = isEdit;

        txtMemberCode.setText(m.getMemberCode());
        txtMemberCode.setEditable(!isEdit); // Lock member code during edit

        txtFullName.setText(m.getFullName());
        cmbGender.setSelectedItem(m.getGender());
        txtPhone.setText(m.getPhoneNumber());

        if (m.getPackageType() != null) {
            for (int i = 0; i < cmbPackageType.getItemCount(); i++) {
                PackageType pt = cmbPackageType.getItemAt(i);
                if (pt.getId() == m.getPackageType().getId()) {
                    cmbPackageType.setSelectedIndex(i);
                    break;
                }
            }
        }

        if (m.getMembershipTier() != null) {
            for (int i = 0; i < cmbMembershipTier.getItemCount(); i++) {
                MembershipTier mt = cmbMembershipTier.getItemAt(i);
                if (mt.getId() == m.getMembershipTier().getId()) {
                    cmbMembershipTier.setSelectedIndex(i);
                    break;
                }
            }
        }

        txtPrice.setText(String.valueOf(m.getPrice()));
        spnDuration.setValue(m.getDuration() > 0 ? m.getDuration() : 1);
        cmbStatus.setSelectedItem(m.getActiveStatus());
        spnCheckIn.setValue(m.getCheckInCount());
    }

    public void setViewOnlyMode() {
        txtMemberCode.setEditable(false);
        txtFullName.setEditable(false);
        cmbGender.setEnabled(false);
        txtPhone.setEditable(false);
        cmbPackageType.setEnabled(false);
        cmbMembershipTier.setEnabled(false);
        txtPrice.setEditable(false);
        spnDuration.setEnabled(false);
        cmbStatus.setEnabled(false);
        spnCheckIn.setEnabled(false);
        btnSave.setVisible(false);
        btnCancel.setText("Close");
    }

    public boolean isSaved() {
        return saved;
    }

    public Member getMemberData() {
        return currentMember;
    }
}
