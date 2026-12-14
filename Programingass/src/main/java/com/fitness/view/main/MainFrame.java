package com.fitness.view.main;

import com.fitness.view.analytics.AnalyticsPanel;
import com.fitness.view.category.MembershipTierPanel;
import com.fitness.view.category.PackageTypePanel;
import com.fitness.view.member.MemberPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

/**
 * Main application window for Fitness Membership & Attendance System.
 * Uses CardLayout to switch cleanly between functional views:
 * - MemberPanel (Membership Information Management)
 * - AnalyticsPanel (Attendance & Membership Analytics)
 * - PackageTypePanel (Package Type Management)
 * - MembershipTierPanel (Membership Tier Management)
 */
public class MainFrame extends JFrame {
    public static final String CARD_MEMBER = "CARD_MEMBER";
    public static final String CARD_ANALYTICS = "CARD_ANALYTICS";
    public static final String CARD_PACKAGE = "CARD_PACKAGE";
    public static final String CARD_TIER = "CARD_TIER";

    private CardLayout cardLayout;
    private JPanel cardsPanel;

    private MemberPanel memberPanel;
    private AnalyticsPanel analyticsPanel;
    private PackageTypePanel packageTypePanel;
    private MembershipTierPanel membershipTierPanel;

    private JButton btnNavMember;
    private JButton btnNavAnalytics;
    private JButton btnNavPackage;
    private JButton btnNavTier;
    private JButton btnLogout;

    private JLabel lblUserBadge;
    private Consumer<String> onCardChange;

    public MainFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Fitness Membership & Attendance System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        // Menu Bar
        setJMenuBar(createMenuBar());

