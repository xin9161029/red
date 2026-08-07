<p align="center">
  <h1>红色文化教育平台</h1>
  <p align="center">
    一个面向红色文化传承的 B/S 架构综合平台，整合资讯传播、图书电商、知识答题与 AI 智能生成。
    <br>
    <a href="https://github.com/xin9161029/red"><img src="https://img.shields.io/badge/GitHub-red-ff6b6b" alt="GitHub"></a>
    <a href="https://gitee.com/xinxinxin-1029/redspirit"><img src="https://img.shields.io/badge/Gitee-redspirit-ff6b6b" alt="Gitee"></a>
    <img src="https://img.shields.io/badge/Java-8-+-orange" alt="Java">
    <img src="https://img.shields.io/badge/Vue-3-brightgreen" alt="Vue3">
    <img src="https://img.shields.io/badge/MySQL-8.0-blue" alt="MySQL">
  </p>
</p>

---

## 📖 项目简介

红色文化教育平台是一个融合**内容传播**与**电商交易**的综合性 B/S 架构项目。平台以红色文化为主题，面向 C 端用户提供资讯浏览、英雄故事阅读、图书购买和知识答题服务，同时为运营管理员提供完整的内容管理、订单处理和题库维护后台。

项目采用**前后端分离**架构：用户前台使用 JSP 服务端渲染，管理后台使用 Vue3 单页应用，后端基于 Servlet + JDBC 分层架构，集成百度云 OCR 图像识别与千帆大模型 AI 出题能力。

## ✨ 核心功能

### 🛒 用户端（JSP + JSTL）

| 功能 | 说明 |
|------|------|
| 📰 新闻资讯 | 红色新闻浏览、评论互动、分页加载 |
| 🦸 英雄故事 | 革命英雄事迹展示、分类浏览、热门推荐 |
| 📚 图书商城 | 图书浏览、详情查看、下单购买、订单管理 |
| 📝 知识答题 | 红色历史知识答题、自动评分、答题记录留存 |
| 💬 留言反馈 | 用户留言、管理员回复、审核发布 |
| 👤 用户中心 | 注册登录、个人信息维护、修改密码 |

### 🛠️ 管理端（Vue3 SPA）

| 功能 | 说明 |
|------|------|
| 🔐 登录鉴权 | 管理员独立登录、路由守卫拦截、Session 管理 |
| 📰 新闻管理 | 新闻增删改查、上下架、图片上传 |
| 🦸 故事管理 | 故事录入、分类维护、置顶推荐 |
| 📚 图书管理 | 图书维护、库存管理、OCR 自动识别书名作者 |
| 📋 订单管理 | 订单列表、状态流转、详情查看 |
| ❓ 题库管理 | 题目录入、分类维护、AI 自动生成题库 |
| 👥 用户管理 | 用户列表、角色管理、状态控制 |
| 💬 留言管理 | 留言审核、回复、删除 |

## 🏆 项目亮点

- **双端架构**：用户端 JSP 服务端渲染保证首屏性能与 SEO，管理端 Vue3 SPA 提供流畅交互体验
- **分层设计**：严格遵循 `entity → dao → service → servlet → filter` 分层，职责清晰易维护
- **AI + OCR 集成**：百度 OCR 自动识别图书封面信息，千帆大模型智能生成红色知识题目
- **事务一致性**：JDBC `Connection` 手动事务保证订单写入与库存扣减的原子性
- **权限隔离**：`LoginFilter` 白名单鉴权，用户端与管理端 Session 独立、互不干扰
- **跨域会话**：前端 `cookieDomainRewrite` / `cookiePathRewrite` 解决跨端口 Cookie 透传

## 🛠️ 技术栈

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.x | 管理后台 SPA 框架 |
| Vue Router | 4.x | 路由管理、路由守卫 |
| JSP | 2.2 | 用户前台服务端渲染 |
| JSTL | 1.2 | 模板标签库 |
| Fetch API | - | HTTP 请求（携带 credentials 维持会话） |

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 8 | 编程语言 |
| Servlet | 4.0 | Web 请求处理 |
| JSP | 2.2 | 视图渲染 |
| JDBC | - | 数据库访问 |
| Druid | - | 数据库连接池 |
| MySQL | 8.0+ | 关系型数据库 |
| org.json | - | JSON 数据处理 |
| commons-fileupload | 1.5 | 文件上传处理 |

