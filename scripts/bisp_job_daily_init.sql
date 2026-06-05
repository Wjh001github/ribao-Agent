-- bisp_job_daily 完整初始化：表结构 + 模拟业务数据
-- 默认员工登录密码均为 123456 (MD5 Base64: 4QrcOUm6Wau+VuBX8g+IPg==)

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS bisp_job_daily;
CREATE DATABASE bisp_job_daily DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bisp_job_daily;

-- ========== 表结构 ==========

CREATE TABLE `department_position_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门岗位ID',
  `post` varchar(255) NOT NULL COMMENT '部门名',
  `dept` varchar(255) NOT NULL COMMENT '岗位名',
  `scheme` varchar(255) NOT NULL COMMENT '岗位编码',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门岗位信息表';

CREATE TABLE `employee_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `name` varchar(255) NOT NULL COMMENT '姓名',
  `job_number` varchar(125) NOT NULL COMMENT '工号',
  `nt_number` varchar(125) NOT NULL COMMENT 'nt账号',
  `phone` varchar(125) DEFAULT NULL COMMENT '手机号',
  `post_id` bigint DEFAULT NULL COMMENT '部门岗位ID',
  `reviewer_id` bigint DEFAULT NULL COMMENT '日报审核人ID',
  `status` tinyint(1) DEFAULT 1 COMMENT '员工状态（1:在职, 0:离职）',
  `pwd` varchar(255) DEFAULT NULL COMMENT '密码',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_nt_number` (`nt_number`),
  UNIQUE KEY `uk_job_number` (`job_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工表';

CREATE TABLE `role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `name` varchar(255) NOT NULL COMMENT '角色名称',
  `description` varchar(255) DEFAULT NULL COMMENT '角色描述',
  `department` varchar(255) DEFAULT NULL COMMENT '部门',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';

CREATE TABLE `employee_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `employee_id` bigint NOT NULL COMMENT '员工ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `name` varchar(255) NOT NULL COMMENT '姓名',
  `department` varchar(255) NOT NULL COMMENT '部门',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工角色关联表';

CREATE TABLE `classify_tree` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `parent_id` bigint DEFAULT NULL,
  `level` int DEFAULT NULL,
  `code` varchar(100) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `position_level_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `post_id` bigint DEFAULT NULL COMMENT '部门岗位ID',
  `classify` varchar(125) NOT NULL COMMENT '工作内容',
  `weight` int DEFAULT NULL COMMENT '加权',
  `coefficient` varchar(125) DEFAULT NULL COMMENT '系数',
  `code` varchar(255) DEFAULT NULL COMMENT '工作内容编码',
  `parent_id` bigint DEFAULT NULL COMMENT '父级分类ID',
  `parent_classify` int DEFAULT NULL COMMENT '级别（大类1/小类2）',
  `sort` int DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='岗位级别方案配置表';

CREATE TABLE `employee_position_level_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '员工ID',
  `post_id` bigint DEFAULT NULL COMMENT '部门岗位ID',
  `efficiency_level` double DEFAULT NULL COMMENT '基础效能级别',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='人员岗位级别方案对应关系表';

