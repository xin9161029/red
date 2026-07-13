package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.Story;
import com.xxxy.zjx.util.DBUtil;
import com.xxxy.zjx.util.PageUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StoryDAO {

    public int count() {
        String sql = "SELECT COUNT(*) FROM story";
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
            System.err.println("StoryDAO.count error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    public Story findById(Integer id) {
        String sql = "SELECT id, title, content, hero_name, image, category, view_count, status, is_top, create_time FROM story WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                Story story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setContent(rs.getString("content"));
                story.setHeroName(rs.getString("hero_name"));
                story.setImage(rs.getString("image"));
                story.setCategory(rs.getString("category"));
                story.setViewCount(rs.getInt("view_count"));
                story.setStatus(rs.getInt("status"));
                story.setIsTop(rs.getInt("is_top"));
                story.setCreateTime(rs.getTimestamp("create_time"));
                return story;
            }
        } catch (SQLException e) {
            System.err.println("StoryDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public void updateStatus(Integer id, Integer status) {
        String sql = "UPDATE story SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, status);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("StoryDAO.updateStatus error: " + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    public void updateTop(Integer id, Integer isTop) {
        String sql = "UPDATE story SET is_top = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, isTop);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("StoryDAO.updateTop error: " + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    public void incrementViewCount(Integer id) {
        String sql = "UPDATE story SET view_count = view_count + 1 WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("StoryDAO.incrementViewCount error: " + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }

    public boolean add(Story story) {
        String sql = "INSERT INTO story (title, content, hero_name, image, category, view_count, status, is_top) VALUES (?, ?, ?, ?, ?, 0, 0, 0)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, story.getTitle());
            pstmt.setString(2, story.getContent());
            pstmt.setString(3, story.getHeroName());
            pstmt.setString(4, story.getImage());
            pstmt.setString(5, story.getCategory());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("StoryDAO.add error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean update(Story story) {
        String sql = "UPDATE story SET title = ?, content = ?, hero_name = ?, image = ?, category = ?, status = ?, is_top = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, story.getTitle());
            pstmt.setString(2, story.getContent());
            pstmt.setString(3, story.getHeroName());
            pstmt.setString(4, story.getImage());
            pstmt.setString(5, story.getCategory());
            pstmt.setInt(6, story.getStatus() != null ? story.getStatus() : 0);
            pstmt.setInt(7, story.getIsTop() != null ? story.getIsTop() : 0);
            pstmt.setInt(8, story.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("StoryDAO.update error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public PageUtil<Story> search(String keyword, int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM story WHERE (title LIKE ? OR hero_name LIKE ? OR content LIKE ?) AND status = 1";
        String listSql = "SELECT id, title, content, hero_name, image, category, view_count, status, is_top, create_time FROM story WHERE (title LIKE ? OR hero_name LIKE ? OR content LIKE ?) AND status = 1 ORDER BY is_top DESC, create_time DESC LIMIT ?, ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            
            pstmt = conn.prepareStatement(countSql);
            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            rs = pstmt.executeQuery();
            int totalCount = 0;
            if (rs.next()) {
                totalCount = rs.getInt(1);
            }
            DBUtil.close(pstmt, rs);

            pstmt = conn.prepareStatement(listSql);
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setInt(4, (pageNum - 1) * pageSize);
            pstmt.setInt(5, pageSize);
            rs = pstmt.executeQuery();
            List<Story> list = new ArrayList<>();
            while (rs.next()) {
                Story story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setContent(rs.getString("content"));
                story.setHeroName(rs.getString("hero_name"));
                story.setImage(rs.getString("image"));
                story.setCategory(rs.getString("category"));
                story.setViewCount(rs.getInt("view_count"));
                story.setStatus(rs.getInt("status"));
                story.setIsTop(rs.getInt("is_top"));
                story.setCreateTime(rs.getTimestamp("create_time"));
                list.add(story);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            System.err.println("StoryDAO.search error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM story WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("StoryDAO.delete error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public List<Story> findAll() {
        String sql = "SELECT id, title, content, hero_name, image, category, view_count, status, is_top, create_time FROM story WHERE status = 1 ORDER BY is_top DESC, create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Story> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Story story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setContent(rs.getString("content"));
                story.setHeroName(rs.getString("hero_name"));
                story.setImage(rs.getString("image"));
                story.setCategory(rs.getString("category"));
                story.setViewCount(rs.getInt("view_count"));
                story.setStatus(rs.getInt("status"));
                story.setIsTop(rs.getInt("is_top"));
                story.setCreateTime(rs.getTimestamp("create_time"));
                list.add(story);
            }
        } catch (SQLException e) {
            System.err.println("StoryDAO.findAll error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    public PageUtil<Story> findByPage(int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM story WHERE status = 1";
        String listSql = "SELECT id, title, content, hero_name, image, category, view_count, status, is_top, create_time FROM story WHERE status = 1 ORDER BY is_top DESC, create_time DESC LIMIT ?, ?";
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
            List<Story> list = new ArrayList<>();
            while (rs.next()) {
                Story story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setContent(rs.getString("content"));
                story.setHeroName(rs.getString("hero_name"));
                story.setImage(rs.getString("image"));
                story.setCategory(rs.getString("category"));
                story.setViewCount(rs.getInt("view_count"));
                story.setStatus(rs.getInt("status"));
                story.setIsTop(rs.getInt("is_top"));
                story.setCreateTime(rs.getTimestamp("create_time"));
                list.add(story);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            System.err.println("StoryDAO.findByPage error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public PageUtil<Story> findAllByPage(int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM story";
        String listSql = "SELECT id, title, content, hero_name, image, category, view_count, status, is_top, create_time FROM story ORDER BY create_time DESC LIMIT ?, ?";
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
            List<Story> list = new ArrayList<>();
            while (rs.next()) {
                Story story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setContent(rs.getString("content"));
                story.setHeroName(rs.getString("hero_name"));
                story.setImage(rs.getString("image"));
                story.setCategory(rs.getString("category"));
                story.setViewCount(rs.getInt("view_count"));
                story.setStatus(rs.getInt("status"));
                story.setIsTop(rs.getInt("is_top"));
                story.setCreateTime(rs.getTimestamp("create_time"));
                list.add(story);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            System.err.println("StoryDAO.findAllByPage error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public PageUtil<Story> findByCategory(String category, int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM story WHERE category = ? AND status = 1";
        String listSql = "SELECT id, title, content, hero_name, image, category, view_count, status, is_top, create_time FROM story WHERE category = ? AND status = 1 ORDER BY is_top DESC, create_time DESC LIMIT ?, ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            
            pstmt = conn.prepareStatement(countSql);
            pstmt.setString(1, category);
            rs = pstmt.executeQuery();
            int totalCount = 0;
            if (rs.next()) {
                totalCount = rs.getInt(1);
            }
            DBUtil.close(pstmt, rs);

            pstmt = conn.prepareStatement(listSql);
            pstmt.setString(1, category);
            pstmt.setInt(2, (pageNum - 1) * pageSize);
            pstmt.setInt(3, pageSize);
            rs = pstmt.executeQuery();
            List<Story> list = new ArrayList<>();
            while (rs.next()) {
                Story story = new Story();
                story.setId(rs.getInt("id"));
                story.setTitle(rs.getString("title"));
                story.setContent(rs.getString("content"));
                story.setHeroName(rs.getString("hero_name"));
                story.setImage(rs.getString("image"));
                story.setCategory(rs.getString("category"));
                story.setViewCount(rs.getInt("view_count"));
                story.setStatus(rs.getInt("status"));
                story.setIsTop(rs.getInt("is_top"));
                story.setCreateTime(rs.getTimestamp("create_time"));
                list.add(story);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            System.err.println("StoryDAO.findByCategory error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }
}
