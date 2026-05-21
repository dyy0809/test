-- ============================================================
-- 在线考试系统 - 初始化测试数据（随机抽题版）
-- 题库：60 道题（15单选 + 15多选 + 15判断 + 15填空）
-- 抽题配额：6单选×5分 + 3多选×10分 + 2判断×5分 + 3填空×10分 = 100分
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
(1, 'Java 基础知识测试', '本考试涵盖 Java 语言基础语法、面向对象、集合框架等核心知识点。每次考试随机抽取题目，确保每位考生试卷不同。', 60, 100);

-- ============================================================
-- 题目数据 - 单选题（15题，每题5分）
-- ============================================================
INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(1, 'Java 中哪个关键字用于实现继承？', 'SINGLE_CHOICE', '["A. implements","B. extends","C. inherit","D. super"]', 'B', 5),
(2, '以下哪个不是 Java 的基本数据类型？', 'SINGLE_CHOICE', '["A. int","B. boolean","C. String","D. double"]', 'C', 5),
(3, 'Java 中用于强制退出循环的关键字是？', 'SINGLE_CHOICE', '["A. continue","B. return","C. break","D. exit"]', 'C', 5),
(4, '下面哪个集合类是线程安全的？', 'SINGLE_CHOICE', '["A. ArrayList","B. HashMap","C. LinkedList","D. ConcurrentHashMap"]', 'D', 5),
(5, 'Java 程序的入口方法签名是？', 'SINGLE_CHOICE', '["A. public void main(String[] args)","B. public static void main(String[] args)","C. static void main(String args)","D. public static int main(String[] args)"]', 'B', 5),
(6, '以下哪个修饰符使得变量在所有类中均可访问？', 'SINGLE_CHOICE', '["A. private","B. protected","C. default","D. public"]', 'D', 5),
(7, 'Java 中用于定义常量的关键字是？', 'SINGLE_CHOICE', '["A. const","B. final","C. static","D. immutable"]', 'B', 5),
(8, '哪个方法可以获取字符串的长度？', 'SINGLE_CHOICE', '["A. size()","B. count()","C. length()","D. getLength()"]', 'C', 5),
(9, 'Java 中数组的索引从几开始？', 'SINGLE_CHOICE', '["A. 0","B. 1","C. -1","D. 取决于声明"]', 'A', 5),
(10, '以下哪个不是 Java 的访问修饰符？', 'SINGLE_CHOICE', '["A. public","B. private","C. friendly","D. protected"]', 'C', 5),
(11, 'Java 中创建对象使用哪个关键字？', 'SINGLE_CHOICE', '["A. create","B. new","C. alloc","D. make"]', 'B', 5),
(12, '以下哪种循环至少执行一次循环体？', 'SINGLE_CHOICE', '["A. for","B. while","C. do-while","D. foreach"]', 'C', 5),
(13, 'Java 中哪个类用于读取控制台输入？', 'SINGLE_CHOICE', '["A. System","B. Scanner","C. Console","D. Reader"]', 'B', 5),
(14, '以下哪个是 Java 的逻辑与运算符？', 'SINGLE_CHOICE', '["A. &","B. |","C. &&","D. ||"]', 'C', 5),
(15, 'String 类位于哪个包中？', 'SINGLE_CHOICE', '["A. java.util","B. java.io","C. java.lang","D. java.text"]', 'C', 5);

