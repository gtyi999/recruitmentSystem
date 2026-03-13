# AI智能考勤管理模块设计

## 1. 模块设计

### 1.1 模块定位
AI智能考勤管理模块用于整合员工排班、打卡、请假、加班等原始数据，通过规则引擎优先计算考勤结果与异常，再由AI生成解释与管理建议。

### 1.2 设计原则
- 原始考勤数据与AI分析结果分离建模。
- 规则计算优先，AI仅做解释、趋势洞察和建议输出。
- 支持员工、团队、部门多维分析。

### 1.3 领域拆分
- 原始域：员工、排班、打卡、请假、加班
- 规则域：日考勤记录、异常识别、统计汇总
- AI域：分析输入快照、AI结论与建议

### 1.4 业务流程
1. 维护员工基础信息（团队/部门）。
2. 录入排班、打卡、请假、加班数据。
3. 执行规则引擎生成日考勤记录与异常标签。
4. 进行考勤统计（员工/团队/部门维度）。
5. 基于规则结果触发AI分析，输出趋势洞察与管理建议。

## 2. 表设计

### 2.1 hr_employee（员工）
- `id` `tenant_id`
- `employee_no` `employee_name`
- `department_name` `team_name`
- `manager_user_id`
- `employment_status`（ACTIVE/INACTIVE）
- 审计字段

### 2.2 hr_attendance_schedule（排班）
- `id` `tenant_id`
- `employee_id` `work_date`
- `shift_name`
- `shift_start_time` `shift_end_time`
- `rest_minutes`
- `grace_late_minutes`
- `grace_early_leave_minutes`
- 审计字段

### 2.3 hr_attendance_clock_record（打卡）
- `id` `tenant_id`
- `employee_id` `clock_time`
- `clock_type`（IN/OUT）
- `clock_source`（APP/DEVICE/WEB）
- `device_id`
- 审计字段

### 2.4 hr_attendance_leave_record（请假）
- `id` `tenant_id`
- `employee_id`
- `leave_type`（SICK/ANNUAL/PERSONAL/OTHER）
- `start_time` `end_time`
- `duration_hours`
- `approval_status`（PENDING/APPROVED/REJECTED）
- `reason`
- 审计字段

### 2.5 hr_attendance_overtime_record（加班）
- `id` `tenant_id`
- `employee_id`
- `start_time` `end_time`
- `duration_hours`
- `approval_status`（PENDING/APPROVED/REJECTED）
- `reason`
- 审计字段

### 2.6 hr_attendance_record（日考勤记录，规则产物）
- `id` `tenant_id`
- `employee_id` `work_date`
- `scheduled_start_time` `scheduled_end_time`
- `actual_first_in_time` `actual_last_out_time`
- `attendance_status`（NORMAL/LATE/EARLY_LEAVE/ABSENT/LEAVE）
- `late_minutes` `early_leave_minutes`
- `work_hours`
- `leave_hours` `overtime_hours`
- `anomaly_tags`（JSON数组）
- 唯一键：`tenant_id + employee_id + work_date + deleted`
- 审计字段

### 2.7 ai_attendance_analysis（AI分析结果）
- `id` `tenant_id`
- `analysis_scope`（TEAM/DEPARTMENT）
- `scope_value`
- `date_from` `date_to`
- `rule_summary_json`（规则统计快照）
- `late_frequency_analysis`
- `absence_anomaly_analysis`
- `leave_pattern_analysis`
- `overtime_anomaly_analysis`
- `team_trend_analysis`
- `management_suggestion`
- `model` `temperature` `max_tokens`
- `prompt_template_key` `prompt_template_version`
- `ai_request_payload` `ai_response_payload`
- `analysis_status`（SUCCESS/FAILED）
- `error_code` `error_message`
- `analyzed_at`
- 审计字段

## 3. 规则引擎设计

### 3.1 输入
- 当日排班
- 当日打卡
- 审批通过的请假
- 审批通过的加班

### 3.2 规则优先级
1. 存在审批通过且覆盖排班时段的请假 -> `LEAVE`
2. 无有效请假且无有效打卡 -> `ABSENT`
3. 计算迟到：`firstIn > scheduleStart + graceLate`
4. 计算早退：`lastOut < scheduleEnd - graceEarlyLeave`
5. 正常：满足上下班时段要求且无异常

### 3.3 异常识别规则
- 迟到异常：`late_minutes > 0`
- 缺勤异常：`attendance_status = ABSENT`
- 请假异常：连续请假天数 > 阈值（默认3天）或月请假小时 > 阈值
- 加班异常：单日加班小时 > 4 或月累计 > 20
- 团队趋势异常：团队迟到率/缺勤率环比上升超过阈值

### 3.4 统计口径
- 按员工：出勤天数、迟到次数、缺勤天数、请假小时、加班小时
- 按团队/部门：平均迟到率、缺勤率、请假率、加班率

## 4. AI分析提示词模板

### 4.1 System Prompt
你是企业考勤管理分析顾问。请基于规则引擎统计结果输出考勤分析报告。
要求：
1. 仅输出JSON。
2. 仅解释规则结果，不编造不存在的数据。
3. 输出字段：
{
  "lateFrequencyAnalysis":"string",
  "absenceAnomalyAnalysis":"string",
  "leavePatternAnalysis":"string",
  "overtimeAnomalyAnalysis":"string",
  "teamAttendanceTrendAnalysis":"string",
  "managementSuggestion":"string"
}

### 4.2 User Prompt变量
- `${scope}`：TEAM/DEPARTMENT
- `${scopeValue}`：团队或部门名
- `${dateRange}`：分析日期范围
- `${ruleSummaryJson}`：规则引擎输出的统计快照
- `${customInstruction}`：额外分析指令

## 5. 接口设计

### 5.1 原始数据管理
- `POST /api/v1/ai/attendance/employees`
- `GET /api/v1/ai/attendance/employees`
- `POST /api/v1/ai/attendance/schedules`
- `GET /api/v1/ai/attendance/schedules`
- `POST /api/v1/ai/attendance/clocks`
- `GET /api/v1/ai/attendance/clocks`
- `POST /api/v1/ai/attendance/leaves`
- `GET /api/v1/ai/attendance/leaves`
- `POST /api/v1/ai/attendance/overtimes`
- `GET /api/v1/ai/attendance/overtimes`

### 5.2 规则计算与统计
- `POST /api/v1/ai/attendance/records/compute`（按日期范围重算）
- `GET /api/v1/ai/attendance/records`
- `GET /api/v1/ai/attendance/stats`（employee/team/department）
- `GET /api/v1/ai/attendance/anomalies`

### 5.3 AI分析
- `POST /api/v1/ai/attendance/analysis`
- `GET /api/v1/ai/attendance/analysis`
- `GET /api/v1/ai/attendance/analysis/{analysisId}`

## 6. 前端页面规划
- `AttendanceDataPage`：员工/排班/打卡/请假/加班录入与查询
- `AttendanceAnalysisPage`：规则重算、统计查看、异常清单、AI分析报告

## 7. 单元测试策略
- Controller参数校验测试
- RuleService规则计算测试（迟到、缺勤、请假覆盖）
- AnalysisService流程测试（先规则统计再AI分析）
- AI适配器降级测试
