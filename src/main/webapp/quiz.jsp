<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 知识答题</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="header">
        <div class="container">
            <div class="header-content">
                <div class="logo">红色精神传承与学习平台</div>
                <div class="nav">
                    <li><a href="${pageContext.request.contextPath}/index">首页</a></li>
                    <li><a href="${pageContext.request.contextPath}/news">红色新闻</a></li>
                    <li><a href="${pageContext.request.contextPath}/story">英雄故事</a></li>
                    <li><a href="${pageContext.request.contextPath}/quiz">知识答题</a></li>
                    <li><a href="${pageContext.request.contextPath}/message">学习心得</a></li>
                    <li><a href="${pageContext.request.contextPath}/book">红色商城</a></li>
                </div>
                <div class="user-info">
                    <span>欢迎, ${user.realname}</span>
                    <a href="${pageContext.request.contextPath}/user?action=profile">个人中心</a>
                    <a href="${pageContext.request.contextPath}/logout">退出登录</a>
                </div>
            </div>
        </div>
    </div>

    <div class="main">
        <div class="container">
            <div class="quiz-container">
                <h2>红色知识答题</h2>
                <form action="${pageContext.request.contextPath}/quiz" method="post">
                    <c:forEach items="${questions}" var="question" varStatus="status">
                        <div class="question-item">
                            <h3>${status.index + 1}. ${question.content}</h3>
                            <div class="options">
                                <label><input type="radio" name="question_${question.id}" value="A" required>A. ${question.optionA}</label>
                                <label><input type="radio" name="question_${question.id}" value="B" required>B. ${question.optionB}</label>
                                <label><input type="radio" name="question_${question.id}" value="C" required>C. ${question.optionC}</label>
                                <label><input type="radio" name="question_${question.id}" value="D" required>D. ${question.optionD}</label>
                            </div>
                        </div>
                    </c:forEach>
                    <button type="submit" class="btn">提交答案</button>
                </form>
            </div>
        </div>
    </div>

    <div class="footer">
        <div class="container">
            <p>红色精神传承与学习平台 © 2024</p>
        </div>
    </div>
</body>
</html>