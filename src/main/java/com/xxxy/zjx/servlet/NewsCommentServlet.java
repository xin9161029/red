package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.NewsCommentDAO;
import com.xxxy.zjx.entity.NewsComment;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/news/comment")
public class NewsCommentServlet extends HttpServlet {

    private NewsCommentDAO commentDAO = new NewsCommentDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        response.setContentType("application/json;charset=UTF-8");
        
        if ("list".equals(action)) {
            Integer newsId = Integer.parseInt(request.getParameter("newsId"));
            List<NewsComment> comments = commentDAO.findByNewsId(newsId);
            
            StringBuilder sb = new StringBuilder("{\"success\":true,\"data\":[");
            for (int i = 0; i < comments.size(); i++) {
                NewsComment c = comments.get(i);
                sb.append("{\"id\":").append(c.getId())
                  .append(",\"newsId\":").append(c.getNewsId())
                  .append(",\"userId\":").append(c.getUserId())
                  .append(",\"username\":\"").append(c.getUsername() != null ? c.getUsername() : "").append("\"")
                  .append(",\"content\":\"").append(escapeJson(c.getContent())).append("\"")
                  .append(",\"likeCount\":").append(c.getLikeCount() != null ? c.getLikeCount() : 0)
                  .append(",\"createTime\":\"").append(c.getCreateTime()).append("\"}");
                if (i < comments.size() - 1) sb.append(",");
            }
            sb.append("]}");
            response.getWriter().write(sb.toString());
        } else if ("like".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            boolean result = commentDAO.updateLikeCount(id);
            if (result) {
                response.getWriter().write("{\"success\":true,\"message\":\"点赞成功\"}");
            } else {
                response.getWriter().write("{\"success\":false,\"message\":\"点赞失败\"}");
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        String action = request.getParameter("action");
        
        if ("add".equals(action)) {
            Integer newsId = Integer.parseInt(request.getParameter("newsId"));
            Integer userId = Integer.parseInt(request.getParameter("userId"));
            String username = request.getParameter("username");
            String content = request.getParameter("content");
            
            NewsComment comment = new NewsComment();
            comment.setNewsId(newsId);
            comment.setUserId(userId);
            comment.setUsername(username);
            comment.setContent(content);
            
            boolean result = commentDAO.add(comment);
            if (result) {
                response.getWriter().write("{\"success\":true,\"message\":\"评论成功\"}");
            } else {
                response.getWriter().write("{\"success\":false,\"message\":\"评论失败\"}");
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