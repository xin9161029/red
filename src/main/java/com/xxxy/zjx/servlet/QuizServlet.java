package com.xxxy.zjx.servlet;

import com.xxxy.zjx.dao.AnswerRecordDAO;
import com.xxxy.zjx.dao.QuestionDAO;
import com.xxxy.zjx.dao.QuizTypeDAO;
import com.xxxy.zjx.dao.UserDAO;
import com.xxxy.zjx.entity.AnswerRecord;
import com.xxxy.zjx.entity.Question;
import com.xxxy.zjx.entity.QuizType;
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
    private UserDAO userDAO = new UserDAO();
    private QuizTypeDAO quizTypeDAO = new QuizTypeDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("types".equals(action)) {
            List<QuizType> quizTypes = quizTypeDAO.findAll();
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"types\":[");
                for (int i = 0; i < quizTypes.size(); i++) {
                    QuizType type = quizTypes.get(i);
                    int count = questionDAO.getQuestionCountByQuizType(type.getId());
                    sb.append("{\"id\":").append(type.getId()).append(",\"name\":\"").append(type.getName()).append("\",\"desc\":\"").append(type.getDescription() != null ? type.getDescription() : "").append("\",\"count\":").append(count).append("}");
                    if (i < quizTypes.size() - 1) sb.append(",");
                }
                sb.append("]}");
                response.getWriter().write(sb.toString());
            }
            return;
        } else if ("history".equals(action)) {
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
            
            List<AnswerRecord> records = answerRecordDAO.findByUserId(user.getId());
            Integer totalScore = answerRecordDAO.getTotalScore(user.getId());
            
            List<QuizType> allQuizTypes = quizTypeDAO.findAll();
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"records\":[");
                for (int i = 0; i < records.size(); i++) {
                    AnswerRecord record = records.get(i);
                    String quizTypeName = quizTypeDAO.findNameById(record.getQuizType());
                    sb.append("{\"id\":").append(record.getId()).append(",\"questionId\":").append(record.getQuestionId()).append(",\"userAnswer\":\"").append(record.getUserAnswer() != null ? record.getUserAnswer() : "").append("\",\"isCorrect\":").append(record.getIsCorrect()).append(",\"score\":").append(record.getScore()).append(",\"createTime\":\"").append(record.getCreateTime()).append("\",\"quizType\":").append(record.getQuizType()).append(",\"quizTypeName\":\"").append(quizTypeName).append("\",\"batchId\":\"").append(record.getBatchId() != null ? record.getBatchId() : "").append("\"}");
                    if (i < records.size() - 1) sb.append(",");
                }
                sb.append("],\"totalScore\":").append(totalScore != null ? totalScore : 0);
                
                for (QuizType type : allQuizTypes) {
                    Integer score = answerRecordDAO.getLatestScoreByQuizType(user.getId(), type.getId());
                    sb.append(",\"score").append(type.getId()).append("\":").append(score != null ? score : 0);
                }
                
                sb.append("}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("records", records);
                request.setAttribute("totalScore", totalScore);
                request.getRequestDispatcher("/quiz_history.jsp").forward(request, response);
            }
        } else {
            String quizTypeStr = request.getParameter("quizType");
            List<Question> questions;
            if (quizTypeStr != null && !quizTypeStr.isEmpty()) {
                try {
                    int quizType = Integer.parseInt(quizTypeStr);
                    questions = questionDAO.findByQuizType(quizType);
                } catch (NumberFormatException e) {
                    questions = questionDAO.findAll();
                }
            } else {
                questions = questionDAO.findAll();
            }
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"questions\":[");
                for (int i = 0; i < questions.size(); i++) {
                    Question q = questions.get(i);
                    sb.append("{\"id\":").append(q.getId()).append(",\"content\":\"").append(escapeJson(q.getContent())).append("\",\"optionA\":\"").append(q.getOptionA()).append("\",\"optionB\":\"").append(q.getOptionB()).append("\",\"optionC\":\"").append(q.getOptionC()).append("\",\"optionD\":\"").append(q.getOptionD()).append("\",\"answer\":\"").append(q.getAnswer()).append("\",\"score\":").append(q.getScore()).append(",\"type\":").append(q.getType()).append(",\"quizType\":").append(q.getQuizType()).append("}");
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
        
        System.out.println("===== QuizServlet.doPost =====");
        System.out.println("isAjax: " + isAjax);
        
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        System.out.println("user from session: " + (user != null ? user.getUsername() : "null"));
        
        if (user == null) {
            String userIdStr = request.getParameter("userId");
            System.out.println("userId from parameter: " + userIdStr);
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    int userId = Integer.parseInt(userIdStr);
                    user = userDAO.findById(userId);
                    System.out.println("user from userId: " + (user != null ? user.getUsername() : "null"));
                } catch (NumberFormatException e) {
                    user = null;
                    System.out.println("userId parse error: " + e.getMessage());
                }
            }
        }
        
        if (user == null) {
            System.out.println("===== QuizServlet.doPost - 用户未登录 =====");
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"请先登录\",\"debug\":\"session用户为空，userId参数为空或无效\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return;
        }
        System.out.println("===== QuizServlet.doPost - 用户已登录: " + user.getUsername() + " =====");

        String quizTypeStr = request.getParameter("quizType");
        int quizType = 1;
        if (quizTypeStr != null && !quizTypeStr.isEmpty()) {
            try {
                quizType = Integer.parseInt(quizTypeStr);
            } catch (NumberFormatException e) {
                quizType = 1;
            }
        }
        
        String batchId = System.currentTimeMillis() + "_" + user.getId() + "_" + quizType;
        
        answerRecordDAO.deleteByUserIdAndQuizType(user.getId(), quizType);
        
        List<Question> questions = questionDAO.findByQuizType(quizType);
        int totalScore = 0;
        int correctCount = 0;

        for (Question question : questions) {
            String userAnswer = request.getParameter("question_" + question.getId());
            if (userAnswer == null) userAnswer = "";
            
            AnswerRecord record = new AnswerRecord();
            record.setUserId(user.getId());
            record.setQuestionId(question.getId());
            record.setUserAnswer(userAnswer);
            record.setQuizType(quizType);
            record.setBatchId(batchId);
            
            boolean isCorrect = false;
            if (question.getType() == 1) {
                isCorrect = question.getAnswer().equals(userAnswer);
            } else {
                String[] correctAnswers = question.getAnswer().split("");
                String[] userAnswers = userAnswer.split(",");
                if (correctAnswers.length == userAnswers.length) {
                    isCorrect = true;
                    for (String answer : userAnswers) {
                        if (!question.getAnswer().contains(answer.trim())) {
                            isCorrect = false;
                            break;
                        }
                    }
                }
            }
            
            if (isCorrect) {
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