package com.fitness.dao;

import com.fitness.model.Member;
import com.fitness.model.MembershipTier;
import com.fitness.model.PackageType;
import com.fitness.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý toàn bộ truy vấn & thao tác với bảng Hội viên (MemberDAO)
 * Triển khai đầy đủ các yêu cầu nghiệp vụ:
 * - Membership Information Management (CRUD, View by Code)
 * - Attendance & Membership Analytics (Filter by Package, Filter Active, Filter Expired,
 *   Sort by Total Revenue Ascending, Filter Price > $50, Check-in Attendance).
 */
public class MemberDAO {
    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    private static final String BASE_SELECT =
            "SELECT m.id, m.member_code, m.full_name, m.package_type_id, m.gender, " +
            "       m.membership_tier_id, m.phone_number, m.price, m.duration, " +
            "       m.active_status, m.check_in_count, m.created_by, m.created_at, " +
            "       p.type_name, p.default_price, p.default_duration, p.description AS pkg_desc, " +
            "       t.tier_name, t.discount_percent, t.benefits AS tier_benefits " +
            "FROM member m " +
            "LEFT JOIN package_type p ON m.package_type_id = p.id " +
            "LEFT JOIN membership_tier t ON m.membership_tier_id = t.id ";

    // ========================================================
    // 1. Membership Information Management Functions
    // ========================================================

    /**
     * Lấy toàn bộ danh sách hội viên (Show all members)
     */
    public List<Member> getAllMembers() {
        String sql = BASE_SELECT + "ORDER BY m.id DESC";
        return executeQueryList(sql);
    }

