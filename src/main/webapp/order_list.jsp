<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 我的订单</title>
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
            <div class="order-list">
                <h2>我的订单</h2>
                <table class="order-table">
                    <thead>
                        <tr>
                            <th>订单编号</th>
                            <th>书籍名称</th>
                            <th>数量</th>
                            <th>总价</th>
                            <th>状态</th>
                            <th>下单时间</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${page.list}" var="order">
                            <tr>
                                <td>${order.orderNo}</td>
                                <td>${order.bookName}</td>
                                <td>${order.quantity}</td>
                                <td>¥${order.totalPrice}</td>
                                <td>${order.status == 0 ? '待发货' : '已发货'}</td>
                                <td><fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty page.list}">
                            <tr>
                                <td colspan="6">暂无订单</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
                <div class="pagination">
                    <c:if test="${page.hasPreviousPage()}">
                        <a href="${pageContext.request.contextPath}/order?pageNum=${page.currentPage-1}">上一页</a>
                    </c:if>
                    <c:forEach begin="1" end="${page.totalPage}" var="i">
                        <a href="${pageContext.request.contextPath}/order?pageNum=${i}" <c:if test="${i == page.currentPage}">class="active"</c:if>>${i}</a>
                    </c:forEach>
                    <c:if test="${page.hasNextPage()}">
                        <a href="${pageContext.request.contextPath}/order?pageNum=${page.currentPage+1}">下一页</a>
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