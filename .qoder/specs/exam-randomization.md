# 在线考试系统 - 试卷随机化重构方案

## Context

当前系统中所有用户参加同一考试时看到的题目完全相同（14道固定题目），无法防止作弊。需要重构为支持题库随机抽题功能：按题型配额从题库中随机抽取题目组成试卷，确保每个用户看到不同的题目组合。

## 核心设计思路

引入 **"考试作答会话（exam_attempt）"** 概念：用户开始考试时，系统按配置从题库随机抽取题目，将抽题结果绑定到该用户的 attempt 记录上，后续答题和提交均基于此 attempt 进行。

```
旧流程: GET /exams/{id}/questions → POST /exams/{id}/submit
新流程: POST /exams/{id}/attempts → GET /attempts/{id}/questions → POST /attempts/{id}/submit
```

## 数据库变更

### 新增表

**1. exam_random_config** - 考试抽题配置（按题型配额）
```sql
CREATE TABLE exam_random_config (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id            BIGINT NOT NULL,
    question_type      VARCHAR(20) NOT NULL,
    draw_count         INT NOT NULL,
    score_per_question INT NOT NULL,
    CONSTRAINT fk_erc_exam FOREIGN KEY (exam_id) REFERENCES exam(id),
    CONSTRAINT uk_exam_type UNIQUE (exam_id, question_type)
);
```

**2. exam_attempt** - 用户考试会话
```sql
CREATE TABLE exam_attempt (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id     BIGINT NOT NULL,
    user_name   VARCHAR(100) NOT NULL,
    start_time  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status      VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT fk_ea_exam FOREIGN KEY (exam_id) REFERENCES exam(id)
);
CREATE INDEX idx_attempt_exam_user ON exam_attempt(exam_id, user_name, status);
```

**3. exam_attempt_question** - 会话中抽到的具体题目
```sql
CREATE TABLE exam_attempt_question (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id  BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    sort_order  INT NOT NULL,
    CONSTRAINT fk_eaq_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempt(id),
    CONSTRAINT fk_eaq_question FOREIGN KEY (question_id) REFERENCES question(id),
    CONSTRAINT uk_attempt_question UNIQUE (attempt_id, question_id)
);
```

### 修改表

**exam_submission** - 新增 attempt_id 列
```sql
ALTER TABLE exam_submission ADD COLUMN attempt_id BIGINT;
ALTER TABLE exam_submission ADD CONSTRAINT fk_es_attempt FOREIGN KEY (attempt_id) REFERENCES exam_attempt(id);
```

### 保留 exam_question 作为题库池

现有 `exam_question` 表继续作为"考试题库池"（定义该考试可用的全部题目）。扩充后会有 ~60+ 条记录。

## 后端实现

### 新增文件清单

| 文件路径 | 说明 |
|---------|------|
| `entity/ExamRandomConfig.java` | 抽题配置实体 |
| `entity/ExamAttempt.java` | 考试会话实体 |
| `entity/ExamAttemptQuestion.java` | 会话题目关联实体 |
| `enums/AttemptStatus.java` | IN_PROGRESS, SUBMITTED |
| `repository/ExamRandomConfigRepository.java` | 配置查询 |
| `repository/ExamAttemptRepository.java` | 会话查询 |
| `repository/ExamAttemptQuestionRepository.java` | 会话题目查询 |
| `dto/request/StartAttemptRequest.java` | 开始考试请求 |
| `dto/response/StartAttemptResponse.java` | 开始考试响应 |
| `service/ExamAttemptService.java` | 核心随机抽题+提交逻辑 |
| `controller/ExamAttemptController.java` | 新 API 端点 |

### 核心服务: ExamAttemptService

**startAttempt(examId, request):**
1. 验证考试存在
2. 检查该用户是否有未完成的 attempt（有则直接返回，实现断点续答）
3. 加载 exam_random_config 获取各题型配额
4. 从 exam_question 获取题库中所有 questionId
5. 按题型分组，每组 shuffle 后取前 drawCount 个
6. 若某题型题目不足，抛出 BusinessException
7. 分配 sortOrder，持久化 exam_attempt + exam_attempt_question
8. 返回 attemptId

