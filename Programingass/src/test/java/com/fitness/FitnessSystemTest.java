package com.fitness;

import com.fitness.dao.MemberDAO;
import com.fitness.dao.MembershipTierDAO;
import com.fitness.dao.PackageTypeDAO;
import com.fitness.dao.StaffDAO;
import com.fitness.model.Member;
import com.fitness.model.MembershipTier;
import com.fitness.model.PackageType;
import com.fitness.model.Staff;
import com.fitness.util.SessionManager;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive Accuracy Verification Test Suite
 * Fitness Membership & Attendance System
 * 
 * Verifies the mathematical, logical, and database accuracy of all system features:
 * 1. Authentication & Role-based Authorization Accuracy
 * 2. Membership Information Management (CRUD, Unique Constraint, Validation, Search)
 * 3. Attendance Check-in Counter Accuracy
 * 4. Mathematical Accuracy of Total Revenue = Price * Duration
 * 5. Accuracy of All 5 Analytics Functions & Boundary Conditions
 * 6. Audit Logging and Session Accuracy
 * 7. Category Management (Package Types & Membership Tiers)
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class FitnessSystemTest {

    private static StaffDAO staffDAO;
    private static MemberDAO memberDAO;
    private static PackageTypeDAO packageTypeDAO;
    private static MembershipTierDAO tierDAO;

    @BeforeAll
    public static void setUp() {
        staffDAO = new StaffDAO();
        memberDAO = new MemberDAO();
        packageTypeDAO = new PackageTypeDAO();
        tierDAO = new MembershipTierDAO();
    }

    // =========================================================================
    // SECTION 1: AUTHENTICATION & ROLE-BASED ACCESS ACCURACY
    // =========================================================================

    @Test
    @Order(1)
    @DisplayName("ACC_AUTH_01: Verify Admin credential authentication and role resolution")
    public void testAdminAuthenticationAccuracy() {
        Staff admin = staffDAO.authenticate("admin", "admin123");
        assertNotNull(admin, "Admin login must succeed with correct credentials");
        assertEquals("admin", admin.getUsername(), "Username must match database record");
        assertEquals("ADMIN", admin.getRole(), "Role must strictly equal 'ADMIN'");
        assertTrue(admin.isAdmin(), "isAdmin() must return true for Administrator");
    }

    @Test
    @Order(2)
    @DisplayName("ACC_AUTH_02: Verify Staff credential authentication and role restriction")
    public void testStaffAuthenticationAccuracy() {
        Staff staff = staffDAO.authenticate("staff1", "staff123");
        assertNotNull(staff, "Staff login must succeed with correct credentials");
        assertEquals("staff1", staff.getUsername(), "Username must match database record");
        assertEquals("STAFF", staff.getRole(), "Role must strictly equal 'STAFF'");
        assertFalse(staff.isAdmin(), "Regular staff must not have admin privileges");
    }

    @Test
    @Order(3)
    @DisplayName("ACC_AUTH_03: Verify authentication failure on incorrect password or non-existent user")
    public void testAuthenticationFailureAccuracy() {
        // Wrong password
        Staff wrongPass = staffDAO.authenticate("admin", "invalid_password");
        assertNull(wrongPass, "Authentication must return null for wrong password");

        // Non-existent username
        Staff notFound = staffDAO.authenticate("unknown_user_999", "123456");
        assertNull(notFound, "Authentication must return null for non-existent username");
    }

    // =========================================================================
    // SECTION 2: MATHEMATICAL ACCURACY: TOTAL REVENUE = PRICE * DURATION
    // =========================================================================

    @Test
    @Order(4)
    @DisplayName("ACC_REV_01: Verify mathematical formula Total Revenue = Price * Duration")
    public void testTotalRevenueMathematicalAccuracy() {
        Member m = new Member();

        // Daily pass: $5.00 * 1 month = $5.00
        m.setPrice(5.0);
        m.setDuration(1);
        assertEquals(5.00, m.getTotalRevenue(), 0.0001, "5.0 * 1 must equal 5.00");

        // Monthly pass: $45.00 * 1 month = $45.00
        m.setPrice(45.0);
        m.setDuration(1);
        assertEquals(45.00, m.getTotalRevenue(), 0.0001, "45.0 * 1 must equal 45.00");

        // 3-Month package: $60.00 * 3 months = $180.00
        m.setPrice(60.0);
        m.setDuration(3);
        assertEquals(180.00, m.getTotalRevenue(), 0.0001, "60.0 * 3 must equal 180.00");

        // Yearly discounted package: $35.00/mo * 12 months = $420.00
        m.setPrice(35.0);
        m.setDuration(12);
        assertEquals(420.00, m.getTotalRevenue(), 0.0001, "35.0 * 12 must equal 420.00");

        // VIP annual package: $65.00/mo * 12 months = $780.00
        m.setPrice(65.0);
        m.setDuration(12);
        assertEquals(780.00, m.getTotalRevenue(), 0.0001, "65.0 * 12 must equal 780.00");

        // Zero price edge case
        m.setPrice(0.0);
        m.setDuration(6);
        assertEquals(0.00, m.getTotalRevenue(), 0.0001, "0.0 * 6 must equal 0.00");
    }

    // =========================================================================
    // SECTION 3: MEMBERSHIP INFORMATION MANAGEMENT ACCURACY
    // =========================================================================

    @Test
    @Order(5)
    @DisplayName("ACC_MEM_01: Verify Show All Members loads complete and accurate records")
    public void testShowAllMembersAccuracy() {
        List<Member> members = memberDAO.getAllMembers();
        assertNotNull(members, "Member list must not be null");
        assertTrue(members.size() >= 8, "Database must contain at least 8 seed members");

        for (Member m : members) {
            assertTrue(m.getId() > 0, "Member ID must be positive integer");
            assertNotNull(m.getMemberCode(), "Member Code must not be null");
            assertFalse(m.getMemberCode().trim().isEmpty(), "Member Code must not be blank");
            assertNotNull(m.getFullName(), "Full Name must not be null");
            assertTrue(m.getPrice() >= 0, "Price must be non-negative");
            assertTrue(m.getDuration() >= 1, "Duration must be at least 1 month");
            assertNotNull(m.getActiveStatus(), "Active Status must not be null");
            assertTrue(m.getCheckInCount() >= 0, "Check-in count must be non-negative");
            assertEquals(m.getPrice() * m.getDuration(), m.getTotalRevenue(), 0.0001, "Total Revenue must match Price * Duration");
        }
    }

    @Test
    @Order(6)
    @DisplayName("ACC_MEM_02: Verify View Member Details by Member Code (case-insensitive accuracy)")
    public void testViewMemberByCodeAccuracy() {
        // Query uppercase
        Member mUpper = memberDAO.getMemberByCode("MEM001");
        assertNotNull(mUpper, "Should find member with uppercase code MEM001");
        assertEquals("Tran Van An", mUpper.getFullName());
        assertEquals("Daily", mUpper.getPackageTypeName());
        assertEquals(5.0, mUpper.getPrice(), 0.001);
        assertEquals(1, mUpper.getDuration());
        assertEquals(5.0, mUpper.getTotalRevenue(), 0.001);

        // Query lowercase (case-insensitivity test)
        Member mLower = memberDAO.getMemberByCode("mem001");
        assertNotNull(mLower, "Should find member with lowercase code mem001");
        assertEquals(mUpper.getId(), mLower.getId(), "Both queries must return the exact same member ID");
    }

    @Test
    @Order(7)
    @DisplayName("ACC_MEM_03: Verify Member Lifecycle: Insert, Query, Update, and Delete")
    public void testMemberLifecycleAccuracy() {
        String testCode = "ACC_TEST_001";
        memberDAO.deleteMemberByCode(testCode); // Clean up if exists

        PackageType pkg = packageTypeDAO.getByTypeName("Monthly");
        MembershipTier tier = tierDAO.getByTierName("Standard");

        Member newMember = new Member(
                testCode,
                "Robert McCall",
                pkg,
                "Male",
                tier,
                "0987654321",
                45.0,
                2,
                "Active",
                0,
                "admin"
        );

        // 1. Insert & Verify
        boolean insertResult = memberDAO.insertMember(newMember);
        assertTrue(insertResult, "Member insert must return true");
        assertTrue(memberDAO.existsByMemberCode(testCode), "existsByMemberCode must return true after insert");

        // 2. Query & Verify Exact Field Mapping
        Member loaded = memberDAO.getMemberByCode(testCode);
        assertNotNull(loaded, "Inserted member must be retrievable");
        assertEquals("Robert McCall", loaded.getFullName());
        assertEquals("Male", loaded.getGender());
        assertEquals("0987654321", loaded.getPhoneNumber());
        assertEquals(45.0, loaded.getPrice(), 0.001);
        assertEquals(2, loaded.getDuration());
        assertEquals("Active", loaded.getActiveStatus());
        assertEquals(0, loaded.getCheckInCount());
        assertEquals(90.0, loaded.getTotalRevenue(), 0.001, "45 * 2 must equal 90.0");
        assertEquals("admin", loaded.getCreatedBy(), "CreatedBy audit field must match");

        // 3. Update & Verify
        loaded.setFullName("Robert McCall Updated");
        loaded.setPhoneNumber("0912333444");
        loaded.setPrice(40.0);
        loaded.setDuration(6);
        loaded.setActiveStatus("Frozen");
        loaded.setCheckInCount(5);

        boolean updateResult = memberDAO.updateMember(loaded);
        assertTrue(updateResult, "Member update must return true");

        Member reloaded = memberDAO.getMemberByCode(testCode);
        assertEquals("Robert McCall Updated", reloaded.getFullName());
        assertEquals("0912333444", reloaded.getPhoneNumber());
        assertEquals(40.0, reloaded.getPrice(), 0.001);
        assertEquals(6, reloaded.getDuration());
        assertEquals(240.0, reloaded.getTotalRevenue(), 0.001, "40 * 6 must equal 240.0");
        assertEquals("Frozen", reloaded.getActiveStatus());
        assertEquals(5, reloaded.getCheckInCount());

        // 4. Delete & Verify
        boolean deleteResult = memberDAO.deleteMemberByCode(testCode);
        assertTrue(deleteResult, "Member delete must return true");
        assertFalse(memberDAO.existsByMemberCode(testCode), "Member must not exist after deletion");
        assertNull(memberDAO.getMemberByCode(testCode), "Query after delete must return null");
    }

    @Test
    @Order(8)
    @DisplayName("ACC_MEM_04: Verify Unique Member Code constraint enforcement")
    public void testUniqueMemberCodeConstraintAccuracy() {
        assertTrue(memberDAO.existsByMemberCode("MEM001"), "MEM001 must exist");

        PackageType pkg = packageTypeDAO.getByTypeName("Daily");
        MembershipTier tier = tierDAO.getByTierName("Standard");

        // Attempt to insert duplicate code MEM001
        Member duplicateMember = new Member(
                "MEM001", // Duplicate code
                "Impostor Member",
                pkg,
                "Male",
                tier,
                "0900000000",
                5.0,
                1,
                "Active",
                0,
                "admin"
        );

        boolean result = memberDAO.insertMember(duplicateMember);
        assertFalse(result, "Database must reject insertion of duplicate member_code");
    }

    @Test
    @Order(9)
    @DisplayName("ACC_MEM_05: Verify Search accuracy across Code, Name, and Phone")
    public void testSearchAccuracy() {
        // Search by Member Code
        List<Member> byCode = memberDAO.searchMembers("MEM002");
        assertFalse(byCode.isEmpty(), "Search for 'MEM002' must return result");
        assertEquals("MEM002", byCode.get(0).getMemberCode());
        assertEquals("Le Thi Bich", byCode.get(0).getFullName());

        // Search by partial Name
        List<Member> byName = memberDAO.searchMembers("Pham Minh");
        assertFalse(byName.isEmpty(), "Search for 'Pham Minh' must return result");
        assertEquals("Pham Minh Dung", byName.get(0).getFullName());

        // Search by Phone number substring
        List<Member> byPhone = memberDAO.searchMembers("093456");
        assertFalse(byPhone.isEmpty(), "Search for phone '093456' must return result");
        assertEquals("MEM004", byPhone.get(0).getMemberCode());

        // Search non-existent keyword
        List<Member> nonExistent = memberDAO.searchMembers("XYZ_NON_EXISTENT_KEYWORD");
        assertTrue(nonExistent.isEmpty(), "Non-existent keyword search must return empty list");
    }

    // =========================================================================
    // SECTION 4: ATTENDANCE & CHECK-IN ACCURACY
    // =========================================================================

    @Test
    @Order(10)
    @DisplayName("ACC_ATT_01: Verify Check-in increment counter exact mathematical accuracy")
    public void testCheckInCounterAccuracy() {
        Member mBefore = memberDAO.getMemberByCode("MEM001");
        assertNotNull(mBefore);
        int initialCount = mBefore.getCheckInCount();

        // Perform single check-in
        boolean checkInSuccess = memberDAO.incrementCheckIn("MEM001");
        assertTrue(checkInSuccess, "Check-in command must return true");

        Member mAfter = memberDAO.getMemberByCode("MEM001");
        assertEquals(initialCount + 1, mAfter.getCheckInCount(), "Check-in count must increment by exactly 1");

        // Perform second consecutive check-in
        memberDAO.incrementCheckIn("MEM001");
        Member mAfterSecond = memberDAO.getMemberByCode("MEM001");
        assertEquals(initialCount + 2, mAfterSecond.getCheckInCount(), "Second check-in must increment count by 2 from initial");
    }

    // =========================================================================
    // SECTION 5: ANALYTICS & FILTERING ACCURACY (5 MANDATORY FEATURES)
    // =========================================================================

    @Test
    @Order(11)
    @DisplayName("ACC_ANA_01: Verify Filter by Package Type accuracy for all package types")
    public void testFilterByPackageTypeAccuracy() {
        // Daily
        List<Member> dailyList = memberDAO.getMembersByPackageType("Daily");
        assertNotNull(dailyList);
        assertFalse(dailyList.isEmpty(), "Daily package filter must return members");
        for (Member m : dailyList) {
            assertEquals("Daily", m.getPackageTypeName(), "Every filtered member must have Package Type 'Daily'");
        }

        // Monthly
        List<Member> monthlyList = memberDAO.getMembersByPackageType("Monthly");
        assertNotNull(monthlyList);
        assertFalse(monthlyList.isEmpty(), "Monthly package filter must return members");
        for (Member m : monthlyList) {
            assertEquals("Monthly", m.getPackageTypeName(), "Every filtered member must have Package Type 'Monthly'");
        }

        // Yearly
        List<Member> yearlyList = memberDAO.getMembersByPackageType("Yearly");
        assertNotNull(yearlyList);
        assertFalse(yearlyList.isEmpty(), "Yearly package filter must return members");
        for (Member m : yearlyList) {
            assertEquals("Yearly", m.getPackageTypeName(), "Every filtered member must have Package Type 'Yearly'");
        }

        // VIP
        List<Member> vipList = memberDAO.getMembersByPackageType("VIP");
        assertNotNull(vipList);
        assertFalse(vipList.isEmpty(), "VIP package filter must return members");
        for (Member m : vipList) {
            assertEquals("VIP", m.getPackageTypeName(), "Every filtered member must have Package Type 'VIP'");
        }

        // ALL option
        List<Member> allList = memberDAO.getMembersByPackageType("ALL");
        assertEquals(memberDAO.getAllMembers().size(), allList.size(), "ALL filter must return the entire member population");
    }

    @Test
    @Order(12)
    @DisplayName("ACC_ANA_02: Verify Display members with status 'Active' accuracy")
    public void testFilterActiveStatusAccuracy() {
        List<Member> activeMembers = memberDAO.getMembersByStatus("Active");
        assertNotNull(activeMembers);
        assertFalse(activeMembers.isEmpty(), "Active filter must return records");

        for (Member m : activeMembers) {
            assertEquals("Active", m.getActiveStatus(), "Status must strictly be 'Active'");
        }
    }

    @Test
    @Order(13)
    @DisplayName("ACC_ANA_03: Verify Display members with status 'Expired' (Need renewal) accuracy")
    public void testFilterExpiredStatusAccuracy() {
        List<Member> expiredMembers = memberDAO.getMembersByStatus("Expired");
        assertNotNull(expiredMembers);
        assertFalse(expiredMembers.isEmpty(), "Expired filter must return records");

        for (Member m : expiredMembers) {
            assertEquals("Expired", m.getActiveStatus(), "Status must strictly be 'Expired'");
        }
    }

    @Test
    @Order(14)
    @DisplayName("ACC_ANA_04: Verify Total Revenue Ascending Sorting strict ordering accuracy")
    public void testSortByTotalRevenueAscendingAccuracy() {
        List<Member> sortedList = memberDAO.getMembersSortedByTotalRevenueAsc();
        assertNotNull(sortedList);
        assertTrue(sortedList.size() >= 2, "Need at least 2 records to verify sorting");

        for (int i = 0; i < sortedList.size() - 1; i++) {
            double currentRev = sortedList.get(i).getTotalRevenue();
            double nextRev = sortedList.get(i + 1).getTotalRevenue();
            assertTrue(currentRev <= nextRev,
                    "Strict sorting violation at index " + i + ": current revenue $" + currentRev +
                            " is greater than next revenue $" + nextRev);
        }

        // Verify minimum element has lowest revenue
        double minRev = sortedList.get(0).getTotalRevenue();
        double maxRev = sortedList.get(sortedList.size() - 1).getTotalRevenue();
        assertTrue(minRev <= maxRev, "First element must have revenue <= last element");
    }

    @Test
    @Order(15)
    @DisplayName("ACC_ANA_05: Verify Package Price > $50 filter and boundary condition accuracy")
    public void testFilterPriceGreaterThan50BoundaryAccuracy() {
        double threshold = 50.0;
        List<Member> list = memberDAO.getMembersWithPriceGreaterThan(threshold);
        assertNotNull(list);
        assertFalse(list.isEmpty(), "Must return members with Price > $50");

        for (Member m : list) {
            assertTrue(m.getPrice() > threshold,
                    "Member price $" + m.getPrice() + " must be strictly greater than $" + threshold);
        }

        // Insert temporary boundary test members
        String codeExact50 = "ACC_BOUND_50";
        String codeAbove50 = "ACC_BOUND_51";
        memberDAO.deleteMemberByCode(codeExact50);
        memberDAO.deleteMemberByCode(codeAbove50);

        PackageType pkg = packageTypeDAO.getByTypeName("Monthly");
        MembershipTier tier = tierDAO.getByTierName("Standard");

        // Member with price EXACTLY 50.0 (should NOT be returned by > 50)
        Member member50 = new Member(codeExact50, "Exact 50", pkg, "Male", tier, "0900000050", 50.0, 1, "Active", 0, "admin");
        memberDAO.insertMember(member50);

        // Member with price 50.01 (SHOULD be returned by > 50)
        Member member51 = new Member(codeAbove50, "Above 50", pkg, "Male", tier, "0900000051", 50.01, 1, "Active", 0, "admin");
        memberDAO.insertMember(member51);

        List<Member> boundaryResults = memberDAO.getMembersWithPriceGreaterThan(threshold);
        boolean containsExact50 = boundaryResults.stream().anyMatch(m -> codeExact50.equals(m.getMemberCode()));
        boolean containsAbove51 = boundaryResults.stream().anyMatch(m -> codeAbove50.equals(m.getMemberCode()));

        // Cleanup
        memberDAO.deleteMemberByCode(codeExact50);
        memberDAO.deleteMemberByCode(codeAbove50);

        assertFalse(containsExact50, "Boundary check: Member with price EXACTLY $50.0 must NOT be in > $50 results");
        assertTrue(containsAbove51, "Boundary check: Member with price $50.01 MUST be in > $50 results");
    }

    // =========================================================================
    // SECTION 6: CATEGORY MANAGEMENT ACCURACY (PACKAGES & TIERS)
    // =========================================================================

    @Test
    @Order(16)
    @DisplayName("ACC_CAT_01: Verify Package Type CRUD accuracy")
    public void testPackageTypeCRUDAccuracy() {
        String testTypeName = "CrossFit Special";
        PackageType existing = packageTypeDAO.getByTypeName(testTypeName);
        if (existing != null) {
            packageTypeDAO.delete(existing.getId());
        }

        // Insert
        PackageType pt = new PackageType(testTypeName, 55.0, 3, "High-intensity functional fitness training");
        assertTrue(packageTypeDAO.insert(pt), "PackageType insertion must return true");
        assertTrue(pt.getId() > 0, "Generated ID must be assigned");

        // Read
        PackageType loaded = packageTypeDAO.getByTypeName(testTypeName);
        assertNotNull(loaded);
        assertEquals(55.0, loaded.getDefaultPrice(), 0.001);
        assertEquals(3, loaded.getDefaultDuration());

        // Update
        loaded.setDefaultPrice(60.0);
        loaded.setDefaultDuration(6);
        assertTrue(packageTypeDAO.update(loaded), "PackageType update must return true");

        PackageType updated = packageTypeDAO.getById(loaded.getId());
        assertEquals(60.0, updated.getDefaultPrice(), 0.001);
        assertEquals(6, updated.getDefaultDuration());

        // Delete
        assertTrue(packageTypeDAO.delete(loaded.getId()), "PackageType delete must return true");
        assertNull(packageTypeDAO.getById(loaded.getId()), "Deleted package must no longer exist");
    }

    @Test
    @Order(17)
    @DisplayName("ACC_CAT_02: Verify Membership Tier CRUD and discount percentage accuracy")
    public void testMembershipTierCRUDAccuracy() {
        String testTierName = "Titanium Tier";
        MembershipTier existing = tierDAO.getByTierName(testTierName);
        if (existing != null) {
            tierDAO.delete(existing.getId());
        }

        // Insert
        MembershipTier tier = new MembershipTier(testTierName, 15.0, "15% off pro-shop and personal locker");
        assertTrue(tierDAO.insert(tier), "MembershipTier insertion must return true");
        assertTrue(tier.getId() > 0, "Generated ID must be assigned");

        // Read
        MembershipTier loaded = tierDAO.getByTierName(testTierName);
        assertNotNull(loaded);
        assertEquals(15.0, loaded.getDiscountPercent(), 0.001);

        // Update
        loaded.setDiscountPercent(18.5);
        assertTrue(tierDAO.update(loaded), "MembershipTier update must return true");

        MembershipTier updated = tierDAO.getById(loaded.getId());
        assertEquals(18.5, updated.getDiscountPercent(), 0.001);

        // Delete
        assertTrue(tierDAO.delete(loaded.getId()), "MembershipTier delete must return true");
        assertNull(tierDAO.getById(loaded.getId()), "Deleted tier must no longer exist");
    }

    // =========================================================================
    // SECTION 7: SESSION MANAGER & AUDIT LOGGING ACCURACY
    // =========================================================================

    @Test
    @Order(18)
    @DisplayName("ACC_SES_01: Verify SessionManager state and audit log creator accuracy")
    public void testSessionManagerAndAuditAccuracy() {
        SessionManager session = SessionManager.getInstance();

        // Admin session
        Staff admin = new Staff(1, "admin", "admin123", "ADMIN", "Administrator");
        session.login(admin);
        assertTrue(session.isLoggedIn(), "Session must report logged in");
        assertEquals("admin", session.getCurrentUsername(), "Audit username must match active admin");
        assertTrue(session.isAdmin(), "isAdmin() must return true for admin session");

        // Staff session
        Staff staff = new Staff(2, "staff1", "staff123", "STAFF", "Nguyen Van Thu Ngan");
        session.login(staff);
        assertEquals("staff1", session.getCurrentUsername(), "Audit username must match active staff");
        assertFalse(session.isAdmin(), "isAdmin() must return false for staff session");

        // Logout
        session.logout();
        assertFalse(session.isLoggedIn(), "Session must report logged out");
        assertEquals("Anonymous", session.getCurrentUsername(), "Logged out session must default to Anonymous");
    }
}
