<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 个人中心</title>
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
            <div class="profile-container">
                <h2>个人中心</h2>
                <c:if test="${not empty success}">
                    <div class="success">${success}</div>
                </c:if>
                <c:if test="${not empty error}">
                    <div class="error">${error}</div>
                </c:if>
                <form action="${pageContext.request.contextPath}/user?action=update" method="post">
                    <div class="form-group">
                        <label>用户名</label>
                        <input type="text" name="username" value="${user.username}" readonly>
                    </div>
                    <div class="form-group">
                        <label>真实姓名</label>
                        <input type="text" name="realname" value="${user.realname}" required>
                    </div>
                    <div class="form-group">
                        <label>手机号</label>
                        <input type="tel" name="phone" value="${user.phone}">
                    </div>
                    <div class="form-group">
                        <label>邮箱</label>
                        <input type="email" name="email" value="${user.email}">
                    </div>
                    <button type="submit" class="btn">保存修改</button>
                </form>
                <p style="margin-top: 20px;">
                    <a href="${pageContext.request.contextPath}/user?action=changePassword">修改密码</a>
                </p>
                <p style="margin-top: 10px;">
                    <a href="${pageContext.request.contextPath}/quiz?action=history">查看答题记录</a>
                </p>
                <p style="margin-top: 10px;">
                    <a href="${pageContext.request.contextPath}/order">查看订单</a>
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