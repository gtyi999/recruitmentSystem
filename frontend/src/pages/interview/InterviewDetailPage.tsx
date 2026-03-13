import { Button, Card, Form, Input, InputNumber, Modal, Select, Space, Table, Tag, Typography, message } from 'antd';
import TextArea from 'antd/es/input/TextArea';
import { useEffect, useMemo, useState } from 'react';
import { useParams } from 'react-router-dom';
import {
  addInterviewQuestion,
  adjustInterviewEvaluation,
  deleteInterviewQuestion,
  evaluateInterview,
  generateInterviewQuestions,
  getInterviewPlanDetail,
  saveInterviewAnswers,
  updateInterviewPlanStatus,
  updateInterviewQuestion,
  updateInterviewRecord,
} from '../../api/interview';
import {
  InterviewEvaluation,
  InterviewPlanDetail,
  InterviewPlanStatus,
  InterviewQuestion,
  InterviewQuestionCategory,
} from '../../types/interview';

const { Title, Text } = Typography;

const statusLabel: Record<InterviewPlanStatus, string> = {
  PENDING_INTERVIEW: '待面试',
  INTERVIEWING: '面试中',
  COMPLETED: '已完成',
  PENDING_EVALUATION: '待评估',
  EVALUATED: '已评估',
};

const statusColor: Record<InterviewPlanStatus, string> = {
  PENDING_INTERVIEW: 'default',
  INTERVIEWING: 'processing',
  COMPLETED: 'gold',
  PENDING_EVALUATION: 'purple',
  EVALUATED: 'success',
};

interface AnswerDraft {
  candidateAnswer: string;
  interviewerNote?: string;
}

