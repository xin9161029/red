<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - ${book.name}</title>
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
                    <a href="${pageContext.request.contextPath}/order">我的订单</a>
                    <a href="${pageContext.request.contextPath}/logout">退出登录</a>
                </div>
            </div>
        </div>
    </div>

    <div class="main">
        <div class="container">
            <div class="book-detail">
                <div class="book-info">
                    <img src="${pageContext.request.contextPath}/images/${book.image}" alt="${book.name}">
                    <div class="info">
                        <h1>${book.name}</h1>
                        <div class="author">作者：${book.author}</div>
                        <div class="price">¥${book.price}</div>
                        <div class="stock">库存：${book.stock}本</div>
                        <div class="description">${book.description}</div>
                    </div>
                </div>
                <c:if test="${not empty success}">
                    <div class="success">${success}</div>
                </c:if>
                <c:if test="${not empty error}">
                    <div class="error">${error}</div>
                </c:if>
                <div class="order-form">
                    <form action="${pageContext.request.contextPath}/order" method="post">
                        <input type="hidden" name="bookId" value="${book.id}">
                        <label>购买数量：</label>
                        <input type="number" name="quantity" value="1" min="1" max="${book.stock}" required>
                        <button type="submit" class="btn" style="width: auto; margin-left: 20px;">立即购买</button>
                    </form>
                </div>
                <p style="margin-top: 20px;">
                    <a href="${pageContext.request.contextPath}/book">返回商城</a>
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