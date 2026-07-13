package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.StoryDAO;
import com.xxxy.zjx.entity.Story;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/story")
public class StoryServlet extends HttpServlet {

    private StoryDAO storyDAO = new StoryDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("detail".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            storyDAO.incrementViewCount(id);
            Story story = storyDAO.findById(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + story.getId() + ",\"title\":\"" + story.getTitle() + "\",\"heroName\":\"" + (story.getHeroName() != null ? story.getHeroName() : "") + "\",\"content\":\"" + escapeJson(story.getContent()) + "\",\"image\":\"" + (story.getImage() != null ? story.getImage() : "") + "\",\"category\":\"" + (story.getCategory() != null ? story.getCategory() : "") + "\",\"viewCount\":" + (story.getViewCount() != null ? story.getViewCount() : 0) + ",\"status\":" + (story.getStatus() != null ? story.getStatus() : 0) + ",\"isTop\":" + (story.getIsTop() != null ? story.getIsTop() : 0) + ",\"createTime\":\"" + story.getCreateTime() + "\"}}");
            } else {
                request.setAttribute("story", story);
                request.getRequestDispatcher("/story_detail.jsp").forward(request, response);
            }
        } else {
            String category = request.getParameter("category");
            String keyword = request.getParameter("keyword");
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<Story> page;
            if (keyword != null && !keyword.isEmpty()) {
                page = storyDAO.search(keyword, pageNum, 6);
            } else if (category != null && !category.isEmpty()) {
                page = storyDAO.findByCategory(category, pageNum, 6);
            } else {
                page = storyDAO.findByPage(pageNum, 6);
            }
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<Story> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    Story story = list.get(i);
                    sb.append("{\"id\":").append(story.getId()).append(",\"title\":\"").append(story.getTitle()).append("\",\"heroName\":\"").append(story.getHeroName() != null ? story.getHeroName() : "").append("\",\"content\":\"").append(escapeJson(story.getContent())).append("\",\"image\":\"").append(story.getImage() != null ? story.getImage() : "").append("\",\"category\":\"").append(story.getCategory() != null ? story.getCategory() : "").append("\",\"viewCount\":").append(story.getViewCount() != null ? story.getViewCount() : 0).append(",\"status\":" + (story.getStatus() != null ? story.getStatus() : 0) + ",\"isTop\":" + (story.getIsTop() != null ? story.getIsTop() : 0) + ",\"createTime\":\"").append(story.getCreateTime()).append("\"}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("page", page);
                request.getRequestDispatcher("/story_list.jsp").forward(request, response);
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