    /**
     * Xem thông tin chi tiết hội viên theo Member Code (View member details by Member Code)
     */
    public Member getMemberByCode(String memberCode) {
        String sql = BASE_SELECT + "WHERE LOWER(m.member_code) = LOWER(?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberCode != null ? memberCode.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMember(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi tìm hội viên theo mã: " + e.getMessage());
        }
        return null;
    }

    /**
     * Tìm hội viên theo ID kỹ thuật
     */
    public Member getMemberById(int id) {
        String sql = BASE_SELECT + "WHERE m.id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMember(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi tìm hội viên theo ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Check whether a Member Code already exists (prevents duplicates when adding a new member)
     */
    public boolean existsByMemberCode(String memberCode) {
        String sql = "SELECT COUNT(*) FROM member WHERE LOWER(member_code) = LOWER(?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberCode != null ? memberCode.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi kiểm tra tồn tại mã hội viên: " + e.getMessage());
        }
        return false;
    }

    /**
     * Add a new member
     */
    public boolean insertMember(Member member) {
        String sql = "INSERT INTO member (member_code, full_name, package_type_id, gender, " +
                     "membership_tier_id, phone_number, price, duration, active_status, check_in_count, created_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, member.getMemberCode().trim());
            ps.setString(2, member.getFullName().trim());

            if (member.getPackageTypeId() > 0) {
                ps.setInt(3, member.getPackageTypeId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }

            ps.setString(4, member.getGender());

            if (member.getMembershipTierId() > 0) {
                ps.setInt(5, member.getMembershipTierId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            ps.setString(6, member.getPhoneNumber());
            ps.setDouble(7, member.getPrice());
            ps.setInt(8, member.getDuration());
            ps.setString(9, member.getActiveStatus());
            ps.setInt(10, member.getCheckInCount());
            ps.setString(11, member.getCreatedBy());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        member.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi thêm hội viên: " + e.getMessage());
        }
        return false;
    }

    /**
     * Cập nhật thông tin hội viên theo Member Code (Update/Modify member information based on Member Code)
     */
    public boolean updateMember(Member member) {
        String sql = "UPDATE member SET full_name = ?, package_type_id = ?, gender = ?, " +
                     "membership_tier_id = ?, phone_number = ?, price = ?, duration = ?, " +
                     "active_status = ?, check_in_count = ? WHERE LOWER(member_code) = LOWER(?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, member.getFullName().trim());

            if (member.getPackageTypeId() > 0) {
                ps.setInt(2, member.getPackageTypeId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }

            ps.setString(3, member.getGender());

            if (member.getMembershipTierId() > 0) {
                ps.setInt(4, member.getMembershipTierId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.setString(5, member.getPhoneNumber());
            ps.setDouble(6, member.getPrice());
            ps.setInt(7, member.getDuration());
            ps.setString(8, member.getActiveStatus());
            ps.setInt(9, member.getCheckInCount());
            ps.setString(10, member.getMemberCode().trim());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi cập nhật hội viên: " + e.getMessage());
        }
        return false;
    }

    /**
     * Xóa hồ sơ hội viên theo Member Code (Delete a member profile by Member Code)
     */
    public boolean deleteMemberByCode(String memberCode) {
        String sql = "DELETE FROM member WHERE LOWER(member_code) = LOWER(?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberCode != null ? memberCode.trim() : "");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi xóa hội viên: " + e.getMessage());
        }
        return false;
    }

    /**
     * Điểm danh hội viên: tăng Check-in Count lên 1
     */
    public boolean incrementCheckIn(String memberCode) {
        String sql = "UPDATE member SET check_in_count = check_in_count + 1 WHERE LOWER(member_code) = LOWER(?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberCode != null ? memberCode.trim() : "");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi điểm danh hội viên: " + e.getMessage());
        }
        return false;
    }

    // ========================================================
    // 2. Attendance & Membership Analytics Functions
    // ========================================================

    /**
     * Hiển thị danh sách theo loại gói tập đã chọn (Display members based on selected Package Type)
     */
    public List<Member> getMembersByPackageType(String packageTypeName) {
        if (packageTypeName == null || packageTypeName.equalsIgnoreCase("ALL") || packageTypeName.trim().isEmpty()) {
            return getAllMembers();
        }
        String sql = BASE_SELECT + "WHERE LOWER(p.type_name) = LOWER(?) ORDER BY m.id DESC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, packageTypeName.trim());
            return executeQueryListFromPreparedStatement(ps);
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi lọc theo Package Type: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Hiển thị hội viên theo trạng thái: Active, Expired, hoặc Frozen
     * (Display members with status "Active" / "Expired")
     */
    public List<Member> getMembersByStatus(String status) {
        String sql = BASE_SELECT + "WHERE LOWER(m.active_status) = LOWER(?) ORDER BY m.id DESC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status != null ? status.trim() : "");
            return executeQueryListFromPreparedStatement(ps);
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi lọc hội viên theo trạng thái: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Sắp xếp hội viên theo Tổng doanh thu tạo ra theo thứ tự tăng dần
     * Total Revenue = Price * Duration (Ascending)
     */
    public List<Member> getMembersSortedByTotalRevenueAsc() {
        String sql = BASE_SELECT + "ORDER BY (m.price * m.duration) ASC";
        return executeQueryList(sql);
    }

    /**
     * Hiển thị hội viên có giá gói tập lớn hơn $50 (Package Price > $50)
     */
    public List<Member> getMembersWithPriceGreaterThan(double minPrice) {
        String sql = BASE_SELECT + "WHERE m.price > ? ORDER BY m.price ASC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, minPrice);
            return executeQueryListFromPreparedStatement(ps);
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi lọc giá gói > " + minPrice + ": " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * Tìm kiếm hội viên theo từ khóa (Mã, Tên, Số điện thoại)
     */
    public List<Member> searchMembers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllMembers();
        }
        String sql = BASE_SELECT + "WHERE LOWER(m.member_code) LIKE ? OR LOWER(m.full_name) LIKE ? OR m.phone_number LIKE ? ORDER BY m.id DESC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String term = "%" + keyword.trim().toLowerCase() + "%";
            ps.setString(1, term);
            ps.setString(2, term);
            ps.setString(3, "%" + keyword.trim() + "%");
            return executeQueryListFromPreparedStatement(ps);
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi tìm kiếm hội viên: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    // ========================================================
    // Helper Methods
    // ========================================================

    private List<Member> executeQueryList(String sql) {
        List<Member> list = new ArrayList<>();
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToMember(rs));
            }
        } catch (SQLException e) {
            System.err.println("[MemberDAO] Lỗi thực thi truy vấn danh sách: " + e.getMessage());
        }
        return list;
    }

    private List<Member> executeQueryListFromPreparedStatement(PreparedStatement ps) throws SQLException {
        List<Member> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToMember(rs));
            }
        }
        return list;
    }

    private Member mapResultSetToMember(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setId(rs.getInt("id"));
        m.setMemberCode(rs.getString("member_code"));
        m.setFullName(rs.getString("full_name"));
        m.setGender(rs.getString("gender"));
        m.setPhoneNumber(rs.getString("phone_number"));
        m.setPrice(rs.getDouble("price"));
        m.setDuration(rs.getInt("duration"));
        m.setActiveStatus(rs.getString("active_status"));
        m.setCheckInCount(rs.getInt("check_in_count"));
        m.setCreatedBy(rs.getString("created_by"));
        m.setCreatedAt(rs.getTimestamp("created_at"));

        int pkgId = rs.getInt("package_type_id");
        if (pkgId > 0 && rs.getString("type_name") != null) {
            PackageType pkg = new PackageType(
                    pkgId,
                    rs.getString("type_name"),
                    rs.getDouble("default_price"),
                    rs.getInt("default_duration"),
                    rs.getString("pkg_desc")
            );
            m.setPackageType(pkg);
        }

        int tierId = rs.getInt("membership_tier_id");
        if (tierId > 0 && rs.getString("tier_name") != null) {
            MembershipTier tier = new MembershipTier(
                    tierId,
                    rs.getString("tier_name"),
                    rs.getDouble("discount_percent"),
                    rs.getString("tier_benefits")
            );
            m.setMembershipTier(tier);
        }

        return m;
    }
}
