package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.QuizType;
import com.xxxy.zjx.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuizTypeDAO {

    public List<QuizType> findAll() {
        String sql = "SELECT id, name, description FROM quiz_type ORDER BY id ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<QuizType> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                QuizType quizType = new QuizType();
                quizType.setId(rs.getInt("id"));
                quizType.setName(rs.getString("name"));
                quizType.setDescription(rs.getString("description"));
                list.add(quizType);
            }
        } catch (SQLException e) {
            System.err.println("QuizTypeDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    public QuizType findById(Integer id) {
        String sql = "SELECT id, name, description FROM quiz_type WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                QuizType quizType = new QuizType();
                quizType.setId(rs.getInt("id"));
                quizType.setName(rs.getString("name"));
                quizType.setDescription(rs.getString("description"));
                return quizType;
            }
        } catch (SQLException e) {
            System.err.println("QuizTypeDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public String findNameById(Integer id) {
        String sql = "SELECT name FROM quiz_type WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            System.err.println("QuizTypeDAO.findNameById error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return "试卷" + id;
    }

    public Integer add(QuizType quizType) {
        String sql = "INSERT INTO quiz_type (name, description) VALUES (?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, quizType.getName());
            pstmt.setString(2, quizType.getDescription());
            pstmt.executeUpdate();
            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("QuizTypeDAO.add error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public boolean update(QuizType quizType) {
        String sql = "UPDATE quiz_type SET name = ?, description = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, quizType.getName());
            pstmt.setString(2, quizType.getDescription());
            pstmt.setInt(3, quizType.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("QuizTypeDAO.update error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM quiz_type WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("QuizTypeDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public int getMaxId() {
        String sql = "SELECT COALESCE(MAX(id), 3) FROM quiz_type";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("QuizTypeDAO.getMaxId error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 3;
    }
}
