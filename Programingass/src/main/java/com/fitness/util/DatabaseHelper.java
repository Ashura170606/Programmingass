package com.fitness.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Lớp Singleton quản lý Connection kết nối cơ sở dữ liệu MySQL (DatabaseHelper)
 * Tự động nạp cấu hình từ db.properties và hỗ trợ tự động tạo Database/Bảng dữ liệu mẫu.
 */
public class DatabaseHelper {
    private static DatabaseHelper instance;
    private String url;
    private String user;
    private String password;
    private boolean initialized = false;

    private DatabaseHelper() {
        loadConfiguration();
    }

    public static synchronized DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }

    private void loadConfiguration() {
        Properties prop = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                prop.load(input);
                this.url = prop.getProperty("db.url", "jdbc:mysql://localhost:3306/fitness_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8");
                this.user = prop.getProperty("db.user", "root");
                this.password = prop.getProperty("db.password", "");
            } else {
                setDefaultConfig();
            }
        } catch (Exception e) {
            System.err.println("[DatabaseHelper] Không tìm thấy db.properties, sử dụng cấu hình mặc định: " + e.getMessage());
            setDefaultConfig();
        }
    }

    private void setDefaultConfig() {
        this.url = "jdbc:mysql://localhost:3306/fitness_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
        this.user = "root";
        this.password = "";
    }

    /**
     * Mở và trả về một Connection mới tới MySQL
     */
    public Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy MySQL Driver: " + e.getMessage(), e);
        }

        Connection conn = DriverManager.getConnection(url, user, password);

        // Tự động kiểm tra và khởi tạo các bảng lần đầu tiên
        if (!initialized) {
            initializeDatabaseTables(conn);
            initialized = true;
        }

        return conn;
    }

    /**
     * Tự động chạy script DDL tạo bảng và dữ liệu mẫu nếu bảng chưa tồn tại
     */
    private synchronized void initializeDatabaseTables(Connection conn) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("database.sql")) {
            if (is == null) return;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                 Statement stmt = conn.createStatement()) {

                StringBuilder sqlBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    // Bỏ qua chú thích và dòng trống
                    if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("//")) {
                        continue;
                    }
                    sqlBuilder.append(line).append("\n");
                    if (trimmed.endsWith(";")) {
                        String sql = sqlBuilder.toString().trim();
                        // Bỏ dấu ; ở cuối khi thực thi lệnh đơn
                        sql = sql.substring(0, sql.length() - 1);
                        try {
                            stmt.execute(sql);
                        } catch (SQLException ex) {
                            // Bỏ qua lỗi nếu database/table đã tồn tại
                        }
                        sqlBuilder.setLength(0);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[DatabaseHelper] Khởi tạo CSDL tự động: " + e.getMessage());
        }
    }

    /**
     * Kiểm tra trạng thái kết nối tới Database
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
