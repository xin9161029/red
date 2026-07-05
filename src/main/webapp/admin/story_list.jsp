<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 故事管理</title>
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
                        <h2>故事管理 <a href="${pageContext.request.contextPath}/admin/story?action=add" class="btn" style="width: auto;">添加故事</a></h2>
                        <table class="admin-table">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>标题</th>
                                    <th>英雄名称</th>
                                    <th>内容</th>
                                    <th>图片</th>
                                    <th>发布时间</th>
                                    <th>操作</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${page.list}" var="story">
                                    <tr>
                                        <td>${story.id}</td>
                                        <td>${story.title}</td>
                                        <td>${story.heroName}</td>
                                        <td>${story.content.length() > 50 ? story.content.substring(0, 50) + '...' : story.content}</td>
                                        <td>${story.image}</td>
                                        <td><fmt:formatDate value="${story.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/admin/story?action=edit&id=${story.id}" class="btn btn-secondary" style="width: auto;">编辑</a>
                                            <a href="${pageContext.request.contextPath}/admin/story?action=delete&id=${story.id}" class="btn" style="width: auto;">删除</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                        <div class="pagination">
                            <c:if test="${page.hasPreviousPage()}">
                                <a href="${pageContext.request.contextPath}/admin/story?pageNum=${page.currentPage-1}">上一页</a>
                            </c:if>
                            <c:forEach begin="1" end="${page.totalPage}" var="i">
                                <a href="${pageContext.request.contextPath}/admin/story?pageNum=${i}" <c:if test="${i == page.currentPage}">class="active"</c:if>>${i}</a>
                            </c:forEach>
                            <c:if test="${page.hasNextPage()}">
                                <a href="${pageContext.request.contextPath}/admin/story?pageNum=${page.currentPage+1}">下一页</a>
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