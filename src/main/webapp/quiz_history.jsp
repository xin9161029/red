<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 答题历史</title>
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
                <h2>答题历史</h2>
                <div style="margin-bottom: 20px; font-size: 18px; color: #c0392b;">
                    累计得分：${totalScore}分
                </div>
                <table class="order-table">
                    <thead>
                        <tr>
                            <th>题目</th>
                            <th>你的答案</th>
                            <th>是否正确</th>
                            <th>得分</th>
                            <th>答题时间</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${records}" var="record">
                            <tr>
                                <td>${record.questionContent}</td>
                                <td>${record.userAnswer}</td>
                                <td>${record.isCorrect == 1 ? '正确' : '错误'}</td>
                                <td>${record.score}</td>
                                <td><fmt:formatDate value="${record.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty records}">
                            <tr>
                                <td colspan="5">暂无答题记录</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
                <button class="btn" style="margin-top: 20px; width: auto;" onclick="location.href='${pageContext.request.contextPath}/quiz'">开始答题</button>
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