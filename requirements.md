# 在线考试系统 - 需求文档

## 1. 项目概述

### 1.1 项目简介

本系统是一个简单的在线考试系统，支持用户选择题目并提交答案，系统根据预设答案自动评分并展示考试结果。

### 1.2 技术栈

| 层级 | 技术选型 |
|------|----------|
| 后端框架 | Java + Spring Boot |
| 数据持久层 | Spring Data JPA |
| 数据库 | H2（文件存储模式） |
| 前端框架 | Vue 3 |
| 前后端通信 | RESTful API（JSON） |

### 1.3 系统架构

```
┌─────────────┐       HTTP/JSON       ┌─────────────────────────┐
│   Vue 前端   │ ◄──────────────────► │  Spring Boot 后端        │
│             │                        │  ├── Controller 层       │
│  - 考试页面  │                        │  ├── Service 层          │
│  - 结果页面  │                        │  ├── Repository 层       │
└─────────────┘                        │  └── Entity 层           │
                                       └───────────┬─────────────┘
                                                   │
                                                   ▼
                                       ┌─────────────────────────┐
                                       │   H2 数据库（文件模式）    │
                                       └─────────────────────────┘
```

---

## 2. 功能模块

### 2.1 题目管理模块

#### 功能描述
- 系统预置考试题目，包含题目内容、选项（如适用）和正确答案
- 支持四种题目类型：单选题、多选题、判断题、填空题
- 题目通过数据库初始化脚本预置

#### 题目类型说明

| 题目类型 | 说明 | 选项 | 答案格式 |
|----------|------|------|----------|
| 单选题（SINGLE_CHOICE） | 从多个选项中选择一个正确答案 | 有，如 A/B/C/D | 单个字母，如 `"A"` |
| 多选题（MULTIPLE_CHOICE） | 从多个选项中选择多个正确答案 | 有，如 A/B/C/D | 多个字母逗号分隔，如 `"A,B,C"` |
| 判断题（TRUE_FALSE） | 判断陈述是否正确 | 固定为"正确"/"错误" | `"TRUE"` 或 `"FALSE"` |
| 填空题（FILL_IN_BLANK） | 根据题目填写正确文本 | 无 | 标准答案文本，如 `"面向对象"` |

#### 数据模型 - Question（题目）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| content | String | 题目内容（填空题用 `____` 标记填空位置） |
| type | Enum | 题目类型：SINGLE_CHOICE / MULTIPLE_CHOICE / TRUE_FALSE / FILL_IN_BLANK |
| options | String(JSON) | 选项列表，JSON 格式存储；判断题固定为 `["正确","错误"]`；填空题为 null |
| correctAnswer | String | 正确答案，单选存单个字母如 "A"，多选存多个字母如 "A,B,C"，判断题存 "TRUE"/"FALSE"，填空题存标准答案文本 |
| score | Integer | 该题分值 |

#### 接口定义

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/exams/{examId}/questions` | GET | 获取某场考试的所有题目（不返回正确答案） |

---

### 2.2 考试模块

#### 功能描述
- 系统预置考试信息（考试名称、包含的题目、时长等）
- 用户可以查看可用的考试列表
- 用户选择一场考试后开始答题

#### 数据模型 - Exam（考试）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| title | String | 考试名称 |
| description | String | 考试描述 |
| durationMinutes | Integer | 考试时长（分钟） |
| totalScore | Integer | 总分 |

#### 数据模型 - ExamQuestion（考试-题目关联）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| examId | Long | 关联的考试 ID |
| questionId | Long | 关联的题目 ID |
| sortOrder | Integer | 题目在考试中的排序 |

#### 接口定义

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/exams` | GET | 获取考试列表 |
| `/api/exams/{examId}` | GET | 获取考试详情 |

---

### 2.3 答题与提交模块

#### 功能描述
- 用户在前端逐题或一次性作答
- 用户提交所有答案后，系统记录提交时间
- 支持提交前修改已选答案

#### 数据模型 - ExamSubmission（考试提交记录）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| examId | Long | 关联的考试 ID |
| userName | String | 考生姓名/标识 |
| submitTime | LocalDateTime | 提交时间 |
| totalScore | Integer | 得分（评分后填入） |
| status | Enum | 状态：IN_PROGRESS / SUBMITTED / GRADED |

#### 数据模型 - SubmissionAnswer（提交的答案）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| submissionId | Long | 关联的提交记录 ID |
| questionId | Long | 关联的题目 ID |
| userAnswer | String | 用户作答，格式同 correctAnswer |
| isCorrect | Boolean | 是否正确（评分后填入） |
| earnedScore | Integer | 得分（评分后填入） |

