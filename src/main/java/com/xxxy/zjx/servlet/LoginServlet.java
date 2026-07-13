package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.UserDAO;
import com.xxxy.zjx.entity.User;
import com.xxxy.zjx.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");

        String debugInfo = "";

        try {
            Connection conn = DBUtil.getConnection();
            debugInfo += "数据库连接成功|";
            
            PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM `user`");
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                debugInfo += "用户表记录数:" + rs.getInt(1) + "|";
            }
            DBUtil.close(pstmt, rs);

            pstmt = conn.prepareStatement("SELECT * FROM `user` WHERE username = ?");
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                String dbUsername = rs.getString("username");
                String dbPassword = rs.getString("password");
                int role = rs.getInt("role");
                debugInfo += "找到用户:用户名=" + dbUsername + ",密码=" + dbPassword + ",角色=" + role + "|";
                debugInfo += "密码比较:" + password.equals(dbPassword) + "|";
            } else {
                debugInfo += "未找到用户名:" + username + "|";
            }
            DBUtil.close(pstmt, rs);
            DBUtil.close(conn);
            
        } catch (SQLException e) {
            debugInfo += "数据库操作失败:" + e.getMessage() + "|";
        }

        User user = userDAO.login(username, password);

        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"id\":" + user.getId() + ",\"role\":" + user.getRole() + ",\"username\":\"" + user.getUsername() + "\",\"realname\":\"" + (user.getRealname() != null ? user.getRealname() : "") + "\"}");
            } else {
                if (user.getRole() == 1) {
                    response.sendRedirect(request.getContextPath() + "/admin/index");
                } else {
                    response.sendRedirect(request.getContextPath() + "/index");
                }
            }
        } else {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"用户名或密码错误\",\"debug\":\"" + debugInfo + "\"}");
            } else {
                request.setAttribute("error", "用户名或密码错误");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
            }
        }
    }
}