-- ============================================================
-- 题目数据 - 多选题（15题，每题10分）
-- ============================================================
INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(16, '以下哪些是 Java 面向对象的特性？（多选）', 'MULTIPLE_CHOICE', '["A. 封装","B. 继承","C. 多态","D. 编译"]', 'A,B,C', 10),
(17, '以下哪些接口属于 Java 集合框架？（多选）', 'MULTIPLE_CHOICE', '["A. List","B. Map","C. Set","D. Array"]', 'A,B,C', 10),
(18, '关于 Java 异常处理，以下哪些说法是正确的？（多选）', 'MULTIPLE_CHOICE', '["A. try块后必须跟catch块","B. finally块中的代码一定会执行","C. RuntimeException是非检查异常","D. 可以自定义异常类"]', 'B,C,D', 10),
(19, '以下哪些是 Java 中的基本数据类型？（多选）', 'MULTIPLE_CHOICE', '["A. int","B. String","C. boolean","D. char"]', 'A,C,D', 10),
(20, '以下哪些关键字可以用于类的定义？（多选）', 'MULTIPLE_CHOICE', '["A. class","B. interface","C. enum","D. method"]', 'A,B,C', 10),
(21, '关于 Java 线程，以下哪些说法正确？（多选）', 'MULTIPLE_CHOICE', '["A. 可以继承Thread类","B. 可以实现Runnable接口","C. start()方法启动线程","D. run()方法启动线程"]', 'A,B,C', 10),
(22, '以下哪些是 Java 中合法的变量名？（多选）', 'MULTIPLE_CHOICE', '["A. _name","B. $value","C. 2count","D. myVar"]', 'A,B,D', 10),
(23, '关于 Java 接口，以下哪些说法正确？（多选）', 'MULTIPLE_CHOICE', '["A. 接口中的方法默认是public","B. 接口可以包含常量","C. 一个类只能实现一个接口","D. Java 8后接口可以有默认方法"]', 'A,B,D', 10),
(24, '以下哪些是 Java 中的循环结构？（多选）', 'MULTIPLE_CHOICE', '["A. for","B. while","C. do-while","D. switch"]', 'A,B,C', 10),
(25, '以下哪些属于 Java 的包装类？（多选）', 'MULTIPLE_CHOICE', '["A. Integer","B. Boolean","C. String","D. Double"]', 'A,B,D', 10),
(26, '关于 Java 抽象类，以下哪些说法正确？（多选）', 'MULTIPLE_CHOICE', '["A. 不能直接实例化","B. 可以有构造方法","C. 必须包含抽象方法","D. 可以有非抽象方法"]', 'A,B,D', 10),
(27, '以下哪些是 Java IO 中的字节流？（多选）', 'MULTIPLE_CHOICE', '["A. InputStream","B. Reader","C. OutputStream","D. Writer"]', 'A,C', 10),
(28, '关于 Java 的 equals 和 ==，以下哪些说法正确？（多选）', 'MULTIPLE_CHOICE', '["A. ==比较引用地址","B. equals默认比较内容","C. String重写了equals","D. ==可以比较基本类型"]', 'A,C,D', 10),
(29, '以下哪些修饰符可以修饰方法？（多选）', 'MULTIPLE_CHOICE', '["A. static","B. final","C. abstract","D. private"]', 'A,B,C,D', 10),
(30, '关于 Java 的 HashMap，以下哪些说法正确？（多选）', 'MULTIPLE_CHOICE', '["A. 允许null键","B. 线程安全","C. 基于哈希表实现","D. 允许null值"]', 'A,C,D', 10);

-- ============================================================
-- 题目数据 - 判断题（15题，每题5分）
-- ============================================================
INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(31, 'Java 是一种纯面向对象的编程语言，不支持基本数据类型。', 'TRUE_FALSE', '["正确","错误"]', 'FALSE', 5),
(32, 'Java 中的 String 类是不可变的（immutable）。', 'TRUE_FALSE', '["正确","错误"]', 'TRUE', 5),
(33, 'Java 支持多重继承，一个类可以同时继承多个父类。', 'TRUE_FALSE', '["正确","错误"]', 'FALSE', 5),
(34, 'Java 中的 main 方法必须是 public static 的。', 'TRUE_FALSE', '["正确","错误"]', 'TRUE', 5),
(35, 'Java 中的接口可以包含构造方法。', 'TRUE_FALSE', '["正确","错误"]', 'FALSE', 5),
(36, 'finally 块中的代码即使发生异常也一定会执行。', 'TRUE_FALSE', '["正确","错误"]', 'TRUE', 5),
(37, 'Java 中的数组长度一旦确定就不能改变。', 'TRUE_FALSE', '["正确","错误"]', 'TRUE', 5),
(38, '在 Java 中，子类可以访问父类的 private 成员。', 'TRUE_FALSE', '["正确","错误"]', 'FALSE', 5),
(39, 'Java 中的 static 方法可以直接访问非 static 成员变量。', 'TRUE_FALSE', '["正确","错误"]', 'FALSE', 5),
(40, 'Java 中的 char 类型占用 2 个字节。', 'TRUE_FALSE', '["正确","错误"]', 'TRUE', 5),
(41, 'Java 中所有异常都必须被捕获或声明抛出。', 'TRUE_FALSE', '["正确","错误"]', 'FALSE', 5),
(42, 'Java 中可以使用 this 关键字调用本类的其他构造方法。', 'TRUE_FALSE', '["正确","错误"]', 'TRUE', 5),
(43, '抽象方法可以有方法体。', 'TRUE_FALSE', '["正确","错误"]', 'FALSE', 5),
(44, 'Java 编译后生成的字节码文件扩展名为 .class。', 'TRUE_FALSE', '["正确","错误"]', 'TRUE', 5),
(45, 'Java 中的局部变量在使用前必须初始化。', 'TRUE_FALSE', '["正确","错误"]', 'TRUE', 5);

