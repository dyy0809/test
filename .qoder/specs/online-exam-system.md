# 在线考试系统 - 实施方案

## Context

项目已完成需求分析和数据库设计，Maven 骨架目录结构、pom.xml、application.yml、schema.sql 均已就位。现在需要从零编写全部 Java 后端代码和 Vue 前端代码，实现完整的在线考试系统。

**当前状态：** 阶段一基本完成（实体+枚举+4个Repository已创建），缺 SubmissionAnswerRepository。阶段二~四全部未开始。  
**恢复点：** 从 SubmissionAnswerRepository → DTO → 异常 → Service → Controller → 前端 继续  
**目标：** 编写全部源码，确保后端编译通过、前端构建成功，核心评分逻辑正确

---

## 实施步骤

### 阶段一：后端基础层（实体 + 枚举 + Repository）

**Step 1** - 创建启动类和枚举

| 文件 | 路径 |
|------|------|
| OnlineExamApplication.java | backend/src/main/java/com/exam/online/ |
| QuestionType.java | .../enums/ |
| SubmissionStatus.java | .../enums/ |

**Step 2** - 创建 6 个实体类（Lombok @Data + JPA 注解）

| 文件 | 映射表 | 要点 |
|------|--------|------|
| SysUser.java | sys_user | 预留扩展 |
| Exam.java | exam | 基础字段 |
| Question.java | question | type用@Enumerated(STRING)，options为String存JSON |
| ExamQuestion.java | exam_question | @ManyToOne关联Exam和Question |
| ExamSubmission.java | exam_submission | status用@Enumerated(STRING) |
| SubmissionAnswer.java | submission_answer | |

**Step 3** - 创建 5 个 Repository 接口

| 文件 | 关键自定义查询 |
|------|--------------|
| ExamRepository | 无 |
| QuestionRepository | findAllById |
| ExamQuestionRepository | findByExamIdOrderBySortOrder |
| ExamSubmissionRepository | findByUserName, 重复提交检测查询 |
| SubmissionAnswerRepository | findBySubmissionId |

**Step 4** - 复制 data.sql 到 resources（当前缺失）

---

### 阶段二：后端核心逻辑（DTO + 异常 + Service + Controller）

**Step 5** - 创建 DTO 类

- request: `SubmitExamRequest`(@Valid注解), `AnswerItem`
- response: `ExamListResponse`, `ExamDetailResponse`, `QuestionResponse`(不含correctAnswer), `SubmitResultResponse`, `GradeDetailItem`, `SubmissionSummary`
- error: `ErrorResponse`(code, message, timestamp)

**Step 6** - 创建异常处理

| 文件 | 职责 |
|------|------|
| BusinessException | 自定义运行时异常，携带 HTTP 状态码 |
| ResourceNotFoundException | 404 特化 |
| GlobalExceptionHandler | @RestControllerAdvice 统一处理 |

处理的异常类型：
- BusinessException → 对应状态码
- ResourceNotFoundException → 404
- MethodArgumentNotValidException → 400
- HttpMessageNotReadableException → 400
- Exception(兜底) → 500

**Step 7** - 实现 ExamService + ExamController

```
ExamService:
  - listExams() → List<ExamListResponse>
  - getExamDetail(examId) → ExamDetailResponse (含题目数量)
  - getQuestions(examId) → List<QuestionResponse> (解析options JSON，不含correctAnswer)

ExamController:
  - GET /api/exams
  - GET /api/exams/{examId}
  - GET /api/exams/{examId}/questions
```

**Step 8** - 实现 GradingService（评分核心）

```
核心方法:
  gradeSubmission(List<Question> questions, Map<Long,String> userAnswerMap) → GradingResult

评分分派:
  SINGLE_CHOICE  → trim + uppercase 精确匹配
  MULTIPLE_CHOICE → split(",") + trim + uppercase + 去重放入TreeSet → set.equals
  TRUE_FALSE     → trim + uppercase 精确匹配
  FILL_IN_BLANK  → trim + equalsIgnoreCase

关键边界:
  - userAnswer 为 null/空 → 0分
  - 多选重复字母如 "A,A,B" → 去重后比较
  - 多选顺序不同 → TreeSet自动排序
  - 少选或多选 → 均为0分
  - 填空前后空格 → trim处理
  - 填空大小写 → ignoreCase
```

**Step 9** - 实现 SubmissionService + SubmissionController

```
SubmissionService.submitExam(@Transactional):
  1. 校验 exam 存在
  2. 校验重复提交（60秒窗口）
  3. 校验 questionId 均属于该考试
  4. 保存 ExamSubmission (status=SUBMITTED)
  5. 调用 GradingService 评分
  6. 批量保存 SubmissionAnswer
  7. 更新 ExamSubmission (totalScore, status=GRADED)
  8. 返回 SubmitResultResponse

SubmissionService.getResult(submissionId)
SubmissionService.getHistory(userName)

SubmissionController:
  - POST /api/exams/{examId}/submit
  - GET /api/submissions/{submissionId}
  - GET /api/submissions?userName={name}
```

