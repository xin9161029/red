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
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + story.getId() + ",\"title\":\"" + story.getTitle() + "\",\"content\":\"" + escapeJson(story.getContent()) + "\",\"heroName\":\"" + (story.getHeroName() != null ? story.getHeroName() : "") + "\",\"image\":\"" + (story.getImage() != null ? story.getImage() : "") + "\",\"category\":\"" + (story.getCategory() != null ? story.getCategory() : "") + "\",\"status\":" + (story.getStatus() != null ? story.getStatus() : 0) + ",\"isTop\":" + (story.getIsTop() != null ? story.getIsTop() : 0) + "}}");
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
        } else if ("audit".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Integer status = Integer.parseInt(request.getParameter("status"));
            storyDAO.updateStatus(id, status);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"审核成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/story");
            }
        } else if ("top".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Integer isTop = Integer.parseInt(request.getParameter("isTop"));
            storyDAO.updateTop(id, isTop);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"置顶设置成功\"}");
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
            PageUtil<Story> page = storyDAO.findAllByPage(pageNum, 10);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<Story> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    Story story = list.get(i);
                    sb.append("{\"id\":").append(story.getId()).append(",\"title\":\"").append(story.getTitle()).append("\",\"content\":\"").append(escapeJson(story.getContent())).append("\",\"heroName\":\"").append(story.getHeroName() != null ? story.getHeroName() : "").append("\",\"image\":\"").append(story.getImage() != null ? story.getImage() : "").append("\",\"category\":\"").append(story.getCategory() != null ? story.getCategory() : "").append("\",\"viewCount\":").append(story.getViewCount() != null ? story.getViewCount() : 0).append(",\"status\":" + (story.getStatus() != null ? story.getStatus() : 0) + ",\"isTop\":" + (story.getIsTop() != null ? story.getIsTop() : 0) + ",\"createTime\":\"").append(story.getCreateTime()).append("\"}");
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
        response.setContentType("application/json;charset=UTF-8");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        try {
            String action = request.getParameter("action");
            
            String title = request.getParameter("title");
            String content = request.getParameter("content");
            String heroName = request.getParameter("heroName");
            String image = request.getParameter("image");
            String category = request.getParameter("category");
            String statusStr = request.getParameter("status");
            String isTopStr = request.getParameter("isTop");
            
            System.out.println("AdminStoryServlet.doPost: action=" + action);
            System.out.println("  title=" + (title != null ? title.substring(0, Math.min(30, title.length())) + "..." : "null"));
            System.out.println("  heroName=" + heroName);
            System.out.println("  image=" + image);
            System.out.println("  category=" + category);
            System.out.println("  content=" + (content != null ? "length=" + content.length() : "null"));
            System.out.println("  status=" + statusStr);
            System.out.println("  isTop=" + isTopStr);
            
            if ("add".equals(action)) {
                System.out.println("Executing add action...");
                Story story = new Story();
                story.setTitle(title);
                story.setContent(content);
                story.setHeroName(heroName);
                story.setImage(image);
                story.setCategory(category);
                boolean result = storyDAO.add(story);
                System.out.println("Add result: " + result);
                if (result) {
                    response.getWriter().write("{\"success\":true,\"message\":\"添加成功\"}");
                } else {
                    response.getWriter().write("{\"success\":false,\"message\":\"添加失败\"}");
                }
            } else if ("update".equals(action)) {
                Integer id = Integer.parseInt(request.getParameter("id"));
                Story story = storyDAO.findById(id);
                story.setTitle(title);
                story.setContent(content);
                story.setHeroName(heroName);
                story.setImage(image);
                story.setCategory(category);
                story.setStatus(statusStr != null ? Integer.parseInt(statusStr) : 0);
                story.setIsTop(isTopStr != null ? Integer.parseInt(isTopStr) : 0);
                boolean result = storyDAO.update(story);
                if (result) {
                    response.getWriter().write("{\"success\":true,\"message\":\"更新成功\"}");
                } else {
                    response.getWriter().write("{\"success\":false,\"message\":\"更新失败\"}");
                }
            } else if ("delete".equals(action)) {
                Integer id = Integer.parseInt(request.getParameter("id"));
                storyDAO.delete(id);
                response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
            } else if ("audit".equals(action)) {
                String idParam = request.getParameter("id");
                String statusParam = request.getParameter("status");
                System.out.println("AdminStoryServlet audit: id=" + idParam + ", status=" + statusParam);
                
                Integer id = Integer.parseInt(idParam);
                Integer status = Integer.parseInt(statusParam);
                storyDAO.updateStatus(id, status);
                response.getWriter().write("{\"success\":true,\"message\":\"审核成功\"}");
            } else if ("top".equals(action)) {
                String idParam = request.getParameter("id");
                String isTopParam = request.getParameter("isTop");
                System.out.println("AdminStoryServlet top: id=" + idParam + ", isTop=" + isTopParam);
                
                Integer id = Integer.parseInt(idParam);
                Integer isTop = Integer.parseInt(isTopParam);
                storyDAO.updateTop(id, isTop);
                response.getWriter().write("{\"success\":true,\"message\":\"置顶设置成功\"}");
            } else {
                response.getWriter().write("{\"success\":false,\"message\":\"未知操作\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("{\"success\":false,\"message\":\"服务器错误: " + e.getMessage().replace("\"", "'").replace("\n", " ") + "\"}");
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