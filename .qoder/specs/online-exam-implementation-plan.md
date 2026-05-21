# 在线考试系统 - 实施方案

## Context

基于已完成的需求文档和数据库设计（schema.sql + data.sql），从零搭建一个完整的在线考试系统。技术栈为 Java 17 + Spring Boot 3.x + Spring Data JPA + H2（文件模式）+ Vue 3 + Element Plus。项目为单体结构，前后端分目录开发，代码需生产级质量：清晰注释、完整异常处理、覆盖所有边界场景。

---

## 1. 项目目录结构

```
e:/AI-Agent/test/
├── sql/                              # (已有) SQL 脚本
│   ├── schema.sql
│   └── data.sql
├── requirements.md                   # (已有) 需求文档
│
├── backend/                          # Spring Boot 后端
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/exam/online/
│       │   │   ├── OnlineExamApplication.java
│       │   │   ├── config/
│       │   │   │   └── WebConfig.java              # CORS 配置
│       │   │   ├── controller/
│       │   │   │   ├── ExamController.java         # 考试相关接口
│       │   │   │   └── SubmissionController.java   # 提交与成绩接口
│       │   │   ├── service/
│       │   │   │   ├── ExamService.java            # 考试/题目查询
│       │   │   │   ├── SubmissionService.java      # 提交编排
│       │   │   │   └── GradingService.java         # 评分引擎
│       │   │   ├── repository/
│       │   │   │   ├── ExamRepository.java
│       │   │   │   ├── QuestionRepository.java
│       │   │   │   ├── ExamQuestionRepository.java
│       │   │   │   ├── ExamSubmissionRepository.java
│       │   │   │   └── SubmissionAnswerRepository.java
│       │   │   ├── entity/
│       │   │   │   ├── SysUser.java
│       │   │   │   ├── Exam.java
│       │   │   │   ├── Question.java
│       │   │   │   ├── ExamQuestion.java
│       │   │   │   ├── ExamSubmission.java
│       │   │   │   └── SubmissionAnswer.java
│       │   │   ├── dto/
│       │   │   │   ├── request/
│       │   │   │   │   ├── SubmitExamRequest.java
│       │   │   │   │   └── AnswerItem.java
│       │   │   │   └── response/
│       │   │   │       ├── ExamListResponse.java
│       │   │   │       ├── ExamDetailResponse.java
│       │   │   │       ├── QuestionResponse.java
│       │   │   │       ├── SubmitResultResponse.java
│       │   │   │       ├── GradeDetailItem.java
│       │   │   │       └── SubmissionSummary.java
│       │   │   ├── enums/
│       │   │   │   ├── QuestionType.java
│       │   │   │   └── SubmissionStatus.java
│       │   │   └── exception/
│       │   │       ├── BusinessException.java
│       │   │       ├── ResourceNotFoundException.java
│       │   │       └── GlobalExceptionHandler.java
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── schema.sql
│       │       └── data.sql
│       └── test/java/com/exam/online/
│           └── service/
│               └── GradingServiceTest.java
│
└── frontend/                         # Vue 3 前端
    ├── index.html
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── main.js
        ├── App.vue
        ├── api/
        │   ├── index.js              # Axios 实例 + 拦截器
        │   ├── exam.js
        │   └── submission.js
        ├── router/
        │   └── index.js
        ├── views/
        │   ├── ExamList.vue
        │   ├── ExamTaking.vue
        │   └── ExamResult.vue
        ├── components/
        │   ├── QuestionCard.vue
        │   ├── SingleChoice.vue
        │   ├── MultipleChoice.vue
        │   ├── TrueFalse.vue
        │   ├── FillBlank.vue
        │   └── QuestionNav.vue
        └── styles/
            └── global.css
```

---

## 2. 后端关键配置

### pom.xml 核心依赖

- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`（@Valid 校验）
- `com.h2database:h2`（runtime）
- `org.projectlombok:lombok`（provided）
- `spring-boot-starter-test`（test）
- Spring Boot 3.2.x，Java 17

### application.yml

```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/exam_db;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: none       # 使用 schema.sql 建表，不由 JPA 自动建
    show-sql: true
    open-in-view: false
  h2:
    console:
      enabled: true
      path: /h2-console
  sql:
    init:
      mode: always
      schema-locations: classpath:schema.sql
      data-locations: classpath:data.sql
server:
  port: 8080
```

---

## 3. 后端实现要点

### 3.1 实体层设计

- 所有实体使用 Lombok `@Data`、`@NoArgsConstructor`、`@AllArgsConstructor`
- `Question.type` 使用 `@Enumerated(EnumType.STRING)` 映射 `QuestionType`
- `ExamSubmission.status` 使用 `@Enumerated(EnumType.STRING)` 映射 `SubmissionStatus`
- `Question.options` 保持 String 类型（存 JSON），在 Service 层使用 Jackson 解析为 `List<String>`
- 表名通过 `@Table(name = "xxx")` 显式映射

### 3.2 GradingService 评分核心逻辑

```
gradeSubmission(questions, userAnswers):
    totalScore = 0
    details = []
    for each question in examQuestions:
        userAnswer = userAnswerMap.get(question.id)  // 可能为 null
        result = gradeQuestion(question, userAnswer)
        totalScore += result.earnedScore
        details.add(result)
    return {totalScore, details}

gradeQuestion(question, userAnswer):
    if userAnswer == null or blank → return {correct=false, score=0}
    switch question.type:
        SINGLE_CHOICE  → exact match (trim + uppercase)
        MULTIPLE_CHOICE → set comparison (split by comma, trim, uppercase, dedup, sorted set equals)
        TRUE_FALSE     → exact match (trim + uppercase)
        FILL_IN_BLANK  → trim + equalsIgnoreCase
```

**多选题详细逻辑：**
1. 将正确答案和用户答案按逗号分割
2. 对每个元素 trim + toUpperCase
3. 去重（放入 TreeSet 自动排序去重）
4. 比较两个 Set 是否完全相等
5. 不完全相等（无论少选还是多选）→ 0 分

### 3.3 SubmissionService 提交编排

在 `@Transactional` 中执行：
1. 校验 examId 存在，否则抛 `ResourceNotFoundException`
2. 校验 userName 非空（由 @Valid 完成）
3. 校验重复提交（60秒窗口内同用户同考试）
4. 校验 answers 中的 questionId 均属于该考试
5. 创建 `ExamSubmission`（status=SUBMITTED）
6. 调用 `GradingService` 评分
7. 创建所有 `SubmissionAnswer` 记录
8. 更新 `ExamSubmission`（totalScore + status=GRADED）
9. 组装并返回响应 DTO

### 3.4 异常处理策略

```
GlobalExceptionHandler (@RestControllerAdvice):
├── BusinessException        → 返回对应 HTTP 状态码 + message
├── ResourceNotFoundException → 404 + message
├── MethodArgumentNotValidException → 400 + 首条校验错误信息
├── HttpMessageNotReadableException → 400 + "请求体格式错误"
└── Exception (兜底)        → 500 + "系统内部错误"

统一响应格式:
{
  "code": 400,
  "message": "具体错误描述",
  "timestamp": "2026-05-17T10:30:00"
}
```

### 3.5 API 接口总览

| 接口 | 方法 | Controller | 说明 |
|------|------|-----------|------|
| `/api/exams` | GET | ExamController | 获取考试列表 |
| `/api/exams/{examId}` | GET | ExamController | 获取考试详情 |
| `/api/exams/{examId}/questions` | GET | ExamController | 获取题目列表（不含正确答案） |
| `/api/exams/{examId}/submit` | POST | SubmissionController | 提交答案并评分 |
| `/api/submissions/{submissionId}` | GET | SubmissionController | 查询成绩详情 |
| `/api/submissions` | GET | SubmissionController | 按用户名查询历史 |

---

## 4. 前端实现要点

### 4.1 技术选型

- Vue 3 + Composition API (setup 语法糖)
- Vue Router 4（history 模式）
- Axios（HTTP 请求）
- Element Plus（UI 组件库）
- Vite（构建工具）

### 4.2 Vite 开发代理

```js
// vite.config.js
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### 4.3 页面交互逻辑

