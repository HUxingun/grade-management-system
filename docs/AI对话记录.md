# AI 对话记录

> 本文档记录使用 AI 辅助完成「大学成绩管理系统」课程设计的过程，供提交材料使用。
>
> - 使用工具：Trae（AI 编程助手）
> - 对话起始时间：2026-12-28
> - 记录范围：从项目需求确认开始，后续对话持续追加

---

## 一、需求确认

### 用户

> 一、题目（每人选择一个题目独立完成）
> 1、大学成绩管理系统
> 2、计算机学科在线作业系统
>
> 二、要求
> 1、使用 Spring Boot 4 + Vue 3
> 2、系统需适配高校教学场景，满足大学实际业务使用需求
> 3、需准备足够覆盖核心业务流程的测试数据，包含多角色、多专业、多班级、多课程的全量业务记录，支撑系统各功能场景的演示与验证
> 4、系统需遵循现代 Web 应用的交互设计规范，具备响应式布局与友好的用户操作体验
> 5、源代码上传至 Github
> 6、项目部署在 Docker 中演示
>
> 三、提交材料
> 1、项目源代码：整个项目目录，确保可正常编译运行，SpringBoot 项目不包含 target 目录，vue 项目不包含 node_modules 目录；以及数据库建表语句和测试数据的 SQL 脚本，以压缩包的形式（小于 2M）。
> 2、设计报告（word 文档）
> 3、若使用 AI，则需要说明使用了何种 AI，用于完成什么功能，并提交与 AI 的对话（markdown 格式）。
>
> 先一步一步来，项目选大学成绩管理系统，先完成项目后验收项目验证数据库联通性上传 github，数据库用 MySQL
> 并且将我现在开始包括之后的对话保存为 .md 文档

### AI 执行要点

1. 确认本机环境：JDK 25、Maven 3.9.6、Node.js 24、MySQL 8.0.41（3306 端口）。
2. 确认数据库账号：`sa / ABCD1379`，实际连接成功。
3. 确认 Spring Boot 4 的依赖坐标：`spring-boot-starter-webmvc`、`spring-boot-starter-data-jpa` 等，版本 4.2.1。

---

## 二、项目搭建

### 用户

> （确认数据库账号与 Docker 处理方式）

### AI 执行要点

1. 创建独立目录 `grade-management-system`，不影响已有项目。
2. 后端采用分层结构：
   - entity：User、Major、Clazz、Student、Teacher、Course、CourseOffering、Grade
   - repository：8 个 Spring Data JPA 接口
   - service：AuthService、MajorService、ClazzService、StudentService、TeacherService、CourseService、OfferingService、GradeService、StatsService
   - controller：9 个 REST 控制器
   - security：JwtUtil、JwtInterceptor、UserContext、@RequireRole
   - common：统一响应、分页、业务异常、全局异常处理
3. 认证方案：JWT + 拦截器 + BCrypt 密码加密，未引入完整 Spring Security 过滤器链，降低课程设计复杂度。
4. 成绩规则：总评 = 平时 × 30% + 考试 × 70%，绩点 = (总评 − 50) / 10，低于 60 记 0。
5. 编写 `db/schema.sql` 建表脚本与 `db/data.sql` 测试数据脚本。
6. 生成测试数据：4 个专业、8 个班级、120 名学生、12 名教师、24 门课程、96 个教学班、1366 条成绩，全部账号密码为 123456（BCrypt 加密）。
7. 前端采用 Vue 3 + Vite + Element Plus + Pinia + Vue Router + ECharts，共 11 个页面：
   - 登录、数据看板、专业管理、班级管理、学生管理、教师管理、课程管理、开课管理、成绩录入、我的成绩、个人中心
8. 编写 Dockerfile、Nginx 配置与 docker-compose.yml。

---

## 三、数据库联通性验证

### AI 执行要点

1. 执行 `schema.sql` 与 `data.sql`，导入成功。
2. 数据量核对：

```
majors  classes  students  teachers  courses  offerings  grades  users
4       8        120       12        24       96         1366    133
```

3. 启动后端后访问 `/api/health`：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "service": "grade-management-system",
    "database": "connected",
    "check": 1,
    "studentCount": 120
  }
}
```

4. 接口联调结果：
   - 管理员登录成功，看板返回学生 120、教师 12、课程 24、教学班 96、平均分 75.4、及格率 89.7%
   - 教师登录成功，返回 2 个教学班，名单 15 人
   - 学生登录成功，成绩单 GPA 3.11、已修学分 41.5/45.5
   - 成绩保存成功：平时 88、考试 91 → 总评 90.1、绩点 4.01
   - 未登录访问受保护接口返回 401，学生访问管理员接口返回 403

---

## 四、前端与联调

### AI 执行要点

1. `npm install`、`npm run build` 均成功。
2. 浏览器验证：
   - admin / 123456 登录后，数据看板显示学生总数 120
   - 学生管理页显示 120 条记录，含学号、姓名、班级、专业等列
   - 教师 T2015001 登录后，成绩录入页加载 15 名学生，提供平时成绩、考试成绩输入框与保存按钮

---

## 五、版本管理与部署准备

### 用户

> 一、题目（每人选择一个题目独立完成）……项目选大学成绩管理系统，先完成项目后验收项目验证数据库联通性上传 github，数据库用 MySQL

### AI 执行要点

1. 在 `grade-management-system` 目录初始化 Git 仓库，完成首次提交（89 个文件，源码约 0.4 MB）。
2. `.gitignore` 已排除 `backend/target`、`frontend/node_modules`、`frontend/dist`，满足提交要求。
3. 已编写 `backend/Dockerfile`（Maven 多阶段构建）、`frontend/Dockerfile`（Node 构建 + Nginx 托管）、`frontend/nginx.conf` 与 `docker-compose.yml`。

### AI 处理

- 完成项目源代码的本地 Git 提交。
- 暂不配置 GitHub 远程仓库，待项目容器化验证通过后统一推送。

---

## 六、容器化部署验证

### 用户

> 好的，直接执行部署验证吧

### AI 执行要点

1. 在项目目录执行 `docker compose up -d --build`，完成镜像构建并启动三个容器。
2. 容器状态：`gms-mysql` 映射 3307→3306（healthy）、`gms-backend` 映射 8080、`gms-frontend` 映射 8081→80。
3. 数据库连通性：`/api/health` 返回 `database: connected`，学生数 120。
4. 容器内数据核对：专业 5、班级 8、学生 120、教师 12、课程 24、教学班 96、成绩 1366、账号 133。
5. 权限验证：未携带令牌访问 `/api/students` 返回 401；学生角色访问 `/api/teachers` 返回 403。
6. 角色验证：教师 `T2015001` 登录后身份为 TEACHER，可查询本人教学班；管理员登录后仪表盘统计正常。
7. 页面验证：浏览器访问 `http://localhost:8081`，`admin / 123456` 登录成功跳转 `/dashboard`，看板显示学生 120、教师 12、课程 24、教学班 96、平均分 75.4、及格率 89.7%。

---

## 七、说明

- AI 用于：需求拆解、数据库设计、后端接口与业务代码编写、前端页面编写、测试数据生成、联调验证、Docker 配置和文档编写。
- 全部代码经本地实际编译、启动与接口验证，非仅生成未运行。
- 容器化部署已在本地实际执行并通过验证。
