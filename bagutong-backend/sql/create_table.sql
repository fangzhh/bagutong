# 数据库初始化

-- 创建库
create database if not exists bagutong;

-- 切换库
use bagutong;

-- 用户表
create table if not exists user
(
    id bigint auto_increment comment 'id' primary key,
    user_account varchar(256) not null comment '账号',
    user_password varchar(512) not null comment '密码',
    union_id varchar(256) null comment '微信开放平台id',
    mp_open_id varchar(256) null comment '公众号openId',
    user_name varchar(256) null comment '用户昵称',
    user_avatar varchar(1024) null comment '用户头像',
    user_profile varchar(512) null comment '用户简介',
    user_role varchar(256) default 'user' not null comment '用户角色 user/admin/ban',
    edit_time datetime default CURRENT_TIMESTAMP not null comment '编辑时间',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete tinyint default 0 not null comment '是否删除',
    index idx_union_id (union_id)
) comment '用户表' collate = utf8mb4_unicode_ci;


-- 题库表
create table if not exists question_bank
(
    id bigint auto_increment comment 'id' primary key,
    title varchar(256) not null comment '标题',
    description text null comment '描述',
    picture varchar(2048) null comment '图片',
    user_id bigint not null comment '创建用户id',
    priority int default 0 not null comment '优先级（数值越大优先展示）',
    view_count bigint default 0 not null comment '浏览量',
    edit_time datetime default CURRENT_TIMESTAMP not null comment '编辑时间',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete tinyint default 0 not null comment '是否删除',
    isPublic tinyint default 0 not null comment '是否公开',
    index idx_title (title),
    index idx_user_id (user_id)
) comment '题库表' collate = utf8mb4_unicode_ci;


-- 题目表
create table if not exists question
(
    id bigint auto_increment comment 'id' primary key,
    title varchar(256) null comment '标题',
    content text null comment '内容',
    tags varchar(1024) null comment '标签列表（json数组）',
    answer text null comment '推荐答案',
    user_id bigint not null comment '创建用户id',
    view_count bigint default 0 not null comment '浏览量',
    priority int default 0 not null comment '优先级（数值越大越靠前）',
    source varchar(512) null comment '题目来源',
    like_count bigint default 0 not null comment '点赞数量',
    edit_time datetime default CURRENT_TIMESTAMP not null comment '编辑时间',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    is_delete tinyint default 0 not null comment '是否删除',
    index idx_title (title),
    index idx_user_id (user_id)
) comment '题目表' collate = utf8mb4_unicode_ci;

-- 题库题目关系表
create table if not exists question_bank_question
(
    id bigint auto_increment comment 'id' primary key,
    question_bank_id bigint not null comment '题库id',
    question_id bigint not null comment '题目id',
    user_id bigint not null comment '创建用户id',
    order_num int default 0 not null comment '题目顺序（越小越靠前）',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    unique (question_bank_id, question_id)
) comment '题库-题目关联表（硬删除）' collate = utf8mb4_unicode_ci;

-- ========================================
-- 初始化测试数据
-- ========================================

-- 插入测试用户数据
-- 密码都是: 12345678 (经过加密后的值)
INSERT INTO user (id, user_account, user_password, user_name, user_avatar, user_profile, user_role) VALUES
(1, 'admin', 'b0dd3697a192885d7c055db46155b26a', '管理员', 'https://www.code-nav.cn/logo.png', '我是系统管理员', 'admin'),
(2, 'zhangsan', 'b0dd3697a192885d7c055db46155b26a', '张三', 'https://img1.baidu.com/it/u=1645832347,2375824523&fm=253&fmt=auto&app=138&f=JPEG', 'Java开发工程师，热爱编程', 'user'),
(3, 'lisi', 'b0dd3697a192885d7c055db46155b26a', '李四', 'https://img0.baidu.com/it/u=2396068252,4277062836&fm=253&fmt=auto&app=138&f=JPEG', '前端开发者，喜欢Vue和React', 'user'),
(4, 'wangwu', 'b0dd3697a192885d7c055db46155b26a', '王五', 'https://img2.baidu.com/it/u=2778471297,524433918&fm=253&fmt=auto&app=138&f=JPEG', '算法爱好者，ACM选手', 'user'),
(5, 'zhaoliu', 'b0dd3697a192885d7c055db46155b26a', '赵六', 'https://img1.baidu.com/it/u=3380498097,1474645812&fm=253&fmt=auto&app=138&f=JPEG', '全栈工程师，技术栈广泛', 'user');

