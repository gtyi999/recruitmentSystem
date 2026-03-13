# AI智能笔试模块设计

## 1. 模块设计

### 1.1 模块定位
AI智能笔试模块面向候选人初筛后的能力验证阶段，基于岗位画像自动生成试卷，并支持作答、判卷、主观题AI评估、人工复核和结果输出。

### 1.2 设计原则
- 客观题与主观题分开评分，分别统计。
- 试卷、试题、答卷、评分结果分别建模。
- 试卷支持人工编辑。
- 评分结果支持人工复核与最终结论覆盖。

### 1.3 领域对象
- 试卷（ExamPaper）
- 试题（ExamQuestion）
- 答卷（ExamAnswerSheet + ExamAnswerItem）
- 评分结果（ExamScoreResult）

### 1.4 核心流程
1. 选择岗位，获取已确认岗位画像。
2. AI生成试卷与试题（支持五种题型）。
3. HR可人工编辑试卷试题。
4. 候选人开始答题并提交答卷。
5. 自动判卷：
   - 客观题（单选/多选/判断）规则判分
   - 主观题（简答/场景分析）AI评分与评语
6. 汇总总分、题目得分、薄弱知识点与通过建议。
7. HR人工复核后输出最终结果。

## 2. 表设计

### 2.1 ai_exam_paper（试卷）
- `id`
- `tenant_id`
- `paper_name`
- `job_id`
- `talent_profile_version_id`
- `paper_status`（DRAFT/PUBLISHED）
- `question_count`
- `objective_total_score`
- `subjective_total_score`
- `total_score`
- `pass_score`
- `remark`
- 审计字段：`created_by/created_at/updated_by/updated_at/deleted`

### 2.2 ai_exam_question（试题）
- `id`
- `tenant_id`
- `paper_id`
- `question_no`
- `question_type`（SINGLE_CHOICE/MULTIPLE_CHOICE/TRUE_FALSE/SHORT_ANSWER/SCENARIO_ANALYSIS）
- `question_stem`
- `option_json`（客观题选项）
- `correct_answer`（客观题标准答案）
- `reference_answer`（主观题参考答案）
- `knowledge_points`（JSON数组）
- `question_score`
- `source_type`（AI/MANUAL）
- `active`
- 审计字段

### 2.3 ai_exam_answer_sheet（答卷）
- `id`
- `tenant_id`
- `paper_id`
- `candidate_id`
- `sheet_status`（IN_PROGRESS/SUBMITTED/GRADED/REVIEWED）
- `started_at/submitted_at/graded_at`
- 审计字段

### 2.4 ai_exam_answer_item（答题项）
- `id`
- `tenant_id`
- `answer_sheet_id`
- `question_id`
- `question_type`
- `question_stem_snapshot`
- `answer_content`
- `is_correct`（客观题）
- `objective_score`
- `subjective_ai_score`
- `subjective_ai_comment`
- `final_score`
- `manual_score`
- `manual_comment`
- `reviewed`
- 审计字段

### 2.5 ai_exam_score_result（评分结果）
- `id`
- `tenant_id`
- `answer_sheet_id`
- `objective_total_score`
- `subjective_ai_total_score`
- `final_total_score`
- `pass_suggestion`（是否建议通过）
- `weak_knowledge_points`（JSON数组）
- `ai_comment`
- `ai_recommendation`
- `review_comment`
- `reviewed_by/reviewed_at`
- `ai_request_payload/ai_response_payload`
- `evaluated_at`
- 审计字段

## 3. 试卷生成提示词模板

### 3.1 System Prompt
你是资深技术笔试命题官，请根据岗位画像生成笔试题。
要求：
1. 仅输出JSON，不输出解释文字。
2. 题型必须覆盖：单选、多选、判断、简答、场景分析。
3. 输出字段：
{
  "questions": [
    {
      "questionType": "SINGLE_CHOICE|MULTIPLE_CHOICE|TRUE_FALSE|SHORT_ANSWER|SCENARIO_ANALYSIS",
      "questionStem": "string",
      "options": ["A.xxx", "B.xxx"],
      "correctAnswer": ["A"],
      "referenceAnswer": "string",
      "knowledgePoints": ["string"]
    }
  ]
}
4. 客观题必须给标准答案，主观题必须给参考答案。

### 3.2 User Prompt 变量
- `${jobJson}` 岗位信息
- `${talentProfileJson}` 岗位画像
- `${paperConfigJson}` 出题配置（题量、分值）
- `${customInstruction}` 补充要求

## 4. 主观题评估提示词模板

### 4.1 System Prompt
你是笔试阅卷官，请对主观题回答进行评分。
要求：
1. 仅输出JSON。
2. 每题给0-100分、评语、薄弱知识点。
3. 输出总评与通过建议。
4. 输出字段：
{
  "subjectiveEvaluations": [
    {
      "questionId": 1,
      "score": 78,
      "comment": "string",
      "weakPoints": ["string"]
    }
  ],
  "overall": {
    "comment": "string",
    "recommendation": "PASS|FAIL"
  }
}

### 4.2 User Prompt 变量
- `${jobJson}` 岗位信息
- `${talentProfileJson}` 岗位画像
- `${qaJson}` 主观题题干、参考答案、候选人作答
- `${customInstruction}` 评估补充规则

## 5. 接口设计

### 5.1 试卷与试题
- `POST /api/v1/ai/exams/papers/generate` 生成试卷
- `GET /api/v1/ai/exams/papers` 试卷列表
- `GET /api/v1/ai/exams/papers/{paperId}` 试卷详情
- `POST /api/v1/ai/exams/papers/{paperId}/questions` 手工新增试题
- `PUT /api/v1/ai/exams/questions/{questionId}` 编辑试题
- `DELETE /api/v1/ai/exams/questions/{questionId}` 删除试题

### 5.2 答卷与作答
- `POST /api/v1/ai/exams/papers/{paperId}/answer-sheets` 创建答卷
- `GET /api/v1/ai/exams/answer-sheets/{sheetId}` 答卷详情
- `POST /api/v1/ai/exams/answer-sheets/{sheetId}/answers` 保存答题
- `POST /api/v1/ai/exams/answer-sheets/{sheetId}/submit` 提交并判卷

### 5.3 评分与复核
- `GET /api/v1/ai/exams/answer-sheets/{sheetId}/score` 获取评分结果
- `PUT /api/v1/ai/exams/answer-sheets/{sheetId}/score/review` 人工复核

## 6. 评分规则

### 6.1 客观题
- 单选：答案完全一致得分
- 多选：选项集合完全一致得分
- 判断：True/False一致得分

### 6.2 主观题
- AI按题评分（映射到题目满分）
- 输出题目评语
- 提取薄弱知识点

### 6.3 总分
- `总分 = 客观题得分 + 主观题得分`
- `通过建议 = 总分 >= 及格分`
- 可人工复核覆盖最终分与建议

## 7. 前端页面规划
- `ExamPaperPage`：生成试卷 + 试卷列表
- `ExamPaperDetailPage`：试题编辑、创建答卷、答题、判卷、复核结果

## 8. 单元测试策略
- Controller参数校验
- Service试卷生成流程
- Service客观题判分逻辑
- Service人工复核覆盖最终结果
- AI适配器降级兜底逻辑
