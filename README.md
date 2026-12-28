# 大学成绩管理系统

基于 Spring Boot 4 + Vue 3 + MySQL 的高校成绩管理系统，实现管理员、教师、学生三种角色的成绩管理业务。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Spring Boot 4.2.1、Spring MVC、Spring Data JPA、Hibernate、JWT、BCrypt |
| 前端 | Vue 3、Vite 7、Vue Router、Pinia、Element Plus、ECharts、Axios |
| 数据库 | MySQL 8.0、HikariCP 连接池 |
| 部署 | Docker、Docker Compose、Nginx |
| 构建 | Maven 3.9、Node.js 22+、JDK 21+ |

## 功能说明

### 管理员

- 数据看板：学生数、教师数、课程数、教学班数、平均分、及格率
- 专业、班级、学生、教师、课程、教学班的增删改查
- 学生、教师新增时自动创建登录账号（初始密码 123456）
- 查看任意学生成绩单

### 教师

- 查看本人授课的教学班
- 按教学班录入平时成绩与考试成绩，自动计算总评与绩点
- 查看课程成绩统计（平均分、最高分、最低分、及格率、分数段分布）

### 学生

- 查看本人成绩单、GPA、已获学分
- 按学期筛选成绩

### 成绩规则

- 总评 = 平时成绩 × 30% + 考试成绩 × 70%
- 绩点：总评低于 60 为 0；否则为 (总评 − 50) / 10，最高 5.0
- GPA = Σ(课程学分 × 绩点) / Σ课程学分

## 目录结构

```
grade-management-system/
├─ backend/                      Spring Boot 后端
│  ├─ src/main/java/com/example/gms/
│  │  ├─ common/                 统一响应与异常处理
│  │  ├─ config/                 跨域、拦截器、密码加密
│  │  ├─ controller/             9 个 REST 控制器
│  │  ├─ dto/                    请求与响应对象
│  │  ├─ entity/                 8 个实体类
│  │  ├─ repository/             Spring Data JPA 接口
│  │  ├─ security/               JWT 与用户上下文
│  │  └─ service/                9 个业务服务
│  ├─ src/main/resources/application.yml
│  └─ Dockerfile
├─ frontend/                     Vue 3 前端
│  ├─ src/api/                   Axios 封装与接口定义
│  ├─ src/layout/                主框架布局
│  ├─ src/router/                路由与权限守卫
│  ├─ src/stores/                Pinia 用户状态
│  ├─ src/views/                 11 个页面
│  ├─ Dockerfile
│  └─ nginx.conf
├─ db/
│  ├─ schema.sql                 建表语句
│  └─ data.sql                   测试数据
└─ docker-compose.yml
```

## 快速开始（本机运行）

### 1. 初始化数据库

```bash
mysql -usa -p --default-character-set=utf8mb4 -e "source db/schema.sql"
mysql -usa -p --default-character-set=utf8mb4 -e "source db/data.sql"
```

数据库默认配置在 `backend/src/main/resources/application.yml`，可通过环境变量覆盖：

| 变量 | 默认值 |
| --- | --- |
| DB_URL | jdbc:mysql://localhost:3306/grade_management?... |
| DB_USERNAME | sa |
| DB_PASSWORD | ABCD1379 |
| SERVER_PORT | 8080 |

### 2. 启动后端

```bash
cd backend
mvn clean package -DskipTests
java -jar target/grade-management-backend.jar
```

或直接运行 `GradeManagementApplication`。

数据库连通性检查：`http://localhost:8080/api/health`

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`。

前端开发服务器已配置 `/api` 代理到 `http://localhost:8080`。

## Docker 部署

```bash
docker compose up -d --build
```

| 服务 | 地址 |
| --- | --- |
| 前端 | http://localhost:8081 |
| 后端 | http://localhost:8080 |
| MySQL | localhost:3307（容器内 3306） |

MySQL 容器首次启动时自动执行 `db/schema.sql` 与 `db/data.sql`。

## 测试账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | 123456 |
| 教师 | T2015001 | 123456 |
| 学生 | 2022010101 | 123456 |

> 所有教师、学生的登录账号为工号或学号，密码统一为 123456。

## 测试数据规模

| 数据 | 数量 |
| --- | --- |
| 专业 | 4 |
| 班级 | 8 |
| 学生 | 120 |
| 教师 | 12 |
| 课程 | 24 |
| 教学班 | 96（8 班 × 3 学期 × 4 门） |
| 成绩 | 1366 |

覆盖计算机科学与技术、软件工程、数据科学与大数据技术、人工智能四个专业，2022—2024 三个年级。

## 主要接口

| 方法 | 路径 | 说明 | 角色 |
| --- | --- | --- | --- |
| POST | /api/auth/login | 登录 | 公开 |
| GET | /api/auth/me | 当前用户 | 登录用户 |
| PUT | /api/auth/password | 修改密码 | 登录用户 |
| GET | /api/health | 服务与数据库健康检查 | 公开 |
| GET/POST/PUT/DELETE | /api/majors | 专业管理 | 管理员 |
| GET/POST/PUT/DELETE | /api/classes | 班级管理 | 管理员 |
| GET/POST/PUT/DELETE | /api/students | 学生管理 | 管理员 |
| GET/POST/PUT/DELETE | /api/teachers | 教师管理 | 管理员 |
| GET/POST/PUT/DELETE | /api/courses | 课程管理 | 管理员 |
| GET/POST/PUT/DELETE | /api/offerings | 教学班管理 | 管理员 |
| GET | /api/grades/offering/{id} | 成绩名单 | 管理员、教师 |
| POST | /api/grades/offering/{id} | 批量保存成绩 | 管理员、教师 |
| GET | /api/grades/mine | 本人成绩单 | 学生 |
| GET | /api/grades/student/{id} | 指定学生成绩单 | 管理员、教师 |
| GET | /api/stats/dashboard | 全局统计 | 登录用户 |
| GET | /api/stats/offering/{id} | 教学班统计 | 管理员、教师 |

统一响应格式：

```json
{ "code": 200, "message": "success", "data": {} }
```

## 安全设计

- 登录成功后签发 JWT，前端通过 `Authorization: Bearer <token>` 访问接口
- 拦截器统一校验令牌并写入线程上下文，请求结束后清理
- `@RequireRole` 注解按角色限制接口访问
- 密码使用 BCrypt 加密存储
- 教师只能操作本人授课的教学班成绩，学生只能查看本人成绩