-- 插入题库数据
INSERT INTO question_bank (id, title, description, picture, user_id, priority, view_count) VALUES
(1, 'Java面试宝典', '涵盖Java基础、集合、并发、JVM等核心知识点，适合准备Java面试的同学', 'https://img-blog.csdnimg.cn/img_convert/1b9a0f0e3c3e4f5e8f5e8f5e8f5e8f5e.png', 1, 100, 15230),
(2, '前端面试题库', '包含HTML、CSS、JavaScript、Vue、React等前端技术栈面试题', 'https://img-blog.csdnimg.cn/img_convert/2b9a0f0e3c3e4f5e8f5e8f5e8f5e8f5e.png', 1, 90, 12450),
(3, '算法与数据结构', '经典算法题目集合，包含数组、链表、树、图、动态规划等', 'https://img-blog.csdnimg.cn/img_convert/3b9a0f0e3c3e4f5e8f5e8f5e8f5e8f5e.png', 1, 95, 18900),
(4, 'MySQL数据库面试', 'MySQL数据库相关面试题，包含索引、事务、锁、优化等', 'https://img-blog.csdnimg.cn/img_convert/4b9a0f0e3c3e4f5e8f5e8f5e8f5e8f5e.png', 2, 85, 9870),
(5, 'Spring框架精讲', 'Spring、Spring Boot、Spring Cloud相关面试题和知识点', 'https://img-blog.csdnimg.cn/img_convert/5b9a0f0e3c3e4f5e8f5e8f5e8f5e8f5e.png', 2, 88, 11200),
(6, '计算机网络基础', '计算机网络协议、TCP/IP、HTTP等基础知识', 'https://img-blog.csdnimg.cn/img_convert/6b9a0f0e3c3e4f5e8f5e8f5e8f5e8f5e.png', 3, 80, 7650),
(7, '操作系统原理', '操作系统核心概念，进程、线程、内存管理、文件系统等', 'https://img-blog.csdnimg.cn/img_convert/7b9a0f0e3c3e4f5e8f5e8f5e8f5e8f5e.png', 3, 82, 6540),
(8, 'Redis缓存技术', 'Redis数据结构、持久化、集群、应用场景等', 'https://img-blog.csdnimg.cn/img_convert/8b9a0f0e3c3e4f5e8f5e8f5e8f5e8f5e.png', 4, 75, 8920);

-- 插入题目数据
INSERT INTO question (id, title, content, tags, answer, user_id, view_count, priority, source, like_count) VALUES
-- Java基础题目
(1, '什么是Java虚拟机（JVM）？', 'Java虚拟机是什么？它的作用是什么？请详细说明。', '["Java", "JVM", "基础"]',
'Java虚拟机（JVM）是一个虚拟的计算机，它有自己的指令集并使用不同的存储区域。JVM的主要作用是：\n1. 加载代码\n2. 验证代码\n3. 执行代码\n4. 提供运行时环境\n\nJVM的主要特点：\n- 平台无关性：一次编译，到处运行\n- 自动内存管理：垃圾回收机制\n- 安全性：字节码验证\n- 多线程支持',
1, 2340, 100, 'LeetCode', 156),

(2, 'Java中==和equals的区别', '请说明Java中==运算符和equals()方法的区别', '["Java", "基础", "面试"]',
'==和equals的区别：\n\n1. ==运算符：\n- 基本数据类型：比较的是值\n- 引用数据类型：比较的是内存地址\n\n2. equals()方法：\n- Object类中的equals()默认比较内存地址\n- String等类重写了equals()，比较的是内容\n- 可以根据需要重写equals()方法\n\n示例：\nString s1 = new String("hello");\nString s2 = new String("hello");\ns1 == s2; // false，不同对象\ns1.equals(s2); // true，内容相同',
1, 1890, 95, '牛客网', 234),

