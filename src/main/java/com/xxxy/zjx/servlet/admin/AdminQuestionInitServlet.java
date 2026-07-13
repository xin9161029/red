package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.QuestionDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/question/init")
public class AdminQuestionInitServlet extends HttpServlet {
    private QuestionDAO questionDAO = new QuestionDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            questionDAO.initQuestions();
            response.getWriter().write("{\"success\":true,\"message\":\"题目初始化完成\"}");
        } catch (Exception e) {
            response.getWriter().write("{\"success\":false,\"message\":\"初始化失败: " + e.getMessage() + "\"}");
        }
    }
}
