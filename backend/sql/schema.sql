-- ============================================================
-- 校园闲置互助流转平台 Campus Loop（第 11 小组）
-- 建库与建表脚本：backend/sql/schema.sql
-- 目标版本：MySQL 5.7.17 ｜ 字符集 utf8mb4 ｜ 引擎 InnoDB
-- 说明：严格对齐《03-01 需求开发概要设计_V1.1》与《03-05 需求详细设计_V1.0》第五章 DDL
--       共 15 张表、26 个索引、仅保留 2 条物理外键（fk_item_owner、fk_image_item）
-- ============================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS `campus_loop`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE `campus_loop`;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id`           int           NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`     varchar(30)   NOT NULL                COMMENT '登录账号',
  `password`     varchar(100)  NOT NULL                COMMENT 'BCrypt 哈希密文',
  `real_name`    varchar(50)   DEFAULT NULL            COMMENT '真实姓名或社团名',
  `role`         varchar(20)   NOT NULL                COMMENT 'admin/club/student',
  `student_no`   varchar(20)   DEFAULT NULL            COMMENT '学号',
  `college`      varchar(50)   DEFAULT NULL            COMMENT '所属学院',
  `campus`       varchar(30)   DEFAULT NULL            COMMENT '所在校区',
  `credit_score` int           DEFAULT 100             COMMENT '诚信积分',
  `auth_status`  tinyint       DEFAULT 0               COMMENT '0未认证 1已认证 2驳回',
  `status`       tinyint       DEFAULT 1               COMMENT '1正常 0停用',
  `create_time`  datetime      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  datetime      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 物品分类表
