package com.fitness.view.analytics;

import com.fitness.model.Member;
import com.fitness.model.PackageType;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Attendance & Membership Analytics Panel (AnalyticsPanel)
 * Fulfills all 5 required analytics functions:
 * 1. Display members based on selected Package Type
 * 2. Display members with status "Active"
 * 3. Display members with status "Expired" (Need renewal)
 * 4. Display members sorted by Total Revenue generated in ascending order (Price * Duration)
 * 5. Display members with a Package Price greater than $50
 */
public class AnalyticsPanel extends JPanel {
    private JTable analyticsTable;
    private DefaultTableModel tableModel;

    // Filter controls
    private JComboBox<String> cmbPackageFilter;
    private JButton btnFilterPackage;
    private JButton btnFilterActive;
    private JButton btnFilterExpired;
    private JButton btnFilterRevenueAsc;
    private JButton btnFilterPriceAbove50;
    private JButton btnResetAll;

    // KPI Cards
    private JLabel lblTotalMembers;
    private JLabel lblActiveCount;
    private JLabel lblExpiredCount;
    private JLabel lblTotalRevenue;
    private JLabel lblFilterDescription;

    public AnalyticsPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. Header & KPI Cards Panel
        JPanel topContainer = new JPanel(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("ATTENDANCE & MEMBERSHIP ANALYTICS");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(30, 41, 59));

        // KPI Summary Cards
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        lblTotalMembers = createCardLabel("0", "Total Filtered Members", new Color(59, 130, 246));
        lblActiveCount = createCardLabel("0", "Active Members", new Color(34, 197, 94));
        lblExpiredCount = createCardLabel("0", "Expired (Need Renewal)", new Color(239, 68, 68));
        lblTotalRevenue = createCardLabel("$0.00", "Total Package Revenue", new Color(168, 85, 247));

        kpiPanel.add(lblTotalMembers);
        kpiPanel.add(lblActiveCount);
        kpiPanel.add(lblExpiredCount);
        kpiPanel.add(lblTotalRevenue);

        topContainer.add(lblTitle, BorderLayout.NORTH);
        topContainer.add(kpiPanel, BorderLayout.CENTER);

        // 2. Analytics Toolbar (5 core required filters without emojis)
        JPanel filterToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filterToolbar.setBorder(BorderFactory.createTitledBorder("Attendance & Analytics Filters"));

        // (1) Filter by Package Type
        filterToolbar.add(new JLabel("Package Type:"));
        cmbPackageFilter = new JComboBox<>(new String[]{"-- All Packages --", "Daily", "Monthly", "Yearly", "VIP"});
        btnFilterPackage = new JButton("Filter Package");
        filterToolbar.add(cmbPackageFilter);
        filterToolbar.add(btnFilterPackage);

        // (2) Filter Active
        btnFilterActive = new JButton("Active Members");
        btnFilterActive.setToolTipText("Display members with Active status");
        filterToolbar.add(btnFilterActive);

        // (3) Filter Expired
        btnFilterExpired = new JButton("Expired (Need Renewal)");
        btnFilterExpired.setToolTipText("Display expired members who need renewal contact");
        filterToolbar.add(btnFilterExpired);

        // (4) Sort by Total Revenue Ascending
        btnFilterRevenueAsc = new JButton("Revenue Ascending (Price*Duration)");
        btnFilterRevenueAsc.setToolTipText("Display members sorted by Total Revenue generated in ascending order");
        filterToolbar.add(btnFilterRevenueAsc);

        // (5) Filter Price > $50
        btnFilterPriceAbove50 = new JButton("Price > $50");
        btnFilterPriceAbove50.setToolTipText("Display members with Package Price greater than $50");
        filterToolbar.add(btnFilterPriceAbove50);

        // Reset
        btnResetAll = new JButton("View All");
        filterToolbar.add(btnResetAll);

        topContainer.add(filterToolbar, BorderLayout.SOUTH);

        // 3. Center Table
        String[] columnNames = {
                "ID", "Member Code", "Full Name", "Package Type", "Membership Tier",
                "Price ($/mo)", "Duration (Months)", "Status", "Check-ins", "Total Revenue ($)"
        };

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        analyticsTable = new JTable(tableModel);
        analyticsTable.setRowHeight(28);
        analyticsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        analyticsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        analyticsTable.getColumnModel().getColumn(0).setCellRenderer(center);
        analyticsTable.getColumnModel().getColumn(1).setCellRenderer(center);
        analyticsTable.getColumnModel().getColumn(6).setCellRenderer(center);
        analyticsTable.getColumnModel().getColumn(7).setCellRenderer(center);
        analyticsTable.getColumnModel().getColumn(8).setCellRenderer(center);

