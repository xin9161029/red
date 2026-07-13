package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.NewsDAO;
import com.xxxy.zjx.entity.News;
import com.xxxy.zjx.util.PageUtil;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + news.getId() + ",\"title\":\"" + news.getTitle() + "\",\"content\":\"" + escapeJson(news.getContent()) + "\",\"image\":\"" + (news.getImage() != null ? news.getImage() : "") + "\",\"images\":\"" + (news.getImages() != null ? news.getImages() : "") + "\",\"author\":\"" + (news.getAuthor() != null ? news.getAuthor() : "") + "\",\"status\":" + news.getStatus() + "\"}}");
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
            PageUtil<News> page = newsDAO.findAllByPage(pageNum, 10);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"page\":{\"list\":[");
                List<News> list = page.getList();
                for (int i = 0; i < list.size(); i++) {
                    News news = list.get(i);
                    sb.append("{\"id\":").append(news.getId()).append(",\"title\":\"").append(news.getTitle()).append("\",\"content\":\"").append(escapeJson(news.getContent())).append("\",\"author\":\"").append(news.getAuthor() != null ? news.getAuthor() : "").append("\",\"status\":").append(news.getStatus()).append(",\"image\":\"").append(news.getImage() != null ? news.getImage() : "").append("\",\"images\":\"").append(news.getImages() != null ? news.getImages() : "").append("\",\"createTime\":\"").append(news.getCreateTime()).append("\"}");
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
        response.setContentType("application/json;charset=UTF-8");
        
        String action = "";
        String title = "";
        String content = "";
        String author = "";
        String image = "";
        String images = "";
        Integer status = 1;
        Integer id = null;

        if (ServletFileUpload.isMultipartContent(request)) {
            Map<String, String> params = new HashMap<>();
            List<String> uploadedImages = new ArrayList<>();
            
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);
            upload.setFileSizeMax(5 * 1024 * 1024);

            try {
                List<FileItem> items = upload.parseRequest(request);
                for (FileItem item : items) {
                    if (item.isFormField()) {
                        params.put(item.getFieldName(), item.getString("UTF-8"));
                    } else {
                        String originalFileName = item.getName();
                        if (originalFileName != null && !originalFileName.isEmpty()) {
                            String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
                            String newFileName = UUID.randomUUID().toString() + extension;

                            String deployPath = getServletContext().getRealPath("/") + "images";
                            String sourcePath = System.getProperty("user.dir") + "/src/main/webapp/images";
                            
                            System.out.println("AdminNewsServlet: deployPath = " + deployPath);
                            System.out.println("AdminNewsServlet: sourcePath = " + sourcePath);

                            File deployDir = new File(deployPath);
                            if (!deployDir.exists()) {
                                deployDir.mkdirs();
                            }

                            File sourceDir = new File(sourcePath);
                            if (!sourceDir.exists()) {
                                sourceDir.mkdirs();
                            }

                            File deployFile = new File(deployPath + File.separator + newFileName);
                            item.write(deployFile);
                            System.out.println("AdminNewsServlet: file saved to deploy path, size = " + deployFile.length());

                            File sourceFile = new File(sourcePath + File.separator + newFileName);
                            Files.copy(deployFile.toPath(), sourceFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            System.out.println("AdminNewsServlet: file copied to source path");

                            uploadedImages.add(newFileName);
                        }
                    }
                }

                action = params.get("action");
                title = params.get("title");
                content = params.get("content");
                author = params.get("author");
                status = params.get("status") != null ? Integer.parseInt(params.get("status")) : 1;
                
                if (!uploadedImages.isEmpty()) {
                    image = uploadedImages.get(0);
                    if (uploadedImages.size() > 1) {
                        images = String.join(",", uploadedImages);
                    } else {
                        images = image;
                    }
                }
                
                if (params.containsKey("id")) {
                    id = Integer.parseInt(params.get("id"));
                }
                if (params.containsKey("image")) {
                    String existingImage = params.get("image");
                    if (image.isEmpty() && existingImage != null && !existingImage.isEmpty()) {
                        image = existingImage;
                    }
                }
                if (params.containsKey("images")) {
                    String existingImages = params.get("images");
                    if (images.isEmpty() && existingImages != null && !existingImages.isEmpty()) {
                        images = existingImages;
                    } else if (!images.isEmpty() && existingImages != null && !existingImages.isEmpty()) {
                        List<String> allImages = new ArrayList<>();
                        for (String img : existingImages.split(",")) {
                            allImages.add(img.trim());
                        }
                        for (String img : uploadedImages) {
                            if (!allImages.contains(img)) {
                                allImages.add(img);
                            }
                        }
                        images = String.join(",", allImages);
                    }
                }

            } catch (FileUploadException e) {
                System.err.println("AdminNewsServlet upload error: " + e.getMessage());
                e.printStackTrace();
                response.getWriter().write("{\"success\":false,\"message\":\"文件上传失败: " + e.getMessage() + "\"}");
                return;
            } catch (Exception e) {
                System.err.println("AdminNewsServlet save error: " + e.getMessage());
                e.printStackTrace();
                response.getWriter().write("{\"success\":false,\"message\":\"处理失败: " + e.getMessage() + "\"}");
                return;
            }
        } else {
            request.setCharacterEncoding("UTF-8");
            action = request.getParameter("action");
            title = request.getParameter("title");
            content = request.getParameter("content");
            author = request.getParameter("author");
            image = request.getParameter("image");
            images = request.getParameter("images");
            status = request.getParameter("status") != null ? Integer.parseInt(request.getParameter("status")) : 1;
            if (request.getParameter("id") != null) {
                id = Integer.parseInt(request.getParameter("id"));
            }
        }

        if ("add".equals(action)) {
            News news = new News();
            news.setTitle(title);
            news.setContent(content);
            news.setAuthor(author);
            news.setImage(image);
            news.setImages(images);
            news.setStatus(status);
            newsDAO.add(news);
            response.getWriter().write("{\"success\":true,\"message\":\"添加成功\"}");
        } else if ("update".equals(action)) {
            if (id == null) {
                response.getWriter().write("{\"success\":false,\"message\":\"缺少ID\"}");
                return;
            }
            News news = newsDAO.findById(id);
            news.setTitle(title);
            news.setContent(content);
            news.setAuthor(author);
            news.setImage(image);
            news.setImages(images);
            news.setStatus(status);
            newsDAO.update(news);
            response.getWriter().write("{\"success\":true,\"message\":\"更新成功\"}");
        } else if ("delete".equals(action)) {
            if (id == null) {
                id = Integer.parseInt(request.getParameter("id"));
            }
            newsDAO.delete(id);
            response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
        } else {
            response.getWriter().write("{\"success\":false,\"message\":\"未知操作\"}");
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