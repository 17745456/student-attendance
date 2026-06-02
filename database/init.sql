-- ============================================
-- 考勤管理系统 数据库初始化脚本 (MySQL)
-- 使用方式: mysql -u root -p < init.sql
-- 默认密码: 123456
-- ============================================

CREATE DATABASE IF NOT EXISTS attendance_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE attendance_system;

-- ============================================
-- 用户表 (users)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码 (BCrypt加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    role VARCHAR(20) NOT NULL DEFAULT 'TEACHER' COMMENT '角色: ADMIN/TEACHER',
    status INT DEFAULT 1 COMMENT '状态: 1正常 0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- ============================================
-- 学生表 (student)
-- ============================================
CREATE TABLE IF NOT EXISTS student (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    student_id VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(2) COMMENT '性别',
    class_name VARCHAR(50) COMMENT '班级',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    status INT DEFAULT 1 COMMENT '状态: 1正常 0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '学生表';

-- ============================================
-- 课程表 (course)
-- ============================================
CREATE TABLE IF NOT EXISTS course (
    course_id VARCHAR(20) PRIMARY KEY COMMENT '课程编号',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    teacher_id BIGINT COMMENT '教师ID',
    classroom_name VARCHAR(50) COMMENT '教室名称',
    seat_rows INT COMMENT '座位行数',
    seat_cols INT COMMENT '座位列数',
    exclude_seats VARCHAR(200) COMMENT '排除座位 (格式: row,col;row,col)',
    weekday INT COMMENT '上课日 (1-7)',
    start_week INT COMMENT '开始周次',
    end_week INT COMMENT '结束周次',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (teacher_id) REFERENCES users(id) ON DELETE SET NULL
) COMMENT '课程表';

-- ============================================
-- 选课表 (course_selection)
-- ============================================
CREATE TABLE IF NOT EXISTS course_selection (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学号',
    student_name VARCHAR(50) NOT NULL COMMENT '学生姓名',
    gender VARCHAR(2) COMMENT '性别',
    course_id VARCHAR(20) NOT NULL COMMENT '课程编号',
    select_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE
) COMMENT '选课表';

-- ============================================
-- 考勤表 (attendance)
-- ============================================
CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学号',
    student_name VARCHAR(50) NOT NULL COMMENT '学生姓名',
    course_id VARCHAR(20) NOT NULL COMMENT '课程编号',
    check_in_time DATETIME NOT NULL COMMENT '签到时间',
    seat_row INT COMMENT '座位行',
    seat_col INT COMMENT '座位列',
    status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '考勤状态: NORMAL/LATE/EARLY/ABSENT',
    ip VARCHAR(15) COMMENT '签到IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_course_id (course_id),
    INDEX idx_student_id (student_id),
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE
) COMMENT '考勤记录表';

-- ============================================
-- 初始数据 (密码均为 123456 的BCrypt加密)
-- ============================================

-- BCrypt hash for "123456":
-- $2b$10$f3BDpOsGh1A9XEVWx1ISJO5Pjnrk7Mt4Zp6zhi3w0uFWJWzCx63iu

INSERT IGNORE INTO users (username, password, real_name, role, status) VALUES
('admin', '$2b$10$f3BDpOsGh1A9XEVWx1ISJO5Pjnrk7Mt4Zp6zhi3w0uFWJWzCx63iu', '系统管理员', 'ADMIN', 1),
('teacher1', '$2b$10$f3BDpOsGh1A9XEVWx1ISJO5Pjnrk7Mt4Zp6zhi3w0uFWJWzCx63iu', '张老师', 'TEACHER', 1),
('teacher2', '$2b$10$f3BDpOsGh1A9XEVWx1ISJO5Pjnrk7Mt4Zp6zhi3w0uFWJWzCx63iu', '李老师', 'TEACHER', 1);

-- 示例学生数据
INSERT IGNORE INTO student (student_id, name, gender, class_name, phone, email) VALUES
('2023001', '张三', '男', '计算机科学与技术1班', '13800138001', 'zhangsan@example.com'),
('2023002', '李四', '女', '计算机科学与技术1班', '13800138002', 'lisi@example.com'),
('2023003', '王五', '男', '软件工程2班', '13800138003', 'wangwu@example.com'),
('2023004', '赵六', '女', '软件工程2班', '13800138004', 'zhaoliu@example.com'),
('2023005', '孙七', '男', '数据科学1班', '13800138005', 'sunqi@example.com');

-- 示例课程数据
INSERT IGNORE INTO course (course_id, course_name, class_name, teacher_id, classroom_name, seat_rows, seat_cols, weekday, start_week, end_week) VALUES
('CS101', 'Java程序设计', '计算机科学与技术1班', 2, 'A101', 8, 10, 1, 1, 16),
('CS102', '数据库原理', '计算机科学与技术1班', 3, 'B201', 6, 8, 3, 1, 16),
('SE201', '软件工程', '软件工程2班', 2, 'C301', 10, 12, 2, 1, 16);
