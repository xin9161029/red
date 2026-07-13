package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.BookDAO;
import com.xxxy.zjx.dao.OrderDAO;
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
    private OrderDAO orderDAO = new OrderDAO();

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
                if (page == null) {
                    response.getWriter().write("{\"success\":false,\"message\":\"查询失败，请检查数据库连接\"}");
                    return;
                }
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<Book> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    Book book = list.get(i);
                    sb.append("{\"id\":").append(book.getId()).append(",\"name\":\"").append(book.getName()).append("\",\"author\":\"").append(book.getAuthor() != null ? book.getAuthor() : "").append("\",\"price\":").append(book.getPrice()).append(",\"stock\":").append(book.getStock()).append(",\"sales\":").append(book.getSales() != null ? book.getSales() : 0).append(",\"description\":\"").append(escapeJson(book.getDescription())).append("\",\"image\":\"").append(book.getImage() != null ? book.getImage() : "").append("\",\"status\":").append(book.getStatus()).append("}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
                System.out.println("AdminBookServlet: response JSON = " + sb.toString());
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

        if ("delete".equals(action)) {
            try {
                Integer id = Integer.parseInt(request.getParameter("id"));
                orderDAO.deleteByBookId(id);
                boolean success = bookDAO.delete(id);

                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    if (success) {
                        response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
                    } else {
                        response.getWriter().write("{\"success\":false,\"message\":\"删除失败\"}");
                    }
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/book");
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"删除失败: " + e.getMessage() + "\"}");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/book");
                }
            }
            return;
        }

        String name = request.getParameter("name");
        String author = request.getParameter("author");
        String description = request.getParameter("description");
        String image = request.getParameter("image");

        BigDecimal price;
        Integer stock;
        Integer status;
        try {
            price = new BigDecimal(request.getParameter("price"));
            stock = Integer.parseInt(request.getParameter("stock"));
            status = Integer.parseInt(request.getParameter("status"));
        } catch (NumberFormatException e) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"message\":\"参数格式错误: " + e.getMessage() + "\"}");
            return;
        }

        if ("add".equals(action)) {
            try {
                Book book = new Book();
                book.setName(name);
                book.setAuthor(author);
                book.setPrice(price);
                book.setStock(stock);
                book.setDescription(description);
                book.setImage(image);
                book.setStatus(status);
                boolean success = bookDAO.add(book);

                response.setContentType("application/json;charset=UTF-8");
                if (success) {
                    response.getWriter().write("{\"success\":true,\"message\":\"添加成功\"}");
                } else {
                    response.getWriter().write("{\"success\":false,\"message\":\"添加失败，请检查数据库\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"添加失败: " + e.getMessage() + "\"}");
            }
        } else if ("update".equals(action)) {
            try {
                Integer id = Integer.parseInt(request.getParameter("id"));
                Book book = bookDAO.findById(id);
                if (book == null) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"书籍不存在\"}");
                    return;
                }
                book.setName(name);
                book.setAuthor(author);
                book.setPrice(price);
                book.setStock(stock);
                book.setDescription(description);
                book.setImage(image);
                book.setStatus(status);
                boolean success = bookDAO.update(book);

                response.setContentType("application/json;charset=UTF-8");
                if (success) {
                    response.getWriter().write("{\"success\":true,\"message\":\"更新成功\"}");
                } else {
                    response.getWriter().write("{\"success\":false,\"message\":\"更新失败\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"更新失败: " + e.getMessage() + "\"}");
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