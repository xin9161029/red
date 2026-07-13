package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.News;
import com.xxxy.zjx.util.DBUtil;
import com.xxxy.zjx.util.PageUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NewsDAO {

    public int count() {
        String sql = "SELECT COUNT(*) FROM news";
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
            System.err.println("NewsDAO.count error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    public List<News> findAll() {
        String sql = "SELECT id, title, content, author, image, images, status, view_count, create_time FROM news WHERE status = 1 ORDER BY create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<News> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                News news = new News();
                news.setId(rs.getInt("id"));
                news.setTitle(rs.getString("title"));
                news.setContent(rs.getString("content"));
                news.setAuthor(rs.getString("author"));
                news.setImage(rs.getString("image"));
                news.setImages(rs.getString("images"));
                news.setStatus(rs.getInt("status"));
                news.setViewCount(rs.getInt("view_count"));
                news.setCreateTime(rs.getTimestamp("create_time"));
                list.add(news);
            }
        } catch (SQLException e) {
            System.err.println("NewsDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }
    
    public void updateViewCount(Integer id) {
        String sql = "UPDATE news SET view_count = view_count + 1 WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("NewsDAO.updateViewCount error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    public News findById(Integer id) {
        String sql = "SELECT id, title, content, author, image, images, status, view_count, create_time FROM news WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                News news = new News();
                news.setId(rs.getInt("id"));
                news.setTitle(rs.getString("title"));
                news.setContent(rs.getString("content"));
                news.setAuthor(rs.getString("author"));
                news.setImage(rs.getString("image"));
                news.setImages(rs.getString("images"));
                news.setStatus(rs.getInt("status"));
                news.setViewCount(rs.getInt("view_count"));
                news.setCreateTime(rs.getTimestamp("create_time"));
                return news;
            }
        } catch (SQLException e) {
            System.err.println("NewsDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public boolean add(News news) {
        String sql = "INSERT INTO news (title, content, author, image, images, status, view_count) VALUES (?, ?, ?, ?, ?, ?, 0)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, news.getTitle());
            pstmt.setString(2, news.getContent());
            pstmt.setString(3, news.getAuthor());
            pstmt.setString(4, news.getImage());
            pstmt.setString(5, news.getImages());
            pstmt.setInt(6, news.getStatus() != null ? news.getStatus() : 1);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("NewsDAO.add error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean update(News news) {
        String sql = "UPDATE news SET title = ?, content = ?, author = ?, image = ?, images = ?, status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, news.getTitle());
            pstmt.setString(2, news.getContent());
            pstmt.setString(3, news.getAuthor());
            pstmt.setString(4, news.getImage());
            pstmt.setString(5, news.getImages());
            pstmt.setInt(6, news.getStatus());
            pstmt.setInt(7, news.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("NewsDAO.update error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public PageUtil<News> search(String keyword, int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM news WHERE status = 1 AND (title LIKE ? OR content LIKE ?)";
        String listSql = "SELECT id, title, content, author, image, images, status, view_count, create_time FROM news WHERE status = 1 AND (title LIKE ? OR content LIKE ?) ORDER BY create_time DESC LIMIT ?, ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            
            pstmt = conn.prepareStatement(countSql);
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            rs = pstmt.executeQuery();
            int totalCount = 0;
            if (rs.next()) {
                totalCount = rs.getInt(1);
            }
            DBUtil.close(pstmt, rs);

            pstmt = conn.prepareStatement(listSql);
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            pstmt.setInt(3, (pageNum - 1) * pageSize);
            pstmt.setInt(4, pageSize);
            rs = pstmt.executeQuery();
            List<News> list = new ArrayList<>();
            while (rs.next()) {
                News news = new News();
                news.setId(rs.getInt("id"));
                news.setTitle(rs.getString("title"));
                news.setContent(rs.getString("content"));
                news.setAuthor(rs.getString("author"));
                news.setImage(rs.getString("image"));
                news.setImages(rs.getString("images"));
                news.setStatus(rs.getInt("status"));
                news.setViewCount(rs.getInt("view_count"));
                news.setCreateTime(rs.getTimestamp("create_time"));
                list.add(news);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            System.err.println("NewsDAO.search error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM news WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("NewsDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public PageUtil<News> findByPage(int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM news WHERE status = 1";
        String listSql = "SELECT id, title, content, author, image, images, status, view_count, create_time FROM news WHERE status = 1 ORDER BY create_time DESC LIMIT ?, ?";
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
            List<News> list = new ArrayList<>();
            while (rs.next()) {
                News news = new News();
                news.setId(rs.getInt("id"));
                news.setTitle(rs.getString("title"));
                news.setContent(rs.getString("content"));
                news.setAuthor(rs.getString("author"));
                news.setImage(rs.getString("image"));
                news.setImages(rs.getString("images"));
                news.setStatus(rs.getInt("status"));
                news.setViewCount(rs.getInt("view_count"));
                news.setCreateTime(rs.getTimestamp("create_time"));
                list.add(news);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            System.err.println("NewsDAO.findByPage error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public PageUtil<News> findAllByPage(int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM news";
        String listSql = "SELECT id, title, content, author, image, images, status, view_count, create_time FROM news ORDER BY create_time DESC LIMIT ?, ?";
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
            List<News> list = new ArrayList<>();
            while (rs.next()) {
                News news = new News();
                news.setId(rs.getInt("id"));
                news.setTitle(rs.getString("title"));
                news.setContent(rs.getString("content"));
                news.setAuthor(rs.getString("author"));
                news.setImage(rs.getString("image"));
                news.setImages(rs.getString("images"));
                news.setStatus(rs.getInt("status"));
                news.setViewCount(rs.getInt("view_count"));
                news.setCreateTime(rs.getTimestamp("create_time"));
                list.add(news);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            System.err.println("NewsDAO.findAllByPage error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }
}