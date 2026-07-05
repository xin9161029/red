package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.BookDAO;
import com.xxxy.zjx.entity.Book;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/book")
public class BookServlet extends HttpServlet {

    private BookDAO bookDAO = new BookDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("detail".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Book book = bookDAO.findById(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + book.getId() + ",\"name\":\"" + book.getName() + "\",\"author\":\"" + (book.getAuthor() != null ? book.getAuthor() : "") + "\",\"price\":" + book.getPrice() + ",\"stock\":" + book.getStock() + ",\"description\":\"" + escapeJson(book.getDescription()) + "\",\"image\":\"" + (book.getImage() != null ? book.getImage() : "") + "\"}}");
            } else {
                request.setAttribute("book", book);
                request.getRequestDispatcher("/book_detail.jsp").forward(request, response);
            }
        } else {
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<Book> page = bookDAO.findByPage(pageNum, 6);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<Book> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    Book book = list.get(i);
                    sb.append("{\"id\":").append(book.getId()).append(",\"name\":\"").append(book.getName()).append("\",\"author\":\"").append(book.getAuthor() != null ? book.getAuthor() : "").append("\",\"price\":").append(book.getPrice()).append(",\"stock\":").append(book.getStock()).append(",\"image\":\"").append(book.getImage() != null ? book.getImage() : "").append("\"}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("page", page);
                request.getRequestDispatcher("/book_list.jsp").forward(request, response);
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