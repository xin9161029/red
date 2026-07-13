package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.MessageDAO;
import com.xxxy.zjx.entity.Message;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/message")
public class AdminMessageServlet extends HttpServlet {

    private MessageDAO messageDAO = new MessageDAO();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("audit".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Integer status = Integer.parseInt(request.getParameter("status"));
            messageDAO.updateStatus(id, status);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"审核成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/message");
            }
        } else if ("delete".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            messageDAO.delete(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/message");
            }
        } else {
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<Message> page = messageDAO.findByPage(pageNum, 10);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<Message> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    Message msg = list.get(i);
                    sb.append("{\"id\":").append(msg.getId()).append(",\"username\":\"").append(msg.getUsername() != null ? msg.getUsername() : "").append("\",\"content\":\"").append(escapeJson(msg.getContent())).append("\",\"status\":").append(msg.getStatus()).append(",\"createTime\":\"").append(msg.getCreateTime()).append("\"}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("page", page);
                request.getRequestDispatcher("/admin/message_list.jsp").forward(request, response);
            }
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