#### 接口定义

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/exams/{examId}/submit` | POST | 提交考试答案 |

#### 提交请求体格式

```json
{
  "userName": "张三",
  "answers": [
    { "questionId": 1, "answer": "A" },
    { "questionId": 2, "answer": "A,B,C" },
    { "questionId": 3, "answer": "TRUE" },
    { "questionId": 4, "answer": "面向对象" }
  ]
}
```

---

### 2.4 自动评分模块

#### 功能描述
- 用户提交答案后，系统立即自动评分
- 评分逻辑：逐题比较用户答案与正确答案
- 评分完成后返回总得分和每题的对错情况

#### 评分规则

| 题目类型 | 评分逻辑 |
|----------|----------|
| 单选题 | 用户答案与正确答案完全一致则得满分，否则 0 分 |
| 多选题 | 用户答案与正确答案完全一致（忽略顺序）则得满分；少选或多选均得 0 分 |
| 判断题 | 用户答案与正确答案完全一致则得满分，否则 0 分 |
| 填空题 | 用户答案去除首尾空格后与正确答案完全一致（不区分大小写）则得满分，否则 0 分 |

#### 评分响应格式

```json
{
  "submissionId": 1,
  "examTitle": "Java 基础测试",
  "userName": "张三",
  "totalScore": 80,
  "fullScore": 100,
  "submitTime": "2026-05-17T10:30:00",
  "details": [
    {
      "questionId": 1,
      "questionContent": "Java中哪个关键字用于继承？",
      "userAnswer": "A",
      "correctAnswer": "A",
      "isCorrect": true,
      "earnedScore": 10
    }
  ]
}
```

---

### 2.5 成绩查询模块

#### 功能描述
- 用户提交后可立即查看考试结果
- 支持通过提交记录 ID 查询历史成绩

#### 接口定义

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/submissions/{submissionId}` | GET | 查询某次考试的成绩详情 |
| `/api/submissions?userName={name}` | GET | 查询某用户的所有考试记录 |

---

## 3. 前端页面设计

### 3.1 页面列表

| 页面 | 路由 | 功能 |
|------|------|------|
| 考试列表页 | `/` | 展示所有可用考试，点击进入考试 |
| 答题页 | `/exam/:examId` | 展示题目、选择答案、提交 |
| 结果页 | `/result/:submissionId` | 展示评分结果、每题对错详情 |

### 3.2 页面交互流程

```
考试列表页 ──点击开始考试──► 答题页 ──提交答案──► 结果页
                                                    │
                                    ◄──返回考试列表──┘
```

### 3.3 答题页交互细节

- 左侧/顶部显示题目导航（题号列表，已答题目标记不同颜色）
- 主区域展示当前题目内容和选项
- 单选题使用 Radio 组件
- 多选题使用 Checkbox 组件
- 判断题使用 Radio 组件（选项固定为"正确"/"错误"）
- 填空题使用 Input 文本输入框
- 底部显示"上一题"/"下一题"/"提交"按钮
- 提交前弹出确认框，提示未答题目数量

---

## 4. 边界条件与异常处理

### 4.1 输入校验

| 场景 | 校验规则 | 处理方式 |
|------|----------|----------|
| 用户名为空 | userName 不能为空或纯空格 | 返回 400，提示"请输入姓名" |
| 答案为空 | answers 数组不能为空 | 返回 400，提示"请至少回答一道题目" |
| 无效的题目 ID | questionId 必须属于该考试 | 返回 400，提示"题目不属于当前考试" |
| 无效的答案格式 | answer 必须是合法格式（选择题为合法选项字母，判断题为 TRUE/FALSE，填空题为非空文本） | 返回 400，提示"答案格式不正确" |
| 考试不存在 | examId 必须有效 | 返回 404，提示"考试不存在" |
| 重复提交 | 同一用户同一考试短时间内重复提交 | 返回 409，提示"请勿重复提交" |

### 4.2 业务边界条件

| 场景 | 处理方式 |
|------|----------|
| 用户未答全部题目就提交 | 允许提交，未答题目计 0 分 |
| 多选题答案顺序不同 | 忽略顺序，仅比较选项集合是否匹配 |
| 多选题少选或多选 | 均得 0 分，只有完全一致才得分 |
| 多选题用户答案有重复字母 | 去重后再比较 |
| 填空题答案有首尾空格 | 去除首尾空格后再比较 |
| 填空题答案大小写不同 | 不区分大小写比较 |
| 前端选项渲染顺序 | 按数据库存储顺序渲染，不随机打乱 |

### 4.3 全局异常处理

- 统一异常响应格式：
```json
{
  "code": 400,
  "message": "错误描述信息",
  "timestamp": "2026-05-17T10:30:00"
}
```
- 未捕获异常返回 500，不暴露内部堆栈信息

---

## 5. 数据库设计

### 5.1 H2 配置（文件模式）

```properties
spring.datasource.url=jdbc:h2:file:./data/exam_db
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
```

### 5.2 ER 关系图

```
┌──────────┐       ┌───────────────┐       ┌──────────┐
│   Exam   │ 1───N │  ExamQuestion │ N───1 │ Question │
└──────────┘       └───────────────┘       └──────────┘
      │
      │ 1
      │
      N
┌────────────────┐       ┌──────────────────┐
│ ExamSubmission │ 1───N │ SubmissionAnswer │
└────────────────┘       └──────────────────┘
      │
      N
      │
      │ 1
┌──────────┐
│ SysUser  │  （预留，当前版本 user_id 可为空）
└──────────┘
```

