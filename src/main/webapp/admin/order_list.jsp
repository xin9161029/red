<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 订单管理</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="header">
        <div class="container">
            <div class="header-content">
                <div class="logo">红色精神传承与学习平台 - 管理后台</div>
                <div class="user-info">
                    <span>欢迎, ${user.realname}</span>
                    <a href="${pageContext.request.contextPath}/admin/index">管理首页</a>
                    <a href="${pageContext.request.contextPath}/logout">退出登录</a>
                </div>
            </div>
        </div>
    </div>

    <div class="main">
        <div class="container">
            <div class="admin-main">
                <div class="sidebar">
                    <h3>用户管理</h3>
                    <ul>
                        <li><a href="${pageContext.request.contextPath}/admin/user">用户列表</a></li>
                    </ul>
                    <h3>内容管理</h3>
                    <ul>
                        <li><a href="${pageContext.request.contextPath}/admin/news">新闻管理</a></li>
                        <li><a href="${pageContext.request.contextPath}/admin/story">故事管理</a></li>
                        <li><a href="${pageContext.request.contextPath}/admin/question">题库管理</a></li>
                    </ul>
                    <h3>互动管理</h3>
                    <ul>
                        <li><a href="${pageContext.request.contextPath}/admin/message">留言管理</a></li>
                    </ul>
                    <h3>商城管理</h3>
                    <ul>
                        <li><a href="${pageContext.request.contextPath}/admin/book">书籍管理</a></li>
                        <li><a href="${pageContext.request.contextPath}/admin/order">订单管理</a></li>
                    </ul>
                </div>
                <div class="admin-content">
                    <div class="home-section">
                        <h2>订单管理</h2>
                        <table class="admin-table">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>订单编号</th>
                                    <th>用户名</th>
                                    <th>书籍名称</th>
                                    <th>数量</th>
                                    <th>总价</th>
                                    <th>状态</th>
                                    <th>下单时间</th>
                                    <th>操作</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${page.list}" var="order">
                                    <tr>
                                        <td>${order.id}</td>
                                        <td>${order.orderNo}</td>
                                        <td>${order.username}</td>
                                        <td>${order.bookName}</td>
                                        <td>${order.quantity}</td>
                                        <td>¥${order.totalPrice}</td>
                                        <td>${order.status == 0 ? '待发货' : '已发货'}</td>
                                        <td><fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                                        <td>
                                            <c:if test="${order.status == 0}">
                                                <a href="${pageContext.request.contextPath}/admin/order?action=updateStatus&id=${order.id}&status=1" class="btn btn-secondary" style="width: auto;">发货</a>
                                            </c:if>
                                            <a href="${pageContext.request.contextPath}/admin/order?action=delete&id=${order.id}" class="btn" style="width: auto;">删除</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                        <div class="pagination">
                            <c:if test="${page.hasPreviousPage()}">
                                <a href="${pageContext.request.contextPath}/admin/order?pageNum=${page.currentPage-1}">上一页</a>
                            </c:if>
                            <c:forEach begin="1" end="${page.totalPage}" var="i">
                                <a href="${pageContext.request.contextPath}/admin/order?pageNum=${i}" <c:if test="${i == page.currentPage}">class="active"</c:if>>${i}</a>
                            </c:forEach>
                            <c:if test="${page.hasNextPage()}">
                                <a href="${pageContext.request.contextPath}/admin/order?pageNum=${page.currentPage+1}">下一页</a>
                            </c:if>
                        </div>
                    </div>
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