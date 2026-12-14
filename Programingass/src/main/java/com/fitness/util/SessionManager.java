package com.fitness.util;

import com.fitness.model.Staff;

/**
 * Lớp Quản lý phiên làm việc của nhân viên (SessionManager - Singleton)
 * Lưu trữ thông tin Staff đang đăng nhập để phục vụ phân quyền và lưu vết (audit log).
 */
public class SessionManager {
    private static SessionManager instance;
    private Staff currentStaff;

    private SessionManager() {
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Bắt đầu phiên làm việc khi đăng nhập thành công
     */
    public void login(Staff staff) {
        this.currentStaff = staff;
    }

    /**
     * Kết thúc phiên làm việc (Đăng xuất)
     */
    public void logout() {
        this.currentStaff = null;
    }

    /**
     * Kiểm tra có đang đăng nhập hay không
     */
    public boolean isLoggedIn() {
        return this.currentStaff != null;
    }

    /**
     * Lấy thông tin Staff hiện tại
     */
    public Staff getCurrentStaff() {
        return this.currentStaff;
    }

    /**
     * Lấy username hiện tại (phục vụ lưu vết audit log)
     */
    public String getCurrentUsername() {
        return currentStaff != null ? currentStaff.getUsername() : "Anonymous";
    }

    /**
     * Kiểm tra quyền quản trị viên (Admin)
     */
    public boolean isAdmin() {
        return currentStaff != null && currentStaff.isAdmin();
    }
}
