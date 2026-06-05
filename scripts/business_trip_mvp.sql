-- 自然语言出差申报 MVP 表结构
-- 执行：mysql -u root -p bisp_job_daily < scripts/business_trip_mvp.sql

CREATE TABLE IF NOT EXISTS `business_trip_directive` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `issuer_employee_id` bigint NOT NULL COMMENT '下达指令人 employee_info.id',
  `issuer_nt_number` varchar(125) NOT NULL,
  `target_nt_numbers` varchar(500) NOT NULL COMMENT '目标员工 NT，逗号分隔',
  `anchor_date` date NOT NULL COMMENT '出差开始日（绝对日期）',
  `duration_days` int NOT NULL COMMENT '连续天数 N',
  `day_count_mode` varchar(20) NOT NULL DEFAULT 'CALENDAR' COMMENT 'CALENDAR=自然日含首尾',
  `destination` varchar(255) DEFAULT NULL,
  `companion_nt` varchar(125) DEFAULT NULL COMMENT '同行领导 NT',
  `raw_text` text,
  `source` varchar(32) DEFAULT 'MANUAL',
  `status` varchar(20) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/CONSUMED/CANCELLED',
  `consumed_by_instance_id` bigint DEFAULT NULL,
  `expire_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_directive_status_anchor` (`status`, `anchor_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='领导出差指令';

CREATE TABLE IF NOT EXISTS `business_trip_instance` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `employee_id` bigint NOT NULL,
  `nt_number` varchar(125) NOT NULL,
  `name` varchar(255) NOT NULL,
  `directive_id` bigint DEFAULT NULL,
  `companion_nt` varchar(125) DEFAULT NULL,
  `companion_name` varchar(255) DEFAULT NULL,
  `destination` varchar(255) DEFAULT NULL,
  `start_date` datetime NOT NULL,
  `end_date` datetime NOT NULL,
  `duration_days` int NOT NULL,
  `day_count_mode` varchar(20) NOT NULL DEFAULT 'CALENDAR',
  `leave_id` bigint DEFAULT NULL,
  `lap_id` int DEFAULT NULL,
  `notice_id` bigint DEFAULT NULL,
  `workflow_status` varchar(32) NOT NULL DEFAULT 'EXECUTED',
  `parse_snapshot` text,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_trip_nt` (`nt_number`),
  KEY `idx_trip_directive` (`directive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='出差实例';

CREATE TABLE IF NOT EXISTS `ribao_assistant_audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` varchar(64) DEFAULT NULL,
  `trigger_nt` varchar(125) NOT NULL,
  `raw_utterance` text,
  `parsed_json` text,
  `directive_id` bigint DEFAULT NULL,
  `business_trip_instance_id` bigint DEFAULT NULL,
  `leave_id` bigint DEFAULT NULL,
  `lap_id` int DEFAULT NULL,
  `notice_id` bigint DEFAULT NULL,
  `action_type` varchar(32) NOT NULL COMMENT 'PREVIEW/EXECUTE',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_audit_trigger` (`trigger_nt`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='助手操作审计';
