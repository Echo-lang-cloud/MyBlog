SET NAMES utf8mb4;

-- 每次启动都执行：为避免重复数据，先清空再建表
DROP TABLE IF EXISTS article_comments;
DROP TABLE IF EXISTS article_read_logs;
DROP TABLE IF EXISTS user_problem_logs;
DROP TABLE IF EXISTS problem_links;
DROP TABLE IF EXISTS templates;
DROP TABLE IF EXISTS articles;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  is_banned TINYINT(1) NOT NULL DEFAULT 0,
  avatar_url VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE articles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  content TEXT NOT NULL,
  category VARCHAR(50) NOT NULL,
  sub_category VARCHAR(50),
  author_id BIGINT NOT NULL,
  view_count INT NOT NULL DEFAULT 0,
  is_published TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE problem_links (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  external_url VARCHAR(500) NOT NULL,
  source_platform VARCHAR(50) NOT NULL,
  difficulty VARCHAR(20) NOT NULL DEFAULT 'EASY',
  -- 部分 MySQL 版本不支持 JSON 类型；这里用 TEXT 存储 JSON 数组字符串
  tags TEXT NOT NULL,
  related_article_id BIGINT,
  description_summary TEXT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_problem_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  problem_link_id BIGINT NOT NULL,
  status TINYINT(1) NOT NULL DEFAULT 0,
  note VARCHAR(255),
  last_visited DATETIME,
  completed_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_problem (user_id, problem_link_id)
);

CREATE TABLE templates (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  code_content TEXT NOT NULL,
  category VARCHAR(50) NOT NULL,
  language VARCHAR(20) NOT NULL DEFAULT 'java',
  description TEXT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE article_read_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  article_id BIGINT NOT NULL,
  last_read_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_article (user_id, article_id)
);

CREATE TABLE article_comments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  article_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  content TEXT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- -------------------- 测试数据：users --------------------
INSERT INTO users (username, password_hash, email, role, is_banned, avatar_url, created_at) VALUES
('admin', '$2b$12$VALoEvQ5xXry4BXDNjl3HOL5SlZD7y74HWZepOM/J1r6GfLY9uDQa', 'admin@example.com', 'ADMIN', 0, null, '2026-04-01 10:00:00'),
('user1', '$2b$12$XDNKLlEEMLSUhxKh6VAml.IBQ.ZkeB3p5dYrosKQspCIjIVSJBLGW', 'user1@example.com', 'USER', 0, null, '2026-04-01 10:05:00'),
('user2', '$2b$12$UKu2aqtCosDRPWAX40KNKeygGD2y.Kq2.LeDYN.Ps8XXoQQLQxO4a', 'user2@example.com', 'USER', 0, null, '2026-04-01 10:10:00'),
('user3', '$2b$12$VwxGcV11/0HVo3rUlbRPuuL0SF9t7zA67wrfnZdklHDNLCSsMGaQi', 'user3@example.com', 'USER', 0, null, '2026-04-01 10:15:00'),
('user4', '$2b$12$VUTCihU7XXUCBzyaxGm4Kuj0yOWa/jM22kMAPZ5LVIYpoEwyaN33O', 'user4@example.com', 'USER', 1, null, '2026-04-01 10:20:00'),
('user5', '$2b$12$Crw.ZYc3UUV1jqr6RGoYBOAevNTr9UWIKv3/RJ/ROydYT.zFc8oU.', 'user5@example.com', 'USER', 0, null, '2026-04-01 10:25:00');

