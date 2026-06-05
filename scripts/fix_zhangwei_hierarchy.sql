-- 增量修复脚本（不 DROP 库）：工作类型、系统配置、上下级、报销审核关联
-- 适用库：bisp_job_daily，执行前请备份

USE bisp_job_daily;

-- 1. 日报填写所需：每日总工时配置（缺失会导致 getClassifyList 异常）
INSERT INTO sys_config (name, value, description, create_time, update_time)
SELECT 'total_time', '8', '每日标准工时（小时）', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE name = 'total_time');

-- 2. 技术经理岗位（post_id=3，张伟）工作类型约 10 项
DELETE FROM position_level_plan WHERE post_id = 3;
INSERT INTO position_level_plan (post_id, classify, weight, coefficient, code, parent_id, parent_classify, sort) VALUES
(3, '代码编写', 120, '1.2', 'MGR-CODE', 2, 2, 1),
(3, '测试', 100, '1.0', 'MGR-TEST', 3, 2, 2),
(3, '文档编写', 90, '0.9', 'MGR-DOC', 4, 2, 3),
(3, '代码评审', 80, '0.8', 'MGR-CR', 4, 2, 4),
(3, '需求分析', 110, '1.1', 'MGR-REQ', 2, 2, 5),
(3, '缺陷修复', 100, '1.0', 'MGR-BUG', 3, 2, 6),
(3, '会议沟通', 70, '0.7', 'MGR-MEET', NULL, 2, 7),
(3, '技术调研', 100, '1.0', 'MGR-RD', NULL, 2, 8),
(3, '部署上线', 90, '0.9', 'MGR-DEPLOY', NULL, 2, 9),
(3, '培训学习', 60, '0.6', 'MGR-TRAIN', NULL, 2, 10);

-- 3. 上下级：张伟(id=1) 为技术研发部负责人，直属下属 reviewer_id=1
UPDATE employee_info SET reviewer_id = 1, status = 1 WHERE id IN (2, 3, 4);
UPDATE employee_info SET reviewer_id = NULL, post_id = 3, status = 1 WHERE id = 1;

-- 4. 角色：张伟 = 部门经理 + 系统管理员（全局 admin 路由权限）
DELETE FROM employee_role WHERE employee_id = 1;
INSERT INTO employee_role (employee_id, role_id, name, department, created_at, updated_at) VALUES
(1, 2, '张伟', '技术研发部', NOW(), NOW()),
(1, 6, '张伟', '技术研发部', NOW(), NOW());

-- 4b. 确保系统管理员角色存在
INSERT INTO role (id, name, description, department, created_at, updated_at)
SELECT 6, '系统管理员', '系统配置与全局管理', NULL, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM role WHERE id = 6 OR name = '系统管理员');

-- 5. 报销单：审核人=张伟，post_id=报销人自己的岗位（用于关联部门名称）
UPDATE lap_info SET reviewer_id = 1, post_id = 1 WHERE nt_number = 'liming';
UPDATE lap_info SET reviewer_id = 1, post_id = 8 WHERE nt_number = 'wuhao';

-- 删除审核人/岗位无效的脏数据（避免报销页反复报错）
DELETE FROM lap_info WHERE reviewer_id IS NULL OR reviewer_id NOT IN (SELECT id FROM employee_info);

-- 6. 兼容人员管理「审核人」下拉：部门经理也算可选审核人（原 SQL 只查「项目经理」）
-- 见后端 EmployeeDao.getManager 已改为包含部门经理

-- 7. 问题反馈表（若不存在则创建）
CREATE TABLE IF NOT EXISTS problem_feedback (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  employee_id BIGINT NOT NULL COMMENT '提交人员工ID',
  submitter_name VARCHAR(255) NOT NULL COMMENT '提交人姓名',
  submitter_nt VARCHAR(125) NOT NULL COMMENT '提交人NT',
  department VARCHAR(255) DEFAULT NULL COMMENT '所属部门',
  title VARCHAR(255) NOT NULL COMMENT '标题',
  content TEXT NOT NULL COMMENT '反馈内容',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '0待处理 1已处理',
  handler_id BIGINT DEFAULT NULL COMMENT '处理人ID',
  handler_comment VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_employee_id (employee_id),
  KEY idx_submitter_nt (submitter_nt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问题反馈';

-- 8. 示例：下属向张伟反馈（仅演示）
INSERT INTO problem_feedback (employee_id, submitter_name, submitter_nt, department, title, content, status, created_at, updated_at)
SELECT 2, '李明', 'liming', '技术研发部', '日报接口偶发超时', '填写日报时偶尔加载很慢，请排查。', 0, NOW(), NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM problem_feedback WHERE submitter_nt = 'liming' AND title = '日报接口偶发超时');

INSERT INTO problem_feedback (employee_id, submitter_name, submitter_nt, department, title, content, status, created_at, updated_at)
SELECT 3, '王芳', 'wangfang', '技术研发部', '工作类型选项偏少', '希望增加「联调」「验收」等工作类型。', 0, NOW(), NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM problem_feedback WHERE submitter_nt = 'wangfang' AND title = '工作类型选项偏少');
