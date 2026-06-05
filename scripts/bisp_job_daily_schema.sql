CREATE DATABASE IF NOT EXISTS bisp_job_daily DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bisp_job_daily;

CREATE TABLE IF NOT EXISTS `employee_info` (
  `reviewer_id` bigint COMMENT '日报审核人ID',
  `post_id` bigint COMMENT '部门岗位ID',
  `status` tinyint(1) COMMENT '员工状态（1: 在职, 0: 离职）',
  `pwd` varchar(255) COMMENT '密码',
  `phone` varchar(125) COMMENT '手机号',
  `name` varchar(255) NOT NULL COMMENT '姓名',
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `nt_number` varchar(125) NOT NULL COMMENT 'nt账号',
  `job_number` varchar(125) NOT NULL COMMENT '工号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工表';

CREATE TABLE IF NOT EXISTS `classify_tree` (
  `level` int,
  `description` varchar(255),
  `code` varchar(100),
  `id` bigint,
  `name` varchar(255),
  `parent_id` bigint
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sys_holiday` (
  `name` varchar(255),
  `type` varchar(255),
  `id` bigint NOT NULL AUTO_INCREMENT,
  `date` date NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `user_habit` (
  `code` varchar(255) NOT NULL COMMENT '工作内容编码',
  `sub_count` int NOT NULL COMMENT '提交次数',
  `content` varchar(255) NOT NULL COMMENT '工作内容',
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '员工ID',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户习惯表，记录过去七天工作内容的提交次数，每天24点更新';

CREATE TABLE IF NOT EXISTS `role` (
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间',
  `department` varchar(255) COMMENT '部门',
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `name` varchar(255) NOT NULL COMMENT '角色名称',
  `description` varchar(255) COMMENT '角色描述',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';

CREATE TABLE IF NOT EXISTS `monthly_report_sum` (
  `late_dates` text,
  `late_count` int,
  `un_report_dates` text,
  `late_rate` double,
  `record_month` varchar(255),
  `work_days` int,
  `law_days` int,
  `un_reported_count` int,
  `job_number` varchar(255),
  `name` varchar(255),
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nt_number` varchar(255),
  `report_dates` text,
  `report_count` int,
  `dept` varchar(255),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sys_config` (
  `description` varchar(255),
  `create_time` timestamp,
  `update_time` timestamp,
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `value` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `employee_role` (
  `updated_at` datetime NOT NULL COMMENT '更新时间',
  `name` varchar(255) NOT NULL COMMENT '姓名',
  `department` varchar(255) NOT NULL COMMENT '部门',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `employee_id` bigint NOT NULL COMMENT '员工ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工角色关联表';

CREATE TABLE IF NOT EXISTS `position_level_plan` (
  `parent_id` bigint COMMENT '父级分类ID',
  `code` varchar(255) COMMENT '工作内容编码',
  `sort` int COMMENT '工作内容排列顺序',
  `parent_classify` int COMMENT '级别（大类1/小类2）',
  `coefficient` varchar(125) COMMENT '系数',
  `post_id` bigint COMMENT '部门岗位ID',
  `id` bigint NOT NULL AUTO_INCREMENT,
  `weight` int COMMENT '加权',
  `classify` varchar(125) NOT NULL COMMENT '工作内容',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='岗位级别方案配置表';

CREATE TABLE IF NOT EXISTS `employee_position_level_plan` (
  `post_id` bigint COMMENT '部门岗位ID',
  `efficiency_level` double COMMENT '基础效能级别',
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '员工ID',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='人员岗位级别方案对应关系表';

CREATE TABLE IF NOT EXISTS `daily_work_report` (
  `create_user` bigint NOT NULL COMMENT '创建人',
  `create_time` datetime(6) NOT NULL COMMENT '创建时间',
  `total_weight_duration` double NOT NULL COMMENT '总加权时长',
  `edit_time` datetime(6) NOT NULL COMMENT '修改时间',
  `process_comments` varchar(255) COMMENT '审核意见',
  `process_status` int NOT NULL COMMENT '审核状态（1已阅/0未审核）',
  `edit_user` bigint NOT NULL COMMENT '修改人',
  `job_number` varchar(125) NOT NULL COMMENT '员工工号',
  `name` varchar(255) NOT NULL COMMENT '日报员工名',
  `id` bigint NOT NULL AUTO_INCREMENT,
  `nt_number` varchar(125) NOT NULL COMMENT '员工nt账号',
  `total_duration` double NOT NULL COMMENT '总时长',
  `weight_duration` double NOT NULL COMMENT '加权时长',
  `job_date` date NOT NULL COMMENT '日期',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工作日报主体表';

CREATE TABLE IF NOT EXISTS `employee_leave` (
  `nt_number` varchar(125) NOT NULL COMMENT 'NT账号',
  `department` varchar(125) NOT NULL COMMENT '部门名称',
  `leave_days` double NOT NULL COMMENT '请假天数',
  `approver_id` bigint COMMENT '审批人ID',
  `remarks` varchar(255) COMMENT '备注',
  `job_number` varchar(125) NOT NULL COMMENT '工号',
  `employee_id` bigint NOT NULL COMMENT '员工ID',
  `name` varchar(255) NOT NULL COMMENT '姓名',
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键自增id',
  `end_date` datetime NOT NULL COMMENT '请假结束日期',
  `start_date` datetime NOT NULL COMMENT '请假开始日期',
  `leave_type` tinyint(1) NOT NULL COMMENT '请假类型（0: 年假, 1: 病假, 2: 事假）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='员工请假表';

CREATE TABLE IF NOT EXISTS `daily_work_detail` (
  `correlationdmp` tinyint(1) NOT NULL COMMENT '是否关联DMP',
  `job_duration` double NOT NULL COMMENT '工作时长',
  `sort` int NOT NULL COMMENT '排序',
  `completion_status` int NOT NULL COMMENT '完成进度',
  `job_id` bigint NOT NULL COMMENT '工作日报主体ID',
  `id` bigint NOT NULL AUTO_INCREMENT,
  `job_describe` varchar(255) NOT NULL COMMENT '工作内容描述',
  `content` varchar(255) NOT NULL COMMENT '工作内容',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='工作日报下的每一项工作内容细节';

CREATE TABLE IF NOT EXISTS `department_position_info` (
  `dept` varchar(255) NOT NULL COMMENT '岗位名',
  `scheme` varchar(255) NOT NULL COMMENT '岗位编码',
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '部门岗位ID',
  `post` varchar(255) NOT NULL COMMENT '部门名',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门岗位信息表';

CREATE TABLE IF NOT EXISTS `lap_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `lap_name` varchar(255) DEFAULT NULL,
  `lap_code` varchar(125) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `notifications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(255) DEFAULT NULL,
  `content` text,
  `type` int DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `create_user` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `notification_comments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `notification_id` bigint DEFAULT NULL,
  `content` text,
  `create_time` datetime DEFAULT NULL,
  `create_user` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `notification_read_status` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `notification_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `read_status` tinyint DEFAULT NULL,
  `read_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `work_table` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `content` text,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

