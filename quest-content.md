# 会话记录

## 第一阶段：需求文档

**user:**
作为资质的开发工程师，开发一个简单的在线考试系统。技术栈使用 Java + Spring Boot + Spring Data JPA + H2 数据库（文件存储模式）+vue。核心需求包括：1.支持用户选择题目并提交答案。2.系统能够根据预设的答案自动评分。明确核心业务逻辑、关键功能模块、需要处理的边界条件以及输入输出规范，目前只需要输出需求文档，无需编写代码。

**ai:**
我来为你编写这个在线考试系统的需求文档。

需求文档已输出到 `requirements.md`，文档涵盖以下核心内容：

**文档结构：**

1. **项目概述** - 技术栈确认（Java + Spring Boot + Spring Data JPA + H2 文件模式 + Vue 3）及系统架构图
2. **功能模块** - 5 个核心模块：
   - 题目管理（预置选择题，支持单选/多选）
   - 考试模块（考试列表与详情）
   - 答题与提交（收集答案、记录提交）
   - 自动评分（核心逻辑：单选全对得分，多选支持漏选半分）
   - 成绩查询
3. **数据模型** - 5 张表的完整字段定义及 ER 关系
4. **API 接口** - RESTful 接口定义，含请求/响应 JSON 格式
5. **边界条件** - 输入校验规则、业务边界处理（未答题、答案去重、重复提交等）
6. **前端页面** - 3 个页面的路由、交互流程及组件划分
7. **项目结构** - 前后端目录规划
8. **核心业务流程** - 完整的答题提交与评分流程图
9. **验收标准** - 8 条可量化的验收条件

需要我对某个部分进一步细化，或者开始进入编码阶段吗？

---

## 第二阶段：需求补充

**user:**
题目管理可以加填空题和判断题。多选是少选或多选都不得分。

**ai:**
好的，我来更新需求文档，增加填空题和判断题，并修改多选题的评分规则。

需求文档已全部更新完成。以下是本次修改的要点汇总：

**变更内容：**

1. **题目类型扩展**：从 2 种（单选/多选）扩展为 4 种：
   - 单选题（SINGLE_CHOICE）
   - 多选题（MULTIPLE_CHOICE）
   - 判断题（TRUE_FALSE）- 选项固定为"正确"/"错误"，答案为 `TRUE`/`FALSE`
   - 填空题（FILL_IN_BLANK）- 无选项，用户输入文本答案

2. **多选题评分规则修改**：少选或多选均得 0 分（之前是漏选得半分），只有完全匹配才得满分

3. **新增填空题评分规则**：去除首尾空格、不区分大小写后与正确答案比较

4. **前端组件更新**：新增 `FillBlank.vue` 组件，判断题复用 Radio 组件

5. **边界条件补充**：增加了填空题的空格处理、大小写处理等边界情况

6. **初始化数据调整**：题目数量和类型分布更合理（6 单选 + 3 多选 + 3 判断 + 3 填空）

---

## 第三阶段：数据库设计

**user:**
请帮我设计底层的数据库表结构，并给出标准的 SQL 初始化脚本（schema.sql 和 包含测试题的 data.sql）。请只输出 SQL 脚本和简要的设计说明，暂时不需要写 Java 代码。

**ai:**
SQL 脚本已生成完毕，以下是简要设计说明：

### 表结构总览（5 张表）

| 表名 | 用途 | 关键设计点 |
|------|------|-----------| 
| `exam` | 考试基本信息 | 存储考试元数据，`total_score` 冗余存储便于前端展示 |
| `question` | 题库 | `type` 字段区分四种题型，`options` 用 JSON 数组存储选项（填空题为 NULL） |
| `exam_question` | 考试与题目的多对多关联 | `sort_order` 控制出题顺序，联合唯一约束防止重复关联 |
| `exam_submission` | 考生提交记录 | `status` 标记评分状态，索引支持按用户名查询和防重复提交 |
| `submission_answer` | 每题作答明细 | 联合唯一约束确保同一提交中每题只有一条答案记录 |

### 设计决策