(3, 'ArrayList和LinkedList的区别', '请详细说明ArrayList和LinkedList的区别和使用场景', '["Java", "集合", "数据结构"]',
'ArrayList和LinkedList的主要区别：\n\n1. 底层实现：\n- ArrayList：基于动态数组\n- LinkedList：基于双向链表\n\n2. 性能特点：\n- ArrayList：随机访问快O(1)，插入删除慢O(n)\n- LinkedList：随机访问慢O(n)，插入删除快O(1)\n\n3. 内存占用：\n- ArrayList：连续内存，空间利用率高\n- LinkedList：需要额外空间存储指针\n\n4. 使用场景：\n- ArrayList：频繁查询，少量插入删除\n- LinkedList：频繁插入删除，少量查询',
2, 3210, 90, '力扣', 445),

-- 前端题目
(4, 'Vue2和Vue3的区别', '请说明Vue2和Vue3的主要区别', '["Vue", "前端", "框架"]',
'Vue2和Vue3的主要区别：\n\n1. 性能提升：\n- Vue3使用Proxy替代Object.defineProperty\n- 更快的虚拟DOM\n- 更小的打包体积\n\n2. Composition API：\n- 更好的逻辑复用\n- 更好的TypeScript支持\n- 更灵活的代码组织\n\n3. 新特性：\n- Teleport组件\n- Fragments支持\n- Suspense组件\n\n4. 生命周期变化：\n- beforeDestroy -> beforeUnmount\n- destroyed -> unmounted',
3, 2780, 88, 'MDN', 312),

(5, '什么是闭包？', 'JavaScript中的闭包是什么？请举例说明', '["JavaScript", "前端", "基础"]',
'闭包是指有权访问另一个函数作用域中变量的函数。\n\n特点：\n1. 函数嵌套函数\n2. 内部函数可以访问外部函数的变量\n3. 外部函数执行完后，变量不会被销毁\n\n示例：\nfunction outer() {\n  let count = 0;\n  return function inner() {\n    count++;\n    console.log(count);\n  }\n}\nconst counter = outer();\ncounter(); // 1\ncounter(); // 2\n\n应用场景：\n- 数据私有化\n- 函数柯里化\n- 防抖节流',
3, 4120, 92, '掘金', 567),

-- 算法题目
(6, '两数之和', '给定一个整数数组nums和一个目标值target，请找出数组中和为目标值的两个整数的下标', '["算法", "数组", "哈希表"]',
'解法一：暴力法（时间复杂度O(n²)）\n遍历每个元素，再遍历其后的元素，判断和是否等于target\n\n解法二：哈希表（时间复杂度O(n)）\npublic int[] twoSum(int[] nums, int target) {\n    Map<Integer, Integer> map = new HashMap<>();\n    for (int i = 0; i < nums.length; i++) {\n        int complement = target - nums[i];\n        if (map.containsKey(complement)) {\n            return new int[] { map.get(complement), i };\n        }\n        map.put(nums[i], i);\n    }\n    return null;\n}',
4, 5670, 100, 'LeetCode', 892),

(7, '反转链表', '给定一个单链表，请反转该链表并返回反转后的链表', '["算法", "链表", "经典题"]',
'解法一：迭代法\npublic ListNode reverseList(ListNode head) {\n    ListNode prev = null;\n    ListNode curr = head;\n    while (curr != null) {\n        ListNode next = curr.next;\n        curr.next = prev;\n        prev = curr;\n        curr = next;\n    }\n    return prev;\n}\n\n解法二：递归法\npublic ListNode reverseList(ListNode head) {\n    if (head == null || head.next == null) {\n        return head;\n    }\n    ListNode newHead = reverseList(head.next);\n    head.next.next = head;\n    head.next = null;\n    return newHead;\n}',
4, 4890, 98, 'LeetCode', 756),

