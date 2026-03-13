# AI智能考核管理模块设计

## 1. 模块设计

### 1.1 模块目标
基于员工绩效指标、KPI/OKR完成情况、考勤关联数据、主管评价，构建“规则评分 + AI总结”双层考核能力，输出可复核、可修正、可追溯的绩效建议。

### 1.2 分层架构
- 数据层：模板、绩效数据、KPI/OKR、考勤关联、主管评价、考核结果、AI记录。
- 规则层：可解释的量化评分（先算分，后分级）。
- AI层：基于规则结果和证据生成总结建议，不直接改写规则分。
- 人工复核层：允许人工覆盖绩效等级/结论，保留修正痕迹。

### 1.3 核心流程
1. 创建考核模板（指标权重、评分规则、等级阈值）。
2. 创建员工考核单并录入绩效指标。
3. 录入KPI/OKR完成情况。
4. 关联考勤统计数据。
5. 录入主管评价。
6. 执行规则评分，生成总分、等级建议、优势/改进/风险。
7. 调用AI生成总评、培养建议、风险提示。
8. 人工复核并可覆盖最终结论，形成最终版本。

## 2. 表设计

### 2.1 ai_performance_template（模板）
- `id`, `tenant_id`
- `template_name`, `template_version`
- `description`
- `scoring_config_json`（权重、阈值、规则参数）
- `active`
- 审计字段

### 2.2 ai_performance_assessment（考核主表）
- `id`, `tenant_id`
- `employee_id`, `employee_no`, `employee_name`
- `department_name`, `team_name`
- `assessment_period`（如`2026-Q1`）
- `template_id`
- `performance_data_json`（员工绩效指标明细）
- `rule_score`, `kpi_score`, `attendance_score`, `supervisor_score`, `final_score`
- `grade_suggestion`（A/B/C/D/E）
- `rule_evidence_json`（规则依据留痕）
- `overall_comment`, `indicator_summary`, `strengths_json`, `improvements_json`, `promotion_suggestion`, `risk_tips_json`
- `status`（DRAFT/ANALYZED/REVIEWED）
- `manual_override`、`manual_grade`, `manual_comment`, `manual_strengths_json`, `manual_improvements_json`, `manual_risk_tips_json`
- `reviewed_by`, `reviewed_at`
- 审计字段

### 2.3 ai_performance_kpi_record（KPI/OKR）
- `id`, `tenant_id`
- `assessment_id`
- `objective_type`（KPI/OKR）
- `objective_name`
- `target_value`, `actual_value`
- `completion_rate`
- `weight`
- `comment`
- 审计字段

### 2.4 ai_performance_attendance_link（考勤关联）
- `id`, `tenant_id`
- `assessment_id`
- `date_from`, `date_to`
- `late_count`, `absent_count`, `leave_days`, `overtime_hours`
- `attendance_score`
- `attendance_evidence_json`
- 审计字段

### 2.5 ai_performance_supervisor_review（主管评价）
- `id`, `tenant_id`
- `assessment_id`
- `reviewer_user_id`, `reviewer_name`
- `leadership_score`, `collaboration_score`, `execution_score`, `innovation_score`, `overall_score`
- `strength_comment`, `improvement_comment`, `risk_comment`
- 审计字段

### 2.6 ai_performance_ai_record（AI记录）
- `id`, `tenant_id`
- `assessment_id`
- `model`, `temperature`, `max_tokens`
- `prompt_template_key`, `prompt_template_version`
- `system_prompt`, `user_prompt`
- `request_payload`, `response_payload`
- `ai_result_json`
- `generation_status`（SUCCESS/FAILED）
- `error_code`, `error_message`
- `retry_count`, `started_at`, `ended_at`
- 审计字段

## 3. 规则评分设计

### 3.1 评分项
- 绩效指标分（`metricWeight`）
- KPI/OKR分（`kpiWeight`）
- 考勤分（`attendanceWeight`）
- 主管评价分（`supervisorWeight`）