-- -------------------- 测试数据：articles --------------------
-- 注意：content 中包含 \n 用于 Markdown 渲染；无需追求真实排版
INSERT INTO articles (title, content, category, sub_category, author_id, view_count, is_published, created_at, updated_at) VALUES
('算法基础：复杂度入门', '## 算法基础\\n\\n本节讲解时间复杂度与空间复杂度。', '学习', '算法基础', 2, 120, 1, '2026-03-10 09:00:00', '2026-03-10 09:00:00'),
('基础查找：二分查找', '## 二分查找\\n\\n理解边界与不变量。', '学习', '算法基础', 2, 210, 1, '2026-03-11 09:00:00', '2026-03-11 09:00:00'),
('动态规划入门', '## DP 入门\\n\\n从状态与转移开始。', '学习', '动态规划', 3, 320, 1, '2026-03-12 09:00:00', '2026-03-12 09:00:00'),
('贪心策略：区间调度', '## 区间调度\\n\\n选择最优子结构。', '学习', '贪心算法', 3, 180, 1, '2026-03-13 09:00:00', '2026-03-13 09:00:00'),
('双指针实战', '## 双指针\\n\\n常见套路与边界条件。', '学习', '双指针', 4, 140, 1, '2026-03-14 09:00:00', '2026-03-14 09:00:00'),
('KMP 字符串算法', '## KMP\\n\\n前缀函数与失配回退。', '学习', '字符串算法', 5, 260, 1, '2026-03-15 09:00:00', '2026-03-15 09:00:00'),
('AC 自动机概览', '## AC 自动机\\n\\n多模式匹配。', '学习', '字符串算法', 5, 80, 0, '2026-03-16 09:00:00', '2026-03-16 09:00:00'),
('数据结构：栈与队列', '## 栈与队列\\n\\n应用场景整理。', '学习', '数据结构', 2, 95, 1, '2026-03-17 09:00:00', '2026-03-17 09:00:00'),
('链表：快慢指针', '## 快慢指针\\n\\n检测环与找中点。', '学习', '数据结构', 3, 175, 1, '2026-03-18 09:00:00', '2026-03-18 09:00:00'),
('树状数组：区间求和', '## 树状数组\\n\\n差分思想与实现。', '学习', '树状数组', 4, 205, 1, '2026-03-19 09:00:00', '2026-03-19 09:00:00'),
('线段树：区间更新', '## 线段树\\n\\n懒标记的基本理解。', '学习', '线段树', 4, 240, 1, '2026-03-20 09:00:00', '2026-03-20 09:00:00'),
('图论：最短路', '## 最短路\\n\\nDijkstra 与 Bellman-Ford。', '学习', '图论', 5, 310, 1, '2026-03-21 09:00:00', '2026-03-21 09:00:00'),
('最小生成树概览', '## MST\\n\\nKruskal 与 Prim 对比。', '学习', '图论', 2, 115, 1, '2026-03-22 09:00:00', '2026-03-22 09:00:00'),
('骗分技巧：调试思路', '## 调试技巧\\n\\n从边界到反例。', '技巧', '骗分技巧', 2, 60, 1, '2026-03-23 09:00:00', '2026-03-23 09:00:00'),
('考试策略：时间分配', '## 时间分配\\n\\n先易后难，保住得分。', '技巧', '考试策略', 3, 75, 1, '2026-03-24 09:00:00', '2026-03-24 09:00:00'),
('OS 速记：进程调度', '## 进程调度\\n\\n就绪队列与上下文切换。', '校内知识', '操作系统', 4, 90, 1, '2026-03-25 09:00:00', '2026-03-25 09:00:00'),
('网络复习：TCP 重传', '## TCP 重传\\n\\n超时重传与快速重传。', '校内知识', '计算机网络', 5, 88, 1, '2026-03-26 09:00:00', '2026-03-26 09:00:00'),
('组成原理：流水线', '## 流水线\\n\\n冒险与停顿。', '校内知识', '组成原理', 5, 52, 1, '2026-03-27 09:00:00', '2026-03-27 09:00:00'),
('技巧总结：二分边界', '## 二分边界\\n\\nmid 的更新规则。', '技巧', '刷题技巧', 2, 260, 1, '2026-03-28 09:00:00', '2026-03-28 09:00:00'),
('排序算法：快速理解', '## 排序\\n\\n从 O(n log n) 到细节。', '学习', '排序基础', 3, 330, 1, '2026-03-29 09:00:00', '2026-03-29 09:00:00');