### 5.3 初始化数据

系统启动时通过 `data.sql` 预置一套示例数据：
- 3 个预置用户（admin/teacher/student，预留登录扩展）
- 1 场考试（如"Java 基础测试"）
- 14 道题目（6 道单选 + 3 道多选 + 2 道判断题 + 3 道填空题）
- 单选题每题 5 分，多选题每题 10 分，判断题每题 5 分，填空题每题 10 分
- 满分 100 分（6×5 + 3×10 + 2×5 + 3×10 = 30+30+10+30 = 100）

---

## 6. 非功能需求

| 项目 | 要求 |
|------|------|
| 部署方式 | 单体应用，前后端可分离部署或打包为一体 |
| 并发 | 无需考虑高并发，满足单用户使用即可 |
| 安全 | 本版本不要求用户登录认证 |
| 数据持久化 | H2 文件模式确保重启后数据不丢失 |
| 浏览器兼容 | 支持 Chrome、Edge 等现代浏览器 |
| API 文档 | 可选集成 Swagger/OpenAPI |

---

## 7. 项目结构规划

### 后端结构
```
src/main/java/com/exam/
├── controller/          # REST 控制器
│   ├── ExamController
│   └── SubmissionController
├── service/             # 业务逻辑
│   ├── ExamService
│   ├── QuestionService
│   └── GradingService   # 评分核心逻辑
├── repository/          # 数据访问
│   ├── ExamRepository
│   ├── QuestionRepository
│   └── SubmissionRepository
├── entity/              # JPA 实体
│   ├── Exam
│   ├── Question
│   ├── ExamQuestion
│   ├── ExamSubmission
│   └── SubmissionAnswer
├── dto/                 # 数据传输对象
│   ├── SubmitRequest
│   ├── SubmitResponse
│   └── GradeDetail
├── enums/               # 枚举
│   ├── QuestionType     # SINGLE_CHOICE, MULTIPLE_CHOICE, TRUE_FALSE, FILL_IN_BLANK
│   └── SubmissionStatus
└── exception/           # 异常处理
    ├── GlobalExceptionHandler
    └── BusinessException
```

### 前端结构
```
src/
├── views/
│   ├── ExamList.vue      # 考试列表页
│   ├── ExamTaking.vue    # 答题页
│   └── ExamResult.vue    # 结果页
├── components/
│   ├── QuestionCard.vue  # 题目卡片组件（根据题型渲染不同交互）
│   ├── OptionRadio.vue   # 单选选项组件（单选题、判断题复用）
│   ├── OptionCheckbox.vue # 多选选项组件
│   └── FillBlank.vue     # 填空题输入组件
├── api/
│   └── exam.js           # API 请求封装
├── router/
│   └── index.js          # 路由配置
└── App.vue
```

---

## 8. 核心业务流程

### 8.1 答题提交与评分流程

```
用户点击提交
    │
    ▼
前端收集所有答案 ──► 校验是否有未答题 ──► 弹出确认框
    │                                         │
    │                                    用户确认
    │                                         │
    ▼                                         ▼
POST /api/exams/{examId}/submit ◄─────────────┘
    │
    ▼
后端接收请求
    │
    ├── 校验 examId 是否存在
    ├── 校验 userName 非空
    ├── 校验 answers 格式
    │
    ▼
创建 ExamSubmission 记录（状态: SUBMITTED）
    │
    ▼
遍历每道题执行评分：
    ├── 获取该题正确答案和题目类型
    ├── 根据题目类型比较用户答案
    │   ├── 单选题：完全匹配 → 满分，否则 0 分
    │   ├── 多选题：完全匹配（忽略顺序） → 满分，少选或多选 → 0 分
    │   ├── 判断题：完全匹配 → 满分，否则 0 分
    │   └── 填空题：去首尾空格、忽略大小写后匹配 → 满分，否则 0 分
    ├── 记录 SubmissionAnswer（含 isCorrect、earnedScore）
    │
    ▼
计算总分，更新 ExamSubmission（状态: GRADED，totalScore）
    │
    ▼
返回评分结果 JSON
```

---

## 9. 验收标准

1. 用户可以从考试列表中选择考试并进入答题
2. 答题页根据题目类型正确渲染交互组件（单选 Radio、多选 Checkbox、判断 Radio、填空 Input）
3. 用户提交答案后，系统在 1 秒内返回评分结果
4. 评分结果页展示总分、每题的用户答案、正确答案和对错标记
5. 各题型评分规则正确执行：
   - 单选题：答对满分，答错 0 分
   - 多选题：完全一致满分，少选或多选均 0 分
   - 判断题：答对满分，答错 0 分
   - 填空题：忽略大小写和首尾空格匹配后，正确满分，错误 0 分
6. 输入校验能拦截非法请求并返回友好错误信息
7. H2 文件模式下重启应用后，提交记录和评分数据不丢失
8. 前端页面在现代浏览器中正常渲染，交互流畅