**Step 10** - WebConfig（CORS配置）

允许 localhost:5173 跨域访问所有 /api/** 端点。

---

### 阶段三：前端搭建

**Step 11** - 初始化 Vue 3 项目

```
frontend/
├── package.json (vue3, vue-router, axios, element-plus, vite)
├── vite.config.js (proxy /api → localhost:8080)
├── index.html
└── src/
    ├── main.js (注册 Element Plus + Router)
    ├── App.vue
    ├── api/ (axios实例 + 接口封装)
    ├── router/ (3个路由)
    ├── views/ (3个页面)
    ├── components/ (6个组件)
    └── styles/global.css
```

**Step 12** - 实现 API 层

- `api/index.js` - Axios 实例 + 响应拦截器(错误提示)
- `api/exam.js` - getExams, getExamDetail, getQuestions
- `api/submission.js` - submitExam, getResult, getHistory

**Step 13** - 实现页面和组件

| 组件/页面 | 功能 |
|-----------|------|
| ExamList.vue | el-card 列表展示考试，点击跳转 |
| ExamTaking.vue | 输入姓名→加载题目→逐题作答→确认提交 |
| ExamResult.vue | 展示总分+每题详情(对错标记) |
| QuestionCard.vue | 根据type分发到子组件 |
| SingleChoice.vue | el-radio-group |
| MultipleChoice.vue | el-checkbox-group |
| TrueFalse.vue | el-radio-group 固定"正确"/"错误" |
| FillBlank.vue | el-input |
| QuestionNav.vue | 题号导航，已答/未答颜色区分 |

---

### 阶段四：验证

**Step 14** - 后端编译验证
- `cd backend && mvn clean compile`

**Step 15** - 前端构建验证  
- `cd frontend && npm install && npm run build`

**Step 16** - 单元测试
- GradingServiceTest: 覆盖全对、全错、多选顺序/少选/多选、填空大小写/空格

---

## 关键文件清单

```
backend/src/main/java/com/exam/online/
├── OnlineExamApplication.java
├── config/WebConfig.java
├── enums/QuestionType.java
├── enums/SubmissionStatus.java
├── entity/SysUser.java
├── entity/Exam.java
├── entity/Question.java
├── entity/ExamQuestion.java
├── entity/ExamSubmission.java
├── entity/SubmissionAnswer.java
├── repository/ExamRepository.java
├── repository/QuestionRepository.java
├── repository/ExamQuestionRepository.java
├── repository/ExamSubmissionRepository.java
├── repository/SubmissionAnswerRepository.java
├── dto/request/SubmitExamRequest.java
├── dto/request/AnswerItem.java
├── dto/response/ExamListResponse.java
├── dto/response/ExamDetailResponse.java
├── dto/response/QuestionResponse.java
├── dto/response/SubmitResultResponse.java
├── dto/response/GradeDetailItem.java
├── dto/response/SubmissionSummary.java
├── dto/response/ErrorResponse.java
├── service/ExamService.java
├── service/GradingService.java
├── service/SubmissionService.java
├── controller/ExamController.java
├── controller/SubmissionController.java
├── exception/BusinessException.java
├── exception/ResourceNotFoundException.java
└── exception/GlobalExceptionHandler.java

backend/src/main/resources/
├── application.yml (已有)
├── schema.sql (已有)
└── data.sql (需复制)

backend/src/test/java/com/exam/online/service/
└── GradingServiceTest.java

frontend/
├── package.json
├── vite.config.js
├── index.html
└── src/
    ├── main.js
    ├── App.vue
    ├── api/index.js
    ├── api/exam.js
    ├── api/submission.js
    ├── router/index.js
    ├── views/ExamList.vue
    ├── views/ExamTaking.vue
    ├── views/ExamResult.vue
    ├── components/QuestionCard.vue
    ├── components/SingleChoice.vue
    ├── components/MultipleChoice.vue
    ├── components/TrueFalse.vue
    ├── components/FillBlank.vue
    ├── components/QuestionNav.vue
    └── styles/global.css
```

---

## 验证方案

1. **后端编译**: `cd e:/AI-Agent/test/backend && mvn clean compile` — 0 error
2. **前端构建**: `cd e:/AI-Agent/test/frontend && npm install && npm run build` — 0 error
3. **单元测试**: `mvn test` — GradingServiceTest 全部通过
4. **API 手动验证**（启动后）:
   - `GET /api/exams` → 返回考试列表
   - `GET /api/exams/1/questions` → 返回14题（无correctAnswer）
   - `POST /api/exams/1/submit` 全对 → 100分
   - `POST /api/exams/1/submit` 空userName → 400错误
   - 60秒内重复提交 → 409错误