**ExamList.vue：**
- 加载时调用 GET /api/exams
- 使用 el-card 展示考试卡片（名称、描述、时长、总分）
- 点击"开始考试"按钮跳转到答题页

**ExamTaking.vue：**
- 加载时调用 GET /api/exams/{id}/questions
- 进入前弹出输入框要求填写姓名（el-dialog）
- 左侧题号导航（QuestionNav），已答/未答用不同颜色区分
- 主区域 QuestionCard 根据 type 动态渲染：
  - SINGLE_CHOICE → SingleChoice.vue (el-radio-group)
  - MULTIPLE_CHOICE → MultipleChoice.vue (el-checkbox-group)
  - TRUE_FALSE → TrueFalse.vue (el-radio-group，固定"正确"/"错误")
  - FILL_IN_BLANK → FillBlank.vue (el-input)
- 底部"上一题"/"下一题"/"提交"按钮
- 提交前弹出确认框，显示未答题数量
- 提交成功后跳转到结果页

**ExamResult.vue：**
- 加载时调用 GET /api/submissions/{id}
- 顶部显示总分/满分、考试名称、提交时间
- 下方逐题展示：题目内容、用户答案、正确答案、对错标记
- 正确用绿色标记，错误用红色标记
- 底部"返回考试列表"按钮

---

## 5. 实施步骤（执行顺序）

### 阶段一：后端基础骨架
1. 创建 Maven 项目结构 + pom.xml
2. 创建 application.yml + 复制 schema.sql/data.sql 到 resources
3. 创建启动类 OnlineExamApplication
4. 创建枚举类（QuestionType, SubmissionStatus）
5. 创建所有实体类（6个）
6. 创建所有 Repository 接口（5个）
7. 启动验证：应用能成功启动，H2 控制台可访问

### 阶段二：后端核心逻辑
8. 创建 DTO 类（request 2个 + response 6个）
9. 创建异常类 + GlobalExceptionHandler
10. 实现 ExamService + ExamController
11. 实现 GradingService（评分核心）
12. 实现 SubmissionService + SubmissionController
13. 创建 WebConfig（CORS）
14. 编写 GradingServiceTest 单元测试

### 阶段三：前端搭建
15. 初始化 Vue 3 + Vite 项目
16. 安装 Element Plus + Vue Router + Axios
17. 配置 vite.config.js（代理）+ 路由 + Axios 实例
18. 实现 ExamList.vue 页面
19. 实现答题组件（SingleChoice/MultipleChoice/TrueFalse/FillBlank/QuestionNav）
20. 实现 ExamTaking.vue 页面
21. 实现 ExamResult.vue 页面

### 阶段四：联调验证
22. 前后端联调，完整流程测试
23. 边界场景验证（空答案、重复提交、无效ID等）

---

## 6. 验证方案

### 后端验证
- 应用启动成功，访问 http://localhost:8080/h2-console 确认数据已初始化
- 使用 curl 或浏览器测试各 API 端点
- 运行 GradingServiceTest，覆盖以下场景：
  - 全部答对 → 100 分
  - 全部答错 → 0 分
  - 多选题顺序不同 → 满分
  - 多选题少选 → 0 分
  - 多选题多选 → 0 分
  - 填空题首尾空格 → 满分
  - 填空题大小写不同 → 满分
  - 跳过部分题目 → 对应扣分

### 前端验证
- 考试列表正常展示
- 四种题型组件渲染正确
- 题号导航颜色区分已答/未答
- 提交确认弹窗正常工作
- 评分结果页正确展示每题详情
- 异常情况下显示友好提示（ElMessage）

### 编译验证
- 后端：`mvn clean compile` 通过无错误
- 前端：`npm run build` 通过无错误
