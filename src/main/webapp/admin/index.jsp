<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>红色精神传承与学习平台 - 管理后台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .admin-main { min-height: calc(100vh - 120px); }
        .admin-content { padding: 0 !important; overflow: hidden; }
        #content-frame {
            width: 100%;
            height: calc(100vh - 130px);
            border: none;
            display: block;
        }
    </style>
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
                        <li><a href="${pageContext.request.contextPath}/admin/user" target="content">用户列表</a></li>
                    </ul>
                    <h3>内容管理</h3>
                    <ul>
                        <li><a href="${pageContext.request.contextPath}/admin/news" target="content">新闻管理</a></li>
                        <li><a href="${pageContext.request.contextPath}/admin/story" target="content">故事管理</a></li>
                        <li><a href="${pageContext.request.contextPath}/admin/question" target="content">题库管理</a></li>
                    </ul>
                    <h3>互动管理</h3>
                    <ul>
                        <li><a href="${pageContext.request.contextPath}/admin/message" target="content">留言管理</a></li>
                    </ul>
                    <h3>商城管理</h3>
                    <ul>
                        <li><a href="${pageContext.request.contextPath}/admin/book" target="content">书籍管理</a></li>
                        <li><a href="${pageContext.request.contextPath}/admin/order" target="content">订单管理</a></li>
                    </ul>
                </div>
                <div class="admin-content">
                    <iframe id="content-frame" name="content" src="${pageContext.request.contextPath}/admin/home.jsp" frameborder="0"></iframe>
                </div>
            </div>
        </div>
    </div>

    <div class="footer">
        <div class="container">
            <p>红色精神传承与学习平台 © 2024</p>
        </div>
    </div>

    <script>
        var iframe = document.getElementById('content-frame');
        function hideChrome() {
            try {
                var doc = iframe.contentDocument || iframe.contentWindow.document;
                if (!doc) return;
                var style = doc.createElement('style');
                style.textContent = [
                    '.header, .sidebar, .footer { display: none !important; }',
                    '.main { padding: 0 !important; margin: 0 !important; }',
                    '.container { width: 100% !important; max-width: 100% !important; padding: 0 !important; margin: 0 !important; }',
                    '.admin-main { min-height: 100vh !important; }',
                    '.admin-content { margin: 0 !important; padding: 15px !important; width: 100% !important; box-sizing: border-box; }'
                ].join('\n');
                doc.head.appendChild(style);
            } catch(e) {
                console.log('iframe load error', e);
            }
        }
        iframe.addEventListener('load', hideChrome);
    </script>
</body>
</html>
