package com.xxxy.zjx.servlet;

import com.xxxy.zjx.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/debug")
public class DebugServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        
        try {
            Connection conn = DBUtil.getConnection();
            sb.append("\"connection\":\"success\",");
            
            PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM `user`");
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                sb.append("\"userCount\":").append(rs.getInt(1)).append(",");
            }
            DBUtil.close(pstmt, rs);
            
            pstmt = conn.prepareStatement("SELECT * FROM `user` LIMIT 5");
            rs = pstmt.executeQuery();
            sb.append("\"users\":[");
            boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(",");
                sb.append("{");
                sb.append("\"id\":").append(rs.getInt("id")).append(",");
                sb.append("\"username\":\"").append(rs.getString("username")).append("\",");
                sb.append("\"password\":\"").append(rs.getString("password")).append("\",");
                sb.append("\"realname\":\"").append(rs.getString("realname") != null ? rs.getString("realname") : "").append("\",");
                sb.append("\"role\":").append(rs.getInt("role"));
                sb.append("}");
                first = false;
            }
            sb.append("],");
            DBUtil.close(pstmt, rs);
            
            pstmt = conn.prepareStatement("SHOW COLUMNS FROM question");
            rs = pstmt.executeQuery();
            sb.append("\"questionColumns\":[");
            first = true;
            while (rs.next()) {
                if (!first) sb.append(",");
                sb.append("{\"field\":\"").append(rs.getString("Field")).append("\",\"type\":\"").append(rs.getString("Type")).append("\"}");
                first = false;
            }
            sb.append("],");
            DBUtil.close(pstmt, rs);
            
            pstmt = conn.prepareStatement("SELECT COUNT(*) FROM question");
            rs = pstmt.executeQuery();
            if (rs.next()) {
                sb.append("\"questionCount\":").append(rs.getInt(1)).append(",");
            }
            DBUtil.close(pstmt, rs);
            
            pstmt = conn.prepareStatement("SELECT * FROM question LIMIT 3");
            rs = pstmt.executeQuery();
            sb.append("\"questions\":[");
            first = true;
            while (rs.next()) {
                if (!first) sb.append(",");
                sb.append("{");
                sb.append("\"id\":").append(rs.getInt("id")).append(",");
                sb.append("\"content\":\"").append(rs.getString("content") != null ? rs.getString("content").substring(0, Math.min(50, rs.getString("content").length())) : "").append("\",");
                sb.append("\"answer\":\"").append(rs.getString("answer")).append("\",");
                sb.append("\"score\":").append(rs.getInt("score"));
                try {
                    sb.append(",\"type\":").append(rs.getInt("type"));
                } catch (SQLException e) {
                    sb.append(",\"type\":\"NOT_FOUND\"");
                }
                sb.append("}");
                first = false;
            }
            sb.append("]");
            DBUtil.close(pstmt, rs);
            DBUtil.close(conn);
            
        } catch (SQLException e) {
            sb.append("\"connection\":\"failed\",\"error\":\"").append(e.getMessage()).append("\"");
        }
        
        sb.append("}");
        response.getWriter().write(sb.toString());
    }
}