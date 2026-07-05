<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 红色商城</title>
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
            <div class="book-container">
                <h2>红色书籍</h2>
                <div class="book-list">
                    <c:forEach items="${page.list}" var="book">
                        <div class="book-item">
                            <img src="${pageContext.request.contextPath}/images/${book.image}" alt="${book.name}">
                            <h3>${book.name}</h3>
                            <div class="author">作者：${book.author}</div>
                            <div class="price">¥${book.price}</div>
                            <a href="${pageContext.request.contextPath}/book?action=detail&id=${book.id}">查看详情</a>
                        </div>
                    </c:forEach>
                </div>
                <div class="pagination">
                    <c:if test="${page.hasPreviousPage()}">
                        <a href="${pageContext.request.contextPath}/book?pageNum=${page.currentPage-1}">上一页</a>
                    </c:if>
                    <c:forEach begin="1" end="${page.totalPage}" var="i">
                        <a href="${pageContext.request.contextPath}/book?pageNum=${i}" <c:if test="${i == page.currentPage}">class="active"</c:if>>${i}</a>
                    </c:forEach>
                    <c:if test="${page.hasNextPage()}">
                        <a href="${pageContext.request.contextPath}/book?pageNum=${page.currentPage+1}">下一页</a>
                    </c:if>
                </div>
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