-- -------------------- 测试数据：problem_links --------------------
INSERT INTO problem_links (title, external_url, source_platform, difficulty, tags, related_article_id, description_summary, created_at) VALUES
('LeetCode 1：两数之和', 'https://leetcode.com/problems/two-sum/', 'LeetCode', 'EASY', '["Array","Hash"]', 2, '哈希表一遍过。', '2026-03-10 10:00:00'),
('LeetCode 15：三数之和', 'https://leetcode.com/problems/3sum/', 'LeetCode', 'MEDIUM', '["Array","TwoPointers","Sort"]', 4, '排序 + 双指针。', '2026-03-11 10:00:00'),
('LeetCode 53：最大子数组和', 'https://leetcode.com/problems/maximum-subarray/', 'LeetCode', 'EASY', '["DP","Greedy"]', 3, 'Kadane 算法。', '2026-03-12 10:00:00'),
('LeetCode 70：爬楼梯', 'https://leetcode.com/problems/climbing-stairs/', 'LeetCode', 'EASY', '["DP"]', 3, '状态转移。', '2026-03-13 10:00:00'),
('洛谷 P1000：A+B 问题', 'https://www.luogu.com.cn/problem/P1000', 'Luogu', 'EASY', '["Math"]', null, '基础入门题。', '2026-03-14 10:00:00'),
('牛客 剑指 Offer：数组重复数字', 'https://www.nowcoder.com/practice', 'NowCoder', 'EASY', '["Array","Set"]', null, '利用集合去重。', '2026-03-15 10:00:00'),
('LeetCode 26：删除有序数组的重复项', 'https://leetcode.com/problems/remove-duplicates-from-sorted-array/', 'LeetCode', 'EASY', '["TwoPointers","Array"]', 4, '双指针压缩。', '2026-03-16 10:00:00'),
('LeetCode 49：字母异位词分组', 'https://leetcode.com/problems/group-anagrams/', 'LeetCode', 'MEDIUM', '["Hash","String"]', 6, '哈希签名归类。', '2026-03-17 10:00:00'),
('LeetCode 45：跳跃游戏 II', 'https://leetcode.com/problems/jump-game-ii/', 'LeetCode', 'MEDIUM', '["Greedy"]', 4, '最远可达更新。', '2026-03-18 10:00:00'),
('LeetCode 76：最小覆盖子串', 'https://leetcode.com/problems/minimum-window-substring/', 'LeetCode', 'HARD', '["TwoPointers","Hash","String"]', 6, '滑动窗口 + 计数。', '2026-03-19 10:00:00'),
('LeetCode 300：最长递增子序列', 'https://leetcode.com/problems/longest-increasing-subsequence/', 'LeetCode', 'MEDIUM', '["DP","BinarySearch"]', 2, '耐心排序思想。', '2026-03-20 10:00:00'),
('LeetCode 127：单词接龙', 'https://leetcode.com/problems/word-ladder/', 'LeetCode', 'HARD', '["BFS","Graph"]', 11, '图上的最短路径。', '2026-03-21 10:00:00'),
('Luogu P3371：打家劫舍三', 'https://www.luogu.com.cn/problem/P3371', 'Luogu', 'MEDIUM', '["DP","Tree"]', 10, '树形 DP。', '2026-03-22 10:00:00'),
('NowCoder 牛客竞赛：字符串匹配', 'https://www.nowcoder.com/contest', 'NowCoder', 'HARD', '["String","KMP"]', 6, '前缀函数回退。', '2026-03-23 10:00:00'),
('LeetCode 206：反转链表', 'https://leetcode.com/problems/reverse-linked-list/', 'LeetCode', 'EASY', '["LinkedList"]', 8, '指针反转。', '2026-03-24 10:00:00'),
('LeetCode 146：LRU 缓存', 'https://leetcode.com/problems/lru-cache/', 'LeetCode', 'MEDIUM', '["LinkedList","Hash"]', null, '双向链表 + 哈希。', '2026-03-25 10:00:00'),
('LeetCode 34：在排序数组中查找元素的第一个和最后一个位置', 'https://leetcode.com/problems/find-first-and-last-position-of-element-in-sorted-array/', 'LeetCode', 'MEDIUM', '["BinarySearch"]', 2, '二分边界。', '2026-03-26 10:00:00'),
('Luogu P3912：树状数组区间修改', 'https://www.luogu.com.cn/problem/P3912', 'Luogu', 'HARD', '["BIT","Array"]', 9, '差分 + BIT。', '2026-03-27 10:00:00'),
('LeetCode 307：区域和检索 - 数组可修改', 'https://leetcode.com/problems/range-sum-query-mutable/', 'LeetCode', 'MEDIUM', '["BIT","SegmentTree"]', 9, '动态区间和。', '2026-03-28 10:00:00'),
('LeetCode 148：排序链表', 'https://leetcode.com/problems/sort-list/', 'LeetCode', 'MEDIUM', '["LinkedList","MergeSort"]', 8, '归并排序。', '2026-03-29 10:00:00'),
('LeetCode 358：不同元素的和', 'https://leetcode.com/problems/count-of-range-sum/', 'LeetCode', 'HARD', '["PrefixSum","BIT"]', 9, '前缀和 + 离散化。', '2026-03-30 10:00:00'),
('Luogu P1880：线段树区间查询', 'https://www.luogu.com.cn/problem/P1880', 'Luogu', 'MEDIUM', '["SegmentTree"]', 10, '区间查询。', '2026-03-31 10:00:00'),
('NowCoder 字符串自动机', 'https://www.nowcoder.com/practice', 'NowCoder', 'HARD', '["AC","String"]', 7, '多模式匹配。', '2026-04-01 10:00:00'),
('LeetCode 230：二叉搜索树中第 K 小的元素', 'https://leetcode.com/problems/kth-smallest-element-in-a-bst/', 'LeetCode', 'MEDIUM', '["Tree","DFS"]', null, '中序遍历。', '2026-04-02 10:00:00'),
('Luogu P4147：最短路模板', 'https://www.luogu.com.cn/problem/P4147', 'Luogu', 'HARD', '["Graph","Dijkstra"]', 12, '最短路。', '2026-04-03 10:00:00'),
('LeetCode 279：完全平方数', 'https://leetcode.com/problems/perfect-squares/', 'LeetCode', 'MEDIUM', '["DP"]', 3, '完全平方数。', '2026-04-03 10:05:00'),
('LeetCode 152：乘积最大子数组', 'https://leetcode.com/problems/maximum-product-subarray/', 'LeetCode', 'MEDIUM', '["DP","Greedy"]', 3, '正负数特性。', '2026-04-03 10:10:00'),
('LeetCode 990：等式方程的可满足性', 'https://leetcode.com/problems/satisfiability-of-equality-equations/', 'LeetCode', 'MEDIUM', '["UnionFind","Graph"]', null, '并查集。', '2026-04-03 10:15:00'),
('NowCoder 并查集入门', 'https://www.nowcoder.com/practice', 'NowCoder', 'EASY', '["UnionFind"]', null, '快速合并。', '2026-04-03 10:20:00'),
('LeetCode 119：杨辉三角 II', 'https://leetcode.com/problems/pascals-triangle-ii/', 'LeetCode', 'EASY', '["DP","Array"]', 3, '一维 DP。', '2026-04-03 10:25:00'),
('Luogu P5072：最小生成树', 'https://www.luogu.com.cn/problem/P5072', 'Luogu', 'HARD', '["Graph","MST"]', 13, '最小生成树。', '2026-04-03 10:30:00');

