-- =====================================================
--  在线课程管理系统 — 数据库建表脚本
--  数据库名: managesystem
--  MySQL 8.0+
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS managesystem
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE managesystem;

-- =====================================================
--  1. 院系表 (sys_department)
-- =====================================================
CREATE TABLE IF NOT EXISTS sys_department (
    dept_id     INT AUTO_INCREMENT PRIMARY KEY COMMENT '院系ID',
    dept_name   VARCHAR(100) NOT NULL        COMMENT '院系名称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='院系表';

-- =====================================================
--  2. 用户表 (sys_user)
-- =====================================================
CREATE TABLE IF NOT EXISTS sys_user (
    user_id       INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username      VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password      VARCHAR(64)  NOT NULL        COMMENT '密码（MD5加密）',
    real_name     VARCHAR(50)  NOT NULL        COMMENT '真实姓名',
    school_number VARCHAR(50)  NOT NULL        COMMENT '学号/工号',
    role_type     TINYINT      NOT NULL DEFAULT 1 COMMENT '角色类型: 1=学生, 2=教师, 3=管理员',
    dept_id       INT          DEFAULT NULL    COMMENT '所属院系ID',
    phone         VARCHAR(20)  DEFAULT NULL    COMMENT '手机号',
    email         VARCHAR(100) DEFAULT NULL    COMMENT '邮箱',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态: 0=禁用, 1=正常',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_sys_user_username (username),
    INDEX idx_sys_user_dept_id (dept_id),
    CONSTRAINT fk_user_dept FOREIGN KEY (dept_id) REFERENCES sys_department(dept_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- =====================================================
--  3. 课程信息表 (course_info)
-- =====================================================
CREATE TABLE IF NOT EXISTS course_info (
    course_id     INT AUTO_INCREMENT PRIMARY KEY COMMENT '课程ID',
    course_name   VARCHAR(100) NOT NULL        COMMENT '课程名称',
    credit        INT          DEFAULT 0       COMMENT '学分',
    class_hour    INT          DEFAULT 0       COMMENT '课时',
    teacher_id    INT          DEFAULT NULL    COMMENT '授课教师ID',
    dept_id       INT          DEFAULT NULL    COMMENT '开课院系ID',
    course_status TINYINT      DEFAULT 2       COMMENT '课程状态: 1=草稿, 2=已发布',
    is_template   TINYINT      DEFAULT 0       COMMENT '是否模板: 0=否, 1=是',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_course_info_teacher (teacher_id),
    INDEX idx_course_info_dept (dept_id),
    INDEX idx_course_info_name (course_name),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_id) REFERENCES sys_user(user_id) ON DELETE SET NULL,
    CONSTRAINT fk_course_dept FOREIGN KEY (dept_id) REFERENCES sys_department(dept_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程信息表';

-- =====================================================
--  4. 课程章节表 (course_chapter)
--  两级结构: parent_id IS NULL = 章, parent_id 有值 = 节
-- =====================================================
CREATE TABLE IF NOT EXISTS course_chapter (
    chapter_id   INT AUTO_INCREMENT PRIMARY KEY COMMENT '章节ID',
    course_id    INT          NOT NULL        COMMENT '所属课程ID',
    parent_id    INT          DEFAULT NULL    COMMENT '父章节ID（NULL=章级别）',
    chapter_name VARCHAR(200) NOT NULL        COMMENT '章节名称',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

    INDEX idx_chapter_course (course_id),
    INDEX idx_chapter_parent (parent_id),
    CONSTRAINT fk_chapter_course FOREIGN KEY (course_id) REFERENCES course_info(course_id) ON DELETE CASCADE,
    CONSTRAINT fk_chapter_parent FOREIGN KEY (parent_id) REFERENCES course_chapter(chapter_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程章节表（章→节 树结构）';

-- =====================================================
--  5. 教学班表 (course_class)
-- =====================================================
CREATE TABLE IF NOT EXISTS course_class (
    class_id       INT AUTO_INCREMENT PRIMARY KEY COMMENT '教学班ID',
    course_id      INT          NOT NULL        COMMENT '关联课程ID',
    class_name     VARCHAR(100) NOT NULL        COMMENT '班级名称',
    teacher_id     INT          DEFAULT NULL    COMMENT '教师ID',
    semester       VARCHAR(50)  DEFAULT NULL    COMMENT '学期',
    class_time     VARCHAR(100) DEFAULT NULL    COMMENT '上课时间',
    class_location VARCHAR(100) DEFAULT NULL    COMMENT '上课地点',
    max_capacity   INT          NOT NULL DEFAULT 60  COMMENT '最大容量',
    sign_number    INT          NOT NULL DEFAULT 0   COMMENT '已报名人数',
    status         TINYINT      DEFAULT 1       COMMENT '状态: 1=启用, 2=停用, 3=已满员',

    INDEX idx_class_course (course_id),
    INDEX idx_class_teacher (teacher_id),
    CONSTRAINT fk_class_course FOREIGN KEY (course_id) REFERENCES course_info(course_id) ON DELETE CASCADE,
    CONSTRAINT fk_class_teacher FOREIGN KEY (teacher_id) REFERENCES sys_user(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教学班表';

-- =====================================================
--  6. 学生选班关联表 (student_class)
-- =====================================================
CREATE TABLE IF NOT EXISTS student_class (
    student_id INT NOT NULL COMMENT '学生用户ID',
    class_id   INT NOT NULL COMMENT '教学班ID',

    PRIMARY KEY (student_id, class_id),
    INDEX idx_sc_student (student_id),
    INDEX idx_sc_class (class_id),
    CONSTRAINT fk_sc_student FOREIGN KEY (student_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_sc_class FOREIGN KEY (class_id) REFERENCES course_class(class_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生选班关联表（多对多）';

-- =====================================================
--  7. 学生成绩表 (student_score)
-- =====================================================
CREATE TABLE IF NOT EXISTS student_score (
    score_id       INT AUTO_INCREMENT PRIMARY KEY COMMENT '成绩ID',
    student_id     INT NOT NULL COMMENT '学生用户ID',
    class_id       INT NOT NULL COMMENT '教学班ID',
    sign_score     INT DEFAULT 0 COMMENT '签到分',
    homework_score INT DEFAULT 0 COMMENT '作业分',
    exam_score     INT DEFAULT 0 COMMENT '考试分',
    activity_score INT DEFAULT 0 COMMENT '课堂互动分',
    total_score    INT DEFAULT 0 COMMENT '总评成绩',

    INDEX idx_score_student (student_id),
    INDEX idx_score_class (class_id),
    UNIQUE KEY uk_student_class (student_id, class_id),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_score_class FOREIGN KEY (class_id) REFERENCES course_class(class_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生成绩表';

-- =====================================================
--  8. 课程作业表 (course_homework)
-- =====================================================
CREATE TABLE IF NOT EXISTS course_homework (
    homework_id   INT AUTO_INCREMENT PRIMARY KEY COMMENT '作业ID',
    class_id      INT          NOT NULL        COMMENT '所属教学班ID',
    title         VARCHAR(200) NOT NULL        COMMENT '作业标题',
    content       TEXT         DEFAULT NULL    COMMENT '作业内容',
    total_score   INT          DEFAULT 100     COMMENT '满分值',
    start_time    DATETIME     DEFAULT NULL    COMMENT '开始时间',
    end_time      DATETIME     DEFAULT NULL    COMMENT '截止时间',
    homework_type VARCHAR(50)  DEFAULT '个人作业' COMMENT '作业类型: 个人作业/小组作业/实验报告/在线测验',

    INDEX idx_hw_class (class_id),
    CONSTRAINT fk_hw_class FOREIGN KEY (class_id) REFERENCES course_class(class_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程作业表';

-- =====================================================
--  9. 作业提交表 (homework_submit)
-- =====================================================
CREATE TABLE IF NOT EXISTS homework_submit (
    submit_id      INT AUTO_INCREMENT PRIMARY KEY COMMENT '提交ID',
    homework_id    INT  NOT NULL        COMMENT '作业ID',
    student_id     INT  NOT NULL        COMMENT '学生用户ID',
    answer_content TEXT DEFAULT NULL    COMMENT '作答内容',
    answer_file    VARCHAR(500) DEFAULT NULL COMMENT '附件文件路径',

    INDEX idx_submit_hw (homework_id),
    INDEX idx_submit_student (student_id),
    UNIQUE KEY uk_hw_student (homework_id, student_id),
    CONSTRAINT fk_submit_hw FOREIGN KEY (homework_id) REFERENCES course_homework(homework_id) ON DELETE CASCADE,
    CONSTRAINT fk_submit_student FOREIGN KEY (student_id) REFERENCES sys_user(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业提交表';

-- =====================================================
--  初始化数据（可选）
-- =====================================================

-- 插入默认院系
INSERT INTO sys_department (dept_name) VALUES
 ('计算机学院'),
 ('电子信息学院'),
 ('经济管理学院'),
 ('外国语学院'),
 ('理学院'),
 ('文学院'),
 ('艺术学院'),
 ('马克思主义学院'),
 ('体育学院'),
 ('法学院');

-- 插入管理员账号 (密码: admin123, MD5: 0192023a7bbd73250516f069df18b500)
-- 实际使用时请修改密码
INSERT INTO sys_user (username, password, real_name, school_number, role_type, dept_id, status) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '系统管理员', 'A00001', 3, 1, 1);
