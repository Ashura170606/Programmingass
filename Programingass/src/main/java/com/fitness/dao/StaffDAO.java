package com.fitness.dao;

import com.fitness.model.Staff;
import com.fitness.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý xác thực & truy vấn Nhân viên (StaffDAO)
 */
public class StaffDAO {
    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    /**
     * Xác thực thông tin đăng nhập của nhân viên
     */
    public Staff authenticate(String username, String password) {
        String sql = "SELECT id, username, password, role, full_name FROM staff WHERE username = ? AND password = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStaff(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[StaffDAO] Lỗi xác thực đăng nhập: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lấy danh sách toàn bộ nhân viên
     */
    public List<Staff> getAllStaff() {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT id, username, password, role, full_name FROM staff ORDER BY id ASC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToStaff(rs));
            }
        } catch (SQLException e) {
            System.err.println("[StaffDAO] Lỗi lấy danh sách nhân viên: " + e.getMessage());
        }
        return list;
    }

    /**
     * Thêm nhân viên mới
     */
    public boolean createStaff(Staff staff) {
        String sql = "INSERT INTO staff (username, password, role, full_name) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, staff.getUsername());
            ps.setString(2, staff.getPassword());
            ps.setString(3, staff.getRole());
            ps.setString(4, staff.getFullName());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        staff.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[StaffDAO] Lỗi tạo nhân viên: " + e.getMessage());
        }
        return false;
    }

    /**
     * Cập nhật thông tin nhân viên
     */
    public boolean updateStaff(Staff staff) {
        String sql = "UPDATE staff SET password = ?, role = ?, full_name = ? WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, staff.getPassword());
            ps.setString(2, staff.getRole());
            ps.setString(3, staff.getFullName());
            ps.setInt(4, staff.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[StaffDAO] Lỗi cập nhật nhân viên: " + e.getMessage());
        }
        return false;
    }

    /**
     * Xóa nhân viên theo ID
     */
    public boolean deleteStaff(int id) {
        String sql = "DELETE FROM staff WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[StaffDAO] Lỗi xóa nhân viên: " + e.getMessage());
        }
        return false;
    }

    private Staff mapResultSetToStaff(ResultSet rs) throws SQLException {
        return new Staff(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role"),
                rs.getString("full_name")
        );
    }
}
