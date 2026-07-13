package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.Order;
import com.xxxy.zjx.util.DBUtil;
import com.xxxy.zjx.util.PageUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public int count() {
        String sql = "SELECT COUNT(*) FROM orders";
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
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    public List<Order> findAll() {
        String sql = "SELECT o.*, b.name as book_name, u.username FROM orders o LEFT JOIN book b ON o.book_id = b.id LEFT JOIN `user` u ON o.user_id = u.id ORDER BY o.create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setOrderNo(rs.getString("order_no"));
                order.setUserId(rs.getInt("user_id"));
                order.setBookId(rs.getInt("book_id"));
                order.setQuantity(rs.getInt("quantity"));
                order.setTotalPrice(rs.getBigDecimal("total_price"));
                order.setStatus(rs.getInt("status"));
                order.setPayMethod(rs.getString("pay_method"));
                order.setCreateTime(rs.getTimestamp("create_time"));
                order.setBookName(rs.getString("book_name"));
                order.setUsername(rs.getString("username"));
                list.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    public PageUtil<Order> findByUserId(Integer userId, int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM orders WHERE user_id = ?";
        String listSql = "SELECT o.*, b.name as book_name FROM orders o LEFT JOIN book b ON o.book_id = b.id WHERE o.user_id = ? ORDER BY o.create_time DESC LIMIT ?, ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            
            pstmt = conn.prepareStatement(countSql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            int totalCount = 0;
            if (rs.next()) {
                totalCount = rs.getInt(1);
            }
            DBUtil.close(pstmt, rs);

            pstmt = conn.prepareStatement(listSql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, (pageNum - 1) * pageSize);
            pstmt.setInt(3, pageSize);
            rs = pstmt.executeQuery();
            List<Order> list = new ArrayList<>();
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setOrderNo(rs.getString("order_no"));
                order.setUserId(rs.getInt("user_id"));
                order.setBookId(rs.getInt("book_id"));
                order.setQuantity(rs.getInt("quantity"));
                order.setTotalPrice(rs.getBigDecimal("total_price"));
                order.setStatus(rs.getInt("status"));
                order.setPayMethod(rs.getString("pay_method"));
                order.setCreateTime(rs.getTimestamp("create_time"));
                order.setBookName(rs.getString("book_name"));
                list.add(order);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public PageUtil<Order> findAllByPage(int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM orders";
        String listSql = "SELECT o.*, b.name as book_name, u.username FROM orders o LEFT JOIN book b ON o.book_id = b.id LEFT JOIN `user` u ON o.user_id = u.id ORDER BY o.create_time DESC LIMIT ?, ?";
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
            List<Order> list = new ArrayList<>();
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setOrderNo(rs.getString("order_no"));
                order.setUserId(rs.getInt("user_id"));
                order.setBookId(rs.getInt("book_id"));
                order.setQuantity(rs.getInt("quantity"));
                order.setTotalPrice(rs.getBigDecimal("total_price"));
                order.setStatus(rs.getInt("status"));
                order.setPayMethod(rs.getString("pay_method"));
                order.setCreateTime(rs.getTimestamp("create_time"));
                order.setBookName(rs.getString("book_name"));
                order.setUsername(rs.getString("username"));
                list.add(order);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public boolean add(Order order, Connection conn) {
        String sql = "INSERT INTO orders (order_no, user_id, book_id, quantity, total_price, status, pay_method) VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, order.getOrderNo());
            pstmt.setInt(2, order.getUserId());
            pstmt.setInt(3, order.getBookId());
            pstmt.setInt(4, order.getQuantity());
            pstmt.setBigDecimal(5, order.getTotalPrice());
            pstmt.setInt(6, order.getStatus());
            pstmt.setString(7, order.getPayMethod());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(pstmt);
        }
        return false;
    }

    public boolean updateStatus(Integer id, Integer status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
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
    public boolean deleteByBookId(Integer bookId) {
        String sql = "DELETE FROM orders WHERE book_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }
    public boolean delete(Integer id) {
        String sql = "DELETE FROM orders WHERE id = ?";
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
