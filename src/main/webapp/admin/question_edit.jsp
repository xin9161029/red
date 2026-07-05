<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 编辑题目</title>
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
                        <h2>编辑题目</h2>
                        <form action="${pageContext.request.contextPath}/admin/question?action=update" method="post">
                            <input type="hidden" name="id" value="${question.id}">
                            <div class="form-group">
                                <label>题目内容</label>
                                <input type="text" name="content" value="${question.content}" required>
                            </div>
                            <div class="form-group">
                                <label>选项A</label>
                                <input type="text" name="optionA" value="${question.optionA}" required>
                            </div>
                            <div class="form-group">
                                <label>选项B</label>
                                <input type="text" name="optionB" value="${question.optionB}" required>
                            </div>
                            <div class="form-group">
                                <label>选项C</label>
                                <input type="text" name="optionC" value="${question.optionC}" required>
                            </div>
                            <div class="form-group">
                                <label>选项D</label>
                                <input type="text" name="optionD" value="${question.optionD}" required>
                            </div>
                            <div class="form-group">
                                <label>答案</label>
                                <select name="answer" required>
                                    <option value="A" <c:if test="${question.answer == 'A'}">selected</c:if>>A</option>
                                    <option value="B" <c:if test="${question.answer == 'B'}">selected</c:if>>B</option>
                                    <option value="C" <c:if test="${question.answer == 'C'}">selected</c:if>>C</option>
                                    <option value="D" <c:if test="${question.answer == 'D'}">selected</c:if>>D</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>分值</label>
                                <input type="number" name="score" value="${question.score}" required>
                            </div>
                            <button type="submit" class="btn">保存</button>
                            <a href="${pageContext.request.contextPath}/admin/question" class="btn btn-secondary" style="width: auto;">返回</a>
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