-- -------------------- 测试数据：templates --------------------
INSERT INTO templates (name, code_content, category, language, description, created_at) VALUES
('快速排序模板', 'public void quickSort(int[] a){/*...*/}', '排序', 'java', '快速排序基础模板', '2026-03-10 08:00:00'),
('二分查找模板', 'int lowerBound(int[] a,int x){/*...*/return 0;}', '查找', 'java', 'lowerBound 模板', '2026-03-11 08:00:00'),
('KMP 前缀函数', 'int[] prefix(String s){/*...*/return null;}', '字符串', 'java', 'KMP 前缀函数', '2026-03-12 08:00:00'),
('滑动窗口计数', 'Map<Character,Integer> cnt = new HashMap<>();', '双指针', 'java', '滑动窗口计数模板', '2026-03-13 08:00:00'),
('并查集模板', 'int find(int x){/*...*/return 0;}', '图论', 'java', '并查集（Union-Find）', '2026-03-14 08:00:00'),
('Dijkstra 最短路', 'PriorityQueue<Node> pq = new PriorityQueue<>();', '图论', 'java', 'Dijkstra 模板', '2026-03-15 08:00:00'),
('线段树模板', 'class SegTree{ /*...*/ }', '数据结构', 'java', '线段树（区间查询）', '2026-03-16 08:00:00'),
('树状数组模板', 'class BIT{ /*...*/ }', '数据结构', 'java', '树状数组（Fenwick）', '2026-03-17 08:00:00'),
('BFS 模板', 'Queue<int[]> q = new ArrayDeque<>();', '图论', 'java', 'BFS 广度优先搜索', '2026-03-18 08:00:00'),
('DFS 模板', 'void dfs(int u){/*...*/}', '图论', 'java', 'DFS 深度优先搜索', '2026-03-19 08:00:00'),
('动态规划一维', 'for(int i=0;i<n;i++){/*...*/}', '动态规划', 'java', '一维 DP 框架', '2026-03-20 08:00:00'),
('动态规划二维', 'for(int i=0;i<n;i++){for(int j=0;j<m;j++){/*...*/}}', '动态规划', 'java', '二维 DP 框架', '2026-03-21 08:00:00'),
('AC 自动机骨架', 'class AhoCorasick{ /*...*/ }', '字符串', 'java', 'AC 自动机骨架', '2026-03-22 08:00:00'),
('Tarjan 桥/割点', 'void tarjan(){/*...*/}', '图论', 'java', 'Tarjan 模板', '2026-03-23 08:00:00'),
('Kruskal 最小生成树', 'edges.sort((a,b)->a.w-b.w);', '图论', 'java', 'Kruskal MST', '2026-03-24 08:00:00');

