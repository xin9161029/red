package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.BookDAO;
import com.xxxy.zjx.dao.OrderDAO;
import com.xxxy.zjx.entity.Book;
import com.xxxy.zjx.entity.Order;
import com.xxxy.zjx.entity.User;
import com.xxxy.zjx.util.DBUtil;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {

    private BookDAO bookDAO = new BookDAO();
    private OrderDAO orderDAO = new OrderDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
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

        int pageNum = 1;
        try {
            pageNum = Integer.parseInt(request.getParameter("pageNum"));
        } catch (NumberFormatException e) {
            pageNum = 1;
        }
        PageUtil<Order> page = orderDAO.findByUserId(user.getId(), pageNum, 10);
        
        if (isAjax) {
            response.setContentType("application/json;charset=UTF-8");
            StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
            List<Order> list = page.getList();
            for (int i = 0; i < list.size(); i++) {
                Order order = list.get(i);
                sb.append("{\"id\":").append(order.getId()).append(",\"orderNo\":\"").append(order.getOrderNo()).append("\",\"bookName\":\"").append(order.getBookName() != null ? order.getBookName() : "").append("\",\"quantity\":").append(order.getQuantity()).append(",\"totalPrice\":").append(order.getTotalPrice()).append(",\"status\":").append(order.getStatus()).append(",\"payMethod\":\"").append(order.getPayMethod() != null ? order.getPayMethod() : "").append("\",\"createTime\":\"").append(order.getCreateTime()).append("\"}");
                if (i < list.size() - 1) sb.append(",");
            }
            sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
            response.getWriter().write(sb.toString());
        } else {
            request.setAttribute("page", page);
            request.getRequestDispatcher("/order_list.jsp").forward(request, response);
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

        Integer bookId = Integer.parseInt(request.getParameter("bookId"));
        Integer quantity = Integer.parseInt(request.getParameter("quantity"));
        String payMethod = request.getParameter("payMethod");
        if (payMethod == null || payMethod.isEmpty()) {
            payMethod = "wechat";
        }
        System.out.println("OrderServlet: payMethod = " + payMethod);

        Book book = bookDAO.findById(bookId);
        if (book == null || book.getStock() < quantity) {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"库存不足\"}");
            } else {
                request.setAttribute("error", "库存不足");
                request.setAttribute("book", book);
                request.getRequestDispatcher("/book_detail.jsp").forward(request, response);
            }
            return;
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            boolean updateStock = bookDAO.updateStockAndSales(bookId, quantity, conn);
            if (!updateStock) {
                conn.rollback();
                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"下单失败，库存不足\"}");
                } else {
                    request.setAttribute("error", "下单失败，库存不足");
                    request.setAttribute("book", book);
                    request.getRequestDispatcher("/book_detail.jsp").forward(request, response);
                }
                return;
            }

            Order order = new Order();
            order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 20));
            order.setUserId(user.getId());
            order.setBookId(bookId);
            order.setQuantity(quantity);
            order.setTotalPrice(book.getPrice().multiply(new BigDecimal(quantity)));
            order.setStatus(0);
            order.setPayMethod(payMethod);

            boolean addOrder = orderDAO.add(order, conn);
            if (!addOrder) {
                conn.rollback();
                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"下单失败\"}");
                } else {
                    request.setAttribute("error", "下单失败");
                    request.setAttribute("book", book);
                    request.getRequestDispatcher("/book_detail.jsp").forward(request, response);
                }
                return;
            }

            conn.commit();
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"下单成功\"}");
            } else {
                request.setAttribute("success", "下单成功");
                request.setAttribute("book", book);
                request.getRequestDispatcher("/book_detail.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"下单失败\"}");
            } else {
                request.setAttribute("error", "下单失败");
                request.setAttribute("book", book);
                request.getRequestDispatcher("/book_detail.jsp").forward(request, response);
            }
        } finally {
            DBUtil.close(conn);
        }
    }
}