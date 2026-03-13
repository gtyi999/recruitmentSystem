# HR招聘系统联调与集成设计方案

## 一、联调设计

### 1. 模块依赖关系
- 基础公共层（common）
  - 提供：租户/用户/链路上下文、统一返回、统一异常、拦截器
  - 被所有业务模块依赖
- 日志审计层（log）
  - 提供：审计日志、操作日志
  - 被 job/resume-screening/talent-profile/interview/exam/salary-band/attendance/performance/aiconfig 依赖
- AI配置中心（aiconfig）
  - 提供：能力配置、版本、运行时读取、日志聚合查询
  - 被 talent-profile/resume-screening/salary-band/interview/exam/attendance/performance 的 Prompt 与 AI 参数读取依赖
- 招聘主链路模块
  - `job` -> `talentprofile` -> `resumescreening` -> `interview` -> `exam` -> `salaryband`
- 员工后链路模块
  - `attendance` -> `performance`

### 2. 模块间接口调用关系
- 岗位 -> 人才画像
  - `POST /api/v1/ai/talent-profiles/generate`（内部读取岗位与要求）
- 人才画像 -> 简历筛选
  - `POST /api/v1/ai/resume-screening/tasks`
  - 异步执行：解析简历 -> AI筛选 -> 结果落库
- 简历筛选 -> 面试
  - `POST /api/v1/ai/interviews/plans`
  - `POST /api/v1/ai/interviews/plans/{planId}/questions/generate`
  - `POST /api/v1/ai/interviews/plans/{planId}/evaluate`
- 面试 -> 笔试
  - `POST /api/v1/ai/exams/papers/generate`
  - `POST /api/v1/ai/exams/answer-sheets/{sheetId}/submit`
- 笔试 -> 薪酬建议
  - `POST /api/v1/ai/salary-band/analysis`

### 3. 统一错误码规范
- 结构：`{DOMAIN}_{HTTP}_{SEQ}`
- 例：
  - `SYS_400_001` 参数校验失败
  - `SYS_500_001` 系统异常
  - `TP_...` 人才画像
  - `RS_...` 简历筛选
  - `IT_...` 面试
  - `EX_...` 笔试
  - `SB_...` 薪酬
  - `AT_...` 考勤
  - `PF_...` 考核
  - `AIC_...` AI配置中心
- 规则：
  - 参数错误统一走 `SYS_400_001`
  - 非预期异常统一走 `SYS_500_001`
  - 业务异常必须使用模块专属错误码

### 4. 统一返回结构规范
- 统一响应：
  - `code`
  - `message`
  - `data`
  - `traceId`
  - `timestamp`
- 成功：`code = 0`
- 失败：`code != 0`

### 5. 统一审计日志规范
- `audit_log`
  - 记录业务对象前后快照（before/after）
  - 新增链路字段：`trace_id`、`module_code`
- `operation_log`
  - 记录操作结果与摘要
  - 新增链路字段：`trace_id`、`module_code`
- 规范：
  - 所有关键写操作必须记录操作日志
  - 所有关键状态变更必须记录审计日志

### 6. 统一AI调用链路设计
- 链路入口：`X-Trace-Id`（无则服务端生成）
- AI能力配置读取：统一通过 `AiCapabilityRuntimeService`
- AI调用记录：各模块落库时带 `traceId` 关联（通过公共上下文）
- 配置中心日志查询：按能力聚合各模块 AI 记录表

### 7. 文件上传、简历解析、AI筛选联调流程
1. `POST /api/v1/resumes/upload`
2. 触发/执行解析，写 `hr_resume_parse_result`
3. 创建筛选任务 `POST /api/v1/ai/resume-screening/tasks`
4. 异步处理每份简历，写 `ai_resume_screening_result`
5. 查询筛选结果 `GET /api/v1/ai/resume-screening/results/{taskId}`
6. HR打标与推进下一轮

### 8. 端到端业务链路（招聘）
1. 岗位创建与要求维护
2. 人才画像生成/确认
3. 简历上传+解析
4. AI筛选任务执行与结果确认
5. 面试计划、题目生成、面试评估与人工调整
6. 笔试出卷、作答、评分与复核
7. 薪酬带宽分析与人工确认
8. 输出 Offer 建议

### 9. 端到端业务链路（入职后）
1. 入职后建立员工基础档案
2. 排班/打卡/请假/加班录入
3. 规则引擎产出考勤结果与异常
4. AI考勤分析输出管理建议
5. 绩效考核数据汇总（指标/KPI/考勤/主管评价）
6. 规则评分 + AI总结
7. 人工复核并形成最终绩效结论

## 二、风险点
- 配置漂移风险：多环境配置不一致导致结果偏差
- Prompt变量缺失风险：渲染后出现空字段导致AI输出异常
- 模型参数滥配风险：temperature/maxTokens/maxRetries 配置不当
- 异步链路幂等风险：简历筛选重复处理与状态竞争
- 跨模块状态一致性风险：面试/笔试/薪酬阶段推进顺序不一致
- 错误码污染风险：新增模块若绕过统一规范会失去可观测性
- 日志关联困难风险：缺少 traceId 导致排障耗时

## 三、缺失项清单
- 公共链路ID贯穿（请求响应+日志）
- 系统级统一错误码常量（参数校验/系统异常）
- 审计/操作日志缺少模块码和链路字段
- 端到端联调脚本（Postman/Smoke Test）
- 统一状态机编排入口（招聘主链路）
- 统一AI调用告警与失败补偿策略（按能力）
