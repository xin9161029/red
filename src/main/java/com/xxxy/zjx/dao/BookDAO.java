package com.xxxy.zjx.dao;

import com.xxxy.zjx.entity.Book;
import com.xxxy.zjx.util.DBUtil;
import com.xxxy.zjx.util.PageUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public PageUtil<Book> findByPage(int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM book WHERE status = 1";
        String listSql = "SELECT * FROM book WHERE status = 1 ORDER BY create_time DESC LIMIT ?, ?";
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
            List<Book> list = new ArrayList<>();
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setName(rs.getString("name"));
                book.setAuthor(rs.getString("author"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setStock(rs.getInt("stock"));
                book.setSales(rs.getInt("sales"));
                book.setDescription(rs.getString("description"));
                book.setImage(rs.getString("image"));
                book.setStatus(rs.getInt("status"));
                book.setCreateTime(rs.getTimestamp("create_time"));
                list.add(book);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public PageUtil<Book> findAllByPage(int pageNum, int pageSize) {
        String countSql = "SELECT COUNT(*) FROM book";
        String listSql = "SELECT id, name, author, price, stock, sales, description, image, status, create_time FROM book ORDER BY create_time DESC LIMIT ?, ?";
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
            List<Book> list = new ArrayList<>();
            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setName(rs.getString("name"));
                book.setAuthor(rs.getString("author"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setStock(rs.getInt("stock"));
                book.setSales(rs.getInt("sales"));
                book.setDescription(rs.getString("description"));
                book.setImage(rs.getString("image"));
                book.setStatus(rs.getInt("status"));
                book.setCreateTime(rs.getTimestamp("create_time"));
                list.add(book);
            }
            return new PageUtil<>(list, totalCount, pageSize, pageNum);
        } catch (SQLException e) {
            System.err.println("BookDAO.findAllByPage error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public Book findById(Integer id) {
        String sql = "SELECT id, name, author, price, stock, sales, description, image, status, create_time FROM book WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setName(rs.getString("name"));
                book.setAuthor(rs.getString("author"));
                book.setPrice(rs.getBigDecimal("price"));
                book.setStock(rs.getInt("stock"));
                book.setSales(rs.getInt("sales"));
                book.setDescription(rs.getString("description"));
                book.setImage(rs.getString("image"));
                book.setStatus(rs.getInt("status"));
                book.setCreateTime(rs.getTimestamp("create_time"));
                return book;
            }
        } catch (SQLException e) {
            System.err.println("BookDAO.findById error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    public boolean add(Book book) {
        String sql = "INSERT INTO book (name, author, price, stock, sales, description, image, status) VALUES (?, ?, ?, ?, 0, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getName());
            pstmt.setString(2, book.getAuthor());
            pstmt.setBigDecimal(3, book.getPrice());
            pstmt.setInt(4, book.getStock());
            pstmt.setString(5, book.getDescription());
            pstmt.setString(6, book.getImage());
            pstmt.setInt(7, book.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("BookDAO.add error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean update(Book book) {
        String sql = "UPDATE book SET name = ?, author = ?, price = ?, stock = ?, sales = ?, description = ?, image = ?, status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getName());
            pstmt.setString(2, book.getAuthor());
            pstmt.setBigDecimal(3, book.getPrice());
            pstmt.setInt(4, book.getStock());
            pstmt.setInt(5, book.getSales());
            pstmt.setString(6, book.getDescription());
            pstmt.setString(7, book.getImage());
            pstmt.setInt(8, book.getStatus());
            pstmt.setInt(9, book.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("BookDAO.update error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean updateStockAndSales(Integer id, Integer quantity) {
        String sql = "UPDATE book SET stock = stock - ?, sales = sales + ? WHERE id = ? AND stock >= ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, quantity);
            pstmt.setInt(3, id);
            pstmt.setInt(4, quantity);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("BookDAO.updateStockAndSales error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean updateStockAndSales(Integer id, Integer quantity, Connection conn) {
        String sql = "UPDATE book SET stock = stock - ?, sales = sales + ? WHERE id = ? AND stock >= ?";
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, quantity);
            pstmt.setInt(3, id);
            pstmt.setInt(4, quantity);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("BookDAO.updateStockAndSales(conn) error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(pstmt);
        }
        return false;
    }

    public boolean updateStock(Integer id, Integer stock) {
        String sql = "UPDATE book SET stock = stock - ? WHERE id = ? AND stock >= ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, stock);
            pstmt.setInt(2, id);
            pstmt.setInt(3, stock);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt);
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";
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