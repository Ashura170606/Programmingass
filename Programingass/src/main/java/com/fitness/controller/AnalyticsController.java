package com.fitness.controller;

import com.fitness.dao.MemberDAO;
import com.fitness.dao.PackageTypeDAO;
import com.fitness.model.Member;
import com.fitness.model.PackageType;
import com.fitness.view.analytics.AnalyticsPanel;

import java.util.List;

/**
 * Attendance & Membership Analytics Controller (AnalyticsController)
 * Handles all 5 required analytics and attendance functions:
 * 1. Display members based on selected Package Type
 * 2. Display members with status "Active"
 * 3. Display members with status "Expired" (Need renewal)
 * 4. Display members sorted by Total Revenue generated in ascending order (Price * Duration)
 * 5. Display members with a Package Price greater than $50
 */
public class AnalyticsController {
    private final AnalyticsPanel view;
    private final MemberDAO memberDAO;
    private final PackageTypeDAO packageTypeDAO;

    public AnalyticsController(AnalyticsPanel view) {
        this.view = view;
        this.memberDAO = new MemberDAO();
        this.packageTypeDAO = new PackageTypeDAO();
        initController();
    }

    private void initController() {
        refreshPackageFilterList();

        view.addFilterPackageListener(e -> filterByPackageType());
        view.addFilterActiveListener(e -> filterByActiveStatus());
        view.addFilterExpiredListener(e -> filterByExpiredStatus());
        view.addSortRevenueAscListener(e -> sortByTotalRevenueAscending());
        view.addFilterPriceAbove50Listener(e -> filterByPriceAbove50());
        view.addResetAllListener(e -> loadAllData());

        loadAllData();
    }

    public void refreshPackageFilterList() {
        List<PackageType> packages = packageTypeDAO.getAllPackageTypes();
        view.setPackageFilterList(packages);
    }

    public void loadAllData() {
        List<Member> members = memberDAO.getAllMembers();
        view.displayAnalyticsData(members, "All Members");
    }

    /**
     * 1. Display members based on selected Package Type
     */
    private void filterByPackageType() {
        String selected = view.getSelectedPackageFilter();
        List<Member> members = memberDAO.getMembersByPackageType(selected);
        String desc = selected.equalsIgnoreCase("ALL") ? "All Packages" : "Members with Package: " + selected;
        view.displayAnalyticsData(members, desc);
    }

    /**
     * 2. Display members with status "Active"
     */
    private void filterByActiveStatus() {
        List<Member> members = memberDAO.getMembersByStatus("Active");
        view.displayAnalyticsData(members, "Active Members");
    }

    /**
     * 3. Display members with status "Expired" (Need renewal)
     */
    private void filterByExpiredStatus() {
        List<Member> members = memberDAO.getMembersByStatus("Expired");
        view.displayAnalyticsData(members, "Expired Members (Need Renewal)");
    }

    /**
     * 4. Display members sorted by Total Revenue generated in ascending order
     * (Hint: Total Revenue = Price * Duration)
     */
    private void sortByTotalRevenueAscending() {
        List<Member> members = memberDAO.getMembersSortedByTotalRevenueAsc();
        view.displayAnalyticsData(members, "Sorted by Total Revenue Ascending (Price * Duration ASC)");
    }

    /**
     * 5. Display members with a Package Price greater than $50
     */
    private void filterByPriceAbove50() {
        List<Member> members = memberDAO.getMembersWithPriceGreaterThan(50.0);
        view.displayAnalyticsData(members, "Members with Package Price > $50");
    }
}
