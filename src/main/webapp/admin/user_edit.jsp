<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 编辑用户</title>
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
                    <div class="admin-form">
                        <h2>编辑用户</h2>
                        <form action="${pageContext.request.contextPath}/admin/user?action=update" method="post">
                            <input type="hidden" name="id" value="${user.id}">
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
                            <div class="form-group">
                                <label>角色</label>
                                <select name="role">
                                    <option value="0" <c:if test="${user.role == 0}">selected</c:if>>普通用户</option>
                                    <option value="1" <c:if test="${user.role == 1}">selected</c:if>>管理员</option>
                                </select>
                            </div>
                            <button type="submit" class="btn">保存</button>
                            <a href="${pageContext.request.contextPath}/admin/user" class="btn btn-secondary" style="width: auto;">返回</a>
                        </form>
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