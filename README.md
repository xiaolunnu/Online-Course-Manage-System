# 在线课程管理系统

基于 **Vue 3 + Spring Boot + MyBatis + MySQL** 的全栈在线教育管理平台，支持学生选课、教师发布课程、成绩评定、作业管理等核心教务功能。

## 目录

- [功能简介](#功能简介)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
  - [1. 数据库准备](#1-数据库准备)
  - [2. 后端部署](#2-后端部署)
  - [3. 前端部署](#3-前端部署)
- [生产环境部署](#生产环境部署)
  - [方案一：Nginx + JAR 分离部署（推荐）](#方案一nginx--jar-分离部署推荐)
  - [方案二：前后端合并部署（单 JAR）](#方案二前后端合并部署单-jar)
  - [方案三：Docker 部署](#方案三docker-部署)
- [可用脚本](#可用脚本)
- [配置说明](#配置说明)
- [API 接口概览](#api-接口概览)
- [常见问题](#常见问题)
- [许可证](#许可证)

---

## 功能简介

| 角色 | 功能 |
|------|------|
| **学生** | 注册/登录、浏览课程、按院系选班/退班、查看个人成绩、查看与提交作业 |
| **教师** | 课程发布与管理（含章节编辑）、教学班创建/删除、作业发布与批改、学生成绩打分 |
| **管理员** | 拥有教师全部权限，可扩展用户管理和系统配置 |

### 核心业务模块

- **用户认证**：注册（MD5 加密）、登录（UUID Token）、角色路由
- **课程管理**：课程 CRUD、两级章节树（章 → 节）、按教师过滤
- **教学班管理**：创建/删除班级、容量控制、报名人数统计
- **学生选课**：院系隔离浏览、一键选课/退课、报名人数实时联动
- **成绩管理**：多维度评分（签到 20% + 作业 30% + 互动 10% + 考试 40%）、加权总评、排序筛选
- **作业管理**：作业发布/编辑/删除、状态追踪（未开始/进行中/已截止）、学生在线提交

---

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **前端框架** | Vue 3（Composition API） | 3.x |
| **UI 组件库** | Naive UI | 2.x |
| **路由** | Vue Router（Hash 模式） | 4.x |
| **HTTP 客户端** | Axios | 1.x |
| **图标** | @vicons/ionicons5 | - |
| **后端框架** | Spring Boot | 2.x / 3.x |
| **ORM** | MyBatis（注解方式） | 3.x |
| **数据库** | MySQL | 8.0+ |
| **构建工具** | Maven（后端）/ Vue CLI（前端） | - |

---

## 项目结构

```
网页主要代码/
│
├── 后端主要代码/                         # Spring Boot 源代码
│   ├── java/com/njnu/
│   │   ├── SpringBootMybatsQuickstartApplication.java   # 启动类
│   │   ├── Controller/
│   │   │   ├── LoginController.java          # 登录接口
│   │   │   ├── RegisterController.java       # 注册接口
│   │   │   └── RequestController.java        # 核心业务接口（30+ API）
│   │   ├── Service/
│   │   │   ├── LoginService.java             # 登录逻辑
│   │   │   ├── RegisterService.java          # 注册逻辑
│   │   │   ├── UserService.java              # 用户管理
│   │   │   ├── LessonService.java            # 课程管理（含章节树组装）
│   │   │   ├── ClassService.java             # 班级管理（选课/退课）
│   │   │   ├── GradeService.java             # 成绩管理
│   │   │   └── DeptService.java              # 院系查询
│   │   ├── Mapper/                           # MyBatis 数据访问层
│   │   └── Pojo/                             # 实体/DTO/VO（15个类）
│   └── resources/
│       └── application.properties            # 应用配置
│
├── 前端主要代码/                            # Vue 3 源代码
│   ├── main.js                               # 入口文件
│   ├── App.vue                               # 根组件（Naive UI Provider）
│   ├── router/index.js                       # 路由配置（17条路由）
│   ├── utils/responseAdapter.js              # 响应适配工具
│   └── views/
│       ├── LogIn.vue                         # 登录页
│       ├── RegisterView.vue                 # 注册页
│       ├── Element/
│       │   ├── NaiveUI.vue                   # 教师端主布局
│       │   └── NaiveStudentUI.vue           # 学生端主布局
│       ├── meaus/                            # 教师端功能页（7个）
│       │   ├── ChooseLessonView.vue          # 课程浏览
│       │   ├── ChooseClassView.vue           # 班级浏览
│       │   ├── ReleaseLessonView.vue         # 课程管理
│       │   ├── ReleaseClassView.vue          # 班级管理
│       │   ├── GradeView.vue                 # 成绩管理
│       │   ├── HomeworkView.vue              # 作业管理
│       │   └── SingInView.vue               # 成绩打分
│       └── studentMeaus/                     # 学生端功能页（5个）
│           ├── StudentChooseLesson.vue       # 课程浏览
│           ├── StudentChooseClass.vue        # 选班/退班
│           ├── StudentClass.vue              # 我的班级
│           ├── StudentGrade.vue              # 我的成绩
│           └── StudentHomework.vue           # 作业提交
│
├── dist/                                    # 🚀 前端可部署文件
│   ├── index.html                           # 入口 HTML
│   ├── favicon.ico
│   ├── css/                                 # 样式文件（~15个chunk）
│   └── js/                                  # JS 文件（~20个chunk + sourcemaps）
│
└── target/                                  # 🚀 后端可部署文件
    ├── spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar   # 可执行 JAR
    └── classes/                             # 编译后的 .class 文件
```

> **📦 部署说明**：本仓库同时提供了前后端的可部署文件：
> - `dist/` — 前端静态文件，可直接部署到 Nginx / Apache / CDN
> - `target/` — 后端 Maven 构建产物，`spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar` 为可执行 JAR

---

## 环境要求

| 软件 | 最低版本 | 说明 |
|------|----------|------|
| **JDK** | 17+ | 运行 Spring Boot JAR |
| **MySQL** | 8.0+ | 数据库服务 |
| **Maven** | 3.6+ | 后端构建（仅源码构建时需要） |
| **Node.js** | 18+ | 前端构建（仅源码构建时需要） |
| **Nginx** | 1.18+ | 生产环境前端服务（可选） |

---

## 快速开始

### 1. 数据库准备

```sql
-- 1. 登录 MySQL
mysql -u root -p

-- 2. 创建数据库
CREATE DATABASE IF NOT EXISTS managesystem DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 3. 导入表结构（根据实际 SQL 文件路径调整）
-- SOURCE /path/to/schema.sql;

-- 4. 确认数据库连接信息
-- 数据库名: managesystem
-- 端口: 3306
```

### 2. 后端部署

#### 方式 A：直接运行已构建的 JAR（推荐，无需源码编译）

```bash
# 1. 进入 target 目录
cd target/

# 2. 修改数据库连接信息（在 JAR 同级创建外部配置文件）
# 见下方"配置说明"章节

# 3. 启动 JAR
java -jar spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar

# 或者指定外部配置文件
java -jar spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar \
  --spring.config.location=file:./application.properties

# 后端默认运行在 http://localhost:8080
```

#### 方式 B：从源码重新构建

```bash
# 1. 进入后端源码目录
cd 后端主要代码/

# 2. 修改 src/main/resources/application.properties 中的数据库连接信息

# 3. Maven 构建
mvn clean package -DskipTests

# 4. 运行生成的 JAR（在 target/ 目录）
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar

# 服务启动后访问 http://localhost:8080
```

#### 后端启动验证

```bash
# 测试接口是否正常
curl http://localhost:8080/recommendCourse

# 预期返回 JSON 格式的课程列表
# {"code":200,"message":"操作成功","data":[...]}
```

### 3. 前端部署

#### 方式 A：直接使用已构建的 dist（推荐）

```bash
# 1. 进入 dist 目录
cd dist/

# 2. 使用任意静态服务器启动
# 方式 1：Python（开发测试用）
python -m http.server 8081

# 方式 2：Node.js http-server
npx http-server -p 8081

# 方式 3：Nginx（生产环境，见下方部署章节）
# 将 dist/ 目录内容复制到 Nginx html 目录

# 前端运行在 http://localhost:8081
```

#### 方式 B：从源码重新构建

```bash
# 1. 进入前端源码目录
cd 前端主要代码/

# 2. 安装依赖
npm install

# 3. 开发模式运行（热更新）
npm run serve
# 默认运行在 http://localhost:8081

# 4. 生产构建
npm run build
# 构建产物生成在 dist/ 目录
```

#### 前端启动验证

打开浏览器访问 `http://localhost:8081`，应看到登录页面（紫色渐变背景，显示"在线课程管理系统"）。

---

## 生产环境部署

### 方案一：Nginx + JAR 分离部署（推荐）

这是生产环境推荐方案，前后端分离便于独立扩展和维护。

```
┌─────────────┐     ┌─────────────┐     ┌──────────┐
│   浏览器     │────▶│   Nginx     │────▶│  JAR:8080 │
│  (客户端)    │     │  (静态文件)  │     │  (API服务) │
└─────────────┘     └─────────────┘     └──────────┘
       ▲                   │                    │
       │                   ▼                    ▼
       │            ┌──────────┐         ┌──────────┐
       │            │   dist/  │         │  MySQL   │
       │            └──────────┘         └──────────┘
       └────────────────────────────────────┘
              /api/* 请求代理到后端
```

#### 步骤 1：部署后端 JAR

```bash
# 在服务器上创建部署目录
mkdir -p /opt/course-system/backend
cd /opt/course-system/backend

# 上传 JAR 文件
# scp target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar user@server:/opt/course-system/backend/

# 创建外部配置文件 application-prod.properties
cat > application-prod.properties << 'EOF'
spring.datasource.url=jdbc:mysql://localhost:3306/managesystem?useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=your_db_user
spring.datasource.password=your_db_password
server.port=8080
EOF

# 使用 systemd 管理服务
sudo cat > /etc/systemd/system/course-system.service << 'EOF'
[Unit]
Description=Online Course Management System
After=network.target mysql.service

[Service]
Type=simple
User=appuser
WorkingDirectory=/opt/course-system/backend
ExecStart=/usr/bin/java -jar /opt/course-system/backend/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar \
  --spring.config.location=file:/opt/course-system/backend/application-prod.properties
Restart=on-failure
RestartSec=10
StandardOutput=append:/opt/course-system/backend/app.log
StandardError=append:/opt/course-system/backend/app.log

[Install]
WantedBy=multi-user.target
EOF

# 启动服务
sudo systemctl daemon-reload
sudo systemctl enable course-system
sudo systemctl start course-system

# 检查状态
sudo systemctl status course-system
```

#### 步骤 2：部署前端到 Nginx

```bash
# 安装 Nginx（如未安装）
# CentOS/RHEL: sudo yum install nginx
# Ubuntu/Debian: sudo apt install nginx

# 部署静态文件
sudo cp -r dist/* /usr/share/nginx/html/course-system/

# 或直接替换默认站点
sudo cp -r dist/* /usr/share/nginx/html/
```

#### 步骤 3：配置 Nginx

```bash
sudo cat > /etc/nginx/conf.d/course-system.conf << 'EOF'
server {
    listen       80;
    server_name  your-domain.com;  # 替换为你的域名或 IP

    # 前端静态文件
    location / {
        root   /usr/share/nginx/html;
        index  index.html;
        try_files $uri $uri/ /index.html;  # Vue Router History 模式回退
    }

    # API 代理到后端
    location /api/ {
        # 如果前端通过 /api/ 前缀访问后端
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 静态资源缓存策略
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        root /usr/share/nginx/html;
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
EOF

# 测试 Nginx 配置
sudo nginx -t

# 重启 Nginx
sudo systemctl restart nginx
# 或 sudo nginx -s reload
```

#### 步骤 4：配置防火墙

```bash
# 开放 80 端口
sudo firewall-cmd --add-port=80/tcp --permanent
sudo firewall-cmd --reload
```

> ⚠️ **重要**：当前前端源码中 API 请求直接指向 `http://localhost:8080`。采用此方案部署时，需要**修改前端源码**，将所有 Axios 请求的 baseURL 改为 Nginx 代理地址，然后重新构建 `dist/`。

### 方案二：前后端合并部署（单 JAR）

将前端 `dist/` 的内容复制到 Spring Boot 的静态资源目录，打包成一个 JAR。

```bash
# 1. 将 dist/ 内容复制到 Spring Boot 的 static 目录
mkdir -p 后端主要代码/src/main/resources/static/
cp -r dist/* 后端主要代码/src/main/resources/static/

# 2. 重新构建 JAR
cd 后端主要代码/
mvn clean package -DskipTests

# 3. 部署单个 JAR
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar

# 前后端统一运行在 http://localhost:8080
# 访问 http://localhost:8080 即为前端页面
```

> ⚠️ 采用此方案时，前端 Axios 请求地址需改为相对路径或同源地址。

### 方案三：Docker 部署

```dockerfile
# Dockerfile（后端）
FROM openjdk:17-slim
WORKDIR /app
COPY target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar app.jar
COPY application-docker.properties application.properties
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```dockerfile
# Dockerfile（前端）
FROM nginx:alpine
COPY dist/ /usr/share/nginx/html/
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
```

```yaml
# docker-compose.yml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: your_password
      MYSQL_DATABASE: managesystem
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  backend:
    build:
      context: ./后端主要代码
      dockerfile: Dockerfile
    ports:
      - "8080:8080"
    depends_on:
      - mysql
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/managesystem
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: your_password

  frontend:
    build:
      context: .
      dockerfile: Dockerfile-nginx
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
```

```bash
# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

---

## 可用脚本

### 后端相关

```bash
# === 后端开发 ===

# 编译（跳过测试）
mvn clean compile -DskipTests

# 运行测试
mvn test

# 打包
mvn clean package -DskipTests

# 运行 JAR
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar

# 指定端口运行
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar --server.port=9090

# 使用外部配置
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar \
  --spring.config.location=file:/path/to/application.properties

# 后台运行（Linux）
nohup java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
```

### 前端相关

```bash
# === 前端开发 ===

# 安装依赖
cd 前端主要代码/
npm install

# 开发服务器（热更新）
npm run serve

# 生产构建
npm run build

# 构建产物预览
npx serve -s dist -l 8081

# 检查打包体积
npm run build -- --report
```

### 日常运维

```bash
# === 运维命令 ===

# 检查后端健康状态
curl http://localhost:8080/recommendCourse

# 查看后端进程
ps aux | grep spring-boot-mybats-quickstart

# 优雅停止后端
kill -15 $(pgrep -f spring-boot-mybats-quickstart)

# 查看后端日志（使用 systemd 时）
journalctl -u course-system -f

# Nginx 日志
tail -f /var/log/nginx/access.log
tail -f /var/log/nginx/error.log

# 数据库备份
mysqldump -u root -p managesystem > backup_$(date +%Y%m%d).sql

# 数据库恢复
mysql -u root -p managesystem < backup_20260101.sql
```

---

## 配置说明

### 后端配置（application.properties）

```properties
# 应用名称
spring.application.name=spring-boot-mybats-quickstart

# 数据库驱动
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# 数据库连接 URL（根据实际环境修改）
spring.datasource.url=jdbc:mysql://localhost:3306/managesystem?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8

# 数据库用户名（根据实际环境修改）
spring.datasource.username=root

# 数据库密码（根据实际环境修改）
spring.datasource.password=your_password_here

# 服务器端口
server.port=8080

# MyBatis SQL 日志（生产环境建议关闭）
mybatis.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl

# MyBatis 驼峰命名自动映射
mybatis.configuration.map-underscore-to-camel-case=true
```

### 多环境配置方案

```bash
# 创建不同环境的配置文件
application-dev.properties     # 开发环境
application-prod.properties    # 生产环境

# 启动时指定环境
java -jar app.jar --spring.profiles.active=prod
```

### 前端 API 地址配置

前端目前硬编码了后端地址 `http://localhost:8080`。发布生产环境前，建议：

1. 创建 `.env` 文件统一管理：
   ```
   VUE_APP_API_BASE_URL=http://localhost:8080
   ```

2. 在代码中使用环境变量：
   ```javascript
   axios.get(`${process.env.VUE_APP_API_BASE_URL}/recommendCourse`)
   ```

3. 构建时指定：
   ```bash
   VUE_APP_API_BASE_URL=https://api.your-domain.com npm run build
   ```

---

## API 接口概览

所有接口基础地址：`http://localhost:8080`

### 认证模块

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/login` | 用户登录 |
| POST | `/register` | 用户注册 |

### 课程模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/recommendCourse` | 获取全部课程 |
| GET | `/searchCourse?courseName=` | 按名称搜索课程 |
| GET | `/releaseLesson` | 获取已发布课程及章节树 |
| POST | `/releaseLessonInsert` | 新增课程 |
| POST | `/editcourse` | 编辑课程 |
| POST | `/deleteCourse` | 删除课程及章节 |

### 教学班模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/class` | 获取全部教学班 |
| GET | `/searchClass?classId=` | 按ID搜索教学班 |
| POST | `/createClass` | 创建教学班 |
| GET | `/deleteClass?classId=` | 删除教学班 |

### 选课模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/studentClass?userId=` | 获取学生已选班级 |
| GET | `/studentSelectClass` | 学生选课 |
| GET | `/studentDropClass` | 学生退课 |

### 成绩模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/grade` | 获取全部成绩 |
| GET | `/searchGrade?dataContent=&style=` | 按维度搜索成绩 |
| POST | `/scoreUpdate` | 更新学生成绩 |

### 作业模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/homework` | 获取全部作业 |
| POST | `/homeworkCreate` | 创建作业 |
| POST | `/homeworkUpdate` | 更新作业 |
| GET | `/homeworkDelete?homeworkId=` | 删除作业 |
| GET | `/homeworkByClassId?classId=` | 按班级获取作业 |
| POST | `/homeworkSubmit` | 学生提交作业 |

### 其他

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/department` | 获取院系列表 |
| POST | `/userUpdate` | 更新用户信息 |
| POST | `/upload` | 文件上传 |

### 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

| code | 含义 |
|------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 认证失败 |
| 500 | 服务器内部错误 |

---

## 常见问题

### 1. 启动后端 JAR 后，访问接口返回 500 错误？

检查 MySQL 服务是否已启动，数据库 `managesystem` 是否已创建，`application.properties` 中的数据库用户名和密码是否正确。

```bash
# 检查 MySQL 状态
sudo systemctl status mysql

# 测试数据库连接
mysql -u root -p -e "SHOW DATABASES;"
```

### 2. 前端页面打开后，出现 CORS 跨域错误？

后端已配置 `@CrossOrigin(origins = "http://localhost:8081")`，请确保：
- 前端运行在 `localhost:8081`
- 如果使用其他端口或域名，需修改后端 `RequestController.java` 中的 `@CrossOrigin` 注解

### 3. 登录成功但跳转异常？

检查登录接口返回的 `roleType` 字段：
- `roleType=1`（字符串）→ 跳转学生端 `/studentUI`
- `roleType="1"` 或 `roleType=2/3` → 跳转教师端 `/naive`

### 4. 教师创建课程后看不到？

发布课程页面仅显示当前登录教师创建的课程（按 `teacherId` 过滤）。确保登录用户 `userId` 与课程创建时的 `userId` 一致。

### 5. 如何修改前端请求的后端地址？

当前前端在 30+ 处硬编码了 `http://localhost:8080`，需要全局搜索替换：

```bash
# 在 前端主要代码/ 目录下执行
grep -r "localhost:8080" --include="*.vue" --include="*.js" .
```

建议改为使用环境变量统一管理。

### 6. 生产环境部署后发现页面无法访问？

检查 Nginx 配置中 `try_files $uri $uri/ /index.html` 是否正确（Vue Hash 路由模式通常不需要，但如果用的是 History 模式则需要）。

---

## 许可证

本项目仅供学习和教育用途。

---

*最后更新：2026年6月10日*
