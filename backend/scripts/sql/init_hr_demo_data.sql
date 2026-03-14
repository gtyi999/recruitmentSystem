-- HR recruitment system demo seed data
-- Execute after Flyway migrations.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------------
-- 0) bootstrap tables for tenant/user/department (not in current migration)
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_tenant (
    id BIGINT PRIMARY KEY,
    tenant_code VARCHAR(64) NOT NULL UNIQUE,
    tenant_name VARCHAR(128) NOT NULL,
    tenant_status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='System tenant';

CREATE TABLE IF NOT EXISTS sys_department (
    id BIGINT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    dept_code VARCHAR(64) NOT NULL,
    dept_name VARCHAR(128) NOT NULL,
    parent_id BIGINT NULL,
    manager_user_id VARCHAR(64) NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_sys_department_tenant_code (tenant_id, dept_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='System department';

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    user_id VARCHAR(64) NOT NULL,
    user_name VARCHAR(128) NOT NULL,
    mobile VARCHAR(32) NULL,
    email VARCHAR(128) NULL,
    dept_id BIGINT NULL,
    role_code VARCHAR(64) NOT NULL,
    password_hash VARCHAR(255) NULL,
    user_status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_sys_user_tenant_userid (tenant_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='System user';

-- ------------------------------------------------------------------
-- 1) tenant / admin / hr / department
-- ------------------------------------------------------------------
INSERT INTO sys_tenant (id, tenant_code, tenant_name, tenant_status, created_at, updated_at) VALUES
(1001, 'tenant_demo', 'Demo集团', 'ACTIVE', '2026-03-13 09:00:00', '2026-03-13 09:00:00'),
(2001, 'tenant_sandbox', 'Sandbox科技', 'ACTIVE', '2026-03-13 09:00:00', '2026-03-13 09:00:00')
ON DUPLICATE KEY UPDATE
tenant_name = VALUES(tenant_name),
tenant_status = VALUES(tenant_status),
updated_at = VALUES(updated_at);

INSERT INTO sys_department (id, tenant_id, dept_code, dept_name, parent_id, manager_user_id, created_at, updated_at) VALUES
(11001, 1001, 'HQ', '总部', NULL, 'admin_1001', '2026-03-13 09:05:00', '2026-03-13 09:05:00'),
(11002, 1001, 'HR', '人力资源部', 11001, 'hr_mgr_1001', '2026-03-13 09:05:00', '2026-03-13 09:05:00'),
(11003, 1001, 'ENG', '研发中心', 11001, 'eng_mgr_1001', '2026-03-13 09:05:00', '2026-03-13 09:05:00')
ON DUPLICATE KEY UPDATE
dept_name = VALUES(dept_name),
parent_id = VALUES(parent_id),
manager_user_id = VALUES(manager_user_id),
updated_at = VALUES(updated_at);

INSERT INTO sys_user (id, tenant_id, user_id, user_name, mobile, email, dept_id, role_code, password_hash, user_status, created_at, updated_at) VALUES
(12001, 1001, 'admin_1001', '系统管理员', '13800001001', 'admin@demo.com', 11001, 'ADMIN', '$2a$10$demoAdminHash', 'ACTIVE', '2026-03-13 09:10:00', '2026-03-13 09:10:00'),
(12002, 1001, 'hr_mgr_1001', 'HR经理', '13800001002', 'hr_mgr@demo.com', 11002, 'HR_MANAGER', '$2a$10$demoHrMgrHash', 'ACTIVE', '2026-03-13 09:10:00', '2026-03-13 09:10:00'),
(12003, 1001, 'hr_sp_1001', 'HR专员', '13800001003', 'hr_sp@demo.com', 11002, 'HR_SPECIALIST', '$2a$10$demoHrSpHash', 'ACTIVE', '2026-03-13 09:10:00', '2026-03-13 09:10:00')
ON DUPLICATE KEY UPDATE
user_name = VALUES(user_name),
mobile = VALUES(mobile),
email = VALUES(email),
dept_id = VALUES(dept_id),
role_code = VALUES(role_code),
user_status = VALUES(user_status),
updated_at = VALUES(updated_at);

-- ------------------------------------------------------------------
-- 2) job + requirement
-- ------------------------------------------------------------------
INSERT INTO hr_job (
    id, tenant_id, job_code, job_name, department, employment_type, work_location, headcount,
    owner_user_id, owner_user_name, status, online_at, offline_at, closed_at, close_reason, version,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(13001, 1001, 'JD-JAVA-001', '高级Java工程师', '研发中心', 'FULL_TIME', '上海', 2,
 'hr_mgr_1001', 'HR经理', 'ONLINE', '2026-03-13 10:00:00', NULL, NULL, NULL, 1,
 'hr_mgr_1001', '2026-03-13 10:00:00', 'hr_mgr_1001', '2026-03-13 10:00:00', 0),
(13002, 1001, 'JD-AI-002', 'AI算法工程师', '研发中心', 'FULL_TIME', '北京', 1,
 'hr_mgr_1001', 'HR经理', 'ONLINE', '2026-03-13 10:00:00', NULL, NULL, NULL, 1,
 'hr_mgr_1001', '2026-03-13 10:00:00', 'hr_mgr_1001', '2026-03-13 10:00:00', 0)
ON DUPLICATE KEY UPDATE
job_name = VALUES(job_name),
department = VALUES(department),
employment_type = VALUES(employment_type),
work_location = VALUES(work_location),
headcount = VALUES(headcount),
owner_user_id = VALUES(owner_user_id),
owner_user_name = VALUES(owner_user_name),
status = VALUES(status),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

INSERT INTO hr_job_requirement (
    id, tenant_id, job_id, education_requirement, major_requirement, experience_min_years, experience_max_years,
    skill_requirements, certificate_requirements, soft_skill_requirements, salary_min, salary_max, salary_currency,
    remark, created_by, created_at, updated_by, updated_at, deleted
) VALUES
(13101, 1001, 13001, 'BACHELOR', '计算机相关专业', 3, 8,
 '["Java","Spring Boot","MySQL","Redis","MQ"]',
 '["PMP"]',
 '["沟通协作","Owner意识","问题解决"]',
 25000, 45000, 'CNY',
 '有SaaS平台经验优先',
 'hr_mgr_1001', '2026-03-13 10:05:00', 'hr_mgr_1001', '2026-03-13 10:05:00', 0),
(13102, 1001, 13002, 'MASTER', '人工智能/统计学相关', 2, 6,
 '["Python","LLM","Prompt Engineering","RAG"]',
 '[]',
 '["学习能力","业务理解","跨团队协作"]',
 30000, 55000, 'CNY',
 '有招聘模型实践优先',
 'hr_mgr_1001', '2026-03-13 10:05:00', 'hr_mgr_1001', '2026-03-13 10:05:00', 0)
ON DUPLICATE KEY UPDATE
education_requirement = VALUES(education_requirement),
major_requirement = VALUES(major_requirement),
experience_min_years = VALUES(experience_min_years),
experience_max_years = VALUES(experience_max_years),
skill_requirements = VALUES(skill_requirements),
soft_skill_requirements = VALUES(soft_skill_requirements),
salary_min = VALUES(salary_min),
salary_max = VALUES(salary_max),
remark = VALUES(remark),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

-- ------------------------------------------------------------------
-- 3) candidate + resume + parse result
-- ------------------------------------------------------------------
INSERT INTO hr_candidate (
    id, tenant_id, candidate_name, gender, phone, email, source_channel, current_company, current_title,
    total_work_years, highest_education, candidate_status, created_by, created_at, updated_by, updated_at, deleted
) VALUES
(14001, 1001, '王明', '男', '13911110001', 'wangming@example.com', 'BOSS', '某云科技', '高级后端工程师', 6, '本科', 'SCREENING', 'hr_sp_1001', '2026-03-13 10:20:00', 'hr_sp_1001', '2026-03-13 10:20:00', 0),
(14002, 1001, '李倩', '女', '13911110002', 'liqian@example.com', '内推', '某SaaS公司', 'Java工程师', 4, '硕士', 'SCREENING', 'hr_sp_1001', '2026-03-13 10:20:00', 'hr_sp_1001', '2026-03-13 10:20:00', 0),
(14003, 1001, '赵峰', '男', '13911110003', 'zhaofeng@example.com', '猎头', '某互联网公司', '后端开发', 7, '本科', 'INTERVIEW', 'hr_sp_1001', '2026-03-13 10:20:00', 'hr_sp_1001', '2026-03-13 10:20:00', 0)
ON DUPLICATE KEY UPDATE
candidate_name = VALUES(candidate_name),
phone = VALUES(phone),
email = VALUES(email),
candidate_status = VALUES(candidate_status),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

INSERT INTO hr_resume_attachment (
    id, tenant_id, candidate_id, file_name, file_url, file_type, file_size, upload_status, raw_resume_text,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(15001, 1001, 14001, 'wangming_java.pdf', '/mock/resume/wangming_java.pdf', 'application/pdf', 186542, 'PARSED',
 '6年Java后端经验，主导SaaS平台订单模块重构，熟悉Spring Boot、MySQL、Redis、MQ，参与微服务治理与性能优化。',
 'hr_sp_1001', '2026-03-13 10:30:00', 'hr_sp_1001', '2026-03-13 10:30:00', 0),
(15002, 1001, 14002, 'liqian_backend.pdf', '/mock/resume/liqian_backend.pdf', 'application/pdf', 173210, 'PARSED',
 '4年后端经验，擅长Java与数据库优化，参与招聘中台项目，具备较强沟通能力。',
 'hr_sp_1001', '2026-03-13 10:30:00', 'hr_sp_1001', '2026-03-13 10:30:00', 0),
(15003, 1001, 14003, 'zhaofeng_architect.pdf', '/mock/resume/zhaofeng_architect.pdf', 'application/pdf', 210998, 'PARSED',
 '7年后端经验，承担高并发系统设计，熟悉分布式事务与监控体系。',
 'hr_sp_1001', '2026-03-13 10:30:00', 'hr_sp_1001', '2026-03-13 10:30:00', 0)
ON DUPLICATE KEY UPDATE
file_name = VALUES(file_name),
file_url = VALUES(file_url),
upload_status = VALUES(upload_status),
raw_resume_text = VALUES(raw_resume_text),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

INSERT INTO hr_resume_parse_result (
    id, tenant_id, candidate_id, resume_attachment_id, parse_status, parse_retry_count, raw_text, structured_json,
    parser_name, parser_version, error_code, error_message, parsed_at, created_by, created_at, updated_by, updated_at, deleted
) VALUES
(15101, 1001, 14001, 15001, 'SUCCESS', 0,
 '6年Java后端经验，主导SaaS平台订单模块重构，熟悉Spring Boot、MySQL、Redis、MQ，参与微服务治理与性能优化。',
 '{"skills":["Java","Spring Boot","MySQL","Redis","Kafka"],"education":"BACHELOR","workYears":6,"currentTitle":"高级后端工程师"}',
 'resume-parser', '1.0.0', NULL, NULL, '2026-03-13 10:35:00',
 'hr_sp_1001', '2026-03-13 10:35:00', 'hr_sp_1001', '2026-03-13 10:35:00', 0),
(15102, 1001, 14002, 15002, 'SUCCESS', 0,
 '4年后端经验，擅长Java与数据库优化，参与招聘中台项目，具备较强沟通能力。',
 '{"skills":["Java","MySQL","Spring Cloud"],"education":"MASTER","workYears":4,"currentTitle":"Java工程师"}',
 'resume-parser', '1.0.0', NULL, NULL, '2026-03-13 10:35:00',
 'hr_sp_1001', '2026-03-13 10:35:00', 'hr_sp_1001', '2026-03-13 10:35:00', 0),
(15103, 1001, 14003, 15003, 'SUCCESS', 0,
 '7年后端经验，承担高并发系统设计，熟悉分布式事务与监控体系。',
 '{"skills":["Java","Microservices","Observability"],"education":"BACHELOR","workYears":7,"currentTitle":"后端开发"}',
 'resume-parser', '1.0.0', NULL, NULL, '2026-03-13 10:35:00',
 'hr_sp_1001', '2026-03-13 10:35:00', 'hr_sp_1001', '2026-03-13 10:35:00', 0)
ON DUPLICATE KEY UPDATE
parse_status = VALUES(parse_status),
raw_text = VALUES(raw_text),
structured_json = VALUES(structured_json),
parser_name = VALUES(parser_name),
parser_version = VALUES(parser_version),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

-- ------------------------------------------------------------------
-- 4) AI talent profile sample
-- ------------------------------------------------------------------
INSERT INTO ai_talent_profile (
    id, tenant_id, job_id, profile_status, latest_version_no, confirmed_version_no, latest_summary,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(16001, 1001, 13001, 'CONFIRMED', 1, 1, '核心画像：Java后端、SaaS经验、可独立负责业务模块',
 'hr_mgr_1001', '2026-03-13 11:00:00', 'hr_mgr_1001', '2026-03-13 11:10:00', 0)
ON DUPLICATE KEY UPDATE
profile_status = VALUES(profile_status),
latest_version_no = VALUES(latest_version_no),
confirmed_version_no = VALUES(confirmed_version_no),
latest_summary = VALUES(latest_summary),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

INSERT INTO ai_talent_profile_version (
    id, tenant_id, profile_id, job_id, version_no, version_status, hr_instruction, profile_content_json,
    used_for_resume_screening, used_for_ai_interview, used_for_ai_exam,
    confirm_remark, confirmed_by, confirmed_at, created_by, created_at, updated_by, updated_at, deleted
) VALUES
(16101, 1001, 16001, 13001, 1, 'CONFIRMED',
 '重点评估分布式系统设计能力与SaaS交付经验',
 '{"targetPosition":"高级Java工程师","educationRequirement":"本科及以上","majorRequirement":"计算机相关","workYearsRequirement":"3-8年","coreSkills":["Java","Spring Boot","MySQL","Redis","MQ"],"plusItems":["SaaS平台经验","高并发治理","跨团队协作"],"vetoItems":["简历造假","频繁短期跳槽"],"softSkills":["沟通","owner意识","执行力"],"profileSummary":"关注工程实践与交付能力"}',
 1, 1, 1,
 '确认可用于筛选与面试', 'hr_mgr_1001', '2026-03-13 11:10:00',
 'hr_mgr_1001', '2026-03-13 11:05:00', 'hr_mgr_1001', '2026-03-13 11:10:00', 0)
ON DUPLICATE KEY UPDATE
version_status = VALUES(version_status),
profile_content_json = VALUES(profile_content_json),
confirm_remark = VALUES(confirm_remark),
confirmed_by = VALUES(confirmed_by),
confirmed_at = VALUES(confirmed_at),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

-- ------------------------------------------------------------------
-- 5) AI resume screening demo
-- ------------------------------------------------------------------
INSERT INTO ai_resume_screening_task (
    id, tenant_id, task_name, job_id, talent_profile_id, talent_profile_version_id,
    task_status, total_count, success_count, failed_count, progress_percent, retry_count, filter_json, error_message,
    started_at, ended_at, created_by, created_at, updated_by, updated_at, deleted
) VALUES
(17001, 1001, 'Java岗位简历首轮筛选', 13001, 16001, 16101,
 'SUCCESS', 3, 3, 0, 100, 0, '{"model":"gpt-4.1-mini","temperature":0.2,"maxTokens":1800}', NULL,
 '2026-03-13 11:20:00', '2026-03-13 11:22:00', 'hr_sp_1001', '2026-03-13 11:20:00', 'hr_sp_1001', '2026-03-13 11:22:00', 0)
ON DUPLICATE KEY UPDATE
task_status = VALUES(task_status),
total_count = VALUES(total_count),
success_count = VALUES(success_count),
failed_count = VALUES(failed_count),
progress_percent = VALUES(progress_percent),
ended_at = VALUES(ended_at),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

INSERT INTO ai_resume_screening_result (
    id, tenant_id, screening_task_id, candidate_id, resume_attachment_id, resume_parse_result_id, result_status,
    match_score, match_level, matched_items, unmatched_items, risk_tips, recommendation_reason, suggest_next_round,
    ai_model, ai_temperature, ai_max_tokens, ai_retry_count, ai_request_payload, ai_response_payload,
    hr_mark_status, hr_remark, error_code, error_message, completed_at,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(17101, 1001, 17001, 14001, 15001, 15101, 'SUCCESS',
 92.50, 'HIGH', '["Java","Spring Boot","SaaS经验"]', '["无"]', '["需要进一步验证架构深度"]',
 '关键技能匹配度高，建议进入面试', 1, 'gpt-4.1-mini', 0.20, 1800, 1, '{"task":"screening"}', '{"result":"ok"}',
 'PASS', '优先安排技术一面', NULL, NULL, '2026-03-13 11:21:00',
 'hr_sp_1001', '2026-03-13 11:21:00', 'hr_sp_1001', '2026-03-13 11:21:00', 0),
(17102, 1001, 17001, 14002, 15002, 15102, 'SUCCESS',
 84.00, 'MEDIUM', '["Java","MySQL"]', '["高并发经验不足"]', '["项目规模需面试确认"]',
 '基本符合岗位要求，建议进入面试', 1, 'gpt-4.1-mini', 0.20, 1800, 1, '{"task":"screening"}', '{"result":"ok"}',
 'HOLD', '面试重点追问系统设计', NULL, NULL, '2026-03-13 11:21:20',
 'hr_sp_1001', '2026-03-13 11:21:20', 'hr_sp_1001', '2026-03-13 11:21:20', 0),
(17103, 1001, 17001, 14003, 15003, 15103, 'SUCCESS',
 88.00, 'HIGH', '["Java","分布式经验"]', '["SaaS经验待核验"]', '["业务域匹配需确认"]',
 '工程能力较强，建议进入面试', 1, 'gpt-4.1-mini', 0.20, 1800, 1, '{"task":"screening"}', '{"result":"ok"}',
 'PASS', '可直接进入技术二面', NULL, NULL, '2026-03-13 11:21:40',
 'hr_sp_1001', '2026-03-13 11:21:40', 'hr_sp_1001', '2026-03-13 11:21:40', 0)
ON DUPLICATE KEY UPDATE
result_status = VALUES(result_status),
match_score = VALUES(match_score),
match_level = VALUES(match_level),
recommendation_reason = VALUES(recommendation_reason),
suggest_next_round = VALUES(suggest_next_round),
hr_mark_status = VALUES(hr_mark_status),
hr_remark = VALUES(hr_remark),
completed_at = VALUES(completed_at),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

-- ------------------------------------------------------------------
-- 6) AI interview question sample
-- ------------------------------------------------------------------
INSERT INTO ai_interview_plan (
    id, tenant_id, plan_name, job_id, candidate_id, talent_profile_version_id, resume_parse_result_id,
    plan_status, scheduled_start_at, scheduled_end_at, started_at, ended_at,
    final_score, final_comment, final_strengths, final_risk_points, final_recommendation,
    manual_adjusted, adjusted_by, adjusted_at, remark,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(18001, 1001, '王明-Java技术面', 13001, 14001, 16101, 15101,
 'PENDING_INTERVIEW', '2026-03-15 14:00:00', '2026-03-15 15:00:00', NULL, NULL,
 NULL, NULL, NULL, NULL, NULL,
 0, NULL, NULL, '首轮技术面，关注分布式与SaaS经验',
 'hr_sp_1001', '2026-03-13 11:40:00', 'hr_sp_1001', '2026-03-13 11:40:00', 0)
ON DUPLICATE KEY UPDATE
plan_status = VALUES(plan_status),
scheduled_start_at = VALUES(scheduled_start_at),
scheduled_end_at = VALUES(scheduled_end_at),
remark = VALUES(remark),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

INSERT INTO ai_interview_question (
    id, tenant_id, plan_id, question_no, question_category, question_text, expected_points, source_type, active,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(18101, 1001, 18001, 1, 'BASIC', '请介绍你最近一个Java后端项目的核心职责。', '["角色边界","关键产出","技术栈"]', 'AI', 1, 'hr_sp_1001', '2026-03-13 11:45:00', 'hr_sp_1001', '2026-03-13 11:45:00', 0),
(18102, 1001, 18001, 2, 'PROFESSIONAL', 'Spring Boot 应用在高并发场景下如何做性能优化？', '["线程池","缓存","数据库优化","限流熔断"]', 'AI', 1, 'hr_sp_1001', '2026-03-13 11:45:00', 'hr_sp_1001', '2026-03-13 11:45:00', 0),
(18103, 1001, 18001, 3, 'PROJECT_EXPERIENCE', '描述一次你主导的线上故障排查和恢复过程。', '["定位方法","根因分析","复盘改进"]', 'AI', 1, 'hr_sp_1001', '2026-03-13 11:45:00', 'hr_sp_1001', '2026-03-13 11:45:00', 0),
(18104, 1001, 18001, 4, 'BEHAVIORAL', '当你与产品需求存在分歧时，通常如何推进共识？', '["沟通方式","决策依据","结果导向"]', 'AI', 1, 'hr_sp_1001', '2026-03-13 11:45:00', 'hr_sp_1001', '2026-03-13 11:45:00', 0),
(18105, 1001, 18001, 5, 'MANAGEMENT', '如果让你带3-5人小组，你会如何安排迭代与质量管控？', '["分工机制","进度管理","质量保障"]', 'AI', 1, 'hr_sp_1001', '2026-03-13 11:45:00', 'hr_sp_1001', '2026-03-13 11:45:00', 0)
ON DUPLICATE KEY UPDATE
question_text = VALUES(question_text),
expected_points = VALUES(expected_points),
active = VALUES(active),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

-- ------------------------------------------------------------------
-- 7) AI exam question sample
-- ------------------------------------------------------------------
INSERT INTO ai_exam_paper (
    id, tenant_id, paper_name, job_id, talent_profile_version_id, paper_status, question_count,
    objective_total_score, subjective_total_score, total_score, pass_score, remark,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(19001, 1001, '高级Java工程师笔试卷A', 13001, 16101, 'PUBLISHED', 5,
 55.00, 45.00, 100.00, 60.00, '用于技术能力基线评估',
 'hr_mgr_1001', '2026-03-13 12:00:00', 'hr_mgr_1001', '2026-03-13 12:00:00', 0)
ON DUPLICATE KEY UPDATE
paper_status = VALUES(paper_status),
question_count = VALUES(question_count),
objective_total_score = VALUES(objective_total_score),
subjective_total_score = VALUES(subjective_total_score),
total_score = VALUES(total_score),
pass_score = VALUES(pass_score),
remark = VALUES(remark),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

INSERT INTO ai_exam_question (
    id, tenant_id, paper_id, question_no, question_type, question_stem, option_json, correct_answer,
    reference_answer, knowledge_points, question_score, source_type, active,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(19101, 1001, 19001, 1, 'SINGLE_CHOICE', 'Spring Bean 默认作用域是？', '["singleton","prototype","request","session"]', '["singleton"]', NULL, '["Spring基础"]', 10.00, 'AI', 1, 'hr_mgr_1001', '2026-03-13 12:01:00', 'hr_mgr_1001', '2026-03-13 12:01:00', 0),
(19102, 1001, 19001, 2, 'MULTIPLE_CHOICE', '下列哪些属于缓存穿透治理方案？', '["布隆过滤器","空值缓存","只扩容不优化","参数校验"]', '["布隆过滤器","空值缓存","参数校验"]', NULL, '["缓存","高并发"]', 15.00, 'AI', 1, 'hr_mgr_1001', '2026-03-13 12:01:00', 'hr_mgr_1001', '2026-03-13 12:01:00', 0),
(19103, 1001, 19001, 3, 'TRUE_FALSE', 'MySQL InnoDB 支持事务和行级锁。', '["True","False"]', '["True"]', NULL, '["数据库"]', 10.00, 'AI', 1, 'hr_mgr_1001', '2026-03-13 12:01:00', 'hr_mgr_1001', '2026-03-13 12:01:00', 0),
(19104, 1001, 19001, 4, 'SHORT_ANSWER', '请说明你如何设计一个幂等下单接口。', NULL, NULL, '基于业务唯一键、防重表、状态机与重试策略。', '["系统设计","幂等"]', 25.00, 'AI', 1, 'hr_mgr_1001', '2026-03-13 12:01:00', 'hr_mgr_1001', '2026-03-13 12:01:00', 0),
(19105, 1001, 19001, 5, 'SCENARIO_ANALYSIS', '某核心接口P99延迟升高，请给出排查方案与优化路径。', NULL, NULL, '先观测后定位：流量、线程池、DB/缓存/下游依赖，给出短中长期治理。', '["性能优化","故障排查"]', 40.00, 'AI', 1, 'hr_mgr_1001', '2026-03-13 12:01:00', 'hr_mgr_1001', '2026-03-13 12:01:00', 0)
ON DUPLICATE KEY UPDATE
question_type = VALUES(question_type),
question_stem = VALUES(question_stem),
option_json = VALUES(option_json),
correct_answer = VALUES(correct_answer),
reference_answer = VALUES(reference_answer),
knowledge_points = VALUES(knowledge_points),
question_score = VALUES(question_score),
active = VALUES(active),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

-- ------------------------------------------------------------------
-- 8) attendance rule sample (schedule table carries rule fields)
-- ------------------------------------------------------------------
INSERT INTO hr_employee (
    id, tenant_id, employee_no, employee_name, department_name, team_name, manager_user_id, employment_status,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(20001, 1001, 'E-JAVA-001', '王明', '研发中心', '平台组', 'eng_mgr_1001', 'ACTIVE', 'admin_1001', '2026-03-13 13:00:00', 'admin_1001', '2026-03-13 13:00:00', 0),
(20002, 1001, 'E-HR-001', '李倩', '人力资源部', '招聘组', 'hr_mgr_1001', 'ACTIVE', 'admin_1001', '2026-03-13 13:00:00', 'admin_1001', '2026-03-13 13:00:00', 0)
ON DUPLICATE KEY UPDATE
employee_name = VALUES(employee_name),
department_name = VALUES(department_name),
team_name = VALUES(team_name),
manager_user_id = VALUES(manager_user_id),
employment_status = VALUES(employment_status),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

INSERT INTO hr_attendance_schedule (
    id, tenant_id, employee_id, work_date, shift_name, shift_start_time, shift_end_time,
    rest_minutes, grace_late_minutes, grace_early_leave_minutes,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(21001, 1001, 20001, '2026-03-16', '标准班', '2026-03-16 09:00:00', '2026-03-16 18:00:00', 60, 10, 10, 'hr_mgr_1001', '2026-03-13 13:10:00', 'hr_mgr_1001', '2026-03-13 13:10:00', 0),
(21002, 1001, 20001, '2026-03-17', '标准班', '2026-03-17 09:00:00', '2026-03-17 18:00:00', 60, 10, 10, 'hr_mgr_1001', '2026-03-13 13:10:00', 'hr_mgr_1001', '2026-03-13 13:10:00', 0),
(21003, 1001, 20001, '2026-03-18', '标准班', '2026-03-18 09:00:00', '2026-03-18 18:00:00', 60, 10, 10, 'hr_mgr_1001', '2026-03-13 13:10:00', 'hr_mgr_1001', '2026-03-13 13:10:00', 0),
(21004, 1001, 20001, '2026-03-19', '标准班', '2026-03-19 09:00:00', '2026-03-19 18:00:00', 60, 10, 10, 'hr_mgr_1001', '2026-03-13 13:10:00', 'hr_mgr_1001', '2026-03-13 13:10:00', 0),
(21005, 1001, 20001, '2026-03-20', '标准班', '2026-03-20 09:00:00', '2026-03-20 18:00:00', 60, 10, 10, 'hr_mgr_1001', '2026-03-13 13:10:00', 'hr_mgr_1001', '2026-03-13 13:10:00', 0)
ON DUPLICATE KEY UPDATE
shift_name = VALUES(shift_name),
shift_start_time = VALUES(shift_start_time),
shift_end_time = VALUES(shift_end_time),
rest_minutes = VALUES(rest_minutes),
grace_late_minutes = VALUES(grace_late_minutes),
grace_early_leave_minutes = VALUES(grace_early_leave_minutes),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

-- ------------------------------------------------------------------
-- 9) performance template sample
-- ------------------------------------------------------------------
INSERT INTO ai_performance_template (
    id, tenant_id, template_name, template_version, description, scoring_config_json, active,
    created_by, created_at, updated_by, updated_at, deleted
) VALUES
(22001, 1001, CONVERT(0xe7a094e58f91e7bba9e69588e6a8a1e69dbf USING utf8mb4), 'v1.0.0',
 CONVERT(0xe98082e794a8e4ba8ee7a094e58f91e5b297e4bd8de5ada3e5baa6e7bba9e69588e8af84e4bcb0efbc8ce8a784e58899e8af84e58886202b204149e680bbe7bb93202b20e4babae5b7a5e5a48de6a0b8 USING utf8mb4),
 '{"metricWeight":0.35,"kpiWeight":0.30,"attendanceWeight":0.15,"supervisorWeight":0.20}',
 1, 'hr_mgr_1001', '2026-03-13 13:30:00', 'hr_mgr_1001', '2026-03-13 13:30:00', 0)
ON DUPLICATE KEY UPDATE
description = VALUES(description),
scoring_config_json = VALUES(scoring_config_json),
active = VALUES(active),
updated_by = VALUES(updated_by),
updated_at = VALUES(updated_at),
deleted = 0;

SET FOREIGN_KEY_CHECKS = 1;

