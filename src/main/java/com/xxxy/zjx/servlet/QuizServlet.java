package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.AnswerRecordDAO;
import com.xxxy.zjx.dao.QuestionDAO;
import com.xxxy.zjx.entity.AnswerRecord;
import com.xxxy.zjx.entity.Question;
import com.xxxy.zjx.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/quiz")
public class QuizServlet extends HttpServlet {

    private QuestionDAO questionDAO = new QuestionDAO();
    private AnswerRecordDAO answerRecordDAO = new AnswerRecordDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }

        String action = request.getParameter("action");
        if ("history".equals(action)) {
            List<AnswerRecord> records = answerRecordDAO.findByUserId(user.getId());
            Integer totalScore = answerRecordDAO.getTotalScore(user.getId());
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"records\":[");
                for (int i = 0; i < records.size(); i++) {
                    AnswerRecord record = records.get(i);
                    sb.append("{\"id\":").append(record.getId()).append(",\"questionId\":").append(record.getQuestionId()).append(",\"userAnswer\":\"").append(record.getUserAnswer() != null ? record.getUserAnswer() : "").append("\",\"isCorrect\":").append(record.getIsCorrect()).append(",\"score\":").append(record.getScore()).append(",\"createTime\":\"").append(record.getCreateTime()).append("\"}");
                    if (i < records.size() - 1) sb.append(",");
                }
                sb.append("],\"totalScore\":").append(totalScore != null ? totalScore : 0).append("}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("records", records);
                request.setAttribute("totalScore", totalScore);
                request.getRequestDispatcher("/quiz_history.jsp").forward(request, response);
            }
        } else {
            List<Question> questions = questionDAO.findAll();
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"questions\":[");
                for (int i = 0; i < questions.size(); i++) {
                    Question q = questions.get(i);
                    sb.append("{\"id\":").append(q.getId()).append(",\"content\":\"").append(escapeJson(q.getContent())).append("\",\"optionA\":\"").append(q.getOptionA()).append("\",\"optionB\":\"").append(q.getOptionB()).append("\",\"optionC\":\"").append(q.getOptionC()).append("\",\"optionD\":\"").append(q.getOptionD()).append("\",\"answer\":\"").append(q.getAnswer()).append("\",\"score\":").append(q.getScore()).append("}");
                    if (i < questions.size() - 1) sb.append(",");
                }
                sb.append("]}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("questions", questions);
                request.getRequestDispatcher("/quiz.jsp").forward(request, response);
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"请先登录\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }

        List<Question> questions = questionDAO.findAll();
        int totalScore = 0;
        int correctCount = 0;

        for (Question question : questions) {
            String userAnswer = request.getParameter("question_" + question.getId());
            
            AnswerRecord record = new AnswerRecord();
            record.setUserId(user.getId());
            record.setQuestionId(question.getId());
            record.setUserAnswer(userAnswer);
            
            if (question.getAnswer().equals(userAnswer)) {
                record.setIsCorrect(1);
                record.setScore(question.getScore());
                totalScore += question.getScore();
                correctCount++;
            } else {
                record.setIsCorrect(0);
                record.setScore(0);
            }
            
            answerRecordDAO.add(record);
        }

        if (isAjax) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":true,\"totalScore\":" + totalScore + ",\"correctCount\":" + correctCount + ",\"totalCount\":" + questions.size() + "}");
        } else {
            request.setAttribute("questions", questions);
            request.setAttribute("totalScore", totalScore);
            request.setAttribute("correctCount", correctCount);
            request.setAttribute("totalCount", questions.size());
            request.getRequestDispatcher("/quiz_result.jsp").forward(request, response);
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