### 服务器与工具

| 工具 | 版本 | 用途 |
|------|------|------|
| Tomcat | 8.5+ | Servlet 容器 |
| Maven | 3.6+ | 项目构建 |
| Node.js | 16+ | 前端开发（可选） |
| 百度云 OCR | - | 图像文字识别 |
| 百度千帆 | - | AI 大模型（题目生成） |

## 📦 项目结构

```
red/
├── src/main/java/com/xxxy/zjx/
│   ├── entity/              # 实体类（User、Book、Orders、Question 等）
│   ├── dao/                 # 数据访问层（UserDAO、BookDAO、OrderDAO 等）
│   ├── service/             # 业务逻辑层
│   ├── servlet/             # 用户端 Servlet
│   │   └── admin/           # 管理端 Servlet
│   ├── filter/              # 过滤器（LoginFilter 登录鉴权）
│   ├── listener/            # 监听器
│   └── util/                # 工具类（DBUtil、PageUtil）
├── src/main/resources/
│   ├── druid.properties              # 数据库连接池配置
│   ├── baidu_ocr.properties          # 百度云密钥（已 gitignore）
│   └── baidu_ocr.properties.example  # 密钥配置模板
├── src/main/webapp/
│   ├── index.jsp                     # 用户前台首页
│   ├── admin/                        # 用户前台 JSP 页面
│   ├── admin-vue/                    # 管理后台 Vue 构建产物
│   ├── images/                       # 上传图片存储
│   └── WEB-INF/web.xml               # Servlet 配置
├── sql/
│   ├── create_table.sql              # 建表与初始化数据
│   ├── red.sql                       # 完整数据库结构
│   ├── alter_table.sql               # 表结构变更
│   └── create_quiz_type_table.sql    # 题目分类表
├── radmin/                           # 管理后台 Vue 源码
│   └── src/components/               # 管理后台业务组件
└── ruser/                            # 用户前台 Vue 源码
```

## 🚀 本地运行

### 环境要求

- **JDK** 1.8
- **MySQL** 8.0+
- **Tomcat** 8.5+
- **Maven** 3.6+
- **Node.js** 16+（前端开发可选）

### 步骤一：数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE red DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 切换数据库并执行建表
USE red;
SOURCE sql/create_table.sql;
```

### 步骤二：后端配置与启动

**1. 配置数据库连接**

编辑 `src/main/resources/druid.properties`：

```properties
url=jdbc:mysql://localhost:3306/red?useSSL=false&characterEncoding=utf8
username=root
password=你的MySQL密码
```

**2. 配置百度云密钥（可选）**

复制模板并填入密钥：

```bash
cp src/main/resources/baidu_ocr.properties.example src/main/resources/baidu_ocr.properties
```

```properties
baidu.ocr.apiKey=你的OCR_APIKey
baidu.ocr.secretKey=你的OCR_SecretKey
baidu.ai.apiKey=你的AI_APIKey
baidu.ai.useOpenaiCompatible=true
```

**3. 编译打包**

```bash
mvn clean package
```

**4. 部署到 Tomcat**

将 `target/red.war` 复制到 `TOMCAT_HOME/webapps/`，启动 Tomcat：

```bash
# Windows
TOMCAT_HOME/bin/startup.bat
# Linux/Mac
TOMCAT_HOME/bin/startup.sh
```

### 步骤三：前端开发（可选）

```bash
# 管理后台前端
cd radmin
npm install
npm run serve    # 开发模式访问 http://localhost:8081
npm run build    # 构建产物到 admin-vue/

