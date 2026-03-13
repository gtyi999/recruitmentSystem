# HR 招聘系统初始化数据设计

## 1. 目标
- 提供一套可直接导入的演示数据，覆盖招聘主链路与入职后管理链路。
- 兼容当前系统已有业务表；对系统基础表缺口（租户/用户/部门）提供轻量 bootstrap 表。

## 2. 设计原则
- **可重复执行**：使用固定 ID + `ON DUPLICATE KEY UPDATE`。
- **最小闭环**：每类业务至少一条可联调数据。
- **多租户可演示**：主租户 `1001`，预留租户 `2001`。

## 3. 数据范围（对应需求）
1. 租户数据：`sys_tenant`
2. 管理员用户：`sys_user`（`ADMIN`）
3. HR 用户：`sys_user`（`HR_MANAGER`、`HR_SPECIALIST`）
4. 部门数据：`sys_department`
5. 岗位数据：`hr_job` + `hr_job_requirement`
6. 候选人数据：`hr_candidate`
7. 简历样本数据：`hr_resume_attachment` + `hr_resume_parse_result`
8. AI人才画像样本：`ai_talent_profile` + `ai_talent_profile_version`
9. 面试题样本：`ai_interview_plan` + `ai_interview_question`
10. 笔试题样本：`ai_exam_paper` + `ai_exam_question`
11. 考勤规则样本：`hr_attendance_schedule`（`grace_late_minutes`/`grace_early_leave_minutes`）
12. 绩效模板样本：`ai_performance_template`

## 4. 主数据关系
- 租户(`sys_tenant`) -> 部门(`sys_department`) -> 用户(`sys_user`)
- 岗位(`hr_job`) -> 岗位要求(`hr_job_requirement`)
- 候选人(`hr_candidate`) -> 简历附件(`hr_resume_attachment`) -> 解析结果(`hr_resume_parse_result`)
- 岗位 -> 人才画像(`ai_talent_profile`/`ai_talent_profile_version`)
- 人才画像 + 候选人 -> 面试计划与题目(`ai_interview_plan`/`ai_interview_question`)
- 人才画像 + 岗位 -> 笔试试卷与题目(`ai_exam_paper`/`ai_exam_question`)
- 员工(`hr_employee`) -> 排班规则(`hr_attendance_schedule`)
- 绩效模板(`ai_performance_template`) 用于考核阶段创建评估单

## 5. 建议导入顺序
1. 执行 Flyway 结构迁移
2. 执行 `backend/scripts/sql/init_hr_demo_data.sql`
3. 用 `docs/mock` 下 JSON 作为 API 调用样例进行联调