CREATE TABLE IF NOT EXISTS `category` (
  `id`            int         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_name` varchar(50) NOT NULL                COMMENT '分类名称',
  `parent_id`     int         DEFAULT 0               COMMENT '上级分类ID，一级为0',
  `sort_no`       int         DEFAULT 0               COMMENT '排序号，越小越靠前',
  `is_show`       tinyint     DEFAULT 1               COMMENT '1展示 0隐藏',
  PRIMARY KEY (`id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品分类表';

-- 3. 物品表
CREATE TABLE IF NOT EXISTS `item` (
  `id`              int            NOT NULL AUTO_INCREMENT COMMENT '主键',
  `owner_id`        int            NOT NULL                COMMENT '发布人ID',
  `title`           varchar(100)   NOT NULL                COMMENT '物品标题',
  `category_id`     int            NOT NULL                COMMENT '分类ID',
  `condition_level` varchar(20)    DEFAULT NULL            COMMENT '全新/九成新/七成新/可用',
  `trade_mode`      varchar(20)    NOT NULL                COMMENT 'exchange/consign',
  `expect_item`     varchar(100)   DEFAULT NULL            COMMENT '交换模式期望物品',
  `price`           decimal(10,2)  DEFAULT 0.00            COMMENT '寄售价格',
  `campus`          varchar(30)    DEFAULT NULL            COMMENT '所在校区',
  `trade_place`     varchar(50)    DEFAULT NULL            COMMENT '建议校内面交地点',
  `description`     varchar(1000)  DEFAULT NULL            COMMENT '物品描述',
  `cover_url`       varchar(255)   DEFAULT NULL            COMMENT '封面图路径',
  `status`          tinyint        DEFAULT 0               COMMENT '0待审核 1在售 2锁定 3已完成 4已下架',
  `view_count`      int            DEFAULT 0               COMMENT '浏览次数',
  `is_deleted`      tinyint        DEFAULT 0               COMMENT '0正常 1已删除',
  `create_time`     datetime       DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `update_time`     datetime       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_owner` (`owner_id`),
  KEY `idx_cate_status` (`category_id`, `status`),
  KEY `idx_campus_status` (`campus`, `status`),
  CONSTRAINT `fk_item_owner` FOREIGN KEY (`owner_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品表';

-- 4. 物品图片表
CREATE TABLE IF NOT EXISTS `item_image` (
  `id`          int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `item_id`     int          NOT NULL                COMMENT '物品ID',
  `img_url`     varchar(255) NOT NULL                COMMENT '图片访问路径',
  `sort_no`     int          DEFAULT 0               COMMENT '排序号，0为封面',
  `create_time` datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`),
  KEY `idx_item` (`item_id`),
  CONSTRAINT `fk_image_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品图片表';

-- 5. 技能表
CREATE TABLE IF NOT EXISTS `skill` (
  `id`           int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      int          NOT NULL                COMMENT '发布人ID',
  `skill_name`   varchar(50)  NOT NULL                COMMENT '技能名称',
  `skill_type`   tinyint      NOT NULL                COMMENT '1我能提供 2我需要',
  `level`        varchar(20)  DEFAULT NULL            COMMENT '入门/熟练/精通',
  `description`  varchar(500) DEFAULT NULL            COMMENT '服务时间与说明',
  `expect_skill` varchar(100) DEFAULT NULL            COMMENT '期望交换内容',
  `status`       tinyint      DEFAULT 1               COMMENT '1有效 0已关闭',
  `create_time`  datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`),
  KEY `idx_skill_user` (`user_id`),
  KEY `idx_skill_name` (`skill_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能表';

-- 6. 流转单表
CREATE TABLE IF NOT EXISTS `exchange_order` (
  `id`            int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no`      varchar(32)  NOT NULL                COMMENT '流转单号',
  `item_id`       int          NOT NULL                COMMENT '目标物品ID',
  `from_user_id`  int          NOT NULL                COMMENT '发起方ID（指定核销人）',
  `to_user_id`    int          NOT NULL                COMMENT '物品所有者ID（二维码展示方）',
  `trade_mode`    varchar(20)  NOT NULL                COMMENT 'exchange/consign',
  `offer_item_id` int          DEFAULT NULL            COMMENT '交换模式换出物品ID',
  `order_status`  tinyint      DEFAULT 0               COMMENT '0待确认 1已确认 2待面交 3已完成 4已取消 5已违约',
  `confirm_time`  datetime     DEFAULT NULL            COMMENT '确认接单时间（用于48h未预约超时起算）',
  `appoint_time`  datetime     DEFAULT NULL            COMMENT '预约面交时间',
  `appoint_place` varchar(50)  DEFAULT NULL            COMMENT '预约校内自提点',
  `verify_code`   varchar(64)  DEFAULT NULL            COMMENT '一次性核销码',
  `finish_time`   datetime     DEFAULT NULL            COMMENT '核销完成时间',
  `close_reason`  varchar(255) DEFAULT NULL            COMMENT '取消或违约原因',
  `create_time`   datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_item_status` (`item_id`, `order_status`),
  KEY `idx_from_user` (`from_user_id`),
  KEY `idx_to_user` (`to_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流转单表';

-- 7. 捐赠记录表
CREATE TABLE IF NOT EXISTS `donation` (
  `id`             int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `item_id`        int          NOT NULL                COMMENT '捐赠物品ID',
  `donor_id`       int          NOT NULL                COMMENT '捐赠人ID',
  `club_id`        int          NOT NULL                COMMENT '接收公益社团ID',
  `audit_status`   tinyint      DEFAULT 0               COMMENT '0待审核 1通过 2驳回',
  `audit_user`     varchar(30)  DEFAULT NULL            COMMENT '审核人账号',
  `audit_time`     datetime     DEFAULT NULL            COMMENT '审核时间',
  `audit_remark`   varchar(255) DEFAULT NULL            COMMENT '审核意见',
  `certificate_no` varchar(32)  DEFAULT NULL            COMMENT '唯一凭证编号',
  `create_time`    datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_certificate_no` (`certificate_no`),
  KEY `idx_donation_item` (`item_id`),
  KEY `idx_donation_club` (`club_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='捐赠记录表';

-- 8. 诚信积分流水表
CREATE TABLE IF NOT EXISTS `credit_log` (
  `id`           int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`      int          NOT NULL                COMMENT '用户ID',
  `change_value` int          NOT NULL                COMMENT '变动分值（正加负减）',
  `reason_type`  varchar(30)  DEFAULT NULL            COMMENT 'publish/finish/good_review/donation/no_show/report_valid/timeout/appeal_refund',
  `ref_id`       int          DEFAULT NULL            COMMENT '关联业务单号',
  `remark`       varchar(255) DEFAULT NULL            COMMENT '变动说明',
  `create_time`  datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  PRIMARY KEY (`id`),
  KEY `idx_credit_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诚信积分流水表';

-- 9. 履约评价表
CREATE TABLE IF NOT EXISTS `review` (
  `id`           int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id`     int          NOT NULL                COMMENT '流转单ID',
  `from_user_id` int          NOT NULL                COMMENT '评价人ID',
  `to_user_id`   int          NOT NULL                COMMENT '被评价人ID',
  `score`        tinyint      DEFAULT 5               COMMENT '评分1-5',
  `content`      varchar(500) DEFAULT NULL            COMMENT '评价内容',
  `tags`         varchar(255) DEFAULT NULL            COMMENT '逗号分隔标签',
  `create_time`  datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_from` (`order_id`, `from_user_id`),
  KEY `idx_review_to` (`to_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='履约评价表';

-- 10. 站内通知表
CREATE TABLE IF NOT EXISTS `notify` (
  `id`          int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     int          NOT NULL                COMMENT '接收人ID',
  `title`       varchar(100) NOT NULL                COMMENT '通知标题',
  `content`     varchar(500) DEFAULT NULL            COMMENT '通知正文',
  `notify_type` varchar(30)  DEFAULT NULL            COMMENT 'order/audit/credit/system',
  `is_read`     tinyint      DEFAULT 0               COMMENT '0未读 1已读',
  `create_time` datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  PRIMARY KEY (`id`),
  KEY `idx_notify_user` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知表';

-- 11. 举报表（兼积分申诉工单）
CREATE TABLE IF NOT EXISTS `report` (
  `id`             int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `item_id`        int          DEFAULT NULL            COMMENT '被举报物品ID，账号举报或积分申诉时为空',
  `reporter_id`    int          NOT NULL                COMMENT '举报人或申诉人ID',
  `report_type`    varchar(30)  DEFAULT NULL            COMMENT '虚假描述/违禁物品/恶意爽约/骚扰辱骂/积分申诉',
  `report_content` varchar(500) DEFAULT NULL            COMMENT '举报说明，或申诉关联的credit_log.id与理由',
  `handle_status`  tinyint      DEFAULT 0               COMMENT '0待处理 1已处置 2驳回',
  `handle_user`    varchar(30)  DEFAULT NULL            COMMENT '处置或复核管理员账号',
  `handle_time`    datetime     DEFAULT NULL            COMMENT '处置或复核时间',
  `create_time`    datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  PRIMARY KEY (`id`),
  KEY `idx_report_status` (`handle_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报表（兼积分申诉工单）';

-- 12. 操作日志表
CREATE TABLE IF NOT EXISTS `oper_log` (
  `id`         int          NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`    int          DEFAULT NULL            COMMENT '操作人ID',
  `user_name`  varchar(30)  DEFAULT NULL            COMMENT '操作账号',
  `role`       varchar(20)  DEFAULT NULL            COMMENT '操作角色',
  `oper_type`  varchar(50)  DEFAULT NULL            COMMENT '操作类型',
  `oper_desc`  varchar(255) DEFAULT NULL            COMMENT '脱敏摘要',
  `oper_time`  datetime     DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `ip_address` varchar(50)  DEFAULT NULL            COMMENT '客户端IP',
  PRIMARY KEY (`id`),
  KEY `idx_log_time` (`oper_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 13. 统计日表
CREATE TABLE IF NOT EXISTS `stat_daily` (
  `id`                int         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `stat_date`         date        NOT NULL                COMMENT '统计日期',
  `campus`            varchar(30) NOT NULL DEFAULT 'ALL'  COMMENT '校区维度，ALL表全校',
  `publish_count`     int         DEFAULT 0               COMMENT '当日发布数',
  `view_count`        int         DEFAULT 0               COMMENT '当日浏览次数',
  `order_count`       int         DEFAULT 0               COMMENT '当日发起流转数',
  `finish_count`      int         DEFAULT 0               COMMENT '当日成交数',
  `exchange_count`    int         DEFAULT 0               COMMENT '当日交换单数',
  `consign_count`     int         DEFAULT 0               COMMENT '当日寄售单数',
  `donation_count`    int         DEFAULT 0               COMMENT '当日捐赠通过数',
  `default_count`     int         DEFAULT 0               COMMENT '当日违约单数',
  `active_user_count` int         DEFAULT 0               COMMENT '当日活跃用户数',
  `create_time`       datetime    DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  `update_time`       datetime    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '重算更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_campus` (`stat_date`, `campus`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统计日表';

-- 14. 活动表
CREATE TABLE IF NOT EXISTS `activity` (
  `id`           int           NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`        varchar(100)  NOT NULL                COMMENT '活动名称',
  `theme_tag`    varchar(50)   DEFAULT NULL            COMMENT '专区标识标签',
  `campus`       varchar(30)   DEFAULT NULL            COMMENT '举办校区',
  `location`     varchar(100)  DEFAULT NULL            COMMENT '线下地点',
  `start_time`   datetime      NOT NULL                COMMENT '开始时间',
  `end_time`     datetime      NOT NULL                COMMENT '结束时间',
  `quota`        int           NOT NULL                COMMENT '总报名名额',
  `remain_quota` int           NOT NULL                COMMENT '剩余名额（唯一真源）',
  `description`  varchar(1000) DEFAULT NULL            COMMENT '活动说明',
  `status`       tinyint       DEFAULT 1               COMMENT '0草稿 1报名中 2进行中 3已结束',
  `creator_id`   int           NOT NULL                COMMENT '发布人ID',
  `is_deleted`   tinyint       DEFAULT 0               COMMENT '0正常 1已删除',
  `create_time`  datetime      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`  datetime      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_activity_time` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 15. 活动报名表
CREATE TABLE IF NOT EXISTS `activity_join` (
  `id`          int         NOT NULL AUTO_INCREMENT COMMENT '主键',
  `activity_id` int         NOT NULL                COMMENT '活动ID',
  `user_id`     int         NOT NULL                COMMENT '报名学生ID',
  `join_no`     varchar(32) NOT NULL                COMMENT '报名凭证号',
  `status`      tinyint     DEFAULT 1               COMMENT '1已报名 0已取消',
  `create_time` datetime    DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
  UNIQUE KEY `uk_join_no` (`join_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';
