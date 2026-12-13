-- ============================================================
-- 校园闲置互助流转平台 Campus Loop（第 11 小组）
-- 初始化数据脚本：backend/sql/data.sql（幂等，重复执行不翻倍且不重置已有业务状态）
-- 依赖：先执行 backend/sql/schema.sql
-- 说明：
--   1. 5 个预置模拟账号（admin / club01 / club02 / student01 / student02），
--      演示登录口令均为 123456，下方为 jBCrypt(10) 真实哈希密文，严禁明文入库。
--   2. 6 个一级物品分类（与 DDD 第五章一致）；自提点与积分规则走应用配置字典。
-- ============================================================

SET NAMES utf8mb4;

USE `campus_loop`;

-- 1) 预置模拟账号（仅补齐缺失演示账号，重复执行不覆盖已改密/积分/停用态）
INSERT IGNORE INTO `user`
  (`id`, `username`, `password`, `real_name`, `role`, `student_no`,
   `college`, `campus`, `credit_score`, `auth_status`, `status`)
VALUES
  (1, 'admin',
   '$2a$10$mr4w.G1d/Vp4rRdxvdLYZes8cGIVmq9LW5WgXmDJvajjTzN7g2Eyq',
   '系统管理员', 'admin', NULL, '信息与网络中心', '本部', 100, 1, 1),
  (2, 'club01',
   '$2a$10$mr4w.G1d/Vp4rRdxvdLYZes8cGIVmq9LW5WgXmDJvajjTzN7g2Eyq',
   '绿源公益社', 'club', NULL, '校团委公益部', '本部', 100, 1, 1),
  (3, 'club02',
   '$2a$10$mr4w.G1d/Vp4rRdxvdLYZes8cGIVmq9LW5WgXmDJvajjTzN7g2Eyq',
   '中南读书协会', 'club', NULL, '人文学院', '新校区', 100, 1, 1),
  (4, 'student01',
   '$2a$10$mr4w.G1d/Vp4rRdxvdLYZes8cGIVmq9LW5WgXmDJvajjTzN7g2Eyq',
   '林同学', 'student', '8208230101', '计算机学院', '新校区', 100, 1, 1),
  (5, 'student02',
   '$2a$10$mr4w.G1d/Vp4rRdxvdLYZes8cGIVmq9LW5WgXmDJvajjTzN7g2Eyq',
   '陈同学', 'student', '8208230102', '计算机学院', '本部', 96, 1, 1);

-- 2) 6 个一级物品分类（parent_id = 0）
INSERT IGNORE INTO `category`
  (`id`, `category_name`, `parent_id`, `sort_no`, `is_show`)
VALUES
  (1, '教材书籍', 0, 1, 1),
  (2, '数码电子', 0, 2, 1),
  (3, '生活用品', 0, 3, 1),
  (4, '运动器材', 0, 4, 1),
  (5, '服饰鞋包', 0, 5, 1),
  (6, '其他',     0, 6, 1);

-- 3) 预置演示闲置物品（仅补齐缺失演示物品，不重置已有状态）
INSERT IGNORE INTO `item`
  (`id`, `owner_id`, `title`, `category_id`, `condition_level`, `trade_mode`,
   `expect_item`, `price`, `campus`, `trade_place`, `description`, `cover_url`,
   `status`, `view_count`, `is_deleted`)
VALUES
  (1, 4, '深入理解计算机系统（CSAPP 第三版）', 1, '九成新', 'exchange',
   '算法导论或数据结构考研辅导书', 0.00, '新校区', 'B栋教学楼大门口',
   '几乎全新，仅前两章有少量铅笔批注，欢迎计算机学院同学以书换书。',
   '/static/img/demo-book.svg', 1, 18, 0),
  (2, 5, '罗技无线静音鼠标 M330（含电池）', 2, '九成新', 'consign',
   NULL, 38.00, '本部', '本部图书馆南门（有监控）',
   '图书馆自习神器，按键静音无杂音，换了人体工学鼠标所以低价转给学弟学妹。',
   '/static/img/demo-mouse.svg', 1, 25, 0),
  (3, 4, '迪卡侬羽毛球拍一对（含拍包）', 4, '七成新', 'exchange',
   '闲置台灯或寝室折叠小桌', 0.00, '新校区', '二食堂门口',
   '拍线完好无掉漆，平时打得少，支持校内当面验货互换。',
   '/static/img/demo-racket.svg', 1, 12, 0);

INSERT IGNORE INTO `item_image`
  (`id`, `item_id`, `img_url`, `sort_no`)
VALUES
  (1, 1, '/static/img/demo-book.svg', 0),
  (2, 2, '/static/img/demo-mouse.svg', 0),
  (3, 3, '/static/img/demo-racket.svg', 0);
