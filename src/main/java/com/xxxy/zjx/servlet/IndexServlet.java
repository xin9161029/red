package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.NewsDAO;
import com.xxxy.zjx.dao.StoryDAO;
import com.xxxy.zjx.entity.News;
import com.xxxy.zjx.entity.Story;
import com.xxxy.zjx.util.PageUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/index")
public class IndexServlet extends HttpServlet {

    private NewsDAO newsDAO = new NewsDAO();
    private StoryDAO storyDAO = new StoryDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        PageUtil<News> newsPage = newsDAO.findByPage(1, 5);
        PageUtil<Story> storyPage = storyDAO.findByPage(1, 5);
        
        request.setAttribute("newsList", newsPage.getList());
        request.setAttribute("storyList", storyPage.getList());
        
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}