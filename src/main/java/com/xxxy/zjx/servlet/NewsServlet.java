package com.xxxy.zjx.servlet;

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

@WebServlet("/news")
public class NewsServlet extends HttpServlet {

    private NewsDAO newsDAO = new NewsDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("detail".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            News news = newsDAO.findById(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + news.getId() + ",\"title\":\"" + news.getTitle() + "\",\"content\":\"" + escapeJson(news.getContent()) + "\",\"image\":\"" + (news.getImage() != null ? news.getImage() : "") + "\",\"createTime\":\"" + news.getCreateTime() + "\"}}");
            } else {
                request.setAttribute("news", news);
                request.getRequestDispatcher("/news_detail.jsp").forward(request, response);
            }
        } else {
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<News> page = newsDAO.findByPage(pageNum, 5);
            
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
                request.getRequestDispatcher("/news_list.jsp").forward(request, response);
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