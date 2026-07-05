package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.UserDAO;
import com.xxxy.zjx.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/user")
public class UserServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("profile".equals(action)) {
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("user");
            
            if (isAjax) {
                if (user != null) {
                    user = userDAO.findById(user.getId());
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":true,\"data\":{\"username\":\"" + user.getUsername() + "\",\"realname\":\"" + (user.getRealname() != null ? user.getRealname() : "") + "\",\"phone\":\"" + (user.getPhone() != null ? user.getPhone() : "") + "\",\"email\":\"" + (user.getEmail() != null ? user.getEmail() : "") + "\"}}");
                } else {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
                }
            } else {
                if (user != null) {
                    user = userDAO.findById(user.getId());
                    request.setAttribute("user", user);
                }
                request.getRequestDispatcher("/user_profile.jsp").forward(request, response);
            }
        } else if ("changePassword".equals(action)) {
            request.getRequestDispatcher("/change_password.jsp").forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        
        if ("update".equals(action)) {
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("user");
            
            if (user != null) {
                String realname = request.getParameter("realname");
                String phone = request.getParameter("phone");
                String email = request.getParameter("email");
                
                user.setRealname(realname);
                user.setPhone(phone);
                user.setEmail(email);
                
                if (userDAO.update(user)) {
                    session.setAttribute("user", user);
                    if (isAjax) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"success\":true,\"message\":\"个人信息更新成功\"}");
                    } else {
                        request.setAttribute("success", "个人信息更新成功");
                    }
                } else {
                    if (isAjax) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"success\":false,\"message\":\"更新失败\"}");
                    } else {
                        request.setAttribute("error", "更新失败");
                    }
                }
                
                if (!isAjax) {
                    request.setAttribute("user", user);
                    request.getRequestDispatcher("/user_profile.jsp").forward(request, response);
                }
            } else {
                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
                } else {
                    response.sendRedirect(request.getContextPath() + "/login");
                }
            }
        } else if ("changePassword".equals(action)) {
            HttpSession session = request.getSession();
            User user = (User) session.getAttribute("user");
            
            if (user != null) {
                String oldPassword = request.getParameter("oldPassword");
                String newPassword = request.getParameter("newPassword");
                
                if (!user.getPassword().equals(oldPassword)) {
                    if (isAjax) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"success\":false,\"message\":\"原密码错误\"}");
                    } else {
                        request.setAttribute("error", "原密码错误");
                        request.getRequestDispatcher("/change_password.jsp").forward(request, response);
                    }
                    return;
                }
                
                if (userDAO.updatePassword(user.getId(), newPassword)) {
                    user.setPassword(newPassword);
                    session.setAttribute("user", user);
                    if (isAjax) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"success\":true,\"message\":\"密码修改成功\"}");
                    } else {
                        request.setAttribute("success", "密码修改成功");
                    }
                } else {
                    if (isAjax) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"success\":false,\"message\":\"密码修改失败\"}");
                    } else {
                        request.setAttribute("error", "密码修改失败");
                    }
                }
                
                if (!isAjax) {
                    request.getRequestDispatcher("/change_password.jsp").forward(request, response);
                }
            } else {
                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
                } else {
                    response.sendRedirect(request.getContextPath() + "/login");
                }
            }
        }
    }
}