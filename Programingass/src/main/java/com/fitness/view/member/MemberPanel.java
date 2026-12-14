package com.fitness.view.member;

import com.fitness.model.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Membership Information Management Panel (MemberPanel)
 * Fulfills all core requirements:
 * - Show all members
 * - Add a new member
 * - Update/Modify member information based on Member Code
 * - Delete a member profile by Member Code
 * - View member details by Member Code
 * - Attendance Check-in
 */
public class MemberPanel extends JPanel {
    private JTable memberTable;
    private DefaultTableModel tableModel;

    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton btnRefresh;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnViewDetail;
    private JButton btnCheckIn;

    private JLabel lblTotalCount;

    public MemberPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top Header & Search Toolbar
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel lblTitle = new JLabel("MEMBERSHIP INFORMATION MANAGEMENT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(30, 41, 59));
        titlePanel.add(lblTitle);

        JPanel searchToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        txtSearch = new JTextField(18);
        txtSearch.putClientProperty("JTextField.placeholderText", "Enter Code, Name or Phone...");
        btnSearch = new JButton("Search");
        btnRefresh = new JButton("Refresh");

        searchToolbar.add(new JLabel("Search:"));
        searchToolbar.add(txtSearch);
        searchToolbar.add(btnSearch);
        searchToolbar.add(btnRefresh);

        topPanel.add(titlePanel, BorderLayout.WEST);
        topPanel.add(searchToolbar, BorderLayout.EAST);

        // Center Table Panel
        String[] columnNames = {
                "ID", "Member Code", "Full Name", "Package Type", "Gender",
                "Membership Tier", "Phone Number", "Price ($/mo)", "Duration (Months)", "Status",
                "Check-ins", "Total Revenue ($)"
        };

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        memberTable = new JTable(tableModel);
        memberTable.setRowHeight(28);
        memberTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        memberTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Center alignment for numerical and status columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        memberTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        memberTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        memberTable.getColumnModel().getColumn(1).setPreferredWidth(95);
        memberTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        memberTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        memberTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        memberTable.getColumnModel().getColumn(8).setCellRenderer(centerRenderer);
        memberTable.getColumnModel().getColumn(9).setCellRenderer(new StatusBadgeRenderer());
        memberTable.getColumnModel().getColumn(10).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(memberTable);

        // Double-click row to view details
        memberTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && memberTable.getSelectedRow() >= 0) {
                    btnViewDetail.doClick();
                }
            }
        });

        // Bottom Action Bar & Status
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        btnAdd = new JButton("Add Member");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(new Color(22, 163, 74));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);

        btnEdit = new JButton("Edit Member");
        btnEdit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnEdit.setFocusPainted(false);

        btnDelete = new JButton("Delete Member");
        btnDelete.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnDelete.setForeground(new Color(220, 38, 38));
        btnDelete.setFocusPainted(false);

        btnViewDetail = new JButton("View Details");
        btnViewDetail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnViewDetail.setFocusPainted(false);

        btnCheckIn = new JButton("Check-in");
        btnCheckIn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCheckIn.setBackground(new Color(37, 99, 235));
        btnCheckIn.setForeground(Color.WHITE);
        btnCheckIn.setFocusPainted(false);

        actionButtonsPanel.add(btnAdd);
        actionButtonsPanel.add(btnEdit);
        actionButtonsPanel.add(btnDelete);
        actionButtonsPanel.add(btnViewDetail);
        actionButtonsPanel.add(btnCheckIn);

        lblTotalCount = new JLabel("Total Members: 0");
        lblTotalCount.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblTotalCount.setForeground(Color.DARK_GRAY);

        bottomPanel.add(actionButtonsPanel, BorderLayout.WEST);
        bottomPanel.add(lblTotalCount, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Populate members on table
     */
    public void displayMembers(List<Member> members) {
        tableModel.setRowCount(0);
        if (members != null) {
            for (Member m : members) {
                tableModel.addRow(new Object[]{
                        m.getId(),
                        m.getMemberCode(),
                        m.getFullName(),
                        m.getPackageTypeName(),
                        m.getGender(),
                        m.getMembershipTierName(),
                        m.getPhoneNumber(),
                        String.format("$%.2f", m.getPrice()),
                        m.getDuration(),
                        m.getActiveStatus(),
                        m.getCheckInCount(),
                        String.format("$%.2f", m.getTotalRevenue())
                });
            }
            lblTotalCount.setText("Total Members: " + members.size());
        } else {
            lblTotalCount.setText("Total Members: 0");
        }
    }

    public String getSelectedMemberCode() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow >= 0) {
            return (String) tableModel.getValueAt(selectedRow, 1);
        }
        return null;
    }

    public String getSearchKeyword() {
        return txtSearch.getText().trim();
    }

    // Action Listener Binders
    public void addAddListener(ActionListener l) { btnAdd.addActionListener(l); }
    public void addEditListener(ActionListener l) { btnEdit.addActionListener(l); }
    public void addDeleteListener(ActionListener l) { btnDelete.addActionListener(l); }
    public void addViewDetailListener(ActionListener l) { btnViewDetail.addActionListener(l); }
    public void addCheckInListener(ActionListener l) { btnCheckIn.addActionListener(l); }
    public void addSearchListener(ActionListener l) { btnSearch.addActionListener(l); }
    public void addRefreshListener(ActionListener l) { btnRefresh.addActionListener(l); }

    /**
     * Custom renderer for status coloring without emojis
     */
    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (!isSelected && value != null) {
                String status = value.toString();
                if ("Active".equalsIgnoreCase(status)) {
                    c.setForeground(new Color(22, 163, 74));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if ("Expired".equalsIgnoreCase(status)) {
                    c.setForeground(new Color(220, 38, 38));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if ("Frozen".equalsIgnoreCase(status)) {
                    c.setForeground(new Color(217, 119, 6));
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
            }
            return c;
        }
    }
}