CREATE TABLE `sys_holiday` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date` date NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `type` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date` (`date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `sys_config` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `value` varchar(255) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `create_time` timestamp NULL DEFAULT NULL,
  `update_time` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `daily_work_report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL COMMENT '日报员工名',
  `job_number` varchar(125) NOT NULL COMMENT '员工工号',
  `nt_number` varchar(125) NOT NULL COMMENT '员工nt账号',
  `job_date` date NOT NULL COMMENT '日期',
  `weight_duration` double NOT NULL COMMENT '加权时长',
  `total_duration` double NOT NULL COMMENT '总时长',
  `total_weight_duration` double NOT NULL COMMENT '总加权时长',
  `create_time` datetime(6) NOT NULL COMMENT '创建时间',
  `create_user` bigint NOT NULL COMMENT '创建人',
  `edit_time` datetime(6) NOT NULL COMMENT '修改时间',
  `edit_user` bigint NOT NULL COMMENT '修改人',
  `process_status` int NOT NULL COMMENT '审核状态（1已阅/0未审核）',
  `process_comments` varchar(255) DEFAULT NULL COMMENT '审核意见',
  PRIMARY KEY (`id`),
  KEY `idx_nt_job_date` (`nt_number`, `job_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工作日报主体表';

CREATE TABLE `daily_work_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `job_id` bigint NOT NULL COMMENT '工作日报主体ID',
  `content` varchar(255) NOT NULL COMMENT '工作内容',
  `job_describe` varchar(255) NOT NULL COMMENT '工作内容描述',
  `job_duration` double NOT NULL COMMENT '工作时长',
  `correlationdmp` tinyint(1) NOT NULL COMMENT '是否关联DMP',
  `completion_status` int NOT NULL COMMENT '完成进度',
  `sort` int NOT NULL COMMENT '排序',
  PRIMARY KEY (`id`),
  KEY `idx_job_id` (`job_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工作日报明细';

CREATE TABLE `employee_leave` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(255) NOT NULL COMMENT '姓名',
  `employee_id` bigint NOT NULL COMMENT '员工ID',
  `leave_type` tinyint(1) NOT NULL COMMENT '请假类型（0:年假, 1:病假, 2:事假）',
  `start_date` datetime NOT NULL COMMENT '开始日期',
  `end_date` datetime NOT NULL COMMENT '结束日期',
  `leave_days` double NOT NULL COMMENT '请假天数',
  `department` varchar(125) NOT NULL COMMENT '部门名称',
  `nt_number` varchar(125) NOT NULL COMMENT 'NT账号',
  `job_number` varchar(125) NOT NULL COMMENT '工号',
  `remarks` varchar(255) DEFAULT NULL COMMENT '备注',
  `approver_id` bigint DEFAULT NULL COMMENT '审批人(employee_role.id)',
  `is_approved` tinyint(1) DEFAULT 0 COMMENT '是否已审核',
  `comments` varchar(255) DEFAULT NULL COMMENT '审批意见',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工请假表';

CREATE TABLE `monthly_report_sum` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `job_number` varchar(255) DEFAULT NULL,
  `nt_number` varchar(255) DEFAULT NULL,
  `dept` varchar(255) DEFAULT NULL,
  `report_count` int DEFAULT NULL,
  `report_dates` text,
  `un_reported_count` int DEFAULT NULL,
  `un_report_dates` text,
  `late_count` int DEFAULT NULL,
  `late_dates` text,
  `late_rate` double DEFAULT NULL,
  `law_days` int DEFAULT NULL,
  `work_days` int DEFAULT NULL,
  `record_month` varchar(255) DEFAULT NULL,
  `record_date` date DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `user_habit` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '员工ID',
  `content` varchar(255) NOT NULL COMMENT '工作内容',
  `code` varchar(255) NOT NULL COMMENT '工作内容编码',
  `sub_count` int NOT NULL COMMENT '提交次数',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户习惯表';

CREATE TABLE `lap_info` (
  `lap_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `nt_number` varchar(125) DEFAULT NULL,
  `lap_state` int DEFAULT 0 COMMENT '0未报销 1已报销 2拒绝',
  `action` varchar(255) DEFAULT NULL,
  `reimbursement_content` varchar(500) DEFAULT NULL,
  `duration` double DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `reviewer_id` bigint DEFAULT NULL,
  `post_id` bigint DEFAULT NULL,
  PRIMARY KEY (`lap_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='报销信息表';

CREATE TABLE `notifications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(255) DEFAULT NULL,
  `content` text,
  `publisher` varchar(255) DEFAULT NULL,
  `publishing_unit` varchar(255) DEFAULT NULL,
  `publish_time` datetime DEFAULT NULL,
  `read_count` int DEFAULT 0,
  `status` varchar(50) DEFAULT NULL,
  `external_link` varchar(500) DEFAULT NULL,
  `category` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知公告';

CREATE TABLE `notification_comments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `notification_id` int NOT NULL,
  `user_id` bigint NOT NULL,
  `comment` text NOT NULL,
  `created_at` varchar(50) NOT NULL,
  `name` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知评论';

CREATE TABLE `notification_read_status` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `notification_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `read_time` datetime DEFAULT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知阅读状态';

CREATE TABLE `problem_feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `employee_id` bigint NOT NULL COMMENT '提交人员工ID',
  `submitter_name` varchar(255) NOT NULL COMMENT '提交人姓名',
  `submitter_nt` varchar(125) NOT NULL COMMENT '提交人NT',
  `department` varchar(255) DEFAULT NULL COMMENT '所属部门',
  `title` varchar(255) NOT NULL COMMENT '标题',
  `content` text NOT NULL COMMENT '反馈内容',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待处理 1已处理',
  `handler_id` bigint DEFAULT NULL COMMENT '处理人ID',
  `handler_comment` varchar(500) DEFAULT NULL COMMENT '处理备注',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_submitter_nt` (`submitter_nt`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问题反馈';

CREATE TABLE `work_table` (
  `ouid` bigint NOT NULL AUTO_INCREMENT,
  `wo_code` varchar(50) DEFAULT NULL,
  `wo_desc` varchar(500) DEFAULT NULL,
  `wo_eng` varchar(125) DEFAULT NULL,
  `wo_state` int DEFAULT NULL,
  `wo_createtime` datetime DEFAULT NULL,
  `wo_endtime` datetime DEFAULT NULL,
  `wo_user` varchar(125) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  PRIMARY KEY (`ouid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单表';

SET FOREIGN_KEY_CHECKS = 1;

-- ========== 基础数据 ==========

INSERT INTO department_position_info (id, post, dept, scheme) VALUES
(1, '技术研发部', 'Java开发工程师', 'DEV-JAVA'),
(2, '技术研发部', '前端开发工程师', 'DEV-FE'),
(3, '技术研发部', '技术经理', 'DEV-MGR'),
(4, '产品运营部', '产品经理', 'PM-PROD'),
(5, '产品运营部', '运营经理', 'PM-MGR'),
(6, '产品运营部', '运营专员', 'PM-OPS'),
(7, '市场营销部', '部门经理', 'MKT-MGR'),
(8, '市场营销部', '市场专员', 'MKT-STAFF');

-- 密码均为 123456 的 MD5 Base64
INSERT INTO employee_info (id, name, job_number, nt_number, phone, post_id, reviewer_id, status, pwd) VALUES
(1, '张伟', 'E10001', 'zhangwei', '13800001001', 3, NULL, 1, '4QrcOUm6Wau+VuBX8g+IPg=='),
(2, '李明', 'E10002', 'liming',   '13800001002', 1, 1, 1, '4QrcOUm6Wau+VuBX8g+IPg=='),
(3, '王芳', 'E10003', 'wangfang', '13800001003', 2, 1, 1, '4QrcOUm6Wau+VuBX8g+IPg=='),
(4, '周杰', 'E10004', 'zhoujie',  '13800001004', 1, 1, 1, '4QrcOUm6Wau+VuBX8g+IPg=='),
(5, '刘洋', 'E10005', 'liuyang',  '13800001005', 5, NULL, 1, '4QrcOUm6Wau+VuBX8g+IPg=='),
(6, '陈静', 'E10006', 'chenjing', '13800001006', 4, 5, 1, '4QrcOUm6Wau+VuBX8g+IPg=='),
(7, '孙婷', 'E10007', 'sunting',  '13800001007', 6, 5, 1, '4QrcOUm6Wau+VuBX8g+IPg=='),
(8, '赵磊', 'E10008', 'zhaolei',  '13800001008', 7, NULL, 1, '4QrcOUm6Wau+VuBX8g+IPg=='),
(9, '吴昊', 'E10009', 'wuhao',    '13800001009', 8, 8, 1, '4QrcOUm6Wau+VuBX8g+IPg==');

INSERT INTO role (id, name, description, department, created_at, updated_at) VALUES
(1, '普通员工', '日常填报与查看权限', NULL, '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(2, '部门经理', '技术研发部管理权限', '技术研发部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(3, '部门经理', '产品运营部管理权限', '产品运营部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(4, '部门经理', '市场营销部管理权限', '市场营销部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(5, '区域经理', '跨部门汇总查看', NULL, '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(6, '系统管理员', '系统配置管理', NULL, '2025-01-01 09:00:00', '2025-01-01 09:00:00');

INSERT INTO employee_role (id, employee_id, role_id, name, department, created_at, updated_at) VALUES
(1, 1, 2, '张伟', '技术研发部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(2, 2, 1, '李明', '技术研发部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(3, 3, 1, '王芳', '技术研发部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(4, 4, 1, '周杰', '技术研发部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(5, 5, 3, '刘洋', '产品运营部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(6, 6, 1, '陈静', '产品运营部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(7, 7, 1, '孙婷', '产品运营部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(8, 8, 4, '赵磊', '市场营销部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(9, 9, 1, '吴昊', '市场营销部', '2025-01-01 09:00:00', '2025-01-01 09:00:00'),
(10, 1, 6, '张伟', '技术研发部', '2025-01-01 09:00:00', '2025-01-01 09:00:00');

INSERT INTO classify_tree (id, name, parent_id, level, code, description) VALUES
(1, '研发类', NULL, 1, 'DEV', '技术研发相关工作'),
(2, '需求开发', 1, 2, 'DEV-REQ', '功能需求开发与实现'),
(3, '缺陷修复', 1, 2, 'DEV-BUG', '线上及测试缺陷修复'),
(4, '代码评审', 1, 2, 'DEV-CR', 'Code Review 与技术评审'),
(5, '产品类', NULL, 1, 'PM', '产品运营相关工作'),
(6, '需求分析', 5, 2, 'PM-ANA', '需求调研与分析'),
(7, '运营推广', 5, 2, 'PM-OPS', '活动策划与推广'),
(8, '市场类', NULL, 1, 'MKT', '市场营销相关工作'),
(9, '客户拜访', 8, 2, 'MKT-VISIT', '客户沟通与拜访'),
(10, '方案撰写', 8, 2, 'MKT-PLAN', '投标及方案材料');

INSERT INTO position_level_plan (id, post_id, classify, weight, coefficient, code, parent_id, parent_classify, sort) VALUES
(1, 1, '需求开发', 120, '1.2', 'DEV-REQ', 2, 2, 1),
(2, 1, '缺陷修复', 100, '1.0', 'DEV-BUG', 3, 2, 2),
(3, 1, '代码评审', 80,  '0.8', 'DEV-CR', 4, 2, 3),
(4, 2, '需求开发', 100, '1.0', 'DEV-REQ', 2, 2, 1),
(5, 2, '缺陷修复', 100, '1.0', 'DEV-BUG', 3, 2, 2),
(6, 4, '需求分析', 110, '1.1', 'PM-ANA', 6, 2, 1),
(7, 4, '运营推广', 100, '1.0', 'PM-OPS', 7, 2, 2),
(8, 6, '运营推广', 100, '1.0', 'PM-OPS', 7, 2, 1),
(9, 8, '客户拜访', 110, '1.1', 'MKT-VISIT', 9, 2, 1),
(10, 8, '方案撰写', 100, '1.0', 'MKT-PLAN', 10, 2, 2),
(11, 3, '代码编写', 120, '1.2', 'MGR-CODE', 2, 2, 1),
(12, 3, '测试', 100, '1.0', 'MGR-TEST', 3, 2, 2),
(13, 3, '文档编写', 90, '0.9', 'MGR-DOC', 4, 2, 3),
(14, 3, '代码评审', 80, '0.8', 'MGR-CR', 4, 2, 4),
(15, 3, '需求分析', 110, '1.1', 'MGR-REQ', 2, 2, 5),
(16, 3, '缺陷修复', 100, '1.0', 'MGR-BUG', 3, 2, 6),
(17, 3, '会议沟通', 70, '0.7', 'MGR-MEET', NULL, 2, 7),
(18, 3, '技术调研', 100, '1.0', 'MGR-RD', NULL, 2, 8),
(19, 3, '部署上线', 90, '0.9', 'MGR-DEPLOY', NULL, 2, 9),
(20, 3, '培训学习', 60, '0.6', 'MGR-TRAIN', NULL, 2, 10);

INSERT INTO employee_position_level_plan (user_id, post_id, efficiency_level) VALUES
(1, 3, 1.15), (2, 1, 1.05), (3, 2, 1.00), (4, 1, 0.95),
(5, 5, 1.10), (6, 4, 1.00), (7, 6, 0.98), (8, 7, 1.12), (9, 8, 1.00);

INSERT INTO sys_config (name, value, description, create_time, update_time) VALUES
('total_time', '8', '每日标准工时（小时）', NOW(), NOW()),
('daily_report_deadline', '18:00', '日报提交截止时间', NOW(), NOW()),
('late_report_threshold', '1', '迟报判定天数', NOW(), NOW()),
('min_work_hours', '8', '每日最低工时', NOW(), NOW());

-- 2026年5-6月 工作日历
INSERT INTO sys_holiday (date, name, type) VALUES
('2026-05-01', '劳动节', 'HOLIDAY'),
('2026-05-02', '劳动节假期', 'HOLIDAY'),
('2026-05-03', '劳动节假期', 'HOLIDAY'),
('2026-05-04', '劳动节调休', 'HOLIDAY'),
('2026-05-05', '劳动节调休', 'HOLIDAY'),
('2026-05-09', '周六', 'WEEKEND'),
('2026-05-10', '周日', 'WEEKEND'),
('2026-05-16', '周六', 'WEEKEND'),
('2026-05-17', '周日', 'WEEKEND'),
('2026-05-23', '周六', 'WEEKEND'),
('2026-05-24', '周日', 'WEEKEND'),
('2026-05-30', '周六', 'WEEKEND'),
('2026-05-31', '周日', 'WEEKEND'),
('2026-06-06', '周六', 'WEEKEND'),
('2026-06-07', '周日', 'WEEKEND');

INSERT INTO sys_holiday (date, name, type)
SELECT d, CONCAT('工作日', DAY(d)), 'WORKDAY'
FROM (
  SELECT DATE('2026-05-06') + INTERVAL seq DAY AS d
  FROM (
    SELECT 0 seq UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
    SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
    SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
    SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION
    SELECT 30 UNION SELECT 31 UNION SELECT 32 UNION SELECT 33 UNION SELECT 34 UNION
    SELECT 35 UNION SELECT 36 UNION SELECT 37 UNION SELECT 38 UNION SELECT 39 UNION
    SELECT 40 UNION SELECT 41 UNION SELECT 42 UNION SELECT 43 UNION SELECT 44 UNION
    SELECT 45 UNION SELECT 46 UNION SELECT 47 UNION SELECT 48 UNION SELECT 49 UNION
    SELECT 50 UNION SELECT 51 UNION SELECT 52 UNION SELECT 53 UNION SELECT 54 UNION
    SELECT 55 UNION SELECT 56 UNION SELECT 57 UNION SELECT 58 UNION SELECT 59
  ) nums
) days
WHERE DAYOFWEEK(d) NOT IN (1, 7)
  AND d NOT IN ('2026-05-01','2026-05-02','2026-05-03','2026-05-04','2026-05-05')
  AND d BETWEEN '2026-05-06' AND '2026-06-05';

-- ========== 日报数据（2026-05-06 ~ 2026-05-29 工作日的代表性数据）==========

INSERT INTO daily_work_report (id, name, job_number, nt_number, job_date, weight_duration, total_duration, total_weight_duration, create_time, create_user, edit_time, edit_user, process_status, process_comments) VALUES
(1,  '李明', 'E10002', 'liming',   '2026-05-06', 9.6, 8.0, 9.6, '2026-05-06 17:30:00.000000', 2, '2026-05-06 17:30:00.000000', 2, 1, '已阅'),
(2,  '王芳', 'E10003', 'wangfang', '2026-05-06', 8.0, 8.0, 8.0, '2026-05-06 18:00:00.000000', 3, '2026-05-06 18:00:00.000000', 3, 1, '已阅'),
(3,  '陈静', 'E10006', 'chenjing', '2026-05-06', 8.8, 8.0, 8.8, '2026-05-06 17:45:00.000000', 6, '2026-05-06 17:45:00.000000', 6, 1, NULL),
(4,  '李明', 'E10002', 'liming',   '2026-05-07', 10.0, 8.5, 10.0, '2026-05-07 17:20:00.000000', 2, '2026-05-07 17:20:00.000000', 2, 1, '已阅'),
(5,  '周杰', 'E10004', 'zhoujie',  '2026-05-07', 8.0, 8.0, 8.0, '2026-05-07 18:10:00.000000', 4, '2026-05-07 18:10:00.000000', 4, 0, NULL),
(6,  '吴昊', 'E10009', 'wuhao',    '2026-05-08', 8.8, 8.0, 8.8, '2026-05-08 17:50:00.000000', 9, '2026-05-08 17:50:00.000000', 9, 1, '已阅'),
(7,  '李明', 'E10002', 'liming',   '2026-05-08', 9.6, 8.0, 9.6, '2026-05-08 17:35:00.000000', 2, '2026-05-08 17:35:00.000000', 2, 1, NULL),
(8,  '王芳', 'E10003', 'wangfang', '2026-05-11', 8.0, 8.0, 8.0, '2026-05-11 18:05:00.000000', 3, '2026-05-11 18:05:00.000000', 3, 1, '已阅'),
(9,  '陈静', 'E10006', 'chenjing', '2026-05-12', 9.9, 9.0, 9.9, '2026-05-12 17:40:00.000000', 6, '2026-05-12 17:40:00.000000', 6, 1, NULL),
(10, '孙婷', 'E10007', 'sunting',  '2026-05-12', 8.0, 8.0, 8.0, '2026-05-12 18:00:00.000000', 7, '2026-05-12 18:00:00.000000', 7, 1, '已阅'),
(11, '李明', 'E10002', 'liming',   '2026-05-13', 9.6, 8.0, 9.6, '2026-05-13 17:25:00.000000', 2, '2026-05-13 17:25:00.000000', 2, 1, NULL),
(12, '周杰', 'E10004', 'zhoujie',  '2026-05-14', 8.0, 8.0, 8.0, '2026-05-14 18:15:00.000000', 4, '2026-05-14 18:15:00.000000', 4, 1, '已阅'),
(13, '吴昊', 'E10009', 'wuhao',    '2026-05-15', 11.0, 8.0, 11.0, '2026-05-15 17:55:00.000000', 9, '2026-05-15 17:55:00.000000', 9, 1, NULL),
(14, '王芳', 'E10003', 'wangfang', '2026-05-18', 8.0, 8.0, 8.0, '2026-05-18 18:00:00.000000', 3, '2026-05-18 18:00:00.000000', 3, 1, '已阅'),
(15, '李明', 'E10002', 'liming',   '2026-05-19', 9.6, 8.0, 9.6, '2026-05-19 17:30:00.000000', 2, '2026-05-19 17:30:00.000000', 2, 1, NULL),
(16, '陈静', 'E10006', 'chenjing', '2026-05-20', 8.8, 8.0, 8.8, '2026-05-20 17:45:00.000000', 6, '2026-05-20 17:45:00.000000', 6, 1, '已阅'),
(17, '孙婷', 'E10007', 'sunting',  '2026-05-21', 8.0, 8.0, 8.0, '2026-05-21 18:00:00.000000', 7, '2026-05-21 18:00:00.000000', 7, 0, NULL),
(18, '周杰', 'E10004', 'zhoujie',  '2026-05-22', 8.0, 8.0, 8.0, '2026-05-22 18:10:00.000000', 4, '2026-05-22 18:10:00.000000', 4, 1, NULL),
(19, '吴昊', 'E10009', 'wuhao',    '2026-05-25', 8.8, 8.0, 8.8, '2026-05-25 17:50:00.000000', 9, '2026-05-25 17:50:00.000000', 9, 1, '已阅'),
(20, '李明', 'E10002', 'liming',   '2026-05-26', 9.6, 8.0, 9.6, '2026-05-26 17:30:00.000000', 2, '2026-05-26 17:30:00.000000', 2, 1, NULL);

INSERT INTO daily_work_detail (job_id, content, job_describe, job_duration, correlationdmp, completion_status, sort) VALUES
(1, '需求开发', '日报模块列表查询接口优化', 4.0, 1, 100, 1),
(1, '缺陷修复', '修复分页参数校验问题', 2.0, 0, 100, 2),
(1, '代码评审', 'Review 前端日报提交组件', 2.0, 0, 100, 3),
(2, '需求开发', '日报填写页 UI 调整', 5.0, 0, 100, 1),
(2, '缺陷修复', '修复日期选择器时区偏移', 3.0, 0, 100, 2),
(3, '需求分析', '梳理部门月报统计规则', 4.0, 0, 100, 1),
(3, '运营推广', '编写新功能上线通知文案', 4.0, 0, 80, 2),
(4, '需求开发', '实现日报导出 Excel 功能', 5.5, 1, 90, 1),
(4, '代码评审', '组内 Sprint 代码走查', 3.0, 0, 100, 2),
(5, '需求开发', '员工信息同步接口联调', 5.0, 1, 70, 1),
(5, '缺陷修复', '修复 MyBatis 映射空指针', 3.0, 0, 100, 2),
(6, '客户拜访', '拜访华东区重点客户 A 公司', 4.0, 0, 100, 1),
(6, '方案撰写', '整理 Q2 市场推广方案', 4.0, 0, 60, 2),
(7, '需求开发', '日报审核流程后端改造', 4.0, 1, 85, 1),
(7, '缺陷修复', '修复 Druid 连接池配置项', 4.0, 0, 100, 2),
(8, '需求开发', '移动端日报适配', 6.0, 0, 75, 1),
(8, '代码评审', 'Review 移动端样式规范', 2.0, 0, 100, 2),
(9, '需求分析', '竞品日报功能对比分析', 5.0, 0, 100, 1),
(9, '运营推广', '组织产品内测反馈收集', 4.0, 0, 90, 2),
(10, '运营推广', '更新运营活动数据看板', 4.0, 0, 100, 1),
(10, '需求分析', '整理用户反馈 Top10 问题', 4.0, 0, 100, 2),
(11, '需求开发', '请假模块与日报联动逻辑', 5.0, 1, 80, 1),
(11, '代码评审', 'Review 请假审批接口', 3.0, 0, 100, 2),
(12, '缺陷修复', '修复日报重复提交校验', 4.0, 0, 100, 1),
(12, '需求开发', 'Redis 缓存日报习惯数据', 4.0, 1, 60, 2),
(13, '客户拜访', '电话回访上周签约客户', 3.0, 0, 100, 1),
(13, '方案撰写', '准备下周投标技术材料', 5.0, 0, 50, 2),
(14, '需求开发', '日报统计图表组件开发', 6.0, 0, 70, 1),
(14, '缺陷修复', '修复图表数据为空时的展示', 2.0, 0, 100, 2),
(15, '需求开发', 'MinIO 附件上传接口', 4.0, 1, 90, 1),
(15, '代码评审', '组内技术分享准备', 4.0, 0, 100, 2),
(16, '需求分析', '输出 V2.1 需求规格说明书', 5.0, 0, 100, 1),
(16, '运营推广', '协调测试环境数据准备', 3.0, 0, 100, 2),
(17, '运营推广', '618 活动页面内容更新', 4.0, 0, 40, 1),
(17, '需求分析', '整理活动转化数据', 4.0, 0, 100, 2),
(18, '需求开发', 'SSO 单点登录对接调试', 5.0, 1, 55, 1),
(18, '缺陷修复', '修复登录 Token 过期逻辑', 3.0, 0, 100, 2),
(19, '客户拜访', '现场演示日报系统给客户 B', 4.0, 0, 100, 1),
(19, '方案撰写', '撰写客户定制化需求清单', 4.0, 0, 70, 2),
(20, '需求开发', '月报汇总定时任务开发', 4.0, 1, 65, 1),
(20, '缺陷修复', '修复月报统计 SQL 性能问题', 4.0, 0, 100, 2);

-- ========== 请假 / 月报 / 习惯 / 报销 / 通知 / 工单 ==========

INSERT INTO employee_leave (name, employee_id, leave_type, start_date, end_date, leave_days, department, nt_number, job_number, remarks, approver_id, is_approved, comments) VALUES
('李明', 2, 1, '2026-05-14 09:00:00', '2026-05-15 18:00:00', 2, '技术研发部', 'liming', 'E10002', '感冒发烧，需休息', 1, 1, '同意，注意身体'),
('孙婷', 7, 2, '2026-05-28 09:00:00', '2026-05-28 18:00:00', 1, '产品运营部', 'sunting', 'E10007', '家中有事', 5, 0, NULL),
('吴昊', 9, 0, '2026-06-10 09:00:00', '2026-06-12 18:00:00', 3, '市场营销部', 'wuhao', 'E10009', '年假出行', 8, 0, NULL);

INSERT INTO monthly_report_sum (name, job_number, nt_number, dept, report_count, report_dates, un_reported_count, un_report_dates, late_count, late_dates, late_rate, law_days, work_days, record_month, record_date) VALUES
('李明', 'E10002', 'liming', 'Java开发工程师', 14, '2026-05-06,2026-05-07,2026-05-08,2026-05-11,2026-05-13,2026-05-19,2026-05-26', 1, '2026-05-12', 0, NULL, 0.0, 22, 18, '2026-05', '2026-05-31'),
('王芳', 'E10003', 'wangfang', '前端开发工程师', 12, '2026-05-06,2026-05-11,2026-05-18', 2, '2026-05-07,2026-05-08', 1, '2026-05-06', 0.08, 22, 18, '2026-05', '2026-05-31'),
('陈静', 'E10006', 'chenjing', '产品经理', 13, '2026-05-06,2026-05-12,2026-05-20', 0, NULL, 0, NULL, 0.0, 22, 18, '2026-05', '2026-05-31'),
('吴昊', 'E10009', 'wuhao', '市场专员', 11, '2026-05-08,2026-05-15,2026-05-25', 1, '2026-05-09', 0, NULL, 0.0, 22, 18, '2026-05', '2026-05-31');

INSERT INTO user_habit (user_id, content, code, sub_count) VALUES
(2, '需求开发', 'DEV-REQ', 28),
(2, '缺陷修复', 'DEV-BUG', 15),
(3, '需求开发', 'DEV-REQ', 22),
(3, '缺陷修复', 'DEV-BUG', 10),
(6, '需求分析', 'PM-ANA', 18),
(6, '运营推广', 'PM-OPS', 12),
(9, '客户拜访', 'MKT-VISIT', 14),
(9, '方案撰写', 'MKT-PLAN', 9);

INSERT INTO lap_info (name, nt_number, lap_state, action, reimbursement_content, duration, start_time, end_time, reviewer_id, post_id) VALUES
('李明', 'liming', 1, '差旅报销', '5月南京出差交通及住宿', 2.0, '2026-05-10 08:00:00', '2026-05-11 20:00:00', 1, 1),
('吴昊', 'wuhao', 0, '客户招待', '客户 A 商务宴请', 1.0, '2026-05-16 12:00:00', '2026-05-16 14:00:00', 8, 8);

INSERT INTO notifications (title, content, publisher, publishing_unit, publish_time, read_count, status, external_link, category) VALUES
('关于启用新版日报系统的通知', '自下周一（5月6日）起，全员使用新版日报系统填报，旧版入口将关闭。如有问题请联系技术研发部张伟。', '张伟', '技术研发部', '2026-05-05 10:00:00', 6, '已发布', NULL, '系统公告'),
('2026年5月月报填报提醒', '请各部门经理于5月31日前完成所辖团队月报审核，确保统计数据准确。', '刘洋', '产品运营部', '2026-05-25 09:30:00', 3, '已发布', NULL, '工作提醒'),
('端午节放假安排', '根据国家规定，端午节放假安排如下：6月19日至6月21日放假，6月22日正常上班。', '赵磊', '市场营销部', '2026-06-01 11:00:00', 2, '已发布', NULL, '行政通知');

INSERT INTO notification_comments (notification_id, user_id, comment, created_at, name) VALUES
(1, 2, '收到，已切换至新版系统。', '2026-05-05 14:20:00', '李明'),
(1, 6, '产品侧已完成培训，感谢支持。', '2026-05-05 15:10:00', '陈静'),
(2, 1, '技术部月报已审核完毕。', '2026-05-26 16:00:00', '张伟');

INSERT INTO notification_read_status (notification_id, user_id, read_time, is_read) VALUES
(1, 1, '2026-05-05 10:05:00', 1),
(1, 2, '2026-05-05 14:20:00', 1),
(1, 3, '2026-05-05 11:30:00', 1),
(1, 5, '2026-05-05 10:30:00', 1),
(1, 8, '2026-05-05 12:00:00', 1),
(2, 1, '2026-05-25 10:00:00', 1),
(2, 5, '2026-05-25 09:35:00', 1),
(3, 9, '2026-06-01 11:30:00', 1);

INSERT INTO work_table (wo_code, wo_desc, wo_eng, wo_state, wo_createtime, wo_endtime, wo_user, created_at, updated_at) VALUES
('WO-202605-001', '日报系统数据库连接异常排查', 'liming', 2, '2026-05-27 09:00:00', '2026-05-27 11:30:00', 'liming', '2026-05-27 09:00:00', '2026-05-27 11:30:00'),
('WO-202605-002', '新增市场部演示账号', 'zhangwei', 1, '2026-05-28 14:00:00', NULL, 'zhangwei', '2026-05-28 14:00:00', '2026-05-28 14:00:00'),
('WO-202606-001', '月报导出功能性能优化', 'zhoujie', 0, '2026-06-02 10:00:00', NULL, 'zhoujie', '2026-06-02 10:00:00', '2026-06-02 10:00:00');