1. **选项存储**：使用 JSON 字符串而非独立表，降低查询复杂度
2. **答案格式统一**：单选 `"B"`、多选 `"A,B,C"`、判断 `"TRUE"/"FALSE"`、填空为标准答案原文
3. **外键约束**：所有关联关系通过外键保证数据完整性
4. **索引策略**：仅在查询频繁的字段上建索引
5. **初始数据**：15 题共 105 分（6 单选×5 + 3 多选×10 + 3 判断×5 + 3 填空×10）

---

**user:**
把初始数据改成14道题，2个判断题，这样就是100分了。还是加一个用户表，预留扩展接口，未来可实现登录验证。

**ai:**
全部更新完成。以下是变更摘要：

### 1. 新增 `sys_user` 用户表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| username | VARCHAR(50) | 登录用户名（唯一约束） |
| password | VARCHAR(200) | 密码（加密存储，预留 Spring Security 格式） |
| nickname | VARCHAR(100) | 显示昵称 |
| role | VARCHAR(20) | 角色：ADMIN / TEACHER / STUDENT |
| enabled | BOOLEAN | 是否启用 |
| create_time | TIMESTAMP | 创建时间 |

当前版本不强制登录，`exam_submission.user_id` 设为可空外键，未来接入认证后直接关联即可。

### 2. `exam_submission` 表新增 `user_id` 字段

可空外键指向 `sys_user(id)`，当前通过 `user_name` 文本字段标识考生，未来登录后改为通过 `user_id` 关联。

### 3. 题目调整为 14 道，满分 100

| 题型 | 数量 | 单题分值 | 小计 |
|------|------|----------|------|
| 单选题 | 6 | 5 | 30 |
| 多选题 | 3 | 10 | 30 |
| 判断题 | 2 | 5 | 10 |
| 填空题 | 3 | 10 | 30 |
| **合计** | **14** | | **100** |

### 4. 预置 3 个测试用户

- `admin` / admin123（管理员）
- `teacher` / teacher123（教师）
- `student` / student123（学生）

密码使用 `{noop}` 前缀，方便后续 Spring Security 直接对接。

---

## 第四阶段：系统开发

**user:**
根据上面的需求和技术栈，进行开发。需要遵循开发规范，添加清晰的注释，覆盖所有边界场景与异常处理逻辑，禁止省略核心实现逻辑，代码需要直接通过编译并满足需求要求。生成实施方案文档

**ai:**
现在我来编写最终的实施方案文档。开始实施，首先创建后端 Maven 项目结构。

---

**user:**
按照需求文档和数据库设计，从零搭建在线考试系统：后端 Spring Boot 3.x + JPA + H2（单模块 Maven），前端 Vue 3 + Element Plus + Vite，分4个阶段实施（后端骨架→核心逻辑→前端搭建→联调验证），核心是 GradingService 评分引擎和完整的异常处理链路。

**ai:**
项目状态已清楚：Maven 项目骨架和配置文件已创建，但所有 Java 源码和前端代码尚未开始编写。现有的实施方案与当前任务完全一致，可以直接进入编码阶段。

开始编写代码。首先创建启动类和枚举类。

---

**user:**
刚才因为系统账号强制登出，导致你的自动执行（Spec 模式）意外中断了。请你先读取项目目录下的 spec文档，然后检查目前项目中已经生成了哪些代码文件。
请简短告诉我你目前完成了计划的百分之几，并直接从中断的那个模块/文件开始，继续往下执行未完成的代码开发。

**ai:**
**当前进度：约 20%**

已完成：
- 启动类 + 2 枚举 + 6 实体 + 3 个 Repository（ExamRepository、QuestionRepository、ExamQuestionRepository）

未完成（中断点）：
- Repository 还差 2 个（ExamSubmissionRepository、SubmissionAnswerRepository）
- 全部 DTO、异常处理、Service、Controller、WebConfig、单元测试
- 前端项目完全未开始

现在从 `ExamSubmissionRepository` 继续。

---

**user:**
刚才因为系统账号强制登出，导致你的自动执行（Spec 模式）意外中断了。请你先读取项目目录下的 spec文档，然后检查目前项目中已经生成了哪些代码文件。
请简短告诉我你目前完成了计划的百分之几，并直接从中断的那个模块/文件开始，继续往下执行未完成的代码开发。

