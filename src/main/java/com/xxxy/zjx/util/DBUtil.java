package com.xxxy.zjx.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBUtil {

    private static final String URL = "jdbc:mysql://localhost:3306/red?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            initDatabase();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static void initDatabase() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            
            if (!columnExists(conn, "news", "author")) {
                pstmt = conn.prepareStatement("ALTER TABLE news ADD COLUMN author VARCHAR(100) AFTER content");
                pstmt.executeUpdate();
                System.out.println("Added author column to news table");
            }
            if (!columnExists(conn, "news", "status")) {
                pstmt = conn.prepareStatement("ALTER TABLE news ADD COLUMN status INT DEFAULT 1 AFTER image");
                pstmt.executeUpdate();
                System.out.println("Added status column to news table");
            }
            if (!columnExists(conn, "news", "view_count")) {
                pstmt = conn.prepareStatement("ALTER TABLE news ADD COLUMN view_count INT DEFAULT 0 AFTER status");
                pstmt.executeUpdate();
                System.out.println("Added view_count column to news table");
            }
            if (!columnExists(conn, "news", "images")) {
                pstmt = conn.prepareStatement("ALTER TABLE news ADD COLUMN images TEXT AFTER view_count");
                pstmt.executeUpdate();
                System.out.println("Added images column to news table");
            }
            
            if (!columnExists(conn, "story", "hero_name")) {
                pstmt = conn.prepareStatement("ALTER TABLE story ADD COLUMN hero_name VARCHAR(100) AFTER content");
                pstmt.executeUpdate();
                System.out.println("Added hero_name column to story table");
            }
            if (!columnExists(conn, "story", "image")) {
                pstmt = conn.prepareStatement("ALTER TABLE story ADD COLUMN image VARCHAR(255) AFTER hero_name");
                pstmt.executeUpdate();
                System.out.println("Added image column to story table");
            }
            if (!columnExists(conn, "story", "category")) {
                pstmt = conn.prepareStatement("ALTER TABLE story ADD COLUMN category VARCHAR(100) AFTER image");
                pstmt.executeUpdate();
                System.out.println("Added category column to story table");
            }
            if (!columnExists(conn, "story", "view_count")) {
                pstmt = conn.prepareStatement("ALTER TABLE story ADD COLUMN view_count INT DEFAULT 0 AFTER category");
                pstmt.executeUpdate();
                System.out.println("Added view_count column to story table");
            }
            if (!columnExists(conn, "story", "status")) {
                pstmt = conn.prepareStatement("ALTER TABLE story ADD COLUMN status INT DEFAULT 0 AFTER view_count");
                pstmt.executeUpdate();
                System.out.println("Added status column to story table");
            }
            if (!columnExists(conn, "story", "is_top")) {
                pstmt = conn.prepareStatement("ALTER TABLE story ADD COLUMN is_top INT DEFAULT 0 AFTER status");
                pstmt.executeUpdate();
                System.out.println("Added is_top column to story table");
            }
            
            if (!columnExists(conn, "book", "sales")) {
                pstmt = conn.prepareStatement("ALTER TABLE book ADD COLUMN sales INT DEFAULT 0 AFTER stock");
                pstmt.executeUpdate();
                System.out.println("Added sales column to book table");
            }
            
            if (!columnExists(conn, "orders", "pay_method")) {
                pstmt = conn.prepareStatement("ALTER TABLE orders ADD COLUMN pay_method VARCHAR(50) AFTER status");
                pstmt.executeUpdate();
                System.out.println("Added pay_method column to orders table");
            }
            
            if (!columnExists(conn, "question", "type")) {
                pstmt = conn.prepareStatement("ALTER TABLE question ADD COLUMN type INT DEFAULT 1 AFTER score");
                pstmt.executeUpdate();
                System.out.println("Added type column to question table");
            }
            if (!columnExists(conn, "question", "quiz_type")) {
                pstmt = conn.prepareStatement("ALTER TABLE question ADD COLUMN quiz_type INT DEFAULT 1 AFTER type");
                pstmt.executeUpdate();
                System.out.println("Added quiz_type column to question table");
            }
            
            if (!tableExists(conn, "news_comment")) {
                pstmt = conn.prepareStatement("CREATE TABLE news_comment (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "news_id INT NOT NULL," +
                    "user_id INT NOT NULL," +
                    "username VARCHAR(100) NOT NULL," +
                    "content TEXT NOT NULL," +
                    "like_count INT DEFAULT 0," +
                    "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (news_id) REFERENCES news(id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8");
                pstmt.executeUpdate();
                System.out.println("Created news_comment table");
            }
            
            if (!columnExists(conn, "answer_record", "quiz_type")) {
                pstmt = conn.prepareStatement("ALTER TABLE answer_record ADD COLUMN quiz_type INT DEFAULT 1 AFTER score");
                pstmt.executeUpdate();
                System.out.println("Added quiz_type column to answer_record table");
            }
            if (!columnExists(conn, "answer_record", "batch_id")) {
                pstmt = conn.prepareStatement("ALTER TABLE answer_record ADD COLUMN batch_id VARCHAR(50) AFTER quiz_type");
                pstmt.executeUpdate();
                System.out.println("Added batch_id column to answer_record table");
            }
            
            System.out.println("数据库表结构初始化完成");
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    private static boolean columnExists(Connection conn, String tableName, String columnName) {
        ResultSet rs = null;
        try {
            rs = conn.getMetaData().getColumns(null, null, tableName, columnName);
            return rs.next();
        } catch (SQLException e) {
            System.err.println("columnExists error: " + e.getMessage());
            return false;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private static boolean tableExists(Connection conn, String tableName) {
        ResultSet rs = null;
        try {
            rs = conn.getMetaData().getTables(null, null, tableName, null);
            return rs.next();
        } catch (SQLException e) {
            System.err.println("tableExists error: " + e.getMessage());
            return false;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void close(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void close(Connection conn, PreparedStatement pstmt) {
        close(conn, pstmt, null);
    }

    public static void close(Connection conn) {
        close(conn, null, null);
    }

    public static void close(PreparedStatement pstmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void close(PreparedStatement pstmt) {
        close(null, pstmt, null);
    }
}