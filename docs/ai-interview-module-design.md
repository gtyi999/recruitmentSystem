# AI智能面试模块设计

## 1. 模块设计

### 1.1 模块定位
AI智能面试模块用于在一面阶段，围绕岗位画像与候选人简历完成题目生成、面试记录、回答评估和结论输出。

### 1.2 核心边界
- AI能力A：出题能力（Question Generation）
- AI能力B：评估能力（Answer Evaluation）
- 出题后可人工增删改题目
- AI评估后可人工调整最终结论
- 面试计划状态流转：`PENDING_INTERVIEW -> INTERVIEWING -> COMPLETED -> PENDING_EVALUATION -> EVALUATED`

### 1.3 分层架构
- `controller`：面向前端的REST API
- `service`：业务编排、状态机、提示词拼装
- `adapter`：AI网关调用与降级策略
- `repository`：JPA数据访问
- `entity/dto/vo/enums`：领域模型与接口模型

### 1.4 关键业务对象
- 面试计划（Interview Plan）
- 面试题（Interview Question）
- 面试记录（Interview Record）
- 回答记录（Interview Answer）
- AI评估结果（Interview Evaluation）

## 2. 业务流程

### 2.1 创建面试计划
1. 选择岗位、候选人、人才画像版本（可空，空则自动取该岗位已确认版本）
2. 创建计划，状态初始化为 `PENDING_INTERVIEW`
3. 生成默认面试记录草稿

### 2.2 AI出题
1. 聚合岗位信息、岗位要求、人才画像、候选人简历解析结果
2. 调用出题能力生成分类题目（基础/专业/项目经验/行为/管理）
3. 落库为 `AI` 来源题目
4. 面试官可手动新增、编辑、删除题目（`MANUAL` 来源）

### 2.3 面试记录
1. 状态从 `PENDING_INTERVIEW` 切换到 `INTERVIEWING`
2. 录入回答记录（按题逐条录入）
3. 面试结束，状态切换 `COMPLETED`
4. 提交待评估，状态切换 `PENDING_EVALUATION`

### 2.4 AI评估与人工调整
1. 调用评估能力，对回答进行逐题评分并生成总体结论
2. 写入逐题评估 + 总体评估结果
3. 状态切换为 `EVALUATED`
4. 面试官可人工调整分数、评语、录用建议（保留AI原始结果）

## 3. 表设计

### 3.1 `ai_interview_plan`（面试计划）
- 主键：`id`
- 业务字段：`plan_name` `job_id` `candidate_id` `talent_profile_version_id` `resume_parse_result_id`
- 流程字段：`plan_status` `scheduled_start_at` `scheduled_end_at` `started_at` `ended_at`
- 结论字段：`final_score` `final_comment` `final_strengths` `final_risk_points` `final_recommendation` `manual_adjusted` `adjusted_by` `adjusted_at`
- 备注：`remark`

### 3.2 `ai_interview_question`（面试题）
- 主键：`id`
- 关联：`plan_id`
- 字段：`question_no` `question_category` `question_text` `expected_points` `source_type(AI/MANUAL)` `active`

### 3.3 `ai_interview_record`（面试记录）
- 主键：`id`
- 关联：`plan_id`
- 字段：`record_status` `interviewer` `interview_mode` `record_summary` `started_at` `ended_at`

### 3.4 `ai_interview_answer`（回答记录）
- 主键：`id`
- 关联：`plan_id` `question_id`
- 字段：`question_text_snapshot` `candidate_answer` `interviewer_note` `answered_at`

### 3.5 `ai_interview_evaluation`（AI评估结果）
- 主键：`id`
- 关联：`plan_id` `answer_id(逐题可选)`
- 字段：`evaluation_scope(QUESTION/OVERALL)` `ai_score` `ai_comment` `strengths` `risk_points` `recommendation`
- AI审计：`model` `temperature` `max_tokens` `prompt_template_key` `prompt_template_version` `request_payload` `response_payload` `evaluated_at`
- 人工调整：`manual_score` `manual_comment` `manual_recommendation` `final_score` `final_comment` `final_recommendation` `adjusted_by` `adjusted_at`

## 4. AI出题提示词模板

