package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.OrderDAO;
import com.xxxy.zjx.entity.Order;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/order")
public class AdminOrderServlet extends HttpServlet {

    private OrderDAO orderDAO = new OrderDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("updateStatus".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Integer status = Integer.parseInt(request.getParameter("status"));
            orderDAO.updateStatus(id, status);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"状态更新成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/order");
            }
        } else if ("delete".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            orderDAO.delete(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/order");
            }
        } else {
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<Order> page = orderDAO.findAllByPage(pageNum, 10);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<Order> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    Order order = list.get(i);
                    String createTimeStr = order.getCreateTime() != null ? order.getCreateTime().toString() : "";
                    sb.append("{\"id\":").append(order.getId()).append(",\"orderNo\":\"").append(escapeJson(order.getOrderNo())).append("\",\"username\":\"").append(order.getUsername() != null ? escapeJson(order.getUsername()) : "").append("\",\"bookName\":\"").append(order.getBookName() != null ? escapeJson(order.getBookName()) : "").append("\",\"quantity\":").append(order.getQuantity()).append(",\"totalPrice\":").append(order.getTotalPrice()).append(",\"status\":").append(order.getStatus()).append(",\"createTime\":\"").append(escapeJson(createTimeStr)).append("\"}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("page", page);
                request.getRequestDispatcher("/admin/order_list.jsp").forward(request, response);
            }
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r");
    }
}