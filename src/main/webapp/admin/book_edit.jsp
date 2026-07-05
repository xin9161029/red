<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 编辑书籍</title>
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
                        <h2>编辑书籍</h2>
                        <form action="${pageContext.request.contextPath}/admin/book?action=update" method="post">
                            <input type="hidden" name="id" value="${book.id}">
                            <div class="form-group">
                                <label>书名</label>
                                <input type="text" name="name" value="${book.name}" required>
                            </div>
                            <div class="form-group">
                                <label>作者</label>
                                <input type="text" name="author" value="${book.author}">
                            </div>
                            <div class="form-group">
                                <label>价格</label>
                                <input type="text" name="price" value="${book.price}" required>
                            </div>
                            <div class="form-group">
                                <label>库存</label>
                                <input type="number" name="stock" value="${book.stock}" required>
                            </div>
                            <div class="form-group">
                                <label>描述</label>
                                <textarea name="description">${book.description}</textarea>
                            </div>
                            <div class="form-group">
                                <label>图片</label>
                                <input type="text" name="image" value="${book.image}">
                            </div>
                            <div class="form-group">
                                <label>状态</label>
                                <select name="status">
                                    <option value="1" <c:if test="${book.status == 1}">selected</c:if>>上架</option>
                                    <option value="0" <c:if test="${book.status == 0}">selected</c:if>>下架</option>
                                </select>
                            </div>
                            <button type="submit" class="btn">保存</button>
                            <a href="${pageContext.request.contextPath}/admin/book" class="btn btn-secondary" style="width: auto;">返回</a>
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