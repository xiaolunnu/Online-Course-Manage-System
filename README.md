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
- [前端 API 地址配置](#前端-api-地址配置)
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
| **HTTP 客户端** | Axios（统一封装 + 拦截器） | 1.x |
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
├── schema.sql                               # 📄 数据库建表 DDL（含种子数据）
├── application-template.properties          # 📄 后端生产环境配置模板
├── README.md                                # 📄 本文档
├── 系统文档.md                              # 📄 详细技术文档
│
├── 后端主要代码/                            # Spring Boot 源代码
│   ├── java/com/njnu/
│   │   ├── SpringBootMybatsQuickstartApplication.java
│   │   ├── Controller/
│   │   │   ├── LoginController.java         # 登录接口
│   │   │   ├── RegisterController.java      # 注册接口
│   │   │   └── RequestController.java       # 核心业务接口（30+ API）
│   │   ├── Service/                         # 业务逻辑层（7个）
│   │   ├── Mapper/                          # MyBatis 数据访问层（7个）
│   │   └── Pojo/                            # 实体/DTO/VO（15个类）
│   └── resources/
│       └── application.properties            # 默认配置
│
├── 前端主要代码/                            # Vue 3 源代码
│   ├── .env                                 # 开发环境变量
│   ├── .env.production                      # 生产环境变量模板
│   ├── main.js                              # 入口文件
│   ├── App.vue                              # 根组件
│   ├── router/index.js                      # 路由配置（17条路由）
│   ├── utils/
│   │   ├── api.js                           # 🌟 统一 HTTP 模块（axios 封装 + 拦截器）
│   │   └── responseAdapter.js              # 响应适配工具
│   └── views/
│       ├── LogIn.vue                        # 登录页
│       ├── RegisterView.vue                 # 注册页
│       ├── Element/
│       │   ├── NaiveUI.vue                  # 教师端主布局
│       │   └── NaiveStudentUI.vue           # 学生端主布局
│       ├── meaus/                           # 教师端功能页（7个）
│       │   ├── ChooseLessonView.vue         # 课程浏览
│       │   ├── ChooseClassView.vue          # 班级浏览
│       │   ├── ReleaseLessonView.vue        # 课程管理
│       │   ├── ReleaseClassView.vue         # 班级管理
│       │   ├── GradeView.vue                # 成绩管理
│       │   ├── HomeworkView.vue             # 作业管理
│       │   └── SingInView.vue               # 成绩打分
│       └── studentMeaus/                    # 学生端功能页（5个）
│           ├── StudentChooseLesson.vue      # 课程浏览
│           ├── StudentChooseClass.vue       # 选班/退班
│           ├── StudentClass.vue             # 我的班级
│           ├── StudentGrade.vue             # 我的成绩
│           └── StudentHomework.vue          # 作业提交
│
├── dist/                                    # 🚀 前端可部署文件（Vue CLI 构建产物）
│   ├── index.html
│   ├── favicon.ico
│   ├── css/                                 # 样式文件
│   └── js/                                  # JS bundle
│
└── target/                                  # 🚀 后端可部署文件（Maven 构建产物）
    └── spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar  # 可执行 fat JAR
```

---

## 环境要求

| 软件 | 最低版本 | 说明 |
|------|----------|------|
| **JDK** | 17+ | 运行 Spring Boot JAR |
| **MySQL** | 8.0+ | 数据库服务 |
| **Maven** | 3.6+ | 后端构建（仅源码构建时需要） |
| **Node.js** | 18+ | 前端构建和开发运行 |
| **Nginx** | 1.18+ | 生产环境前端反向代理（可选） |

---

## 快速开始

以下步骤将在本地开发环境启动完整系统（前端 `localhost:8081` + 后端 `localhost:8080`）。

### 1. 数据库准备

```bash
# 1. 登录 MySQL
mysql -u root -p

# 2. 执行建表脚本（包含建库、建表、种子数据）
SOURCE schema.sql;

# 3. 验证
mysql -u root -p -e "USE managesystem; SHOW TABLES;"
```

`schema.sql` 脚本包含：
- 9 张表的完整 DDL（含注释、索引、外键）
- 10 条默认院系数据
- 1 个默认管理员账号（admin / admin123）

### 2. 后端部署

#### 方式 A：直接运行已构建的 JAR

```bash
# 1. 复制配置模板并修改密码
cp application-template.properties application-prod.properties
# 编辑 application-prod.properties，修改数据库密码

# 2. 启动 JAR
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar \
  --spring.config.location=file:./application-prod.properties

# 后端运行在 http://localhost:8080
```

#### 方式 B：从源码重新构建

```bash
cd 后端主要代码/

# 修改 application.properties 中的数据库密码
# 然后构建
mvn clean package -DskipTests

# 运行
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar
```

#### 后端启动验证

```bash
curl http://localhost:8080/recommendCourse
# 预期: {"code":200,"message":"操作成功","data":[...]}
```

### 3. 前端部署

#### 方式 A：直接使用已构建的 dist/（本地测试）

```bash
cd dist/

# Python
python -m http.server 8081

# 或 Node.js
npx http-server -p 8081

# 访问 http://localhost:8081
```

> ⚠️ **注意**：预构建的 `dist/` 中 API 地址指向 `http://localhost:8080`。如果后端地址不同，需重新构建（见下方说明）。

#### 方式 B：从源码运行（开发模式）

```bash
cd 前端主要代码/
npm install
npm run serve
# 开发服务器运行在 http://localhost:8081（支持热更新）
```

#### 方式 C：从源码构建生产版本

```bash
cd 前端主要代码/
npm install

# 使用默认 API 地址构建
npm run build

# 或指定自定义 API 地址
VUE_APP_API_BASE_URL=https://api.your-domain.com npm run build

# 构建产物在 dist/ 目录
```

---

## 生产环境部署

### 方案一：Nginx + JAR 分离部署（推荐）

```
┌─────────┐     ┌─────────────────┐     ┌──────────────┐
│  浏览器  │────▶│  Nginx (80端口)  │────▶│  JAR (8080)   │
│  客户端  │     │  静态文件: dist/  │     │  API 服务     │
└─────────┘     └─────────────────┘     └──────────────┘
                                                │
                                                ▼
                                         ┌──────────┐
                                         │  MySQL   │
                                         └──────────┘
```

#### 步骤 1：初始化数据库

```bash
mysql -u root -p < schema.sql
```

#### 步骤 2：部署后端

```bash
mkdir -p /opt/course-system/backend
cd /opt/course-system/backend

# 上传 JAR 和配置模板
cp target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar /opt/course-system/backend/
cp application-template.properties /opt/course-system/backend/application-prod.properties

# 编辑密码
vim application-prod.properties

# 创建 systemd 服务
sudo cat > /etc/systemd/system/course-system.service << 'EOF'
[Unit]
Description=Online Course Management System
After=network.target mysql.service

[Service]
Type=simple
User=appuser
WorkingDirectory=/opt/course-system/backend
ExecStart=/usr/bin/java -jar spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar \
  --spring.config.location=file:/opt/course-system/backend/application-prod.properties
Restart=on-failure
RestartSec=10
StandardOutput=append:/opt/course-system/backend/app.log
StandardError=append:/opt/course-system/backend/app.log

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable --now course-system
sudo systemctl status course-system
```

#### 步骤 3：重新构建前端（指定生产 API 地址）

```bash
cd 前端主要代码/
npm install
VUE_APP_API_BASE_URL=http://YOUR_SERVER_IP:8080 npm run build
# 新 dist/ 生成在项目根目录
```

> 如果使用 Nginx 反向代理，可将 API 地址设为空字符串 `""` 使用相对路径，或设置 Nginx 代理前缀。

#### 步骤 4：部署前端到 Nginx

```bash
sudo cp -r dist/* /usr/share/nginx/html/

sudo cat > /etc/nginx/conf.d/course-system.conf << 'EOF'
server {
    listen       80;
    server_name  your-domain.com;

    # 前端静态文件
    location / {
        root   /usr/share/nginx/html;
        index  index.html;
        try_files $uri $uri/ /index.html;
    }

    # API 反向代理（可选：如果前端使用相对路径 + /api 前缀）
    location /api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }

    # 静态资源长期缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2)$ {
        root /usr/share/nginx/html;
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
EOF

sudo nginx -t && sudo systemctl reload nginx
```

#### 步骤 5：防火墙

```bash
sudo firewall-cmd --add-port=80/tcp --permanent
sudo firewall-cmd --reload
```

---

### 方案二：前后端合并部署（单 JAR）

```bash
# 1. 构建前端（使用同源策略，API 地址留空或相对路径）
cd 前端主要代码/
VUE_APP_API_BASE_URL= npm run build

# 2. 复制 dist 到 Spring Boot 静态资源目录
mkdir -p ../后端主要代码/src/main/resources/static/
cp -r dist/* ../后端主要代码/src/main/resources/static/

# 3. 构建统一 JAR
cd ../后端主要代码/
mvn clean package -DskipTests

# 4. 部署
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar

# 前后端统一在 http://localhost:8080
```

---

### 方案三：Docker 部署

项目根目录创建以下文件：

**Dockerfile（后端）**：
```dockerfile
FROM openjdk:17-slim
WORKDIR /app
COPY target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar app.jar
COPY application-template.properties application.properties
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**docker-compose.yml**：
```yaml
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
      - ./schema.sql:/docker-entrypoint-initdb.d/schema.sql
      - mysql_data:/var/lib/mysql

  backend:
    build:
      context: ./后端主要代码
      dockerfile: ../Dockerfile
    ports:
      - "8080:8080"
    depends_on:
      - mysql
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/managesystem
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: your_password

  frontend:
    image: nginx:alpine
    ports:
      - "80:80"
    volumes:
      - ./dist:/usr/share/nginx/html:ro
    depends_on:
      - backend

volumes:
  mysql_data:
```

```bash
docker-compose up -d
```

---

## 前端 API 地址配置

项目已实现 API 地址的集中管理和环境变量配置。**不再需要在代码中硬编码后端地址**。

### 配置文件

| 文件 | 用途 |
|------|------|
| `前端主要代码/.env` | 开发环境，默认 `http://localhost:8080` |
| `前端主要代码/.env.production` | 生产环境模板，构建前修改 |
| `前端主要代码/utils/api.js` | 统一 HTTP 模块（axios 实例 + 请求/响应拦截器） |

### api.js 功能

```javascript
// 所有视图统一导入此模块
import api from '@/utils/api'

// 自动从环境变量读取 baseURL
const api = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080',
  timeout: 15000
})

// 请求拦截器：自动附加 Bearer Token
// 响应拦截器：统一处理 401 等错误
```

### 构建时指定 API 地址

```bash
# 开发环境（使用 .env）
npm run serve

# 生产构建 — 方式 1：修改 .env.production 后构建
vim .env.production   # 修改 VUE_APP_API_BASE_URL
npm run build

# 生产构建 — 方式 2：命令行直接指定
VUE_APP_API_BASE_URL=https://api.your-domain.com npm run build

# 生产构建 — 方式 3：使用 Nginx 反向代理（设为空字符串）
VUE_APP_API_BASE_URL= npm run build
```

### 部署场景对应配置

| 部署方式 | VUE_APP_API_BASE_URL 设置 |
|----------|--------------------------|
| 本地开发（前后端分离） | `http://localhost:8080` |
| 生产 — 前后端分离，直连后端 | `http://SERVER_IP:8080` |
| 生产 — Nginx 反向代理，无 /api 前缀 | `http://SERVER_IP` 或留空 |
| 生产 — Nginx 反向代理，/api 前缀 | `http://SERVER_IP`（请求时加 /api） |
| 生产 — 前后端合并单 JAR | 留空 `""`（同源请求） |

---

## 可用脚本

### 后端相关

```bash
# 编译（跳过测试）
mvn clean compile -DskipTests

# 打包
mvn clean package -DskipTests

# 运行 JAR（使用外部配置）
java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar \
  --spring.config.location=file:./application-prod.properties

# 后台运行（Linux）
nohup java -jar target/spring-boot-mybats-quickstart-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
```

### 前端相关

```bash
cd 前端主要代码/

# 安装依赖
npm install

# 开发服务器（热更新）
npm run serve

# 生产构建（指定 API 地址）
VUE_APP_API_BASE_URL=http://your-server:8080 npm run build

# 构建产物预览
npx serve -s dist -l 8081
```

### 日常运维

```bash
# 检查后端健康
curl http://localhost:8080/recommendCourse

# 查看后端进程
ps aux | grep spring-boot-mybats-quickstart

# 优雅停止
kill -15 $(pgrep -f spring-boot-mybats-quickstart)

# 查看日志
journalctl -u course-system -f

# 数据库备份
mysqldump -u root -p managesystem > backup_$(date +%Y%m%d).sql

# 数据库恢复
mysql -u root -p managesystem < backup_20260101.sql
```

---

## 配置说明

### 后端配置要点

| 配置项 | 说明 |
|--------|------|
| `spring.datasource.url` | 数据库连接，生产环境建议加 `useSSL=true` |
| `spring.datasource.password` | **必须修改**，建议通过外部配置文件传入 |
| `server.port` | 默认 8080 |
| `mybatis.configuration.log-impl` | 生产环境建议注释掉以关闭 SQL 日志 |

### 外部配置文件

项目根目录提供了 `application-template.properties` 模板：

```bash
# 复制并修改
cp application-template.properties application-prod.properties
vim application-prod.properties

# 启动时加载
java -jar app.jar --spring.config.location=file:./application-prod.properties
```

---

## API 接口概览

所有接口基础地址：`http://localhost:8080`

### 认证模块

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/login` | 用户登录，返回 token + userInfo |
| POST | `/register` | 用户注册 |

### 课程模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/recommendCourse` | 获取全部课程 |
| GET | `/searchCourse?courseName=` | 按名称搜索课程 |
| GET | `/releaseLesson` | 获取已发布课程及章节树 |
| POST | `/releaseLessonInsert` | 新增课程（含章节） |
| POST | `/editcourse` | 编辑课程 |
| POST | `/deleteCourse` | 删除课程及章节 |

### 教学班模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/class` | 获取全部教学班 |
| GET | `/searchClass?classId=` | 按 ID 搜索教学班 |
| POST | `/createClass` | 创建教学班 |
| GET | `/deleteClass?classId=` | 删除教学班 |

### 选课模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/studentClass?userId=` | 获取学生已选班级 |
| GET | `/studentSelectClass?userId=&classId=` | 学生选课（报名人数 +1） |
| GET | `/studentDropClass?userId=&classId=` | 学生退课（报名人数 -1） |

### 成绩模块

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/grade` | 获取全部成绩 |
| GET | `/searchGrade?dataContent=&style=` | 按维度搜索（studentName/schoolNumber/classId） |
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
  "data": { }
}
```

| code | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 认证失败 |
| 500 | 服务器错误 |

---

## 常见问题

### 1. 后端启动后访问接口返回 500？

检查 MySQL 是否运行，`schema.sql` 是否已导入，密码是否正确。

```bash
sudo systemctl status mysql
mysql -u root -p -e "USE managesystem; SHOW TABLES;"
```

### 2. CORS 跨域错误？

后端 `@CrossOrigin(origins = "http://localhost:8081")`。如果前端使用其他端口/域名，需修改所有 Controller 中的注解，或使用 Nginx 反向代理统一域名。

### 3. 前端如何切换后端 API 地址？

```bash
# 修改 .env.production 中的地址后重新构建
VUE_APP_API_BASE_URL=http://NEW_ADDRESS:8080 npm run build
```

详见 [前端 API 地址配置](#前端-api-地址配置) 章节。

### 4. 教师创建的课程看不到？

发布课程页面按 `teacherId` 过滤，只显示当前登录教师创建的课程。

### 5. 默认管理员账号？

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员(3) |

`schema.sql` 中已包含此种子数据。

---

## 许可证

本项目仅供学习和教育用途。

---

*最后更新：2026年6月10日*
