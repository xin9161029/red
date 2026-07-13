package com.xxxy.zjx.servlet;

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
import java.util.List;
import java.util.UUID;

@WebServlet("/upload")
public class FileUploadServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "images";

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");

        if (!ServletFileUpload.isMultipartContent(request)) {
            response.getWriter().write("{\"success\":false,\"message\":\"请求不是multipart类型\"}");
            return;
        }

        DiskFileItemFactory factory = new DiskFileItemFactory();
        ServletFileUpload upload = new ServletFileUpload(factory);
        upload.setFileSizeMax(5 * 1024 * 1024);

        String fileName = "";
        try {
            List<FileItem> items = upload.parseRequest(request);
            for (FileItem item : items) {
                if (!item.isFormField()) {
                    String originalFileName = item.getName();
                    if (originalFileName == null || originalFileName.isEmpty()) {
                        continue;
                    }

                    String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
                    String newFileName = UUID.randomUUID().toString() + extension;

                    String deployPath = getServletContext().getRealPath("/") + UPLOAD_DIR;
                    String sourcePath = System.getProperty("user.dir") + "/src/main/webapp/" + UPLOAD_DIR;
                    
                    System.out.println("FileUploadServlet: deployPath = " + deployPath);
                    System.out.println("FileUploadServlet: sourcePath = " + sourcePath);

                    File deployDir = new File(deployPath);
                    if (!deployDir.exists()) {
                        deployDir.mkdirs();
                        System.out.println("FileUploadServlet: created deploy directory");
                    }

                    File sourceDir = new File(sourcePath);
                    if (!sourceDir.exists()) {
                        sourceDir.mkdirs();
                        System.out.println("FileUploadServlet: created source directory");
                    }

                    File deployFile = new File(deployPath + File.separator + newFileName);
                    item.write(deployFile);
                    System.out.println("FileUploadServlet: file saved to deploy path, size = " + deployFile.length());

                    File sourceFile = new File(sourcePath + File.separator + newFileName);
                    Files.copy(deployFile.toPath(), sourceFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("FileUploadServlet: file copied to source path");

                    fileName = newFileName;
                }
            }
        } catch (FileUploadException e) {
            System.err.println("FileUploadServlet upload error: " + e.getMessage());
            e.printStackTrace();
            response.getWriter().write("{\"success\":false,\"message\":\"文件上传失败: " + e.getMessage() + "\"}");
            return;
        } catch (Exception e) {
            System.err.println("FileUploadServlet save error: " + e.getMessage());
            e.printStackTrace();
            response.getWriter().write("{\"success\":false,\"message\":\"文件保存失败: " + e.getMessage() + "\"}");
            return;
        }

        if (fileName.isEmpty()) {
            response.getWriter().write("{\"success\":false,\"message\":\"未选择文件\"}");
        } else {
            response.getWriter().write("{\"success\":true,\"message\":\"上传成功\",\"fileName\":\"" + fileName + "\"}");
        }
    }
}