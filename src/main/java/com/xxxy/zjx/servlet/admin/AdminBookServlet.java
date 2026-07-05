package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.BookDAO;
import com.xxxy.zjx.entity.Book;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/admin/book")
public class AdminBookServlet extends HttpServlet {

    private BookDAO bookDAO = new BookDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            request.getRequestDispatcher("/admin/book_add.jsp").forward(request, response);
        } else if ("edit".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Book book = bookDAO.findById(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + book.getId() + ",\"name\":\"" + book.getName() + "\",\"author\":\"" + (book.getAuthor() != null ? book.getAuthor() : "") + "\",\"price\":" + book.getPrice() + ",\"stock\":" + book.getStock() + ",\"description\":\"" + escapeJson(book.getDescription()) + "\",\"image\":\"" + (book.getImage() != null ? book.getImage() : "") + "\",\"status\":" + book.getStatus() + "}}");
            } else {
                request.setAttribute("book", book);
                request.getRequestDispatcher("/admin/book_edit.jsp").forward(request, response);
            }
        } else if ("delete".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            bookDAO.delete(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/book");
            }
        } else {
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<Book> page = bookDAO.findAllByPage(pageNum, 10);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<Book> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    Book book = list.get(i);
                    sb.append("{\"id\":").append(book.getId()).append(",\"name\":\"").append(book.getName()).append("\",\"author\":\"").append(book.getAuthor() != null ? book.getAuthor() : "").append("\",\"price\":").append(book.getPrice()).append(",\"stock\":").append(book.getStock()).append(",\"image\":\"").append(book.getImage() != null ? book.getImage() : "").append("\",\"status\":").append(book.getStatus()).append("\"}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("page", page);
                request.getRequestDispatcher("/admin/book_list.jsp").forward(request, response);
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        
        String name = request.getParameter("name");
        String author = request.getParameter("author");
        BigDecimal price = new BigDecimal(request.getParameter("price"));
        Integer stock = Integer.parseInt(request.getParameter("stock"));
        String description = request.getParameter("description");
        String image = request.getParameter("image");
        Integer status = Integer.parseInt(request.getParameter("status"));
        
        if ("add".equals(action)) {
            Book book = new Book();
            book.setName(name);
            book.setAuthor(author);
            book.setPrice(price);
            book.setStock(stock);
            book.setDescription(description);
            book.setImage(image);
            book.setStatus(status);
            bookDAO.add(book);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"添加成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/book");
            }
        } else if ("update".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Book book = bookDAO.findById(id);
            book.setName(name);
            book.setAuthor(author);
            book.setPrice(price);
            book.setStock(stock);
            book.setDescription(description);
            book.setImage(image);
            book.setStatus(status);
            bookDAO.update(book);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"更新成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/book");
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