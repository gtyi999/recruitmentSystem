# HR 招聘系统发布说明

## 1. 项目部署架构说明
- 架构角色：
  - `frontend`：React + Vite 静态站点，由 Nginx 承载。
  - `backend`：Spring Boot 单体服务，承载招聘与 AI 业务能力。
  - `mysql`：业务主库，Flyway 负责结构迁移。
  - `ai provider / ai gateway`：外部大模型服务（HTTP）。
  - `resume parser`：外部简历解析服务（HTTP，可选，未配置时走内置 heuristic）。
- 请求链路：
  - 用户 -> Frontend -> Backend(`/api/*`) -> MySQL / AI Gateway / Resume Parser。
- 运行拓扑建议：
  - 生产：`frontend`、`backend` 最少 2 副本，`mysql` 主从或托管数据库。
  - 灰度：后端采用 RollingUpdate，前端按版本镜像切换。

## 2. 环境变量清单

### 2.1 基础与数据库
- `SERVER_PORT`（默认 `8080`）
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

### 2.2 通用 AI 网关（人才画像使用）
- `AI_GATEWAY_BASE_URL`
- `AI_GATEWAY_API_KEY`
- `AI_GATEWAY_TIMEOUT_MS`
- `AI_DEFAULT_MODEL`
- `AI_DEFAULT_TEMPERATURE`
- `AI_DEFAULT_MAX_TOKENS`
- `AI_MAX_RETRIES`

### 2.3 人才画像 Prompt（兼容配置）
- `AI_TALENT_PROFILE_PROMPT_KEY`
- `AI_TALENT_PROFILE_PROMPT_VERSION`

### 2.4 简历筛选
- `AI_RESUME_SCREENING_BASE_URL`
- `AI_RESUME_SCREENING_API_KEY`
- `AI_RESUME_SCREENING_TIMEOUT_MS`
- `AI_RESUME_SCREENING_MAX_RETRIES`
- `AI_RESUME_SCREENING_DEFAULT_MODEL`
- `AI_RESUME_SCREENING_DEFAULT_TEMPERATURE`
- `AI_RESUME_SCREENING_DEFAULT_MAX_TOKENS`
- `AI_RESUME_SCREENING_PROMPT_KEY`
- `AI_RESUME_SCREENING_PROMPT_VERSION`

### 2.5 面试
- `AI_INTERVIEW_QUESTION_BASE_URL`
- `AI_INTERVIEW_QUESTION_API_KEY`
- `AI_INTERVIEW_QUESTION_TIMEOUT_MS`
- `AI_INTERVIEW_QUESTION_MAX_RETRIES`
- `AI_INTERVIEW_QUESTION_DEFAULT_MODEL`
- `AI_INTERVIEW_QUESTION_DEFAULT_TEMPERATURE`
- `AI_INTERVIEW_QUESTION_DEFAULT_MAX_TOKENS`
- `AI_INTERVIEW_QUESTION_PROMPT_KEY`
- `AI_INTERVIEW_QUESTION_PROMPT_VERSION`
- `AI_INTERVIEW_EVAL_BASE_URL`
- `AI_INTERVIEW_EVAL_API_KEY`
- `AI_INTERVIEW_EVAL_TIMEOUT_MS`
- `AI_INTERVIEW_EVAL_MAX_RETRIES`
- `AI_INTERVIEW_EVAL_DEFAULT_MODEL`
- `AI_INTERVIEW_EVAL_DEFAULT_TEMPERATURE`
- `AI_INTERVIEW_EVAL_DEFAULT_MAX_TOKENS`
- `AI_INTERVIEW_EVAL_PROMPT_KEY`
- `AI_INTERVIEW_EVAL_PROMPT_VERSION`