-- -------------------- 测试数据：user_problem_logs --------------------
-- user_id: 2~6 对应 user1~user5
INSERT INTO user_problem_logs (user_id, problem_link_id, status, note, last_visited, completed_at, created_at, updated_at) VALUES
(2, 1, 2, '已完成：注意边界', '2026-04-01 12:00:00', '2026-04-01 12:30:00', '2026-03-30 10:00:00', '2026-04-01 12:30:00'),
(2, 2, 1, '正在刷：需要优化', '2026-04-02 12:00:00', null, '2026-03-30 10:05:00', '2026-04-02 12:00:00'),
(2, 3, 0, null, null, null, '2026-03-30 10:10:00', '2026-03-30 10:10:00'),
(3, 1, 1, '先理解思路', '2026-04-02 11:00:00', null, '2026-03-31 10:00:00', '2026-04-02 11:00:00'),
(3, 4, 2, '完成！', '2026-04-03 09:30:00', '2026-04-03 09:45:00', '2026-03-31 10:10:00', '2026-04-03 09:45:00'),
(3, 5, 0, null, null, null, '2026-03-31 10:20:00', '2026-03-31 10:20:00'),
(4, 6, 2, '做完了', '2026-04-02 13:00:00', '2026-04-02 13:20:00', '2026-04-01 08:00:00', '2026-04-02 13:20:00'),
(4, 7, 1, '滑动窗口练习', '2026-04-03 13:00:00', null, '2026-04-01 08:10:00', '2026-04-03 13:00:00'),
(4, 8, 0, null, null, null, '2026-04-01 08:20:00', '2026-04-01 08:20:00'),
(5, 9, 2, '完成：记录套路', '2026-04-03 14:00:00', '2026-04-03 14:25:00', '2026-04-02 09:00:00', '2026-04-03 14:25:00'),
(5, 10, 1, '继续', '2026-04-03 15:00:00', null, '2026-04-02 09:10:00', '2026-04-03 15:00:00'),
(5, 11, 0, null, null, null, '2026-04-02 09:20:00', '2026-04-02 09:20:00'),
(6, 12, 2, 'MST / 最短路理解', '2026-04-03 16:00:00', '2026-04-03 16:30:00', '2026-04-02 10:00:00', '2026-04-03 16:30:00'),
(6, 13, 1, 'DP 再巩固', '2026-04-03 17:00:00', null, '2026-04-02 10:10:00', '2026-04-03 17:00:00'),
(6, 14, 0, null, null, null, '2026-04-02 10:20:00', '2026-04-02 10:20:00'),
(2, 15, 2, '完成', '2026-04-03 18:00:00', '2026-04-03 18:20:00', '2026-03-30 10:30:00', '2026-04-03 18:20:00'),
(3, 16, 2, '完成', '2026-04-03 18:10:00', '2026-04-03 18:40:00', '2026-03-31 10:30:00', '2026-04-03 18:40:00'),
(4, 17, 0, null, null, null, '2026-04-01 08:30:00', '2026-04-01 08:30:00'),
(5, 18, 1, '看题解', '2026-04-03 19:00:00', null, '2026-04-02 09:30:00', '2026-04-03 19:00:00'),
(6, 19, 2, '完成', '2026-04-03 19:10:00', '2026-04-03 19:35:00', '2026-04-02 10:30:00', '2026-04-03 19:35:00'),
(2, 20, 0, null, null, null, '2026-03-30 10:40:00', '2026-03-30 10:40:00'),
(3, 21, 1, '再练', '2026-04-03 20:00:00', null, '2026-03-31 10:40:00', '2026-04-03 20:00:00'),
(4, 22, 2, '完成', '2026-04-03 20:10:00', '2026-04-03 20:35:00', '2026-04-01 08:40:00', '2026-04-03 20:35:00'),
(5, 23, 0, null, null, null, '2026-04-02 09:40:00', '2026-04-02 09:40:00'),
(6, 24, 1, '处理中', '2026-04-03 21:00:00', null, '2026-04-02 10:40:00', '2026-04-03 21:00:00');

