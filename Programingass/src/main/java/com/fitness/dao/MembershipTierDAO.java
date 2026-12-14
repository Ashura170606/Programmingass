package com.fitness.dao;

import com.fitness.model.MembershipTier;
import com.fitness.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý truy vấn & thao tác với bảng Hạng thẻ hội viên (MembershipTierDAO)
 */
public class MembershipTierDAO {
    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    public List<MembershipTier> getAllTiers() {
        List<MembershipTier> list = new ArrayList<>();
        String sql = "SELECT id, tier_name, discount_percent, benefits FROM membership_tier ORDER BY id ASC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToTier(rs));
            }
        } catch (SQLException e) {
            System.err.println("[MembershipTierDAO] Lỗi lấy danh sách hạng thẻ: " + e.getMessage());
        }
        return list;
    }

    public MembershipTier getById(int id) {
        String sql = "SELECT id, tier_name, discount_percent, benefits FROM membership_tier WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTier(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[MembershipTierDAO] Lỗi tìm hạng thẻ theo ID: " + e.getMessage());
        }
        return null;
    }

    public MembershipTier getByTierName(String tierName) {
        String sql = "SELECT id, tier_name, discount_percent, benefits FROM membership_tier WHERE tier_name = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tierName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTier(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[MembershipTierDAO] Lỗi tìm hạng thẻ theo tên: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(MembershipTier tier) {
        String sql = "INSERT INTO membership_tier (tier_name, discount_percent, benefits) VALUES (?, ?, ?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, tier.getTierName());
            ps.setDouble(2, tier.getDiscountPercent());
            ps.setString(3, tier.getBenefits());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        tier.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[MembershipTierDAO] Lỗi thêm hạng thẻ: " + e.getMessage());
        }
        return false;
    }

    public boolean update(MembershipTier tier) {
        String sql = "UPDATE membership_tier SET tier_name = ?, discount_percent = ?, benefits = ? WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tier.getTierName());
            ps.setDouble(2, tier.getDiscountPercent());
            ps.setString(3, tier.getBenefits());
            ps.setInt(4, tier.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MembershipTierDAO] Lỗi cập nhật hạng thẻ: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM membership_tier WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MembershipTierDAO] Lỗi xóa hạng thẻ: " + e.getMessage());
        }
        return false;
    }

    private MembershipTier mapResultSetToTier(ResultSet rs) throws SQLException {
        return new MembershipTier(
                rs.getInt("id"),
                rs.getString("tier_name"),
                rs.getDouble("discount_percent"),
                rs.getString("benefits")
        );
    }
}