### 2.6 笔试
- `AI_EXAM_PAPER_BASE_URL`
- `AI_EXAM_PAPER_API_KEY`
- `AI_EXAM_PAPER_TIMEOUT_MS`
- `AI_EXAM_PAPER_MAX_RETRIES`
- `AI_EXAM_PAPER_DEFAULT_MODEL`
- `AI_EXAM_PAPER_DEFAULT_TEMPERATURE`
- `AI_EXAM_PAPER_DEFAULT_MAX_TOKENS`
- `AI_EXAM_PAPER_PROMPT_KEY`
- `AI_EXAM_PAPER_PROMPT_VERSION`
- `AI_EXAM_SUBJECTIVE_BASE_URL`
- `AI_EXAM_SUBJECTIVE_API_KEY`
- `AI_EXAM_SUBJECTIVE_TIMEOUT_MS`
- `AI_EXAM_SUBJECTIVE_MAX_RETRIES`
- `AI_EXAM_SUBJECTIVE_DEFAULT_MODEL`
- `AI_EXAM_SUBJECTIVE_DEFAULT_TEMPERATURE`
- `AI_EXAM_SUBJECTIVE_DEFAULT_MAX_TOKENS`
- `AI_EXAM_SUBJECTIVE_PROMPT_KEY`
- `AI_EXAM_SUBJECTIVE_PROMPT_VERSION`

### 2.7 考勤 / 考核
- `AI_ATTENDANCE_ANALYSIS_BASE_URL`
- `AI_ATTENDANCE_ANALYSIS_API_KEY`
- `AI_ATTENDANCE_ANALYSIS_TIMEOUT_MS`
- `AI_ATTENDANCE_ANALYSIS_MAX_RETRIES`
- `AI_ATTENDANCE_ANALYSIS_DEFAULT_MODEL`
- `AI_ATTENDANCE_ANALYSIS_DEFAULT_TEMPERATURE`
- `AI_ATTENDANCE_ANALYSIS_DEFAULT_MAX_TOKENS`
- `AI_ATTENDANCE_ANALYSIS_PROMPT_KEY`
- `AI_ATTENDANCE_ANALYSIS_PROMPT_VERSION`
- `AI_PERFORMANCE_SUMMARY_BASE_URL`
- `AI_PERFORMANCE_SUMMARY_API_KEY`
- `AI_PERFORMANCE_SUMMARY_TIMEOUT_MS`
- `AI_PERFORMANCE_SUMMARY_MAX_RETRIES`
- `AI_PERFORMANCE_SUMMARY_DEFAULT_MODEL`
- `AI_PERFORMANCE_SUMMARY_DEFAULT_TEMPERATURE`
- `AI_PERFORMANCE_SUMMARY_DEFAULT_MAX_TOKENS`
- `AI_PERFORMANCE_SUMMARY_PROMPT_KEY`
- `AI_PERFORMANCE_SUMMARY_PROMPT_VERSION`

### 2.8 简历解析
- `RESUME_PARSER_BASE_URL`
- `RESUME_PARSER_API_KEY`
- `RESUME_PARSER_TIMEOUT_MS`
- `RESUME_PARSER_MAX_RETRIES`
- `RESUME_PARSER_NAME`
- `RESUME_PARSER_VERSION`

## 3. 配置中心参数清单（必须配置）

### 3.1 统一参数字段（`ai_capability_config`）
- `capability_code`
- `capability_name`
- `model_name`
- `temperature`
- `max_tokens`
- `max_retries`
- `system_prompt`
- `user_prompt_template`
- `output_schema`
- `enabled`
- `version_no`
- `remark`

### 3.2 AI 能力项（全部）
- `TALENT_PROFILE`（AI人才画像）
- `RESUME_SCREENING`（AI筛选简历）
- `SALARY_BAND`（AI薪酬带宽）
- `INTERVIEW_QUESTION`（AI面试题生成）
- `INTERVIEW_EVALUATION`（AI面试评估）
- `EXAM_PAPER`（AI笔试出卷）
- `EXAM_SUBJECTIVE_EVALUATION`（AI笔试主观题评估）
- `ATTENDANCE_ANALYSIS`（AI考勤分析）
- `PERFORMANCE_ANALYSIS`（AI考核分析）

## 4. 中间件依赖清单（全部）
- 必选：
  - MySQL 8.0+（业务主库）
- 应用内置能力（无需额外中间件）：
  - Flyway（迁移框架，运行在应用内）
  - Async ThreadPool（简历筛选异步线程池）
- 交付/网关层（建议）：
  - Nginx / Ingress Controller（静态资源与反向代理）
  - 容器镜像仓库（Harbor/ECR/GCR）