-- -------------------- 测试数据：article_read_logs --------------------
INSERT INTO article_read_logs (user_id, article_id, last_read_at, created_at, updated_at) VALUES
(2, 1, '2026-04-01 11:00:00', '2026-04-01 11:00:00', '2026-04-01 11:00:00'),
(2, 2, '2026-04-01 11:20:00', '2026-04-01 11:20:00', '2026-04-01 11:20:00'),
(2, 3, '2026-04-02 11:00:00', '2026-04-02 11:00:00', '2026-04-02 11:00:00'),
(3, 1, '2026-04-02 12:00:00', '2026-04-02 12:00:00', '2026-04-02 12:00:00'),
(3, 4, '2026-04-02 12:20:00', '2026-04-02 12:20:00', '2026-04-02 12:20:00'),
(3, 6, '2026-04-03 12:30:00', '2026-04-03 12:30:00', '2026-04-03 12:30:00'),
(4, 8, '2026-04-03 13:30:00', '2026-04-03 13:30:00', '2026-04-03 13:30:00'),
(4, 9, '2026-04-03 14:30:00', '2026-04-03 14:30:00', '2026-04-03 14:30:00'),
(5, 10, '2026-04-03 15:30:00', '2026-04-03 15:30:00', '2026-04-03 15:30:00'),
(5, 11, '2026-04-03 16:30:00', '2026-04-03 16:30:00', '2026-04-03 16:30:00'),
(6, 12, '2026-04-03 17:30:00', '2026-04-03 17:30:00', '2026-04-03 17:30:00'),
(6, 13, '2026-04-03 18:30:00', '2026-04-03 18:30:00', '2026-04-03 18:30:00'),
(2, 14, '2026-04-03 19:30:00', '2026-04-03 19:30:00', '2026-04-03 19:30:00'),
(3, 15, '2026-04-03 19:40:00', '2026-04-03 19:40:00', '2026-04-03 19:40:00'),
(4, 16, '2026-04-03 19:50:00', '2026-04-03 19:50:00', '2026-04-03 19:50:00'),
(5, 17, '2026-04-03 20:00:00', '2026-04-03 20:00:00', '2026-04-03 20:00:00'),
(6, 18, '2026-04-03 20:10:00', '2026-04-03 20:10:00', '2026-04-03 20:10:00'),
(2, 19, '2026-04-03 20:20:00', '2026-04-03 20:20:00', '2026-04-03 20:20:00'),
(3, 20, '2026-04-03 20:30:00', '2026-04-03 20:30:00', '2026-04-03 20:30:00'),
(5, 2, '2026-04-03 21:00:00', '2026-04-03 21:00:00', '2026-04-03 21:00:00');

