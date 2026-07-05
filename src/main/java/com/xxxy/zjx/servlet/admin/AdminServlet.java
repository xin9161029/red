package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private NewsDAO newsDAO = new NewsDAO();
    private StoryDAO storyDAO = new StoryDAO();
    private OrderDAO orderDAO = new OrderDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");


        if ("stats".equals(action)) {
            int userCount = userDAO.count();
            int newsCount = newsDAO.count();
            int storyCount = storyDAO.count();
            int orderCount = orderDAO.count();

            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"userCount\":" + userCount + ",\"newsCount\":" + newsCount + ",\"storyCount\":" + storyCount + ",\"orderCount\":" + orderCount + "}}");
            } else {
                request.setAttribute("userCount", userCount);
                request.setAttribute("newsCount", newsCount);
                request.setAttribute("storyCount", storyCount);
                request.setAttribute("orderCount", orderCount);
                request.getRequestDispatcher("/admin/index.jsp").forward(request, response);
            }
        } else {
            request.getRequestDispatcher("/admin/index.jsp").forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}
