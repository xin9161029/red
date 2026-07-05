package com.xxxy.zjx.servlet.admin;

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

@WebServlet("/admin/story")
public class AdminStoryServlet extends HttpServlet {

    private StoryDAO storyDAO = new StoryDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            request.getRequestDispatcher("/admin/story_add.jsp").forward(request, response);
        } else if ("edit".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Story story = storyDAO.findById(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + story.getId() + ",\"title\":\"" + story.getTitle() + "\",\"content\":\"" + escapeJson(story.getContent()) + "\",\"heroName\":\"" + (story.getHeroName() != null ? story.getHeroName() : "") + "\",\"image\":\"" + (story.getImage() != null ? story.getImage() : "") + "\"}}");
            } else {
                request.setAttribute("story", story);
                request.getRequestDispatcher("/admin/story_edit.jsp").forward(request, response);
            }
        } else if ("delete".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            storyDAO.delete(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/story");
            }
        } else {
            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(request.getParameter("pageNum"));
            } catch (NumberFormatException e) {
                pageNum = 1;
            }
            PageUtil<Story> page = storyDAO.findByPage(pageNum, 10);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<Story> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    Story story = list.get(i);
                    sb.append("{\"id\":").append(story.getId()).append(",\"title\":\"").append(story.getTitle()).append("\",\"content\":\"").append(escapeJson(story.getContent())).append("\",\"heroName\":\"").append(story.getHeroName() != null ? story.getHeroName() : "").append("\",\"image\":\"").append(story.getImage() != null ? story.getImage() : "").append("\",\"createTime\":\"").append(story.getCreateTime()).append("\"}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("],\"totalPage\":").append(page.getTotalPage()).append(",\"currentPage\":").append(page.getCurrentPage()).append("}}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("page", page);
                request.getRequestDispatcher("/admin/story_list.jsp").forward(request, response);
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
        String heroName = request.getParameter("heroName");
        String image = request.getParameter("image");
        
        if ("add".equals(action)) {
            Story story = new Story();
            story.setTitle(title);
            story.setContent(content);
            story.setHeroName(heroName);
            story.setImage(image);
            storyDAO.add(story);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"添加成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/story");
            }
        } else if ("update".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Story story = storyDAO.findById(id);
            story.setTitle(title);
            story.setContent(content);
            story.setHeroName(heroName);
            story.setImage(image);
            storyDAO.update(story);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"更新成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/story");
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