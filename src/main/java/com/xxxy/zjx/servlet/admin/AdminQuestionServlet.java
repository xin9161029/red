package com.xxxy.zjx.servlet.admin;

import com.xxxy.zjx.dao.QuestionDAO;
import com.xxxy.zjx.dao.QuizTypeDAO;
import com.xxxy.zjx.entity.Question;
import com.xxxy.zjx.entity.QuizType;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/question")
public class AdminQuestionServlet extends HttpServlet {

    private QuestionDAO questionDAO = new QuestionDAO();
    private QuizTypeDAO quizTypeDAO = new QuizTypeDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            request.getRequestDispatcher("/admin/question_add.jsp").forward(request, response);
        } else if ("edit".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            Question question = questionDAO.findById(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"data\":{\"id\":" + question.getId() + ",\"content\":\"" + escapeJson(question.getContent()) + "\",\"optionA\":\"" + question.getOptionA() + "\",\"optionB\":\"" + question.getOptionB() + "\",\"optionC\":\"" + question.getOptionC() + "\",\"optionD\":\"" + question.getOptionD() + "\",\"answer\":\"" + question.getAnswer() + "\",\"score\":" + question.getScore() + "}}");
            } else {
                request.setAttribute("question", question);
                request.getRequestDispatcher("/admin/question_edit.jsp").forward(request, response);
            }
        } else if ("delete".equals(action)) {
            Integer id = Integer.parseInt(request.getParameter("id"));
            questionDAO.delete(id);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/question");
            }
        } else if ("maxQuizType".equals(action)) {
            int maxType = quizTypeDAO.getMaxId();
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":true,\"maxType\":" + maxType + "}");
        } else if ("addQuizType".equals(action)) {
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            if (name != null && !name.trim().isEmpty()) {
                QuizType quizType = new QuizType();
                quizType.setName(name.trim());
                quizType.setDescription(description != null ? description.trim() : "");
                Integer newId = quizTypeDAO.add(quizType);
                if (newId != null) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":true,\"message\":\"试卷创建成功\",\"id\":" + newId + "}");
                } else {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"试卷创建失败\"}");
                }
            } else {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"请输入试卷名称\"}");
            }
            return;
        } else if ("quizTypes".equals(action)) {
            List<QuizType> quizTypes = quizTypeDAO.findAll();
            response.setContentType("application/json;charset=UTF-8");
            StringBuilder sb = new StringBuilder("{\"success\":true,\"types\":[");
            for (int i = 0; i < quizTypes.size(); i++) {
                QuizType type = quizTypes.get(i);
                sb.append("{\"id\":").append(type.getId()).append(",\"name\":\"").append(type.getName()).append("\",\"description\":\"").append(type.getDescription() != null ? type.getDescription() : "").append("\"}");
                if (i < quizTypes.size() - 1) sb.append(",");
            }
            sb.append("]}");
            response.getWriter().write(sb.toString());
            return;
        } else {
            List<Question> list = questionDAO.findAll();
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                StringBuilder sb = new StringBuilder("{\"success\":true,\"list\":[");
                for (int i = 0; i < list.size(); i++) {
                    Question q = list.get(i);
                    sb.append("{\"id\":").append(q.getId()).append(",\"content\":\"").append(escapeJson(q.getContent())).append("\",\"optionA\":\"").append(q.getOptionA()).append("\",\"optionB\":\"").append(q.getOptionB()).append("\",\"optionC\":\"").append(q.getOptionC()).append("\",\"optionD\":\"").append(q.getOptionD()).append("\",\"answer\":\"").append(q.getAnswer()).append("\",\"score\":").append(q.getScore()).append(",\"type\":").append(q.getType()).append(",\"quizType\":").append(q.getQuizType()).append("}");
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("]}");
                response.getWriter().write(sb.toString());
            } else {
                request.setAttribute("list", list);
                request.getRequestDispatcher("/admin/question_list.jsp").forward(request, response);
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");
        
        try {
            String action = request.getParameter("action");
            
            if ("addQuizType".equals(action)) {
                String name = request.getParameter("name");
                String description = request.getParameter("description");
                if (name != null && !name.trim().isEmpty()) {
                    QuizType quizType = new QuizType();
                    quizType.setName(name.trim());
                    quizType.setDescription(description != null ? description.trim() : "");
                    Integer newId = quizTypeDAO.add(quizType);
                    if (newId != null) {
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"success\":true,\"message\":\"试卷创建成功\",\"id\":" + newId + "}");
                    } else {
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"success\":false,\"message\":\"试卷创建失败\"}");
                    }
                } else {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"请输入试卷名称\"}");
                }
                return;
            }
            
            String content = request.getParameter("content");
            String optionA = request.getParameter("optionA");
            String optionB = request.getParameter("optionB");
            String optionC = request.getParameter("optionC");
            String optionD = request.getParameter("optionD");
            String answer = request.getParameter("answer");
            Integer score = 10;
            try {
                score = Integer.parseInt(request.getParameter("score"));
            } catch (Exception e) {
                score = 10;
            }
            Integer type = 1;
            try {
                type = Integer.parseInt(request.getParameter("type"));
            } catch (Exception e) {
                type = 1;
            }
            Integer quizType = 1;
            try {
                quizType = Integer.parseInt(request.getParameter("quizType"));
            } catch (Exception e) {
                quizType = 1;
            }
            
            if ("add".equals(action)) {
                Question question = new Question();
                question.setContent(content);
                question.setOptionA(optionA);
                question.setOptionB(optionB);
                question.setOptionC(optionC);
                question.setOptionD(optionD);
                question.setAnswer(answer);
                question.setScore(score);
                question.setType(type);
                question.setQuizType(quizType);
                questionDAO.add(question);
                
                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":true,\"message\":\"添加成功\"}");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/question");
                }
            } else if ("update".equals(action)) {
                Integer id = Integer.parseInt(request.getParameter("id"));
                Question question = questionDAO.findById(id);
                question.setContent(content);
                question.setOptionA(optionA);
                question.setOptionB(optionB);
                question.setOptionC(optionC);
                question.setOptionD(optionD);
                question.setAnswer(answer);
                question.setScore(score);
                question.setType(type);
                question.setQuizType(quizType);
                questionDAO.update(question);
                
                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":true,\"message\":\"更新成功\"}");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/question");
                }
            } else if ("delete".equals(action)) {
                Integer id = Integer.parseInt(request.getParameter("id"));
                questionDAO.delete(id);
                
                if (isAjax) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"success\":true,\"message\":\"删除成功\"}");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/question");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"success\":false,\"message\":\"操作失败: " + e.getMessage() + "\"}");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/question");
            }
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