### 3.2 计算公式
- `metricScore = Σ(指标完成率 * 指标权重)`
- `kpiScore = Σ(KPI完成率 * KPI权重)`
- `attendanceScore = 100 - lateCount*2 - absentCount*10 - leaveDays*1 - overtimeHours*0.2`（下限0）
- `supervisorScore = 主管四维平均分`
- `finalScore = metricScore*metricWeight + kpiScore*kpiWeight + attendanceScore*attendanceWeight + supervisorScore*supervisorWeight`

### 3.3 等级建议
- A: `>=90`
- B: `>=80`
- C: `>=70`
- D: `>=60`
- E: `<60`

### 3.4 风险规则
- `attendanceScore < 70` -> 出勤稳定性风险
- `kpiScore < 70` -> 目标达成风险
- `supervisorScore < 70` -> 管理评价风险
- `finalScore < 60` -> 绩效不达标风险

## 4. AI总结提示词模板

### 4.1 System Prompt
你是企业绩效管理顾问。请基于规则评分和证据输出严格JSON，不要输出markdown。
必须包含字段：
`overallComment`、`indicatorSummary`、`strengths`、`improvements`、`gradeSuggestion`、`promotionSuggestion`、`riskTips`。
不得虚构输入中不存在的数据。

### 4.2 User Prompt变量
- `${employeeJson}` 员工信息
- `${assessmentJson}` 考核主信息
- `${metricJson}` 绩效指标明细
- `${kpiJson}` KPI/OKR明细
- `${attendanceJson}` 考勤关联
- `${supervisorJson}` 主管评价
- `${ruleResultJson}` 规则评分结果
- `${customInstruction}` 自定义补充指令

## 5. 接口设计

- 模板管理
  - `POST /api/v1/ai/performance/templates`
  - `GET /api/v1/ai/performance/templates`
  - `PUT /api/v1/ai/performance/templates/{templateId}`

- 考核主数据
  - `POST /api/v1/ai/performance/assessments`
  - `GET /api/v1/ai/performance/assessments`
  - `GET /api/v1/ai/performance/assessments/{assessmentId}`

- KPI/OKR
  - `POST /api/v1/ai/performance/assessments/{assessmentId}/kpi-records`
  - `GET /api/v1/ai/performance/assessments/{assessmentId}/kpi-records`

- 考勤关联
  - `POST /api/v1/ai/performance/assessments/{assessmentId}/attendance-links`
  - `GET /api/v1/ai/performance/assessments/{assessmentId}/attendance-links`

- 主管评价
  - `POST /api/v1/ai/performance/assessments/{assessmentId}/supervisor-reviews`
  - `GET /api/v1/ai/performance/assessments/{assessmentId}/supervisor-reviews`

- 规则+AI分析与人工复核
  - `POST /api/v1/ai/performance/assessments/{assessmentId}/analyze`
  - `PUT /api/v1/ai/performance/assessments/{assessmentId}/manual-review`

## 6. 后端实现要点

- `PerformanceRuleEngineService`：只负责算分、分级、风险标签和证据。
- `PerformanceAiSummaryService`：只负责提示词组装、AI调用、AI结果解析与AI记录留痕。
- `PerformanceServiceImpl`：编排数据读取、规则层和AI层、持久化、人工复核。
- 支持AI不可用时降级（规则结果仍可输出）。

## 7. 前端页面规划

页面：`PerformanceAssessmentPage`
- 左侧：模板与考核单创建
- 中间：KPI/OKR、考勤、主管评价录入
- 右侧：规则评分结果、AI总结结果、人工修正区
- 列表区：历史考核单与状态（DRAFT/ANALYZED/REVIEWED）

## 8. 单元测试策略

- `PerformanceRuleEngineServiceTest`
  - 正常高分场景
  - 考勤低分触发风险场景

- `PerformanceControllerTest`
  - 参数校验场景（必填字段缺失）

- `PerformanceServiceImplTest`
  - 人工复核覆盖结论场景（manual override）