function InterviewDetailPage() {
  const { planId } = useParams();
  const [detail, setDetail] = useState<InterviewPlanDetail>();
  const [evaluation, setEvaluation] = useState<InterviewEvaluation>();
  const [loading, setLoading] = useState(false);
  const [answerDrafts, setAnswerDrafts] = useState<Record<number, AnswerDraft>>({});

  const [recordForm] = Form.useForm<{
    interviewer?: string;
    interviewMode?: string;
    recordSummary?: string;
  }>();

  const numericPlanId = useMemo(() => Number(planId), [planId]);

  const loadDetail = async () => {
    if (!numericPlanId) return;
    setLoading(true);
    try {
      const data = await getInterviewPlanDetail(numericPlanId);
      setDetail(data);
      setEvaluation(data.evaluation);
      recordForm.setFieldsValue({
        interviewer: data.record?.interviewer,
        interviewMode: data.record?.interviewMode,
        recordSummary: data.record?.recordSummary,
      });
      const draft: Record<number, AnswerDraft> = {};
      data.answers.forEach((item) => {
        draft[item.questionId] = {
          candidateAnswer: item.candidateAnswer || '',
          interviewerNote: item.interviewerNote,
        };
      });
      setAnswerDrafts(draft);
    } catch (error) {
      message.error((error as Error).message || '加载详情失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDetail();
  }, [numericPlanId]);

  const refresh = async () => {
    await loadDetail();
  };

  const transitionStatus = async (status: InterviewPlanStatus) => {
    if (!numericPlanId) return;
    try {
      await updateInterviewPlanStatus(numericPlanId, status);
      message.success('状态已更新');
      await refresh();
    } catch (error) {
      message.error((error as Error).message || '状态更新失败');
    }
  };

  const openGenerateQuestionModal = () => {
    let total = 10;
    let customInstruction = '';
    Modal.confirm({
      title: 'AI生成面试题',
      width: 520,
      content: (
        <Space direction="vertical" style={{ width: '100%' }}>
          <InputNumber min={5} max={30} defaultValue={10} addonBefore="总题量" onChange={(v) => { total = Number(v || 10); }} />
          <TextArea rows={4} placeholder="可输入补充要求" onChange={(e) => { customInstruction = e.target.value; }} />
        </Space>
      ),
      onOk: async () => {
        if (!numericPlanId) return;
        await generateInterviewQuestions(numericPlanId, { totalQuestionCount: total, customInstruction });
        message.success('题目生成完成');
        await refresh();
      },
    });
  };

  const openAddQuestionModal = () => {
    let questionCategory: InterviewQuestionCategory = 'BASIC';
    let questionText = '';
    let expectedPointsRaw = '';

    Modal.confirm({
      title: '新增面试题',
      width: 600,
      content: (
        <Space direction="vertical" style={{ width: '100%' }}>
          <Select
            defaultValue={questionCategory}
            options={[
              { label: '基础题', value: 'BASIC' },
              { label: '专业题', value: 'PROFESSIONAL' },
              { label: '项目经验题', value: 'PROJECT_EXPERIENCE' },
              { label: '行为面试题', value: 'BEHAVIORAL' },
              { label: '管理题', value: 'MANAGEMENT' },
            ]}
            onChange={(v) => { questionCategory = v; }}
          />
          <TextArea rows={4} placeholder="题目内容" onChange={(e) => { questionText = e.target.value; }} />
          <TextArea rows={3} placeholder="预期要点（每行一个）" onChange={(e) => { expectedPointsRaw = e.target.value; }} />
        </Space>
      ),
      onOk: async () => {
        if (!numericPlanId) return;
        if (!questionText.trim()) {
          message.warning('题目不能为空');
          return Promise.reject(new Error('题目不能为空'));
        }
        await addInterviewQuestion(numericPlanId, {
          questionCategory,
          questionText,
          expectedPoints: expectedPointsRaw.split('\n').map((i) => i.trim()).filter(Boolean),
        });
        message.success('新增成功');
        await refresh();
      },
    });
  };

  const openEditQuestionModal = (question: InterviewQuestion) => {
    let questionCategory: InterviewQuestionCategory = question.questionCategory;
    let questionText = question.questionText;
    let expectedPointsRaw = (question.expectedPoints || []).join('\n');

    Modal.confirm({
      title: `编辑题目 #${question.questionNo}`,
      width: 600,
      content: (
        <Space direction="vertical" style={{ width: '100%' }}>
          <Select
            defaultValue={questionCategory}
            options={[
              { label: '基础题', value: 'BASIC' },
              { label: '专业题', value: 'PROFESSIONAL' },
              { label: '项目经验题', value: 'PROJECT_EXPERIENCE' },
              { label: '行为面试题', value: 'BEHAVIORAL' },
              { label: '管理题', value: 'MANAGEMENT' },
            ]}
            onChange={(v) => { questionCategory = v; }}
          />
          <TextArea rows={4} defaultValue={questionText} onChange={(e) => { questionText = e.target.value; }} />
          <TextArea rows={3} defaultValue={expectedPointsRaw} onChange={(e) => { expectedPointsRaw = e.target.value; }} />
        </Space>
      ),
      onOk: async () => {
        await updateInterviewQuestion(question.id, {
          questionCategory,
          questionText,
          expectedPoints: expectedPointsRaw.split('\n').map((i) => i.trim()).filter(Boolean),
        });
        message.success('更新成功');
        await refresh();
      },
    });
  };

  const onDeleteQuestion = async (questionId: number) => {
    try {
      await deleteInterviewQuestion(questionId);
      message.success('删除成功');
      await refresh();
    } catch (error) {
      message.error((error as Error).message || '删除失败');
    }
  };

  const onSaveRecord = async () => {
    if (!numericPlanId) return;
    const values = await recordForm.validateFields();
    try {
      await updateInterviewRecord(numericPlanId, values);
      message.success('面试记录已保存');
      await refresh();
    } catch (error) {
      message.error((error as Error).message || '保存失败');
    }
  };

  const onSaveAnswers = async () => {
    if (!numericPlanId || !detail) return;
    const payload = detail.questions
      .map((question) => ({
        questionId: question.id,
        candidateAnswer: answerDrafts[question.id]?.candidateAnswer || '',
        interviewerNote: answerDrafts[question.id]?.interviewerNote,
      }))
      .filter((item) => item.candidateAnswer.trim().length > 0);

    if (payload.length === 0) {
      message.warning('请至少填写一个回答');
      return;
    }

    try {
      await saveInterviewAnswers(numericPlanId, payload);
      message.success('回答记录已保存');
      await refresh();
    } catch (error) {
      message.error((error as Error).message || '保存失败');
    }
  };

  const onEvaluate = async () => {
    if (!numericPlanId) return;
    try {
      await evaluateInterview(numericPlanId, {});
      message.success('AI评估完成');
      await refresh();
    } catch (error) {
      message.error((error as Error).message || '评估失败');
    }
  };

  const openAdjustModal = () => {
    let manualScore: number | undefined = evaluation?.overall?.finalScore;
    let manualComment = evaluation?.overall?.finalComment || '';
    let manualRecommendation = evaluation?.overall?.finalRecommendation || 'HOLD';
    let manualStrengths = (detail?.plan.finalStrengths || []).join('\n');
    let manualRisks = (detail?.plan.finalRiskPoints || []).join('\n');

    Modal.confirm({
      title: '人工调整评估结果',
      width: 680,
      content: (
        <Space direction="vertical" style={{ width: '100%' }}>
          <InputNumber min={0} max={100} defaultValue={manualScore} addonBefore="手动评分" onChange={(v) => { manualScore = v == null ? undefined : Number(v); }} />
          <Select
            defaultValue={manualRecommendation}
            options={[
              { label: '录用', value: 'HIRE' },
              { label: '待定', value: 'HOLD' },
              { label: '淘汰', value: 'REJECT' },
            ]}
            onChange={(v) => { manualRecommendation = v; }}
          />
          <TextArea rows={3} defaultValue={manualComment} placeholder="手动评语" onChange={(e) => { manualComment = e.target.value; }} />
          <TextArea rows={3} defaultValue={manualStrengths} placeholder="优点（每行一个）" onChange={(e) => { manualStrengths = e.target.value; }} />
          <TextArea rows={3} defaultValue={manualRisks} placeholder="风险点（每行一个）" onChange={(e) => { manualRisks = e.target.value; }} />
        </Space>
      ),
      onOk: async () => {
        if (!numericPlanId) return;
        await adjustInterviewEvaluation(numericPlanId, {
          manualScore,
          manualComment,
          manualRecommendation,
          manualStrengths: manualStrengths.split('\n').map((item) => item.trim()).filter(Boolean),
          manualRiskPoints: manualRisks.split('\n').map((item) => item.trim()).filter(Boolean),
        });
        message.success('人工调整已保存');
        await refresh();
      },
    });
  };

  const statusActions = () => {
    if (!detail) return null;
    const status = detail.plan.planStatus;
    if (status === 'PENDING_INTERVIEW') {
      return <Button onClick={() => transitionStatus('INTERVIEWING')}>开始面试</Button>;
    }
    if (status === 'INTERVIEWING') {
      return <Button onClick={() => transitionStatus('COMPLETED')}>结束面试</Button>;
    }
    if (status === 'COMPLETED') {
      return <Button onClick={() => transitionStatus('PENDING_EVALUATION')}>提交待评估</Button>;
    }
    if (status === 'PENDING_EVALUATION') {
      return <Button type="primary" onClick={onEvaluate}>执行AI评估</Button>;
    }
    return <Button onClick={onEvaluate}>重新AI评估</Button>;
  };

  return (
    <Space direction="vertical" style={{ width: '100%' }} size={16}>
      <Card loading={loading} title={`AI智能面试 - 计划 #${planId}`} extra={<Space>{statusActions()}<Button onClick={refresh}>刷新</Button></Space>}>
        <Space direction="vertical" style={{ width: '100%' }}>
          <Text strong>{detail?.plan.planName || '-'}</Text>
          <Space>
            <Tag color={detail ? statusColor[detail.plan.planStatus] : 'default'}>{detail ? statusLabel[detail.plan.planStatus] : '-'}</Tag>
            <span>候选人：{detail?.plan.candidateName || '-'}</span>
            <span>最终评分：{detail?.plan.finalScore ?? '-'}</span>
            <span>录用建议：{detail?.plan.finalRecommendation || '-'}</span>
          </Space>
        </Space>
      </Card>

      <Card title="面试记录" extra={<Button onClick={onSaveRecord}>保存记录</Button>}>
        <Form form={recordForm} layout="vertical">
          <Space align="start" size={16} wrap>
            <Form.Item label="面试官" name="interviewer" style={{ minWidth: 220 }}>
              <Input />
            </Form.Item>
            <Form.Item label="面试方式" name="interviewMode" style={{ minWidth: 220 }}>
              <Select allowClear options={[
                { label: '现场', value: 'ONSITE' },
                { label: '线上', value: 'ONLINE' },
                { label: '电话', value: 'PHONE' },
              ]} />
            </Form.Item>
          </Space>
          <Form.Item label="面试纪要" name="recordSummary">
            <TextArea rows={4} placeholder="记录现场表现、追问情况和总结" />
          </Form.Item>
        </Form>
      </Card>

      <Card title="面试题" extra={<Space><Button onClick={openGenerateQuestionModal}>AI生成题目</Button><Button type="primary" onClick={openAddQuestionModal}>新增题目</Button></Space>}>
        <Table
          rowKey="id"
          pagination={false}
          dataSource={detail?.questions || []}
          columns={[
            { title: '#', dataIndex: 'questionNo', width: 60 },
            { title: '分类', dataIndex: 'questionCategory', width: 180 },
            { title: '题目', dataIndex: 'questionText' },
            { title: '要点', render: (_, row) => row.expectedPoints?.join(' / ') || '-', width: 240 },
            { title: '来源', dataIndex: 'sourceType', width: 100 },
            {
              title: '操作',
              width: 160,
              render: (_, row) => (
                <Space>
                  <Button type="link" onClick={() => openEditQuestionModal(row)}>编辑</Button>
                  <Button type="link" danger onClick={() => onDeleteQuestion(row.id)}>删除</Button>
                </Space>
              ),
            },
          ]}
        />
      </Card>

      <Card title="回答记录" extra={<Button type="primary" onClick={onSaveAnswers}>保存回答</Button>}>
        <Table
          rowKey="id"
          pagination={false}
          dataSource={detail?.questions || []}
          columns={[
            { title: '#', dataIndex: 'questionNo', width: 60 },
            { title: '分类', dataIndex: 'questionCategory', width: 160 },
            { title: '题目', dataIndex: 'questionText', width: 400 },
            {
              title: '候选人回答',
              render: (_, row) => (
                <TextArea
                  rows={3}
                  value={answerDrafts[row.id]?.candidateAnswer || ''}
                  onChange={(e) => {
                    setAnswerDrafts((prev) => ({
                      ...prev,
                      [row.id]: {
                        ...(prev[row.id] || { candidateAnswer: '' }),
                        candidateAnswer: e.target.value,
                      },
                    }));
                  }}
                />
              ),
            },
            {
              title: '面试官备注',
              width: 320,
              render: (_, row) => (
                <TextArea
                  rows={3}
                  value={answerDrafts[row.id]?.interviewerNote || ''}
                  onChange={(e) => {
                    setAnswerDrafts((prev) => ({
                      ...prev,
                      [row.id]: {
                        ...(prev[row.id] || { candidateAnswer: '' }),
                        interviewerNote: e.target.value,
                      },
                    }));
                  }}
                />
              ),
            },
          ]}
        />
      </Card>

      <Card title="AI评估结果" extra={<Space><Button onClick={onEvaluate}>AI评估</Button><Button type="primary" onClick={openAdjustModal}>人工调整</Button></Space>}>
        <Space direction="vertical" style={{ width: '100%' }}>
          <Title level={5} style={{ margin: 0 }}>总体评估</Title>
          <Text>AI分数：{evaluation?.overall?.aiScore ?? '-'}</Text>
          <Text>最终分数：{evaluation?.overall?.finalScore ?? '-'}</Text>
          <Text>AI建议：{evaluation?.overall?.aiRecommendation || '-'}</Text>
          <Text>最终建议：{evaluation?.overall?.finalRecommendation || '-'}</Text>
          <Text>评语：{evaluation?.overall?.finalComment || '-'}</Text>
          <Text>优点：{evaluation?.overall?.strengths?.join('；') || '-'}</Text>
          <Text>风险点：{evaluation?.overall?.riskPoints?.join('；') || '-'}</Text>
        </Space>

        <Table
          style={{ marginTop: 16 }}
          rowKey="evaluationId"
          pagination={false}
          dataSource={evaluation?.questionEvaluations || []}
          columns={[
            { title: 'questionId', dataIndex: 'questionId', width: 100 },
            { title: 'AI分数', dataIndex: 'aiScore', width: 100 },
            { title: '最终分数', dataIndex: 'finalScore', width: 100 },
            { title: '评语', dataIndex: 'finalComment' },
            { title: '优点', render: (_, row) => row.strengths?.join('；') || '-', width: 260 },
            { title: '风险点', render: (_, row) => row.riskPoints?.join('；') || '-', width: 260 },
          ]}
        />
      </Card>
    </Space>
  );
}

export default InterviewDetailPage;
