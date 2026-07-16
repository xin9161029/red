package com.xxxy.zjx.servlet.admin;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.Properties;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import java.util.List;

@WebServlet("/admin/ocr")
public class BaiduOcrServlet extends HttpServlet {

    private static final String TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String OCR_URL = "https://aip.baidubce.com/rest/2.0/ocr/v1/accurate_basic";

    private String apiKey;
    private String secretKey;
    private String accessToken;
    private long tokenExpireTime;

    @Override
    public void init() throws ServletException {
        super.init();
        try {
            Properties props = new Properties();
            InputStream is = getClass().getClassLoader().getResourceAsStream("baidu_ocr.properties");
            if (is != null) {
                props.load(is);
                apiKey = props.getProperty("baidu.ocr.apiKey", "");
                secretKey = props.getProperty("baidu.ocr.secretKey", "");
                is.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private synchronized String getAccessToken() throws Exception {
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken;
        }

        String params = "grant_type=client_credentials&client_id=" + apiKey + "&client_secret=" + secretKey;
        URL url = new URL(TOKEN_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.getOutputStream().write(params.getBytes("UTF-8"));

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();

        String result = sb.toString();
        accessToken = parseJson(result, "access_token");
        int expiresIn = 2592000;
        try {
            expiresIn = Integer.parseInt(parseJson(result, "expires_in"));
        } catch (Exception e) {}
        tokenExpireTime = System.currentTimeMillis() + (expiresIn - 3600) * 1000L;

        return accessToken;
    }

    private String parseJson(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int idx = json.indexOf(searchKey);
        if (idx < 0) return "";
        int colonIdx = json.indexOf(":", idx);
        int start = colonIdx + 1;
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '"')) {
            start++;
        }
        int end = start;
        boolean inQuote = json.charAt(start - 1) == '"';
        if (inQuote) {
            while (end < json.length() && json.charAt(end) != '"') {
                if (json.charAt(end) == '\\') end++;
                end++;
            }
        } else {
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') {
                end++;
            }
        }
        return json.substring(start, end);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        try {
            if (apiKey == null || apiKey.isEmpty() || apiKey.equals("your_api_key_here")) {
                response.getWriter().write("{\"success\":false,\"message\":\"百度OCR未配置，请先配置API Key和Secret Key\"}");
                return;
            }

            if (!ServletFileUpload.isMultipartContent(request)) {
                response.getWriter().write("{\"success\":false,\"message\":\"请求格式错误\"}");
                return;
            }

            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);
            List<FileItem> items = upload.parseRequest(request);

            byte[] imageBytes = null;
            for (FileItem item : items) {
                if (!item.isFormField()) {
                    imageBytes = item.get();
                    break;
                }
            }

            if (imageBytes == null || imageBytes.length == 0) {
                response.getWriter().write("{\"success\":false,\"message\":\"未获取到图片\"}");
                return;
            }

            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            String token = getAccessToken();

            URL url = new URL(OCR_URL + "?access_token=" + token);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

            String body = "image=" + URLEncoder.encode(base64Image, "UTF-8");
            conn.getOutputStream().write(body.getBytes("UTF-8"));

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            String ocrResult = sb.toString();
            response.getWriter().write("{\"success\":true,\"result\":" + ocrResult + "}");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("{\"success\":false,\"message\":\"识别失败:" + e.getMessage() + "\"}");
        }
    }
}
