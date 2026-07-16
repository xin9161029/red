package com.xxxy.zjx.filter;

import com.xxxy.zjx.entity.User;
import com.xxxy.zjx.servlet.admin.AdminLoginServlet;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

@WebFilter("/*")
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession();
        
        String uri = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        
        System.out.println("LoginFilter: uri = " + uri);
        
        if (uri.endsWith(".css") || uri.endsWith(".js") || uri.endsWith(".png") || uri.endsWith(".jpg") || uri.endsWith(".ico") || uri.endsWith(".html") || uri.endsWith(".gif") || uri.contains("/admin-vue/")) {
            chain.doFilter(request, response);
            return;
        }
        
        String[] allowedPaths = {"/login", "/register", "/admin/login", "/login.jsp", "/register.jsp", "/admin/login.jsp", "/debug", "/upload", "/admin/ocr"};
        boolean allowed = false;
        for (String path : allowedPaths) {
            if (uri.equals(contextPath + path) || uri.contains(path)) {
                allowed = true;
                break;
            }
        }
        
        if (allowed) {
            System.out.println("LoginFilter: allowed path, passing through");
            chain.doFilter(request, response);
            return;
        }
        
        String[] publicApiPaths = {"/news", "/story", "/book", "/quiz", "/question/debug", "/user"};
        boolean publicApi = false;
        for (String path : publicApiPaths) {
            if (uri.equals(contextPath + path) || uri.contains(path)) {
                publicApi = true;
                break;
            }
        }
        
        if (publicApi) {
            System.out.println("LoginFilter: public API, passing through");
            chain.doFilter(request, response);
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        // 如果session中没有用户，尝试通过token认证
        if (user == null) {
            String token = httpRequest.getHeader("Authorization");
            if (token == null || token.isEmpty()) {
                token = httpRequest.getParameter("token");
            }
            if (token != null && !token.isEmpty()) {
                Map<String, User> tokenStore = AdminLoginServlet.TOKEN_STORE;
                user = tokenStore.get(token);
                System.out.println("LoginFilter: token auth - token=" + token + ", user=" + (user != null ? user.getUsername() : "null"));
            }
        }
        
        if (user == null) {
            String accept = httpRequest.getHeader("Accept");
            boolean isAjax = accept != null && accept.contains("application/json");
            System.out.println("LoginFilter: user not logged in, uri=" + uri + ", isAjax=" + isAjax);
            
            if (isAjax) {
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.setStatus(401);
                httpResponse.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
            } else {
                httpResponse.sendRedirect(contextPath + "/login");
            }
            return;
        }
        
        if (uri.contains("/admin")) {
            System.out.println("LoginFilter: checking admin access, user=" + (user != null ? user.getUsername() + ", role=" + user.getRole() : "null"));
            if (user.getRole() != 1) {
                String accept = httpRequest.getHeader("Accept");
                boolean isAjax = accept != null && accept.contains("application/json");
                
                if (isAjax) {
                    httpResponse.setContentType("application/json;charset=UTF-8");
                    httpResponse.setStatus(403);
                    httpResponse.getWriter().write("{\"success\":false,\"message\":\"权限不足\"}");
                } else {
                    httpResponse.sendRedirect(contextPath + "/index");
                }
                return;
            }
        }
        
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}