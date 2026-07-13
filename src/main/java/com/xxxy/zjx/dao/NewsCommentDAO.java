package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.NewsComment;
import com.xxxy.zjx.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NewsCommentDAO {

    public List<NewsComment> findByNewsId(Integer newsId) {
        String sql = "SELECT id, news_id, user_id, username, content, like_count, create_time FROM news_comment WHERE news_id = ? ORDER BY create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<NewsComment> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, newsId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                NewsComment comment = new NewsComment();
                comment.setId(rs.getInt("id"));
                comment.setNewsId(rs.getInt("news_id"));
                comment.setUserId(rs.getInt("user_id"));
                comment.setUsername(rs.getString("username"));
                comment.setContent(rs.getString("content"));
                comment.setLikeCount(rs.getInt("like_count"));
                comment.setCreateTime(rs.getTimestamp("create_time"));
                list.add(comment);
            }
        } catch (SQLException e) {
            System.err.println("NewsCommentDAO.findByNewsId error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    public boolean add(NewsComment comment) {
        String sql = "INSERT INTO news_comment (news_id, user_id, username, content, like_count) VALUES (?, ?, ?, ?, 0)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, comment.getNewsId());
            pstmt.setInt(2, comment.getUserId());
            pstmt.setString(3, comment.getUsername());
            pstmt.setString(4, comment.getContent());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("NewsCommentDAO.add error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean updateLikeCount(Integer id) {
        String sql = "UPDATE news_comment SET like_count = like_count + 1 WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("NewsCommentDAO.updateLikeCount error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM news_comment WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("NewsCommentDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
}