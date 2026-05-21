-- ============================================================
-- 在线考试系统 - 初始化测试数据
-- 包含 1 场考试、14 道题目（6单选 + 3多选 + 2判断 + 3填空）
-- 满分：6×5 + 3×10 + 2×5 + 3×10 = 30+30+10+30 = 100 分
-- ============================================================

-- ============================================================
-- 预置用户数据（预留扩展，当前版本不强制登录）
-- ============================================================
INSERT INTO sys_user (id, username, password, nickname, role, enabled) VALUES
(1, 'admin',   '{noop}admin123',   '管理员', 'ADMIN',   TRUE),
(2, 'teacher', '{noop}teacher123', '张老师', 'TEACHER', TRUE),
(3, 'student', '{noop}student123', '李同学', 'STUDENT', TRUE);

-- ============================================================
-- 考试数据
-- ============================================================
INSERT INTO exam (id, title, description, duration_minutes, total_score) VALUES
(1, 'Java 基础知识测试', '本考试涵盖 Java 语言基础语法、面向对象、集合框架等核心知识点。', 60, 100);

-- ============================================================
-- 题目数据 - 单选题（6题，每题5分，共30分）
-- ============================================================
INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(1,
 'Java 中哪个关键字用于实现继承？',
 'SINGLE_CHOICE',
 '["A. implements","B. extends","C. inherit","D. super"]',
 'B',
 5);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(2,
 '以下哪个不是 Java 的基本数据类型？',
 'SINGLE_CHOICE',
 '["A. int","B. boolean","C. String","D. double"]',
 'C',
 5);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(3,
 'Java 中用于强制退出循环的关键字是？',
 'SINGLE_CHOICE',
 '["A. continue","B. return","C. break","D. exit"]',
 'C',
 5);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(4,
 '下面哪个集合类是线程安全的？',
 'SINGLE_CHOICE',
 '["A. ArrayList","B. HashMap","C. LinkedList","D. ConcurrentHashMap"]',
 'D',
 5);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(5,
 'Java 程序的入口方法签名是？',
 'SINGLE_CHOICE',
 '["A. public void main(String[] args)","B. public static void main(String[] args)","C. static void main(String args)","D. public static int main(String[] args)"]',
 'B',
 5);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(6,
 '以下哪个修饰符使得变量在所有类中均可访问？',
 'SINGLE_CHOICE',
 '["A. private","B. protected","C. default","D. public"]',
 'D',
 5);

-- ============================================================
-- 题目数据 - 多选题（3题，每题10分，共30分）
-- ============================================================
INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(7,
 '以下哪些是 Java 面向对象的特性？（多选）',
 'MULTIPLE_CHOICE',
 '["A. 封装","B. 继承","C. 多态","D. 编译"]',
 'A,B,C',
 10);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(8,
 '以下哪些接口属于 Java 集合框架？（多选）',
 'MULTIPLE_CHOICE',
 '["A. List","B. Map","C. Set","D. Array"]',
 'A,B,C',
 10);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(9,
 '关于 Java 异常处理，以下哪些说法是正确的？（多选）',
 'MULTIPLE_CHOICE',
 '["A. try块后必须跟catch块","B. finally块中的代码一定会执行","C. RuntimeException是非检查异常","D. 可以自定义异常类"]',
 'B,C,D',
 10);

-- ============================================================
-- 题目数据 - 判断题（2题，每题5分，共10分）
-- ============================================================
INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(10,
 'Java 是一种纯面向对象的编程语言，不支持基本数据类型。',
 'TRUE_FALSE',
 '["正确","错误"]',
 'FALSE',
 5);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(11,
 'Java 中的 String 类是不可变的（immutable）。',
 'TRUE_FALSE',
 '["正确","错误"]',
 'TRUE',
 5);

-- ============================================================
-- 题目数据 - 填空题（3题，每题10分，共30分）
-- ============================================================
INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(12,
 'Java 中所有类的顶级父类是 ____。',
 'FILL_IN_BLANK',
 NULL,
 'Object',
 10);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(13,
 'Java 中用于实现接口的关键字是 ____。',
 'FILL_IN_BLANK',
 NULL,
 'implements',
 10);

INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(14,
 '在 Java 中，使用 ____ 关键字可以防止类被继承。',
 'FILL_IN_BLANK',
 NULL,
 'final',
 10);

-- ============================================================
-- 考试-题目关联数据（按顺序关联14道题）
-- ============================================================
INSERT INTO exam_question (exam_id, question_id, sort_order) VALUES
(1, 1,  1),
(1, 2,  2),
(1, 3,  3),
(1, 4,  4),
(1, 5,  5),
(1, 6,  6),
(1, 7,  7),
(1, 8,  8),
(1, 9,  9),
(1, 10, 10),
(1, 11, 11),
(1, 12, 12),
(1, 13, 13),
(1, 14, 14);