### 4.1 System Prompt
你是资深技术面试官。请基于岗位画像和候选人简历，输出一轮技术面试题。
要求：
1. 仅输出JSON，不输出解释性文字。
2. 题目分类必须包含：BASIC、PROFESSIONAL、PROJECT_EXPERIENCE、BEHAVIORAL、MANAGEMENT。
3. 每类至少1题，总题量由输入指定。
4. 题目要可追问、可评估，不得过于空泛。
5. 输出格式：
{
  "questions": [
    {
      "questionCategory": "BASIC|PROFESSIONAL|PROJECT_EXPERIENCE|BEHAVIORAL|MANAGEMENT",
      "questionText": "string",
      "expectedPoints": ["string", "string"]
    }
  ]
}

### 4.2 User Prompt Variables
- `${jobJson}`：岗位基础信息 + 岗位要求
- `${talentProfileJson}`：已确认人才画像
- `${candidateJson}`：候选人基础信息
- `${resumeJson}`：简历解析结构化信息 + 原文摘要
- `${questionConfigJson}`：每类题量配置、总题量
- `${customInstruction}`：面试官补充要求

## 5. AI评估提示词模板

### 5.1 System Prompt
你是招聘评估官。请根据面试题和候选人回答进行逐题评估，并输出总评。
要求：
1. 仅输出JSON，不输出解释性文字。
2. 每题给出0-100分、评语、优点、风险点。
3. 总评给出综合分、综合评语、优点、风险点、录用建议（HIRE/HOLD/REJECT）。
4. 输出格式：
{
  "questionEvaluations": [
    {
      "questionId": 1,
      "score": 78,
      "comment": "string",
      "strengths": ["string"],
      "riskPoints": ["string"]
    }
  ],
  "overall": {
    "score": 80,
    "comment": "string",
    "strengths": ["string"],
    "riskPoints": ["string"],
    "recommendation": "HIRE|HOLD|REJECT"
  }
}

### 5.2 User Prompt Variables
- `${jobJson}`：岗位信息
- `${talentProfileJson}`：岗位画像
- `${candidateJson}`：候选人信息
- `${qaJson}`：题目+回答记录
- `${customInstruction}`：额外评估维度

## 6. 接口设计

### 6.1 面试计划
- `POST /api/v1/ai/interviews/plans` 创建计划
- `GET /api/v1/ai/interviews/plans` 计划列表
- `GET /api/v1/ai/interviews/plans/{planId}` 计划详情
- `PUT /api/v1/ai/interviews/plans/{planId}/status` 更新状态

### 6.2 面试题
- `POST /api/v1/ai/interviews/plans/{planId}/questions/generate` AI出题
- `GET /api/v1/ai/interviews/plans/{planId}/questions` 题目列表
- `POST /api/v1/ai/interviews/plans/{planId}/questions` 手工新增
- `PUT /api/v1/ai/interviews/questions/{questionId}` 编辑题目
- `DELETE /api/v1/ai/interviews/questions/{questionId}` 删除题目（软删）

### 6.3 面试记录与回答
- `PUT /api/v1/ai/interviews/plans/{planId}/record` 更新面试记录
- `POST /api/v1/ai/interviews/plans/{planId}/answers` 批量保存回答
- `GET /api/v1/ai/interviews/plans/{planId}/answers` 回答列表

### 6.4 AI评估与调整
- `POST /api/v1/ai/interviews/plans/{planId}/evaluate` 触发AI评估
- `GET /api/v1/ai/interviews/plans/{planId}/evaluation` 获取评估结果
- `PUT /api/v1/ai/interviews/plans/{planId}/evaluation/adjust` 人工调整结论

## 7. 单元测试策略
- Controller校验测试：请求参数缺失/非法
- Service流程测试：
  - 创建计划默认状态
  - 状态流转合法/非法
  - AI出题写入题目
  - AI评估写入逐题与总评
  - 人工调整覆盖最终结论
- Adapter测试：无外部AI地址时走本地启发式降级

## 8. 前端页面规划
- `InterviewPlanPage`：计划创建 + 列表
- `InterviewDetailPage`：题目管理、回答录入、状态流转、AI评估与人工调整
- 菜单入口：`AI智能面试`

## 9. 扩展点
- 增加音频转写接入，自动生成回答记录
- 增加多轮面试与面试官维度评分权重
- 增加评估版本对比与审批流
