<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 首页</title>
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
            <div class="home-section">
                <h2>红色新闻</h2>
                <div class="news-list">
                    <c:forEach items="${newsList}" var="news">
                        <div class="news-item">
                            <h3>${news.title}</h3>
                            <p>${news.content}</p>
                            <a href="${pageContext.request.contextPath}/news?action=detail&id=${news.id}">查看详情 ></a>
                        </div>
                    </c:forEach>
                </div>
                <p style="text-align: right; margin-top: 20px;">
                    <a href="${pageContext.request.contextPath}/news">查看更多 ></a>
                </p>
            </div>

            <div class="home-section">
                <h2>英雄故事</h2>
                <div class="story-list">
                    <c:forEach items="${storyList}" var="story">
                        <div class="story-item">
                            <h3>${story.title}</h3>
                            <p>${story.content}</p>
                            <a href="${pageContext.request.contextPath}/story?action=detail&id=${story.id}">查看详情 ></a>
                        </div>
                    </c:forEach>
                </div>
                <p style="text-align: right; margin-top: 20px;">
                    <a href="${pageContext.request.contextPath}/story">查看更多 ></a>
                </p>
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