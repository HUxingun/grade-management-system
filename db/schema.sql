-- ============================================================
-- 大学成绩管理系统 数据库建表脚本
-- 数据库：MySQL 8.0
-- 执行方式：mysql -u<user> -p --default-character-set=utf8mb4 < schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS grade_management
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE grade_management;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS grade;
DROP TABLE IF EXISTS course_offering;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS clazz;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS major;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- 系统账号
CREATE TABLE sys_user (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(50) NOT NULL COMMENT '登录账号',
    password   VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    role       VARCHAR(20) NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
    real_name  VARCHAR(50)          DEFAULT NULL COMMENT '姓名',
    status     TINYINT              DEFAULT 1 COMMENT '1 启用，0 停用',
    created_at DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统账号';

-- 专业
CREATE TABLE major (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    major_code  VARCHAR(20)  NOT NULL COMMENT '专业代码',
    major_name  VARCHAR(100) NOT NULL COMMENT '专业名称',
    college     VARCHAR(100)          DEFAULT NULL COMMENT '所属学院',
    duration    INT                   DEFAULT 4 COMMENT '学制（年）',
    degree_type VARCHAR(20)           DEFAULT '工学学士' COMMENT '学位类型',
    PRIMARY KEY (id),
    UNIQUE KEY uk_major_code (major_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业';

-- 班级
CREATE TABLE clazz (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    class_code  VARCHAR(30)  NOT NULL COMMENT '班级编号',
    class_name  VARCHAR(100) NOT NULL COMMENT '班级名称',
    major_id    BIGINT       NOT NULL COMMENT '所属专业',
    grade_year  INT                   DEFAULT NULL COMMENT '年级',
    counselor   VARCHAR(50)           DEFAULT NULL COMMENT '辅导员',
    PRIMARY KEY (id),
    UNIQUE KEY uk_class_code (class_code),
    KEY idx_clazz_major (major_id),
    CONSTRAINT fk_clazz_major FOREIGN KEY (major_id) REFERENCES major (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '班级';

-- 教师
CREATE TABLE teacher (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    teacher_no VARCHAR(30) NOT NULL COMMENT '工号',
    name       VARCHAR(50) NOT NULL COMMENT '姓名',
    title      VARCHAR(30)          DEFAULT NULL COMMENT '职称',
    college    VARCHAR(100)         DEFAULT NULL COMMENT '所属学院',
    phone      VARCHAR(20)          DEFAULT NULL,
    email      VARCHAR(100)         DEFAULT NULL,
    user_id    BIGINT               DEFAULT NULL COMMENT '关联账号',
    PRIMARY KEY (id),
    UNIQUE KEY uk_teacher_no (teacher_no),
    KEY idx_teacher_user (user_id),
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教师';

-- 学生
CREATE TABLE student (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    student_no  VARCHAR(30) NOT NULL COMMENT '学号',
    name        VARCHAR(50) NOT NULL COMMENT '姓名',
    gender      VARCHAR(10)          DEFAULT NULL COMMENT '性别',
    birth_date  DATE                 DEFAULT NULL COMMENT '出生日期',
    clazz_id    BIGINT      NOT NULL COMMENT '所属班级',
    enroll_year INT                  DEFAULT NULL COMMENT '入学年份',
    phone       VARCHAR(20)          DEFAULT NULL,
    email       VARCHAR(100)         DEFAULT NULL,
    status      TINYINT              DEFAULT 1 COMMENT '1 在读，0 离校',
    user_id     BIGINT               DEFAULT NULL COMMENT '关联账号',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_no (student_no),
    KEY idx_student_clazz (clazz_id),
    KEY idx_student_user (user_id),
    CONSTRAINT fk_student_clazz FOREIGN KEY (clazz_id) REFERENCES clazz (id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '学生';

-- 课程
CREATE TABLE course (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    course_code VARCHAR(30)  NOT NULL COMMENT '课程代码',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    credit      DECIMAL(3, 1) NOT NULL COMMENT '学分',
    hours       INT                   DEFAULT NULL COMMENT '学时',
    course_type VARCHAR(20)           DEFAULT NULL COMMENT '必修/选修/限选',
    college     VARCHAR(100)          DEFAULT NULL COMMENT '开课学院',
    PRIMARY KEY (id),
    UNIQUE KEY uk_course_code (course_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '课程';

-- 教学班（开课记录）
CREATE TABLE course_offering (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    course_id  BIGINT      NOT NULL,
    teacher_id BIGINT      NOT NULL,
    clazz_id   BIGINT      NOT NULL,
    semester   VARCHAR(30) NOT NULL COMMENT '学期，例如 2025-2026-1',
    exam_type  VARCHAR(20)          DEFAULT '考试' COMMENT '考试/考查',
    classroom  VARCHAR(50)          DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_offering_course (course_id),
    KEY idx_offering_teacher (teacher_id),
    KEY idx_offering_clazz (clazz_id),
    KEY idx_offering_semester (semester),
    CONSTRAINT fk_offering_course FOREIGN KEY (course_id) REFERENCES course (id),
    CONSTRAINT fk_offering_teacher FOREIGN KEY (teacher_id) REFERENCES teacher (id),
    CONSTRAINT fk_offering_clazz FOREIGN KEY (clazz_id) REFERENCES clazz (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '教学班';

-- 成绩
CREATE TABLE grade (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    offering_id BIGINT      NOT NULL COMMENT '教学班',
    student_id  BIGINT      NOT NULL COMMENT '学生',
    usual_score DECIMAL(5, 1)        DEFAULT NULL COMMENT '平时成绩',
    exam_score  DECIMAL(5, 1)        DEFAULT NULL COMMENT '考试成绩',
    total_score DECIMAL(5, 1)        DEFAULT NULL COMMENT '总评成绩',
    grade_point DECIMAL(3, 2)        DEFAULT NULL COMMENT '绩点',
    status      VARCHAR(20)          DEFAULT '正常' COMMENT '正常/缓考/重修',
    remark      VARCHAR(200)         DEFAULT NULL COMMENT '备注',
    updated_at  DATETIME             DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_offering_student (offering_id, student_id),
    KEY idx_grade_student (student_id),
    CONSTRAINT fk_grade_offering FOREIGN KEY (offering_id) REFERENCES course_offering (id),
    CONSTRAINT fk_grade_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '成绩';