**getAttemptQuestions(attemptId):**
1. 从 exam_attempt_question 获取该会话的题目 ID 列表
2. 批量加载 Question 实体
3. 转换为 QuestionResponse（不含正确答案）

**submitAttempt(attemptId, request):**
1. 验证 attempt 存在且状态为 IN_PROGRESS
2. 验证 userName 匹配
3. 从 exam_attempt_question 获取有效 questionId 集合
4. 验证提交的答案 questionId 均属于该 attempt
5. 调用 GradingService.gradeSubmission()（复用现有评分逻辑，无需修改）
6. 保存 ExamSubmission（含 attemptId）+ SubmissionAnswer
7. 将 attempt 状态改为 SUBMITTED
8. 返回 SubmitResultResponse

### 随机抽题算法

```java
for (ExamRandomConfig config : configs) {
    List<Question> typePool = poolQuestions.stream()
        .filter(q -> q.getType() == config.getQuestionType())
        .collect(toList());
    if (typePool.size() < config.getDrawCount()) {
        throw new BusinessException(400, "题库中" + config.getQuestionType() + "类型题目不足");
    }
    Collections.shuffle(typePool);
    selected.addAll(typePool.subList(0, config.getDrawCount()));
}
```

### API 端点

| Method | Path | 说明 |
|--------|------|------|
| POST | `/api/exams/{examId}/attempts` | 开始考试（触发随机抽题） |
| GET | `/api/attempts/{attemptId}/questions` | 获取用户的题目 |
| POST | `/api/attempts/{attemptId}/submit` | 提交答案 |

## 前端实现

### 修改文件

| 文件 | 变更 |
|------|------|
| `src/api/exam.js` | 新增 startAttempt, getAttemptQuestions, submitAttempt |
| `src/views/ExamTaking.vue` | 流程改为：输入姓名 → startAttempt → 加载题目 → 答题 → submitAttempt |

### ExamTaking.vue 新流程

```
1. 显示姓名对话框
2. 用户输入姓名点击"开始答题"
3. 调用 POST /api/exams/{examId}/attempts → 获取 attemptId
4. 调用 GET /api/attempts/{attemptId}/questions → 获取随机题目
5. 用户答题
6. 提交调用 POST /api/attempts/{attemptId}/submit
7. 跳转结果页
```

## 题库扩充

将现有 14 道题扩充为每种题型 15 道，共 60 道题：
- SINGLE_CHOICE: 现有 6 道 + 新增 9 道 = 15 道
- MULTIPLE_CHOICE: 现有 3 道 + 新增 12 道 = 15 道
- TRUE_FALSE: 现有 2 道 + 新增 13 道 = 15 道
- FILL_IN_BLANK: 现有 3 道 + 新增 12 道 = 15 道

抽题配额（与原试卷结构一致）：
- 单选 6 道 x 5分 = 30分
- 多选 3 道 x 10分 = 30分
- 判断 2 道 x 5分 = 10分
- 填空 3 道 x 10分 = 30分
- 总计 = 100分

## 实施顺序

1. **数据库变更**: schema.sql 新增3表 + 修改1表
2. **后端实体/仓库**: 3个实体 + 1个枚举 + 3个仓库
3. **后端服务层**: ExamAttemptService（随机抽题核心逻辑）
4. **后端控制器**: ExamAttemptController（3个端点）
5. **题库扩充**: data.sql 扩充至 60 道题 + exam_question 关联 + exam_random_config
6. **前端修改**: API 层 + ExamTaking.vue 流程重构
7. **编译验证**: mvn compile + npm run build

## 验证方式

1. 后端编译: `cd backend && mvn clean compile` — 0 error
2. 单元测试: `mvn test` — 验证随机抽题逻辑
3. 前端构建: `cd frontend && npm run build` — 0 error
4. 集成测试: 启动应用，用 curl 模拟两个不同用户开始考试，验证返回的题目不同
5. 提交验证: 模拟完整答题提交流程，验证评分正确