-- 数据库题目
(8, 'MySQL索引的类型和区别', '请说明MySQL中索引的类型及其区别', '["MySQL", "数据库", "索引"]',
'MySQL索引类型：\n\n1. B+Tree索引（最常用）：\n- 适用于全值匹配、范围查询\n- InnoDB和MyISAM默认索引\n\n2. Hash索引：\n- 只支持等值查询\n- Memory引擎支持\n\n3. 全文索引：\n- 用于文本搜索\n- MyISAM和InnoDB支持\n\n4. 空间索引：\n- 用于地理数据\n\n按功能分类：\n- 主键索引：唯一且不能为空\n- 唯一索引：值唯一但可以为空\n- 普通索引：最基本的索引\n- 组合索引：多个字段组成',
2, 3450, 85, '牛客网', 423),

(9, '事务的ACID特性', '请详细说明数据库事务的ACID特性', '["MySQL", "数据库", "事务"]',
'ACID是数据库事务的四大特性：\n\n1. 原子性（Atomicity）：\n- 事务是最小执行单位\n- 要么全部成功，要么全部失败\n- 通过undo log实现\n\n2. 一致性（Consistency）：\n- 事务执行前后数据保持一致\n- 满足所有约束条件\n\n3. 隔离性（Isolation）：\n- 并发事务之间相互隔离\n- 通过锁和MVCC实现\n- 四种隔离级别\n\n4. 持久性（Durability）：\n- 事务提交后永久保存\n- 通过redo log实现',
2, 2890, 88, '面试宝典', 389),

-- Spring题目
(10, 'Spring Bean的生命周期', '请详细说明Spring Bean的生命周期', '["Spring", "框架", "Bean"]',
'Spring Bean的生命周期：\n\n1. 实例化（Instantiation）\n- 通过反射创建Bean实例\n\n2. 属性赋值（Populate）\n- 依赖注入\n\n3. 初始化（Initialization）\n- BeanNameAware\n- BeanFactoryAware\n- ApplicationContextAware\n- BeanPostProcessor的前置处理\n- InitializingBean的afterPropertiesSet\n- 自定义init-method\n- BeanPostProcessor的后置处理\n\n4. 使用（In Use）\n- Bean可以被使用\n\n5. 销毁（Destruction）\n- DisposableBean的destroy\n- 自定义destroy-method',
2, 3120, 90, '掘金', 478),

-- 网络题目
(11, 'HTTP和HTTPS的区别', '请说明HTTP和HTTPS的区别', '["网络", "HTTP", "安全"]',
'HTTP和HTTPS的主要区别：\n\n1. 安全性：\n- HTTP：明文传输，不安全\n- HTTPS：加密传输（SSL/TLS），安全\n\n2. 端口：\n- HTTP：默认80端口\n- HTTPS：默认443端口\n\n3. 证书：\n- HTTP：不需要证书\n- HTTPS：需要CA证书\n\n4. 性能：\n- HTTP：速度快\n- HTTPS：需要加密解密，稍慢\n\n5. SEO：\n- HTTPS有更好的搜索排名',
3, 2670, 82, 'MDN', 345),

(12, 'TCP三次握手和四次挥手', '请详细说明TCP的三次握手和四次挥手过程', '["网络", "TCP", "协议"]',
'TCP三次握手：\n1. 客户端发送SYN\n2. 服务端返回SYN+ACK\n3. 客户端发送ACK\n\n为什么需要三次？\n- 确认双方收发能力正常\n- 防止已失效的连接请求\n\nTCP四次挥手：\n1. 客户端发送FIN\n2. 服务端返回ACK\n3. 服务端发送FIN\n4. 客户端返回ACK\n\n为什么需要四次？\n- 服务端可能还有数据要发送\n- 需要等待数据发送完毕\n\nTIME_WAIT状态：\n- 确保对方收到ACK\n- 等待2MSL时间',
3, 3890, 95, '计算机网络', 512),

-- Redis题目
(13, 'Redis的数据类型及应用场景', '请说明Redis的数据类型及其应用场景', '["Redis", "缓存", "数据结构"]',
'Redis的五种基本数据类型：\n\n1. String（字符串）：\n- 应用：缓存、计数器、分布式锁\n\n2. Hash（哈希）：\n- 应用：存储对象、购物车\n\n3. List（列表）：\n- 应用：消息队列、文章列表\n\n4. Set（集合）：\n- 应用：标签、共同好友\n\n5. ZSet（有序集合）：\n- 应用：排行榜、延时队列\n\n三种特殊类型：\n- Bitmap：用户签到\n- HyperLogLog：UV统计\n- GEO：地理位置',
4, 4230, 87, 'Redis官方文档', 623),

