-- ============================================================
-- 在线考试系统 - 数据库表结构定义（H2 兼容版本）
-- ============================================================

DROP TABLE IF EXISTS submission_answer;
DROP TABLE IF EXISTS exam_submission;
DROP TABLE IF EXISTS exam_attempt_question;
DROP TABLE IF EXISTS exam_attempt;
DROP TABLE IF EXISTS exam_random_config;
DROP TABLE IF EXISTS exam_question;
DROP TABLE IF EXISTS question;
DROP TABLE IF EXISTS exam;
DROP TABLE IF EXISTS sys_user;

-- 1. 用户表（预留扩展，未来可实现登录验证）
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL,
    password    VARCHAR(200) NOT NULL,
    nickname    VARCHAR(100),
    role        VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_username UNIQUE (username)
);

-- 2. 考试表
CREATE TABLE exam (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(200)  NOT NULL,
    description      VARCHAR(500),
    duration_minutes INT           NOT NULL,
    total_score      INT           NOT NULL
);

-- 3. 题目表
CREATE TABLE question (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    content        VARCHAR(1000) NOT NULL,
    type           VARCHAR(20)   NOT NULL,
    options        VARCHAR(2000),
    correct_answer VARCHAR(200)  NOT NULL,
    score          INT           NOT NULL
);

-- 4. 考试-题目关联表
CREATE TABLE exam_question (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id     BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    sort_order  INT    NOT NULL,
    CONSTRAINT fk_eq_exam     FOREIGN KEY (exam_id)     REFERENCES exam(id),
    CONSTRAINT fk_eq_question FOREIGN KEY (question_id) REFERENCES question(id),
    CONSTRAINT uk_exam_question UNIQUE (exam_id, question_id)
);

-- 5. 考试抽题配置表（按题型配额随机抽取）
CREATE TABLE exam_random_config (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id            BIGINT      NOT NULL,
    question_type      VARCHAR(20) NOT NULL,
    draw_count         INT         NOT NULL,
    score_per_question INT         NOT NULL,
    CONSTRAINT fk_erc_exam FOREIGN KEY (exam_id) REFERENCES exam(id),
    CONSTRAINT uk_exam_type UNIQUE (exam_id, question_type)
);

-- 6. 考试作答会话表（记录每个用户的随机抽题结果）
CREATE TABLE exam_attempt (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id     BIGINT       NOT NULL,
    user_name   VARCHAR(100) NOT NULL,
    start_time  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status      VARCHAR(20)  NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT fk_ea_exam FOREIGN KEY (exam_id) REFERENCES exam(id)
);
CREATE INDEX idx_attempt_exam_user ON exam_attempt(exam_id, user_name, status);

-- 7. 会话-题目关联表（该用户本次考试抽到的具体题目）
CREATE TABLE exam_attempt_question (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id  BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    sort_order  INT    NOT NULL,
    CONSTRAINT fk_eaq_attempt  FOREIGN KEY (attempt_id)  REFERENCES exam_attempt(id),
    CONSTRAINT fk_eaq_question FOREIGN KEY (question_id) REFERENCES question(id),
    CONSTRAINT uk_attempt_question UNIQUE (attempt_id, question_id)
);

-- 8. 考试提交记录表
CREATE TABLE exam_submission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id     BIGINT       NOT NULL,
    attempt_id  BIGINT,
    user_id     BIGINT,
    user_name   VARCHAR(100) NOT NULL,
    submit_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_score INT,
    status      VARCHAR(20)  NOT NULL DEFAULT 'SUBMITTED',
    CONSTRAINT fk_es_exam    FOREIGN KEY (exam_id)    REFERENCES exam(id),
    CONSTRAINT fk_es_user    FOREIGN KEY (user_id)    REFERENCES sys_user(id),
    CONSTRAINT fk_es_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempt(id)
);

CREATE INDEX idx_submission_user ON exam_submission(user_name);
CREATE INDEX idx_submission_user_id ON exam_submission(user_id);
CREATE INDEX idx_submission_exam_user ON exam_submission(exam_id, user_name, submit_time);

-- 9. 提交答案明细表
CREATE TABLE submission_answer (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    submission_id BIGINT       NOT NULL,
    question_id   BIGINT       NOT NULL,
    user_answer   VARCHAR(500),
    is_correct    BOOLEAN,
    earned_score  INT,
    CONSTRAINT fk_sa_submission FOREIGN KEY (submission_id) REFERENCES exam_submission(id),
    CONSTRAINT fk_sa_question   FOREIGN KEY (question_id)   REFERENCES question(id),
    CONSTRAINT uk_submission_question UNIQUE (submission_id, question_id)
);