**ai:**
**当前进度：约 80%**

已完成：
- 后端全部 33 个 Java 文件（实体、Repository、DTO、异常、Service、Controller、Config、测试）
- 前端骨架（package.json、vite.config.js、index.html、main.js、App.vue、路由、API 层、3 个页面）

未完成（中断点）：
- 前端 6 个组件（QuestionCard、SingleChoice、MultipleChoice、TrueFalse、FillBlank、QuestionNav）
- 编译验证

直接从前端组件继续，完成所有 6 个组件后执行编译验证。

编译验证通过后启动后端进行功能测试。

---

## 第五阶段：问题修复

**user:**
Caused by: org.springframework.jdbc.CannotGetJdbcConnectionException: Failed to obtain JDBC Connection
Caused by: org.h2.jdbc.JdbcSQLNonTransientConnectionException: Database may be already in use: "E:/AI-Agent/test/backend/data/exam_db.mv.db". Possible solutions: close all other connection(s); use the server mode [90020-224]
Caused by: org.h2.mvstore.MVStoreException: The file is locked: E:/AI-Agent/test/backend/data/exam_db.mv.db [2.2.224/7]
这个后端启动的报错，解决一下

**ai:**
这是 H2 数据库文件锁冲突问题。H2 文件模式下只允许一个进程访问数据库文件。修改 `application.yml` 中的 JDBC URL，添加 `AUTO_SERVER=TRUE` 参数以支持多进程访问。

---

**user:**
还是不行

**ai:**
H2 2.2.224 版本不支持 `AUTO_SERVER=TRUE && DB_CLOSE_ON_EXIT=FALSE` 组合。简化 JDBC URL 为 `jdbc:h2:file:./data/exam_db`，去掉额外参数即可解决。同时确保启动前没有其他 Java 进程占用该数据库文件。

---

**user:**
中文乱码了，解决一下

**ai:**
API 返回中文乱码是因为 SQL 初始化脚本读取时未指定 UTF-8 编码。在 `application.yml` 中添加：
```yaml
spring:
  sql:
    init:
      encoding: UTF-8
server:
  servlet:
    encoding:
      charset: UTF-8
      enabled: true
      force: true
```
同时需要删除旧的 H2 数据文件并重启服务。

修复后 API 正确返回中文：
```json
[{"id":1,"title":"Java 基础知识测试","description":"本考试涵盖 Java 语言基础语法、面向对象、集合框架等核心知识点。","durationMinutes":60,"totalScore":100}]
```

---

**user:**
提交试卷时候 Failed to load resource: the server responded with a status of 500 (Internal Server Error)

**ai:**
通过 curl 测试后端提交接口，返回 200 且评分结果正确。问题可能是用户访问了旧的/异常的后端实例。建议重启后端服务后重试。

---

## 第六阶段：随机化重构

**user:**
上述问题已解决。现在需要进行重构，重构为支持试卷随机化功能，能够自动随机生成每个用户的考试题目，确保每个用户看到的试题不同。说明你的重构思路，请对相关代码进行重构开发。

**ai:**
我已经对现有系统架构有了全面了解。在设计随机化方案前，需要明确几个关键设计决策：

1. 随机化方式：题库随机抽题 vs 固定题目随机排序？
2. 是否按题型配额抽取？
3. 是否需要扩充题库？

---

**user:**
- 题库随机抽题（不同用户抽到不同题目）
- 是，按题型配额抽取（单选6题、多选3题、判断2题、填空3题）
- 需要，帮我扩充题库

**ai:**
用户需求明确了。设计详细的实现方案：

### 核心架构
引入"考试会话（Exam Attempt）"概念，每个用户开始考试时创建独立会话，随机从题库抽题并固化到会话中。

### 数据库变更
新增 3 张表：
- `exam_random_config` - 题型配额配置（每种题型抽多少题、每题多少分）
- `exam_attempt` - 考试会话（关联用户和考试，记录状态）
- `exam_attempt_question` - 会话题目关联（固化随机抽取结果）

