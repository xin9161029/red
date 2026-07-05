package com.xxxy.zjx.filter;

import com.xxxy.zjx.entity.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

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
        
        if (uri.endsWith(".css") || uri.endsWith(".js") || uri.endsWith(".png") || uri.endsWith(".jpg") || uri.endsWith(".ico") || uri.endsWith(".html")) {
            chain.doFilter(request, response);
            return;
        }
        
        String accept = httpRequest.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String[] allowedPaths = {"/login", "/register", "/admin/login", "/login.jsp", "/register.jsp", "/admin/login.jsp", "/debug"};
        boolean allowed = false;
        for (String path : allowedPaths) {
            if (uri.equals(contextPath + path) || uri.contains(path)) {
                allowed = true;
                break;
            }
        }
        
        if (allowed) {
            chain.doFilter(request, response);
            return;
        }
        
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            if (isAjax) {
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.setStatus(401);
                httpResponse.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
            } else {
                httpResponse.sendRedirect(contextPath + "/login");
            }
            return;
        }
        
        if (uri.contains("/admin") && user.getRole() != 1) {
            if (isAjax) {
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.setStatus(403);
                httpResponse.getWriter().write("{\"success\":false,\"message\":\"权限不足\"}");
            } else {
                httpResponse.sendRedirect(contextPath + "/index");
            }
            return;
        }
        
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}