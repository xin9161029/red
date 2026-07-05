package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.NewsDAO;
import com.xxxy.zjx.entity.News;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/news")
public class AdminNewsServlet extends HttpServlet {

    private NewsDAO newsDAO = new NewsDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            request.getRequestDispatcher("/admin/news_add.jsp").forward(request, response);
        } else if ("edit".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            News news = newsDAO.findById(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + news.getId() + ",\"title\":\"" + news.getTitle() + "\",\"content\":\"" + escapeJson(news.getContent()) + "\",\"image\":\"" + (news.getImage() != null ? news.getImage() : "") + "\"}}");
            } else {
                request.setAttribute("news", news);
                request.getRequestDispatcher("/admin/news_edit.jsp").forward(request, response);
            }
        } else if ("delete".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            newsDAO.delete(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/news");
            }
        } else {
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<News> page = newsDAO.findByPage(pageNum, 10);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<News> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    News news = list.get(i);
                    sb.append("{\"id\":").append(news.getId()).append(",\"title\":\"").append(news.getTitle()).append("\",\"content\":\"").append(escapeJson(news.getContent())).append("\",\"image\":\"").append(news.getImage() != null ? news.getImage() : "").append("\",\"createTime\":\"").append(news.getCreateTime()).append("\"}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("page", page);
                request.getRequestDispatcher("/admin/news_list.jsp").forward(request, response);
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        
        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String image = request.getParameter("image");
        
        if ("add".equals(action)) {
            News news = new News();
            news.setTitle(title);
            news.setContent(content);
            news.setImage(image);
            newsDAO.add(news);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"添加成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/news");
            }
        } else if ("update".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            News news = newsDAO.findById(id);
            news.setTitle(title);
            news.setContent(content);
            news.setImage(image);
            newsDAO.update(news);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"更新成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/news");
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