# AI配置中心模块设计

## 1. 模块设计

### 1.1 模块目标
建设统一的 AI 配置中心，对 HR 招聘系统全部 AI 能力进行可配置化管理，覆盖模型、Prompt、参数、开关、版本、输出 Schema 与重试策略，并提供 AI 调用日志查询能力。

### 1.2 设计原则
- 单一配置源：AI 业务模块只从配置中心读取 Prompt 与默认参数。
- 版本可追溯：每次配置变更都产生历史版本快照。
- 运行时生效：能力开关、模型参数、重试策略由配置中心实时控制。
- 可审计：记录 AI 调用日志并支持统一查询。

### 1.3 能力范围
- TALENT_PROFILE（AI人才画像）
- RESUME_SCREENING（AI筛选简历）
- SALARY_BAND（AI薪酬带宽）
- INTERVIEW_QUESTION（AI面试题生成）
- INTERVIEW_EVALUATION（AI面试评估）
- EXAM_PAPER（AI笔试出卷）
- EXAM_SUBJECTIVE_EVALUATION（AI笔试主观题评估）
- ATTENDANCE_ANALYSIS（AI考勤分析）
- PERFORMANCE_ANALYSIS（AI考核分析）

### 1.4 关键能力
1. 模型配置管理
2. Prompt 模板管理
3. AI 能力开关管理
4. 参数配置管理（temperature/maxTokens/maxRetries）
5. Prompt 版本管理
6. AI 调用日志查询
7. AI 调用失败重试配置
8. AI 输出结构 Schema 配置

## 2. 表设计

### 2.1 ai_capability_config（能力当前配置）
- `id`, `tenant_id`
- `capability_code`, `capability_name`
- `model_name`, `temperature`, `max_tokens`
- `max_retries`
- `system_prompt`, `user_prompt_template`
- `output_schema`
- `enabled`
- `version_no`
- `remark`
- 审计字段

唯一约束：`tenant_id + capability_code + deleted`

### 2.2 ai_capability_config_version（能力历史版本）
- `id`, `tenant_id`
- `capability_config_id`
- `capability_code`, `capability_name`
- `model_name`, `temperature`, `max_tokens`
- `max_retries`
- `system_prompt`, `user_prompt_template`
- `output_schema`
- `enabled`
- `version_no`
- `change_type`（CREATE/UPDATE/ROLLBACK）
- `remark`
- 审计字段

### 2.3 AI调用日志查询来源
不重复建日志主表，统一聚合现有 AI 业务落库记录表（如人才画像生成记录、简历筛选结果、薪酬AI记录、面试评估、笔试评分、考勤分析、考核AI记录）。

## 3. 接口设计

### 3.1 能力配置
- `POST /api/v1/ai/config-center/capabilities` 创建配置
- `PUT /api/v1/ai/config-center/capabilities/{id}` 更新配置（自动生成新版本）
- `GET /api/v1/ai/config-center/capabilities` 配置列表
- `GET /api/v1/ai/config-center/capabilities/{id}` 配置详情

### 3.2 版本管理
- `GET /api/v1/ai/config-center/capabilities/{id}/versions` 版本列表
- `POST /api/v1/ai/config-center/capabilities/{id}/rollback?versionNo=xx` 回滚到指定版本（生成新版本）

### 3.3 AI调用日志
- `GET /api/v1/ai/config-center/logs?capabilityCode=&status=&dateFrom=&dateTo=&limit=`

## 4. 运行时接入方案

### 4.1 统一运行时读取服务
新增 `AiCapabilityRuntimeService`：
- 按 `capabilityCode` 读取当前启用配置
- 提供模板渲染（变量替换）
- 提供默认模型参数（model/temperature/maxTokens/maxRetries）
- 校验能力开关（禁用即拒绝调用）

### 4.2 业务模块改造规则
- 业务 Service 不得硬编码 Prompt。
- PromptService 改为从 `AiCapabilityRuntimeService` 读取。
- 各 AI 业务默认参数从配置中心读取。
- 各 AI Adapter 重试次数从配置中心读取。

## 5. 前端页面规划

页面：`AiConfigCenterPage`
- 左侧：能力配置列表（编码、名称、模型、版本、启用状态）
- 中部：配置编辑表单（Prompt、参数、Schema、备注）
- 右侧：版本历史与回滚
- 底部：AI调用日志查询（能力/状态/时间）

## 6. 单元测试策略

- `AiConfigCenterServiceImplTest`
  - 创建配置后生成版本快照
  - 更新配置版本号递增
  - 回滚成功并产出新版本

- `AiConfigCenterControllerTest`
  - 参数校验

- `AiCapabilityRuntimeServiceTest`
  - 开关禁用校验
  - 模板渲染正确性
  - 默认参数读取