## 5. 外部依赖清单（全部）
- AI 推理服务（可共用或按能力拆分）：
  - 通用 AI Gateway（人才画像）
  - 简历筛选模型接口
  - 面试题生成模型接口
  - 面试评估模型接口
  - 笔试出卷模型接口
  - 笔试主观题评分模型接口
  - 考勤分析模型接口
  - 考核分析模型接口
  - 薪酬带宽分析模型接口
- 简历解析服务：
  - Resume Parser HTTP API（未配置时走内置 heuristic）
- 可选外部系统：
  - 对象存储（如简历文件由 OSS/S3 承载）
  - 统一日志/监控平台（ELK、Prometheus、Grafana）

## 6. 数据库 migration 执行顺序
按版本号递增执行（Flyway 默认行为）：
1. `V202603120001__create_audit_and_operation_log.sql`
2. `V202603120002__create_hr_job.sql`
3. `V202603120003__create_hr_job_requirement.sql`
4. `V202603120004__create_ai_talent_profile.sql`
5. `V202603120005__create_ai_talent_profile_version.sql`
6. `V202603120006__create_ai_talent_profile_generation_record.sql`
7. `V202603120007__create_hr_candidate.sql`
8. `V202603120008__create_hr_resume_attachment.sql`
9. `V202603120009__create_hr_resume_parse_result.sql`
10. `V202603120010__create_ai_resume_screening_task.sql`
11. `V202603120011__create_ai_resume_screening_result.sql`
12. `V202603120012__create_salary_industry_reference.sql`
13. `V202603120013__create_salary_region_coefficient.sql`
14. `V202603120014__create_salary_education_experience_factor.sql`
15. `V202603120015__create_ai_salary_band_analysis.sql`
16. `V202603120016__create_ai_salary_band_ai_record.sql`
17. `V202603120017__create_ai_interview_module.sql`
18. `V202603120018__create_ai_exam_module.sql`
19. `V202603120019__create_ai_attendance_module.sql`
20. `V202603120020__create_ai_performance_module.sql`
21. `V202603120021__create_ai_config_center_module.sql`
22. `V202603130022__enhance_log_with_trace_and_module.sql`

## 7. 初始化数据执行顺序
1. 应用启动触发 Flyway 迁移完成。
2. 执行初始化脚本：`backend/scripts/sql/init_hr_demo_data.sql`
3. 执行联调 mock（可选）：`docs/mock/*.json` 通过 API 导入或对照验证。

## 8. 发布检查清单
- 代码与构建：
  - 后端 `mvn test` 通过
  - 前端 `npm run build` 通过
  - 镜像可拉取且 Tag 与发布单一致
- 配置：
  - `DB_*` 配置正确，最小权限账户已开通
  - AI/ResumeParser API Key 已注入 Secret
  - 配置中心 9 个能力项全部启用且 `output_schema` 已校验
- 数据：
  - Flyway 版本与目标环境一致，无脏版本
  - 初始化脚本执行成功，核心样本可查询
- 流量与可观测：
  - 健康检查通过
  - 日志可检索（含 `traceId`）
  - 关键接口压测达到基线

## 9. 回滚方案
- 应用回滚：
  1. 回滚镜像 Tag（Deployment `kubectl rollout undo` / 重新部署旧版本）
  2. 清理本次新增 ConfigMap/Secret 键（保留旧值）
- 配置回滚：
  1. 在 `ai_capability_config_version` 按 `capability_code + version_no` 回滚
  2. 将 `ai_capability_config.version_no` 指向稳定版本
- 数据库回滚：
  - 迁移默认只前进，不建议生产直接降版本。
  - 采用“补偿迁移”方式修复（新增 `V...` 修复脚本）。
  - 上线前必须完成数据库快照备份。

## 10. 上线后监控指标建议
- 应用层：
  - 接口 QPS、P95/P99、5xx 比例
  - JVM：Heap 使用率、GC 次数/耗时、线程数
- 数据库层：
  - 连接池占用、慢 SQL 数、事务回滚率
- AI 调用链路：
  - 各 `capability_code` 调用成功率
  - AI 超时率、平均重试次数、响应耗时分布
  - AI 输出 schema 校验失败率
- 业务层：
  - 简历筛选任务成功率/平均完成时长
  - 面试评估完成率
  - 笔试评分完成率
  - 考勤分析与绩效分析生成成功率
- 审计与追踪：
  - `traceId` 覆盖率
  - `operation_log`/`audit_log` 写入失败率