        JScrollPane scrollPane = new JScrollPane(analyticsTable);

        // 4. Bottom Description
        lblFilterDescription = new JLabel("Displaying: All Members");
        lblFilterDescription.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblFilterDescription.setForeground(new Color(71, 85, 105));
        lblFilterDescription.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 0));

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(lblFilterDescription, BorderLayout.SOUTH);
    }

    private JLabel createCardLabel(String value, String title, Color color) {
        JLabel lbl = new JLabel("<html><div style='text-align: center; padding: 6px;'>" +
                "<span style='font-size: 16px; font-weight: bold; color: " + toHex(color) + ";'>" + value + "</span><br>" +
                "<span style='font-size: 10px; color: #64748b;'>" + title + "</span></div></html>", SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(new Color(248, 250, 252));
        lbl.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true));
        return lbl;
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    /**
     * Populate filtered members and update KPI summary cards
     */
    public void displayAnalyticsData(List<Member> members, String filterDescription) {
        tableModel.setRowCount(0);
        int active = 0;
        int expired = 0;
        double totalRevenue = 0.0;

        if (members != null) {
            for (Member m : members) {
                if ("Active".equalsIgnoreCase(m.getActiveStatus())) active++;
                if ("Expired".equalsIgnoreCase(m.getActiveStatus())) expired++;
                totalRevenue += m.getTotalRevenue();

                tableModel.addRow(new Object[]{
                        m.getId(),
                        m.getMemberCode(),
                        m.getFullName(),
                        m.getPackageTypeName(),
                        m.getMembershipTierName(),
                        String.format("$%.2f", m.getPrice()),
                        m.getDuration(),
                        m.getActiveStatus(),
                        m.getCheckInCount(),
                        String.format("$%.2f", m.getTotalRevenue())
                });
            }

            lblTotalMembers.setText(formatCardHtml(String.valueOf(members.size()), "Total Filtered Members", new Color(59, 130, 246)));
            lblActiveCount.setText(formatCardHtml(String.valueOf(active), "Active Members", new Color(34, 197, 94)));
            lblExpiredCount.setText(formatCardHtml(String.valueOf(expired), "Expired (Need Renewal)", new Color(239, 68, 68)));
            lblTotalRevenue.setText(formatCardHtml(String.format("$%.2f", totalRevenue), "Total Package Revenue", new Color(168, 85, 247)));
        }

        lblFilterDescription.setText("Displaying: " + (filterDescription != null ? filterDescription : "All Members"));
    }

    private String formatCardHtml(String value, String title, Color color) {
        return "<html><div style='text-align: center; padding: 6px;'>" +
                "<span style='font-size: 16px; font-weight: bold; color: " + toHex(color) + ";'>" + value + "</span><br>" +
                "<span style='font-size: 10px; color: #64748b;'>" + title + "</span></div></html>";
    }

    public String getSelectedPackageFilter() {
        int idx = cmbPackageFilter.getSelectedIndex();
        if (idx <= 0) return "ALL";
        return (String) cmbPackageFilter.getSelectedItem();
    }

    public void setPackageFilterList(List<PackageType> packageTypes) {
        cmbPackageFilter.removeAllItems();
        cmbPackageFilter.addItem("-- All Packages --");
        if (packageTypes != null) {
            for (PackageType pt : packageTypes) {
                cmbPackageFilter.addItem(pt.getTypeName());
            }
        }
    }

    // Action Listener Binders
    public void addFilterPackageListener(ActionListener l) {
        btnFilterPackage.addActionListener(l);
        cmbPackageFilter.addActionListener(l);
    }
    public void addFilterActiveListener(ActionListener l) { btnFilterActive.addActionListener(l); }
    public void addFilterExpiredListener(ActionListener l) { btnFilterExpired.addActionListener(l); }
    public void addSortRevenueAscListener(ActionListener l) { btnFilterRevenueAsc.addActionListener(l); }
    public void addFilterPriceAbove50Listener(ActionListener l) { btnFilterPriceAbove50.addActionListener(l); }
    public void addResetAllListener(ActionListener l) { btnResetAll.addActionListener(l); }
}
