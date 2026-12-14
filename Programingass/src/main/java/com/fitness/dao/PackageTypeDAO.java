package com.fitness.dao;

import com.fitness.model.PackageType;
import com.fitness.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO xử lý truy vấn & thao tác với bảng Gói tập (PackageTypeDAO)
 */
public class PackageTypeDAO {
    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance();

    public List<PackageType> getAllPackageTypes() {
        List<PackageType> list = new ArrayList<>();
        String sql = "SELECT id, type_name, default_price, default_duration, description FROM package_type ORDER BY id ASC";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToPackageType(rs));
            }
        } catch (SQLException e) {
            System.err.println("[PackageTypeDAO] Lỗi lấy danh sách gói tập: " + e.getMessage());
        }
        return list;
    }

    public PackageType getById(int id) {
        String sql = "SELECT id, type_name, default_price, default_duration, description FROM package_type WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPackageType(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[PackageTypeDAO] Lỗi tìm gói tập theo ID: " + e.getMessage());
        }
        return null;
    }

    public PackageType getByTypeName(String typeName) {
        String sql = "SELECT id, type_name, default_price, default_duration, description FROM package_type WHERE type_name = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, typeName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPackageType(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[PackageTypeDAO] Lỗi tìm gói tập theo tên: " + e.getMessage());
        }
        return null;
    }

    public boolean insert(PackageType pt) {
        String sql = "INSERT INTO package_type (type_name, default_price, default_duration, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, pt.getTypeName());
            ps.setDouble(2, pt.getDefaultPrice());
            ps.setInt(3, pt.getDefaultDuration());
            ps.setString(4, pt.getDescription());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        pt.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[PackageTypeDAO] Lỗi thêm gói tập: " + e.getMessage());
        }
        return false;
    }

    public boolean update(PackageType pt) {
        String sql = "UPDATE package_type SET type_name = ?, default_price = ?, default_duration = ?, description = ? WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pt.getTypeName());
            ps.setDouble(2, pt.getDefaultPrice());
            ps.setInt(3, pt.getDefaultDuration());
            ps.setString(4, pt.getDescription());
            ps.setInt(5, pt.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PackageTypeDAO] Lỗi cập nhật gói tập: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM package_type WHERE id = ?";
        try (Connection conn = dbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[PackageTypeDAO] Lỗi xóa gói tập: " + e.getMessage());
        }
        return false;
    }

    private PackageType mapResultSetToPackageType(ResultSet rs) throws SQLException {
        return new PackageType(
                rs.getInt("id"),
                rs.getString("type_name"),
                rs.getDouble("default_price"),
                rs.getInt("default_duration"),
                rs.getString("description")
        );
    }
}