-- ============================================================
-- 题目数据 - 填空题（15题，每题10分）
-- ============================================================
INSERT INTO question (id, content, type, options, correct_answer, score) VALUES
(46, 'Java 中所有类的顶级父类是 ____。', 'FILL_IN_BLANK', NULL, 'Object', 10),
(47, 'Java 中用于实现接口的关键字是 ____。', 'FILL_IN_BLANK', NULL, 'implements', 10),
(48, '在 Java 中，使用 ____ 关键字可以防止类被继承。', 'FILL_IN_BLANK', NULL, 'final', 10),
(49, 'Java 中用于导入包的关键字是 ____。', 'FILL_IN_BLANK', NULL, 'import', 10),
(50, 'Java 中声明抽象类的关键字是 ____。', 'FILL_IN_BLANK', NULL, 'abstract', 10),
(51, 'Java 中获取对象运行时类型的运算符是 ____。', 'FILL_IN_BLANK', NULL, 'instanceof', 10),
(52, 'Java 中用于定义包名的关键字是 ____。', 'FILL_IN_BLANK', NULL, 'package', 10),
(53, 'Java 中强制类型转换使用 ____ 运算符（填写符号）。', 'FILL_IN_BLANK', NULL, '()', 10),
(54, 'Java 中用于抛出异常的关键字是 ____。', 'FILL_IN_BLANK', NULL, 'throw', 10),
(55, 'Java 中声明常量时同时使用 static 和 ____ 关键字。', 'FILL_IN_BLANK', NULL, 'final', 10),
(56, 'Java 中线程同步使用的关键字是 ____。', 'FILL_IN_BLANK', NULL, 'synchronized', 10),
(57, '在 Java 中，所有的接口方法默认是 public 和 ____。', 'FILL_IN_BLANK', NULL, 'abstract', 10),
(58, 'Java 集合框架中，____ 接口表示有序且可重复的集合。', 'FILL_IN_BLANK', NULL, 'List', 10),
(59, 'Java 中用于在方法签名中声明可能抛出异常的关键字是 ____。', 'FILL_IN_BLANK', NULL, 'throws', 10),
(60, 'Java 中用于创建子类的关键字是 ____。', 'FILL_IN_BLANK', NULL, 'extends', 10);

-- ============================================================
-- 考试-题目关联数据（题库池：60道题全部关联到考试1）
-- ============================================================
INSERT INTO exam_question (exam_id, question_id, sort_order) VALUES
(1, 1, 1), (1, 2, 2), (1, 3, 3), (1, 4, 4), (1, 5, 5),
(1, 6, 6), (1, 7, 7), (1, 8, 8), (1, 9, 9), (1, 10, 10),
(1, 11, 11), (1, 12, 12), (1, 13, 13), (1, 14, 14), (1, 15, 15),
(1, 16, 16), (1, 17, 17), (1, 18, 18), (1, 19, 19), (1, 20, 20),
(1, 21, 21), (1, 22, 22), (1, 23, 23), (1, 24, 24), (1, 25, 25),
(1, 26, 26), (1, 27, 27), (1, 28, 28), (1, 29, 29), (1, 30, 30),
(1, 31, 31), (1, 32, 32), (1, 33, 33), (1, 34, 34), (1, 35, 35),
(1, 36, 36), (1, 37, 37), (1, 38, 38), (1, 39, 39), (1, 40, 40),
(1, 41, 41), (1, 42, 42), (1, 43, 43), (1, 44, 44), (1, 45, 45),
(1, 46, 46), (1, 47, 47), (1, 48, 48), (1, 49, 49), (1, 50, 50),
(1, 51, 51), (1, 52, 52), (1, 53, 53), (1, 54, 54), (1, 55, 55),
(1, 56, 56), (1, 57, 57), (1, 58, 58), (1, 59, 59), (1, 60, 60);

-- ============================================================
-- 随机抽题配置（按题型配额）
-- 单选6题×5分=30 + 多选3题×10分=30 + 判断2题×5分=10 + 填空3题×10分=30 = 100分
-- ============================================================
INSERT INTO exam_random_config (exam_id, question_type, draw_count, score_per_question) VALUES
(1, 'SINGLE_CHOICE',   6,  5),
(1, 'MULTIPLE_CHOICE', 3, 10),
(1, 'TRUE_FALSE',      2,  5),
(1, 'FILL_IN_BLANK',   3, 10);
