package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.UserDAO;
import com.xxxy.zjx.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    public static final Map<String, User> TOKEN_STORE = new ConcurrentHashMap<>();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("logout".equals(action)) {
            String token = request.getParameter("token");
            if (token != null) {
                TOKEN_STORE.remove(token);
            }
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            
            String accept = request.getHeader("Accept");
            boolean isAjax = accept != null && accept.contains("application/json");
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"退出成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/login");
            }
            return;
        }
        
        request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        System.out.println("AdminLoginServlet: login attempt - username=" + username);

        User user = userDAO.login(username, password);

        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");

        if (user != null && user.getRole() == 1) {
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            
            // 生成token
            String token = UUID.randomUUID().toString();
            TOKEN_STORE.put(token, user);
            
            System.out.println("AdminLoginServlet: login success - username=" + username + ", token=" + token);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"登录成功\",\"username\":\"" + user.getUsername() + "\",\"token\":\"" + token + "\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/index");
            }
        } else {
            System.out.println("AdminLoginServlet: login failed - username=" + username + ", user=" + user);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"用户名或密码错误\"}");
            } else {
                request.setAttribute("error", "用户名或密码错误");
                request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
            }
        }
    }
}