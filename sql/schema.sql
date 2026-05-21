-- ============================================================
-- 在线考试系统 - 数据库表结构定义
-- 数据库：H2（文件存储模式）
-- ============================================================

-- 先删除已有表（按外键依赖倒序）
DROP TABLE IF EXISTS submission_answer;
DROP TABLE IF EXISTS exam_submission;
DROP TABLE IF EXISTS exam_question;
DROP TABLE IF EXISTS question;
DROP TABLE IF EXISTS exam;
DROP TABLE IF EXISTS sys_user;

-- ============================================================
-- 1. 用户表（预留扩展，未来可实现登录验证）
-- ============================================================
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    password    VARCHAR(200) NOT NULL COMMENT '密码（加密存储）',
    nickname    VARCHAR(100) NULL     COMMENT '显示昵称',
    role        VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' COMMENT '角色：ADMIN/TEACHER/STUDENT',
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE COMMENT '是否启用',
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT uk_username UNIQUE (username)
);

-- ============================================================
-- 2. 考试表
-- ============================================================
CREATE TABLE exam (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200)  NOT NULL COMMENT '考试名称',
    description VARCHAR(500)  NULL     COMMENT '考试描述',
    duration_minutes INT      NOT NULL COMMENT '考试时长（分钟）',
    total_score INT           NOT NULL COMMENT '总分'
);

-- ============================================================
-- 3. 题目表
-- ============================================================
CREATE TABLE question (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    content        VARCHAR(1000) NOT NULL COMMENT '题目内容，填空题用____标记填空位置',
    type           VARCHAR(20)   NOT NULL COMMENT '题目类型：SINGLE_CHOICE/MULTIPLE_CHOICE/TRUE_FALSE/FILL_IN_BLANK',
    options        VARCHAR(2000) NULL     COMMENT '选项列表，JSON数组格式；填空题为NULL',
    correct_answer VARCHAR(200)  NOT NULL COMMENT '正确答案',
    score          INT           NOT NULL COMMENT '该题分值'
);

-- ============================================================
-- 4. 考试-题目关联表
-- ============================================================
CREATE TABLE exam_question (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id     BIGINT NOT NULL COMMENT '关联的考试ID',
    question_id BIGINT NOT NULL COMMENT '关联的题目ID',
    sort_order  INT    NOT NULL COMMENT '题目在考试中的排序（从1开始）',
    CONSTRAINT fk_eq_exam     FOREIGN KEY (exam_id)     REFERENCES exam(id),
    CONSTRAINT fk_eq_question FOREIGN KEY (question_id) REFERENCES question(id),
    CONSTRAINT uk_exam_question UNIQUE (exam_id, question_id)
);

-- ============================================================
-- 5. 考试提交记录表
-- ============================================================
CREATE TABLE exam_submission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id     BIGINT       NOT NULL COMMENT '关联的考试ID',
    user_id     BIGINT       NULL     COMMENT '关联的用户ID（预留，当前可为空）',
    user_name   VARCHAR(100) NOT NULL COMMENT '考生姓名/标识',
    submit_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    total_score INT          NULL     COMMENT '得分（评分后填入）',
    status      VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED' COMMENT '状态：SUBMITTED/GRADED',
    CONSTRAINT fk_es_exam FOREIGN KEY (exam_id) REFERENCES exam(id),
    CONSTRAINT fk_es_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 索引：按用户名查询历史记录
CREATE INDEX idx_submission_user ON exam_submission(user_name);
-- 索引：按用户ID查询（未来登录后使用）
CREATE INDEX idx_submission_user_id ON exam_submission(user_id);
-- 索引：防止短时间重复提交
CREATE INDEX idx_submission_exam_user ON exam_submission(exam_id, user_name, submit_time);

-- ============================================================
-- 6. 提交答案明细表
-- ============================================================
CREATE TABLE submission_answer (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    submission_id BIGINT       NOT NULL COMMENT '关联的提交记录ID',
    question_id   BIGINT       NOT NULL COMMENT '关联的题目ID',
    user_answer   VARCHAR(500) NULL     COMMENT '用户作答内容',
    is_correct    BOOLEAN      NULL     COMMENT '是否正确（评分后填入）',
    earned_score  INT          NULL     COMMENT '得分（评分后填入）',
    CONSTRAINT fk_sa_submission FOREIGN KEY (submission_id) REFERENCES exam_submission(id),
    CONSTRAINT fk_sa_question   FOREIGN KEY (question_id)   REFERENCES question(id),
    CONSTRAINT uk_submission_question UNIQUE (submission_id, question_id)
);
