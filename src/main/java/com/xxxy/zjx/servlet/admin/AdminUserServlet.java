package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.UserDAO;
import com.xxxy.zjx.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/user")
public class AdminUserServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("edit".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            User user = userDAO.findById(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + user.getId() + ",\"username\":\"" + user.getUsername() + "\",\"realname\":\"" + (user.getRealname() != null ? user.getRealname() : "") + "\",\"phone\":\"" + (user.getPhone() != null ? user.getPhone() : "") + "\",\"email\":\"" + (user.getEmail() != null ? user.getEmail() : "") + "\",\"role\":" + user.getRole() + "}}");
            } else {
                request.setAttribute("user", user);
                request.getRequestDispatcher("/admin/user_edit.jsp").forward(request, response);
            }
        } else {
            List<User> list = userDAO.findAll();
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"list\":[");
                for (int i = 0; i < list.size(); i++) {
                    User user = list.get(i);
                    sb.append("{\"id\":").append(user.getId()).append(",\"username\":\"").append(user.getUsername()).append("\",\"realname\":\"").append(user.getRealname() != null ? user.getRealname() : "").append("\",\"phone\":\"").append(user.getPhone() != null ? user.getPhone() : "").append("\",\"email\":\"").append(user.getEmail() != null ? user.getEmail() : "").append("\",\"role\":").append(user.getRole()).append(",\"createTime\":\"").append(user.getCreateTime()).append("\"}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("]}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("list", list);
                request.getRequestDispatcher("/admin/user_list.jsp").forward(request, response);
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        
        if ("delete".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            userDAO.delete(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/user");
            }
        } else if ("update".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            String realname = request.getParameter("realname");
            String phone = request.getParameter("phone");
            String email = request.getParameter("email");
            Integer role = Integer.parseInt(request.getParameter("role"));
            
            User user = userDAO.findById(id);
            user.setRealname(realname);
            user.setPhone(phone);
            user.setEmail(email);
            user.setRole(role);
            userDAO.update(user);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"更新成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/user");
            }
        } else {
            if (!isAjax) {
                response.sendRedirect(request.getContextPath() + "/admin/user");
            }
        }
    }
}