        // Top Navigation & User Header
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(new Color(241, 245, 249));
        topHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(203, 213, 225)));

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        navPanel.setOpaque(false);

        btnNavMember = createNavButton("Membership Management", true);
        btnNavAnalytics = createNavButton("Attendance & Analytics", false);
        btnNavPackage = createNavButton("Package Types", false);
        btnNavTier = createNavButton("Membership Tiers", false);

        navPanel.add(btnNavMember);
        navPanel.add(btnNavAnalytics);
        navPanel.add(btnNavPackage);
        navPanel.add(btnNavTier);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        userPanel.setOpaque(false);

        lblUserBadge = new JLabel("Staff: Admin (ADMIN)");
        lblUserBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUserBadge.setForeground(new Color(30, 41, 59));

        btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnLogout.setFocusPainted(false);

        userPanel.add(lblUserBadge);
        userPanel.add(btnLogout);

        topHeader.add(navPanel, BorderLayout.WEST);
        topHeader.add(userPanel, BorderLayout.EAST);

        // Center Content using CardLayout
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        memberPanel = new MemberPanel();
        analyticsPanel = new AnalyticsPanel();
        packageTypePanel = new PackageTypePanel();
        membershipTierPanel = new MembershipTierPanel();

        cardsPanel.add(memberPanel, CARD_MEMBER);
        cardsPanel.add(analyticsPanel, CARD_ANALYTICS);
        cardsPanel.add(packageTypePanel, CARD_PACKAGE);
        cardsPanel.add(membershipTierPanel, CARD_TIER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(topHeader, BorderLayout.NORTH);
        getContentPane().add(cardsPanel, BorderLayout.CENTER);

        // Navigation click events
        btnNavMember.addActionListener(e -> showCard(CARD_MEMBER, btnNavMember));
        btnNavAnalytics.addActionListener(e -> showCard(CARD_ANALYTICS, btnNavAnalytics));
        btnNavPackage.addActionListener(e -> showCard(CARD_PACKAGE, btnNavPackage));
        btnNavTier.addActionListener(e -> showCard(CARD_TIER, btnNavTier));
    }

    private JButton createNavButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        setButtonActive(btn, active);
        return btn;
    }

    private void setButtonActive(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(new Color(37, 99, 235));
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(255, 255, 255));
            btn.setForeground(new Color(51, 65, 85));
        }
    }

    public void setOnCardChange(Consumer<String> onCardChange) {
        this.onCardChange = onCardChange;
    }

    public void showCard(String cardName, JButton activeButton) {
        cardLayout.show(cardsPanel, cardName);

        setButtonActive(btnNavMember, activeButton == btnNavMember);
        setButtonActive(btnNavAnalytics, activeButton == btnNavAnalytics);
        setButtonActive(btnNavPackage, activeButton == btnNavPackage);
        setButtonActive(btnNavTier, activeButton == btnNavTier);

        if (onCardChange != null) {
            onCardChange.accept(cardName);
        }
    }

    public void switchCardByName(String cardName) {
        if (CARD_MEMBER.equals(cardName)) showCard(cardName, btnNavMember);
        else if (CARD_ANALYTICS.equals(cardName)) showCard(cardName, btnNavAnalytics);
        else if (CARD_PACKAGE.equals(cardName)) showCard(cardName, btnNavPackage);
        else if (CARD_TIER.equals(cardName)) showCard(cardName, btnNavTier);
    }

    public void setCurrentUserBadge(String fullName, String role) {
        lblUserBadge.setText("Staff: " + fullName + " (" + role + ")");
    }

    /**
     * Role-based UI Authorization
     */
    public void applyRolePermissions(boolean isAdmin) {
        btnNavPackage.setEnabled(isAdmin);
        btnNavTier.setEnabled(isAdmin);
        if (!isAdmin) {
            btnNavPackage.setToolTipText("Restricted to Administrator role");
            btnNavTier.setToolTipText("Restricted to Administrator role");
        }
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuFile = new JMenu("File");
        JMenuItem itemLogout = new JMenuItem("Logout");
        itemLogout.addActionListener(e -> btnLogout.doClick());
        JMenuItem itemExit = new JMenuItem("Exit");
        itemExit.addActionListener(e -> System.exit(0));
        menuFile.add(itemLogout);
        menuFile.addSeparator();
        menuFile.add(itemExit);

        JMenu menuNav = new JMenu("Navigation");
        JMenuItem itemMember = new JMenuItem("Membership Management");
        itemMember.addActionListener(e -> btnNavMember.doClick());
        JMenuItem itemAnalytics = new JMenuItem("Attendance & Analytics");
        itemAnalytics.addActionListener(e -> btnNavAnalytics.doClick());
        JMenuItem itemPackage = new JMenuItem("Package Types");
        itemPackage.addActionListener(e -> btnNavPackage.doClick());
        JMenuItem itemTier = new JMenuItem("Membership Tiers");
        itemTier.addActionListener(e -> btnNavTier.doClick());
        menuNav.add(itemMember);
        menuNav.add(itemAnalytics);
        menuNav.addSeparator();
        menuNav.add(itemPackage);
        menuNav.add(itemTier);

        JMenu menuHelp = new JMenu("Help");
        JMenuItem itemAbout = new JMenuItem("About");
        itemAbout.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Fitness Membership & Attendance System\nVersion 1.0\nArchitecture: MVC + DAO Pattern with Java Swing and MySQL",
                "About Application", JOptionPane.INFORMATION_MESSAGE));
        menuHelp.add(itemAbout);

        menuBar.add(menuFile);
        menuBar.add(menuNav);
        menuBar.add(menuHelp);

        return menuBar;
    }

    // Getters for child panels
    public MemberPanel getMemberPanel() { return memberPanel; }
    public AnalyticsPanel getAnalyticsPanel() { return analyticsPanel; }
    public PackageTypePanel getPackageTypePanel() { return packageTypePanel; }
    public MembershipTierPanel getMembershipTierPanel() { return membershipTierPanel; }

    public void addLogoutListener(ActionListener l) {
        btnLogout.addActionListener(l);
    }
}
