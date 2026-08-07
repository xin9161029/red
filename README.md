# 红色文化教育平台（red）

> 面向红色文化传承主题的 B/S 架构综合平台，包含用户前台（资讯浏览、故事阅读、图书购买、知识答题）与管理后台（内容运营、订单管理、题库维护），实现内容运营与电商交易闭环。

## ✨ 功能模块

### 用户前台（JSP + JSTL）
- **新闻资讯**：红色新闻浏览、评论互动
- **英雄故事**：革命英雄事迹展示
- **图书商城**：图书浏览、下单购买、订单管理
- **知识答题**：红色历史知识答题（单选）、答题记录留存
- **留言反馈**：用户留言与管理员回复
- **用户中心**：注册登录、个人信息、修改密码

### 管理后台（Vue3 SPA）
- **登录鉴权**：管理员独立登录、路由守卫拦截
- **内容管理**：新闻、故事的增删改查与审核
- **图书管理**：图书信息维护、库存管理、图片上传 + 百度 OCR 自动识别书名作者
- **订单管理**：订单查看、状态流转
- **题库管理**：题目录入、分类维护、AI 自动生成题目（百度千帆大模型）
- **用户管理**：用户列表、角色管理
- **留言管理**：留言审核与回复

## 🛠️ 技术栈

### 后端
- **语言**：Java 8
- **Web 框架**：Servlet 4.0 + JSP + JSTL
- **数据库**：MySQL 8.0
- **连接池**：Druid
- **构建工具**：Maven
- **服务器**：Tomcat 8.5+
- **文件上传**：commons-fileupload + commons-io
- **JSON 处理**：org.json

### 前端
- **管理后台**：Vue 3 + Vue Router 4（单页应用 SPA）
- **用户前台**：JSP + JSTL（服务端渲染）
- **HTTP 请求**：Fetch API（携带 `credentials: 'include'` 维持会话）

### 第三方集成
- **百度云 OCR**：图书图片识别书名/作者
- **百度千帆大模型**：AI 自动生成红色知识题目

## 📦 项目结构

```
red/
├── src/main/java/com/xxxy/zjx/
│   ├── entity/              # 实体类
│   ├── dao/                 # 数据访问层（JDBC）
│   ├── service/             # 业务逻辑层
│   ├── servlet/             # 用户端 Servlet
│   │   └── admin/           # 管理端 Servlet
│   ├── filter/              # 过滤器（LoginFilter 鉴权）
│   ├── listener/            # 监听器
│   └── util/                # 工具类（DBUtil、PageUtil）
├── src/main/resources/
│   ├── druid.properties              # 数据库连接池配置
│   ├── baidu_ocr.properties          # 百度云密钥配置（已 gitignore，需本地创建）
│   └── baidu_ocr.properties.example  # 配置模板
├── src/main/webapp/
│   ├── index.jsp                     # 用户前台首页
│   ├── admin/                        # 用户前台 JSP 页面
│   ├── admin-vue/                    # 管理后台 Vue 构建产物
│   └── WEB-INF/web.xml               # Servlet 配置
├── sql/
│   ├── create_table.sql              # 建表语句
│   ├── red.sql                       # 完整数据库结构
│   ├── alter_table.sql               # 表结构变更
│   └── create_quiz_type_table.sql    # 题目分类表
├── radmin/                           # 管理后台 Vue 源码
│   └── src/components/               # 管理后台组件
└── ruser/                            # 用户前台 Vue 源码（如有）
```

## 🚀 快速开始

### 环境要求
- JDK 1.8
- MySQL 8.0+
- Tomcat 8.5+
- Maven 3.6+
- Node.js 16+（仅前端开发需要）

### 1. 数据库初始化
```bash
# 登录 MySQL，创建数据库
mysql -u root -p
CREATE DATABASE red DEFAULT CHARACTER SET utf8mb4;
USE red;
source sql/create_table.sql;
```

### 2. 配置数据库连接
编辑 `src/main/resources/druid.properties`，修改为你本地的 MySQL 账号：
```properties
url=jdbc:mysql://localhost:3306/red?useSSL=false&characterEncoding=utf8
username=root
password=你的密码
```

### 3. 配置百度云密钥（可选，OCR/AI 功能需要）
```bash
# 复制模板
cp src/main/resources/baidu_ocr.properties.example src/main/resources/baidu_ocr.properties
```
编辑 `baidu_ocr.properties`，填入你的百度云密钥（该文件不会提交到仓库）：
```properties
baidu.ocr.apiKey=你的OCR_APIKey
baidu.ocr.secretKey=你的OCR_SecretKey
baidu.ai.apiKey=你的AI_APIKey
baidu.ai.useOpenaiCompatible=true
```
> 密钥获取：[百度云控制台](https://console.bce.baidu.com/) → 文字识别 OCR / 千帆大模型平台

### 4. 构建与部署
```bash
# 编译打包
mvn clean package

# 将 target/red.war 部署到 Tomcat 的 webapps 目录
# 启动 Tomcat，访问 http://localhost:8080/red
```

### 5. 前端开发（可选）
```bash
cd radmin
npm install
npm run serve    # 开发模式，http://localhost:8081
npm run build    # 构建产物输出到 src/main/webapp/admin-vue/
```

## 🔑 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin |
| 普通用户 | user | user |

## 🏗️ 架构亮点

- **分层架构**：`entity → dao → service → servlet → filter`，职责清晰，易于维护
- **双端架构**：用户端 JSP 服务端渲染保证首屏，管理端 Vue3 SPA 提升交互体验
- **权限隔离**：`LoginFilter` 白名单鉴权，用户端与管理端 Session 独立
- **事务一致性**：下单流程基于 JDBC `Connection` 手动事务，保证订单与库存原子性
- **跨域会话**：前端通过 `cookieDomainRewrite` / `cookiePathRewrite` 解决跨端口 Cookie 透传
- **通用工具**：`PageUtil` 分页组件复用，图片双目录落盘避免重启丢失

## 📝 仓库地址

- **Gitee**：https://gitee.com/xinxinxin-1029/redspirit
- **GitHub**：https://github.com/xin9161029/red

## 📄 许可证

本项目仅用于学习交流。
