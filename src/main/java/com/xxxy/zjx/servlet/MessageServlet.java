package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.MessageDAO;
import com.xxxy.zjx.entity.Message;
import com.xxxy.zjx.entity.User;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/message")
public class MessageServlet extends HttpServlet {

    private MessageDAO messageDAO = new MessageDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        int pageNum = 1;
        try {
            pageNum = Integer.parseInt(request.getParameter("pageNum"));
        } catch (NumberFormatException e) {
            pageNum = 1;
        }
        PageUtil<Message> page = messageDAO.findByPageAndStatus(pageNum, 10, 1);
        
        if (isAjax) {
            response.setContentType("application/json;charset=UTF-8");
            StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
            List<Message> list = page.getList();
            for (int i = 0; i < list.size(); i++) {
                Message msg = list.get(i);
                sb.append("{\"id\":").append(msg.getId()).append(",\"username\":\"").append(msg.getUsername() != null ? msg.getUsername() : "").append("\",\"content\":\"").append(escapeJson(msg.getContent())).append("\",\"createTime\":\"").append(msg.getCreateTime()).append("\"}");
                if (i < list.size() - 1) sb.append(",");
            }
            sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
            response.getWriter().write(sb.toString());
        } else {
            request.setAttribute("page", page);
            request.getRequestDispatcher("/message_list.jsp").forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }

        String content = request.getParameter("content");
        
        Message message = new Message();
        message.setUserId(user.getId());
        message.setContent(content);
        message.setStatus(0);
        
        if (messageDAO.add(message)) {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"留言已提交，等待审核\"}");
            } else {
                request.setAttribute("success", "留言已提交，等待审核");
            }
        } else {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"留言提交失败\"}");
            } else {
                request.setAttribute("error", "留言提交失败");
            }
        }
        
        if (!isAjax) {
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<Message> page = messageDAO.findByPageAndStatus(pageNum, 10, 1);
            request.setAttribute("page", page);
            request.getRequestDispatcher("/message_list.jsp").forward(request, response);
        }
    }
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r");
    }
}