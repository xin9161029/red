package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.Message;
import com.xxxy.zjx.util.DBUtil;
import com.xxxy.zjx.util.PageUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO {

    public PageUtil<Message> findByPage(int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM message";
        String listSql = "SELECT m.*, u.username FROM message m LEFT JOIN user u ON m.user_id = u.id ORDER BY m.create_time DESC LIMIT ?, ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            
            pstmt = conn.prepareStatement(countSql);
            rs = pstmt.executeQuery();
            int totalCount = 0;
            if (rs.next()) {
                totalCount = rs.getInt(1);
            }
            DBUtil.close(pstmt, rs);

            pstmt = conn.prepareStatement(listSql);
            pstmt.setInt(1, (pageNum - 1) * pageSize);
            pstmt.setInt(2, pageSize);
            rs = pstmt.executeQuery();
            List<Message> list = new ArrayList<>();
            while (rs.next()) {
                Message message = new Message();
                message.setId(rs.getInt("id"));
                message.setUserId(rs.getInt("user_id"));
                message.setContent(rs.getString("content"));
                message.setStatus(rs.getInt("status"));
                message.setCreateTime(rs.getTimestamp("create_time"));
                message.setUsername(rs.getString("username"));
                list.add(message);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public PageUtil<Message> findByPageAndStatus(int pageNum, int pageSize, Integer status) {
        String countSql = "SELECT COUNT(*) FROM message WHERE status = ?";
        String listSql = "SELECT m.*, u.username FROM message m LEFT JOIN user u ON m.user_id = u.id WHERE m.status = ? ORDER BY m.create_time DESC LIMIT ?, ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            
            pstmt = conn.prepareStatement(countSql);
            pstmt.setInt(1, status);
            rs = pstmt.executeQuery();
            int totalCount = 0;
            if (rs.next()) {
                totalCount = rs.getInt(1);
            }
            DBUtil.close(pstmt, rs);

            pstmt = conn.prepareStatement(listSql);
            pstmt.setInt(1, status);
            pstmt.setInt(2, (pageNum - 1) * pageSize);
            pstmt.setInt(3, pageSize);
            rs = pstmt.executeQuery();
            List<Message> list = new ArrayList<>();
            while (rs.next()) {
                Message message = new Message();
                message.setId(rs.getInt("id"));
                message.setUserId(rs.getInt("user_id"));
                message.setContent(rs.getString("content"));
                message.setStatus(rs.getInt("status"));
                message.setCreateTime(rs.getTimestamp("create_time"));
                message.setUsername(rs.getString("username"));
                list.add(message);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public boolean add(Message message) {
        String sql = "INSERT INTO message (user_id, content, status) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, message.getUserId());
            pstmt.setString(2, message.getContent());
            pstmt.setInt(3, message.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean updateStatus(Integer id, Integer status) {
        String sql = "UPDATE message SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM message WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
}