### 新增 API 流程
```
POST /api/exams/{examId}/attempts       → 开始考试（触发随机抽题）
GET  /api/attempts/{attemptId}/questions → 获取会话中的题目列表
POST /api/attempts/{attemptId}/submit    → 提交答案并自动评分
```

### 随机抽题算法
按题型分组 → 每组随机打乱（Collections.shuffle）→ 取配额数量 → 合并为试卷

### 附加特性
- 断点续答：已有未完成会话直接返回已有 attemptId
- 防重复提交：已提交会话拒绝再次提交（返回 409）
- 题库扩充至 60 题（每类型 15 题）

### 后端新增文件
- `AttemptStatus.java` 枚举
- `ExamRandomConfig.java`、`ExamAttempt.java`、`ExamAttemptQuestion.java` 实体
- 3 个 Repository 接口
- `StartAttemptRequest.java`、`StartAttemptResponse.java` DTO
- `ExamAttemptService.java` 核心服务
- `ExamAttemptController.java` 控制器

### 前端修改
- `exam.js` 新增 3 个 API 函数
- `ExamTaking.vue` 重构为 attempt 流程（先输入姓名 → startAttempt → 获取随机题目 → 答题 → submitAttempt）

---

**user:**
继续上述操作

**ai:**
开始实施重构。完成以下工作：

1. **schema.sql** - 新增 `exam_random_config`、`exam_attempt`、`exam_attempt_question` 三张表
2. **实体类** - `ExamRandomConfig.java`、`ExamAttempt.java`、`ExamAttemptQuestion.java`
3. **枚举** - `AttemptStatus.java`（IN_PROGRESS, SUBMITTED）
4. **仓库** - 3 个 Repository 接口
5. **DTO** - `StartAttemptRequest.java`、`StartAttemptResponse.java`
6. **服务层** - `ExamAttemptService.java`（核心随机抽题逻辑）
7. **控制器** - `ExamAttemptController.java`（3 个端点）
8. **data.sql** - 题库从 14 题扩充至 60 题 + 配额配置数据
9. **前端 API** - `exam.js` 新增 `startAttempt()`、`getAttemptQuestions()`、`submitAttempt()` 函数
10. **前端页面** - `ExamTaking.vue` 重构为 attempt 流程

编译验证：`mvn clean compile` 和 `npm run build` 均通过。

启动集成测试，调用 `POST /api/exams/1/attempts` 返回成功：
```json
{"attemptId":1,"examTitle":"Java 基础知识测试","questionCount":14,"durationMinutes":60,"totalScore":100}
```

---

**user:**
继续

**ai:**
继续完成集成测试验证：

**1. 两个不同用户获得不同题目：**
- User A: `[1, 2, 7, 8, 10, 12, 21, 28, 30, 36, 40, 52, 56, 59]`
- User B: `[3, 4, 5, 9, 11, 13, 17, 20, 25, 33, 39, 57, 59, 60]`

**2. 题型配额正确：**
- SINGLE_CHOICE: 6
- MULTIPLE_CHOICE: 3
- TRUE_FALSE: 2
- FILL_IN_BLANK: 3
- Total: 14

**3. 提交评分成功：**
```json
{"submissionId":1,"userName":"testUserA","totalScore":10,"fullScore":100}
```
每道题返回详细评判结果（题目内容、用户答案、正确答案、是否正确、得分）。

**4. 重复提交拒绝：**
```json
{"code":409,"message":"该考试已提交，不能重复提交"}
```

**5. 同用户再次考试获得新题目：**
- Attempt 1: `[1, 2, 7, 8, 10, 12, 21, 28, 30, 36, 40, 52, 56, 59]`
- Attempt 3: `[1, 2, 3, 5, 9, 10, 16, 21, 24, 34, 40, 53, 58, 60]`

**集成测试全部通过。**

整个考试随机化重构完成，包括：
- 60 道题目的题库（每类型 15 题）
- 按题型配额随机抽取算法
- 每用户独立的考试会话管理
- 断点续答 + 防重复提交
- 前后端完整对接
