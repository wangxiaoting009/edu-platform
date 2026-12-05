package com.eduplatform.admin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库连通性检查工具（放在 test 目录，不会被打进应用包）。
 * 直接运行 main 即可，账号密码优先读取环境变量，未设置时使用本地默认值。
 */
public class CheckDb {

    private static final String URL = System.getenv().getOrDefault("DB_URL",
            "jdbc:mysql://127.0.0.1:3306/edu_platform?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true");
    private static final String USER = System.getenv().getOrDefault("DB_USERNAME", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "111111");

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("[OK] connected -> " + conn.getCatalog()
                    + " (MySQL " + conn.getMetaData().getDatabaseProductVersion() + ")");

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT table_name, table_rows FROM information_schema.tables "
                                 + "WHERE table_schema = 'edu_platform' ORDER BY table_name")) {
                System.out.println("[TABLES]");
                int count = 0;
                while (rs.next()) {
                    count++;
                    System.out.println("  - " + rs.getString(1) + " (approx_rows=" + rs.getString(2) + ")");
                }
                if (count == 0) {
                    System.out.println("  (empty: no tables)");
                }
            }

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, username, role, status FROM sys_user")) {
                System.out.println("[USERS]");
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.println("  id=" + rs.getLong(1)
                            + " username=" + rs.getString(2)
                            + " role=" + rs.getString(3)
                            + " status=" + rs.getInt(4));
                }
                if (!any) {
                    System.out.println("  (no users)");
                }
            }
        } catch (SQLException e) {
            System.out.println("[FAIL] code=" + e.getErrorCode() + " state=" + e.getSQLState()
                    + " msg=" + e.getMessage());
        }
    }
}