-- -------------------- 测试数据：article_comments --------------------
INSERT INTO article_comments (article_id, user_id, content) VALUES
(1, 2, '这个复杂度讲得很清楚，谢谢！'),
(1, 3, '我用这套思路做题很顺。'),
(2, 2, '二分边界很关键，这篇帮到我了。'),
(2, 4, '感觉自己以前老是卡在 mid 更新。'),
(3, 5, 'DP 的状态定义终于理顺了。'),
(4, 3, '贪心什么时候能用？这篇写得不错。'),
(5, 6, '双指针的边界条件要多练。'),
(6, 5, 'KMP 的前缀函数图解太棒了。'),
(10, 2, '树状数组实战要更多例子。'),
(11, 3, '线段树懒标记还得再看一遍。'),
(12, 4, '最短路模板记忆点很好。'),
(13, 5, 'MST 的对比总结很实用。'),
(14, 2, '调试思路比纯背更有效。'),
(15, 3, '时间分配策略值得抄下来。'),
(16, 4, 'OS 的知识点复习效率高。'),
(17, 5, 'TCP 重传的场景讲得很准。'),
(18, 6, '流水线的冒险总结很有帮助。'),
(19, 2, '二分边界又复习了一遍。'),
(20, 3, '排序算法从整体到细节讲得不错。'),
(1, 5, '希望后续补充更多题目练习。');

-- 追加一点更密的评论数据，保证列表页分页可见
INSERT INTO article_comments (article_id, user_id, content) VALUES
(3, 2, '状态转移太有用了。'),
(3, 4, '用例子验证一下就更懂了。'),
(6, 2, 'KMP 失配回退终于不慌了。'),
(7, 3, 'AC 自动机什么时候好理解？'),
(9, 5, '快慢指针的套路刷起来！'),
(10, 6, '区间求和模板可以直接用。'),
(12, 2, 'Dijkstra 的边界要注意。'),
(15, 5, '先易后难策略我一直都用。'),
(16, 3, '操作系统的复习真的快。'),
(20, 4, '排序链路还差几道题。');