# 用户前台前端
cd ../ruser
npm install
npm run serve
```

### 步骤四：访问系统

| 入口 | 地址 | 说明 |
|------|------|------|
| 用户前台 | http://localhost:8080/red/ | JSP 渲染的用户首页 |
| 管理后台 | http://localhost:8080/red/admin-vue/ | Vue3 管理后台 |
| 管理登录 | http://localhost:8080/red/admin-vue/#/login | 管理员登录页 |

**默认账号**

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin |
| 普通用户 | user | user |

## 🖼️ 项目截图

### 用户前台

**首页**

![首页](docs/screenshots/首页.jpeg)

**红色新闻**

![红色新闻](docs/screenshots/红色新闻.jpeg)

**英雄故事**

![英雄故事](docs/screenshots/英雄故事.jpeg)

**红色商城**

![红色商城](docs/screenshots/红色商城.jpeg)

**知识答题**

![知识答题](docs/screenshots/知识答题.jpeg)

**答题记录**

![答题记录](docs/screenshots/答题记录.jpeg)

**学习心得**

![学习心得](docs/screenshots/学习心得.jpeg)

**购物车**

![购物车](docs/screenshots/购物车.jpeg)

**模拟支付**

![模拟支付](docs/screenshots/模拟支付.jpeg)

**我的订单**

![我的订单](docs/screenshots/我的订单.jpeg)

**个人中心**

![个人中心](docs/screenshots/个人中心.jpeg)

### 管理后台

**管理端数据统计**

![管理端数据统计](docs/screenshots/管理端数据统计.jpeg)

**新闻管理**

![新闻管理](docs/screenshots/新闻管理.jpeg)

**故事管理**

![故事管理](docs/screenshots/故事管理.jpeg)

**书籍管理**（支持 OCR 识别）

![书籍管理](docs/screenshots/书籍管理.jpeg)

**题库管理**（支持 AI 出题）

![题库管理](docs/screenshots/题库管理.jpeg)

**订单管理**

![订单管理](docs/screenshots/订单管理.jpeg)

**留言管理**

![留言管理](docs/screenshots/留言管理.jpeg)

**用户管理**

![用户管理](docs/screenshots/用户管理.jpeg)

## 💡 核心功能说明

### 订单状态流转

```
待支付 → 已支付 → 已发货 → 已完成
  ↓
已取消
```

- 下单时基于 JDBC 事务保证订单写入与库存扣减的原子性
- 库存不足时自动阻止下单，避免超卖
- 订单状态由管理员在后台手动流转

### 图书图片 OCR 识别

管理员在后台新增图书时，上传图书封面图片，系统调用百度 OCR 接口自动识别书名和作者，减少人工录入工作量：

```
上传图片 → 调用百度 OCR → 回填书名/作者 → 人工确认 → 保存
```

### AI 智能生成题库

管理员在题库管理页触发 AI 出题，系统调用百度千帆大模型，根据指定主题和数量自动生成单选题：

```
输入主题/数量 → 调用千帆 API → 返回题目 → 回填表单 → 人工审核 → 入库
```

## 📝 开发说明

### 代码规范

- **包结构**：`com.xxxy.zjx.{层}`，按 entity/dao/service/servlet/filter/util 分层
- **Servlet 命名**：用户端为 `{资源}Servlet`，管理端为 `Admin{资源}Servlet`
- **Vue 组件**：采用多词命名（如 `BookManage.vue`、`NewsManage.vue`）
- **RESTful 路径**：管理端统一为 `/admin/{resource}` 格式
- **AJAX 规范**：`fetch` 请求携带 `credentials: 'include'` 与 `Accept: application/json`
- **数据库字段**：统一使用下划线命名，Java 实体使用驼峰命名

### 常见问题

**Q：启动 Tomcat 后访问报 404？**
A：确认 WAR 包已部署到 `webapps/` 目录，且访问路径为 `http://localhost:8080/red/`。

**Q：登录后跳回登录页？**
A：检查 `druid.properties` 中数据库连接是否正确，以及 MySQL 是否启动。

**Q：OCR 或 AI 功能报 401 错误？**
A：检查 `baidu_ocr.properties` 中密钥是否正确填入，密钥是否已在百度云控制台启用。

**Q：前端构建后静态资源 404？**
A：确认 `radmin` 的 `vue.config.js` 中 `publicPath` 配置为 `/red/admin-vue/`。

**Q：跨端口 Cookie 丢失？**
A：确认 `vue.config.js` 中已配置 `cookieDomainRewrite: {'*': ''}` 和 `cookiePathRewrite: {'*': ''}`。

## 📄 License

本项目仅供学习交流使用。
