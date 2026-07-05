package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.UserDAO;
import com.xxxy.zjx.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String realname = request.getParameter("realname");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");

        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");

        if (userDAO.existsUsername(username)) {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"用户名已存在\"}");
            } else {
                request.setAttribute("error", "用户名已存在");
                request.getRequestDispatcher("/register.jsp").forward(request, response);
            }
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealname(realname);
        user.setPhone(phone);
        user.setEmail(email);
        user.setRole(0);

        if (userDAO.register(user)) {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"注册成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
        } else {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"注册失败，请重试\"}");
            } else {
                request.setAttribute("error", "注册失败，请重试");
                request.getRequestDispatcher("/register.jsp").forward(request, response);
            }
        }
    }
}