-- 操作系统题目
(14, '进程和线程的区别', '请详细说明进程和线程的区别', '["操作系统", "进程", "线程"]',
'进程和线程的区别：\n\n1. 定义：\n- 进程：资源分配的基本单位\n- 线程：CPU调度的基本单位\n\n2. 资源：\n- 进程：拥有独立的地址空间\n- 线程：共享进程的地址空间\n\n3. 开销：\n- 进程：创建、切换开销大\n- 线程：创建、切换开销小\n\n4. 通信：\n- 进程：需要IPC机制\n- 线程：可以直接通信\n\n5. 影响：\n- 进程：一个进程崩溃不影响其他进程\n- 线程：一个线程崩溃可能导致整个进程崩溃',
3, 3560, 90, '操作系统原理', 489),

(15, '死锁的四个必要条件', '请说明死锁的四个必要条件及如何预防死锁', '["操作系统", "死锁", "并发"]',
'死锁的四个必要条件：\n\n1. 互斥条件：\n- 资源不能被多个进程共享\n\n2. 请求与保持条件：\n- 进程已持有资源，又请求新资源\n\n3. 不可剥夺条件：\n- 资源不能被强制剥夺\n\n4. 循环等待条件：\n- 存在进程资源的循环等待链\n\n预防死锁的方法：\n1. 破坏互斥条件：资源共享\n2. 破坏请求与保持：一次性申请所有资源\n3. 破坏不可剥夺：允许抢占资源\n4. 破坏循环等待：资源有序分配',
3, 2980, 88, '操作系统教程', 412);

-- 插入题库-题目关联数据
-- Java面试宝典（题库1）包含的题目
INSERT INTO question_bank_question (question_bank_id, question_id, user_id, order_num) VALUES
(1, 1, 1, 1),   -- JVM
(1, 2, 1, 2),   -- ==和equals
(1, 3, 1, 3),   -- ArrayList和LinkedList
(1, 10, 1, 4);  -- Spring Bean生命周期

-- 前端面试题库（题库2）包含的题目
INSERT INTO question_bank_question (question_bank_id, question_id, user_id, order_num) VALUES
(2, 4, 1, 1),   -- Vue2和Vue3
(2, 5, 1, 2),   -- 闭包
(2, 11, 1, 3);  -- HTTP和HTTPS

-- 算法与数据结构（题库3）包含的题目
INSERT INTO question_bank_question (question_bank_id, question_id, user_id, order_num) VALUES
(3, 6, 1, 1),   -- 两数之和
(3, 7, 1, 2),   -- 反转链表
(3, 3, 1, 3);   -- ArrayList和LinkedList（也属于数据结构）

-- MySQL数据库面试（题库4）包含的题目
INSERT INTO question_bank_question (question_bank_id, question_id, user_id, order_num) VALUES
(4, 8, 2, 1),   -- MySQL索引
(4, 9, 2, 2);   -- 事务ACID

-- Spring框架精讲（题库5）包含的题目
INSERT INTO question_bank_question (question_bank_id, question_id, user_id, order_num) VALUES
(5, 10, 2, 1);  -- Spring Bean生命周期

-- 计算机网络基础（题库6）包含的题目
INSERT INTO question_bank_question (question_bank_id, question_id, user_id, order_num) VALUES
(6, 11, 3, 1),  -- HTTP和HTTPS
(6, 12, 3, 2);  -- TCP三次握手

-- 操作系统原理（题库7）包含的题目
INSERT INTO question_bank_question (question_bank_id, question_id, user_id, order_num) VALUES
(7, 14, 3, 1),  -- 进程和线程
(7, 15, 3, 2);  -- 死锁

-- Redis缓存技术（题库8）包含的题目
INSERT INTO question_bank_question (question_bank_id, question_id, user_id, order_num) VALUES
(8, 13, 4, 1);  -- Redis数据类型
