import { Button, Card, Form, Input, InputNumber, Modal, Select, Space, Table, Tag, Typography, message } from 'antd';
import { useEffect, useMemo, useState } from 'react';
import { useParams } from 'react-router-dom';
import {
  addExamQuestion,
  createExamAnswerSheet,
  deleteExamQuestion,
  getExamAnswerSheetDetail,
  getExamPaperDetail,
  reviewExamScore,
  saveExamAnswers,
  submitExam,
  updateExamQuestion,
} from '../../api/exam';
import { queryResumeList } from '../../api/resumeScreening';
import { ExamAnswerSheetDetail, ExamPaperDetail, ExamQuestion, ExamQuestionType } from '../../types/exam';

const { Title, Text } = Typography;

function ExamPaperDetailPage() {
  const { paperId } = useParams();
  const numericPaperId = useMemo(() => Number(paperId), [paperId]);

  const [paperDetail, setPaperDetail] = useState<ExamPaperDetail>();
  const [sheetDetail, setSheetDetail] = useState<ExamAnswerSheetDetail>();
  const [selectedSheetId, setSelectedSheetId] = useState<number>();
  const [candidateOptions, setCandidateOptions] = useState<Array<{ label: string; value: number }>>([]);
  const [answerDrafts, setAnswerDrafts] = useState<Record<number, string>>({});
  const [loading, setLoading] = useState(false);

  const loadPaper = async () => {
    if (!numericPaperId) return;
    setLoading(true);
    try {
      const [paper, resumes] = await Promise.all([
        getExamPaperDetail(numericPaperId),
        queryResumeList({ pageNo: 1, pageSize: 500, parseStatus: 'SUCCESS' }),
      ]);
      setPaperDetail(paper);
      const map = new Map<number, string>();
      resumes.records.forEach((item) => {
        if (!map.has(item.candidateId)) {
          map.set(item.candidateId, `${item.candidateName} (#${item.candidateId})`);
        }
      });
      setCandidateOptions(Array.from(map.entries()).map(([value, label]) => ({ value, label })));

      if (paper.answerSheets.length > 0) {
        const firstId = selectedSheetId ?? paper.answerSheets[0].id;
        setSelectedSheetId(firstId);
        await loadSheet(firstId);
      } else {
        setSheetDetail(undefined);
      }
    } catch (error) {
      message.error((error as Error).message || '加载失败');
    } finally {
      setLoading(false);
    }
  };

  const loadSheet = async (sheetId: number) => {
    const detail = await getExamAnswerSheetDetail(sheetId);
    setSheetDetail(detail);
    const draft: Record<number, string> = {};
    detail.answers.forEach((item) => {
      draft[item.questionId] = item.answerContent || '';
    });
    setAnswerDrafts(draft);
  };

  useEffect(() => {
    loadPaper();
  }, [numericPaperId]);

  const refresh = async () => {
    await loadPaper();
  };

  const openAddQuestion = () => {
    let questionType: ExamQuestionType = 'SINGLE_CHOICE';
    let questionStem = '';
    let optionsRaw = '';
    let correctRaw = '';
    let referenceAnswer = '';
    let knowledgeRaw = '';
    let questionScore = 5;

    Modal.confirm({
      title: '新增试题',
      width: 700,
      content: (
        <Space direction="vertical" style={{ width: '100%' }}>
          <Select
            defaultValue={questionType}
            options={[
              { label: '单选题', value: 'SINGLE_CHOICE' },
              { label: '多选题', value: 'MULTIPLE_CHOICE' },
              { label: '判断题', value: 'TRUE_FALSE' },
              { label: '简答题', value: 'SHORT_ANSWER' },
              { label: '场景分析题', value: 'SCENARIO_ANALYSIS' },
            ]}
            onChange={(v) => { questionType = v; }}
          />
          <Input.TextArea rows={3} placeholder="题干" onChange={(e) => { questionStem = e.target.value; }} />
          <Input.TextArea rows={2} placeholder="选项（每行一个，主观题可不填）" onChange={(e) => { optionsRaw = e.target.value; }} />
          <Input placeholder="标准答案（用逗号分隔，如 A 或 A,C）" onChange={(e) => { correctRaw = e.target.value; }} />
          <Input.TextArea rows={2} placeholder="参考答案（主观题建议填写）" onChange={(e) => { referenceAnswer = e.target.value; }} />
          <Input placeholder="知识点（逗号分隔）" onChange={(e) => { knowledgeRaw = e.target.value; }} />
          <InputNumber min={0} max={100} defaultValue={5} addonBefore="分值" onChange={(v) => { questionScore = Number(v || 0); }} />
        </Space>
      ),
      onOk: async () => {
        if (!numericPaperId) return;
        await addExamQuestion(numericPaperId, {
          questionType,
          questionStem,
          options: optionsRaw.split('\n').map((item) => item.trim()).filter(Boolean),
          correctAnswer: correctRaw.split(',').map((item) => item.trim()).filter(Boolean),
          referenceAnswer,
          knowledgePoints: knowledgeRaw.split(',').map((item) => item.trim()).filter(Boolean),
          questionScore,
        });
        message.success('新增成功');
        await refresh();
      },
    });
  };

  const openEditQuestion = (question: ExamQuestion) => {
    let questionType: ExamQuestionType = question.questionType;
    let questionStem = question.questionStem;
    let optionsRaw = (question.options || []).join('\n');
    let correctRaw = (question.correctAnswer || []).join(',');
    let referenceAnswer = question.referenceAnswer || '';
    let knowledgeRaw = (question.knowledgePoints || []).join(',');
    let questionScore = question.questionScore;

    Modal.confirm({
      title: `编辑试题 #${question.questionNo}`,
      width: 700,
      content: (
        <Space direction="vertical" style={{ width: '100%' }}>
          <Select
            defaultValue={questionType}
            options={[
              { label: '单选题', value: 'SINGLE_CHOICE' },
              { label: '多选题', value: 'MULTIPLE_CHOICE' },
              { label: '判断题', value: 'TRUE_FALSE' },
              { label: '简答题', value: 'SHORT_ANSWER' },
              { label: '场景分析题', value: 'SCENARIO_ANALYSIS' },
            ]}
            onChange={(v) => { questionType = v; }}
          />
          <Input.TextArea rows={3} defaultValue={questionStem} onChange={(e) => { questionStem = e.target.value; }} />
          <Input.TextArea rows={2} defaultValue={optionsRaw} onChange={(e) => { optionsRaw = e.target.value; }} />
          <Input defaultValue={correctRaw} onChange={(e) => { correctRaw = e.target.value; }} />
          <Input.TextArea rows={2} defaultValue={referenceAnswer} onChange={(e) => { referenceAnswer = e.target.value; }} />
          <Input defaultValue={knowledgeRaw} onChange={(e) => { knowledgeRaw = e.target.value; }} />
          <InputNumber min={0} max={100} defaultValue={questionScore} addonBefore="分值" onChange={(v) => { questionScore = Number(v || 0); }} />
        </Space>
      ),
      onOk: async () => {
        await updateExamQuestion(question.id, {
          questionType,
          questionStem,
          options: optionsRaw.split('\n').map((item) => item.trim()).filter(Boolean),
          correctAnswer: correctRaw.split(',').map((item) => item.trim()).filter(Boolean),
          referenceAnswer,
          knowledgePoints: knowledgeRaw.split(',').map((item) => item.trim()).filter(Boolean),
          questionScore,
        });
        message.success('更新成功');
        await refresh();
      },
    });
  };

  const onDeleteQuestion = async (questionId: number) => {
    try {
      await deleteExamQuestion(questionId);
      message.success('删除成功');
      await refresh();
    } catch (error) {
      message.error((error as Error).message || '删除失败');
    }
  };

  const onCreateSheet = () => {
    let candidateId: number | undefined;
    Modal.confirm({
      title: '创建答卷',
      content: (
        <Select
          style={{ width: '100%' }}
          showSearch
          options={candidateOptions}
          optionFilterProp="label"
          onChange={(v) => { candidateId = Number(v); }}
        />
      ),
      onOk: async () => {
        if (!numericPaperId || !candidateId) {
          message.warning('请选择候选人');
          return Promise.reject(new Error('请选择候选人'));
        }
        const sheet = await createExamAnswerSheet(numericPaperId, candidateId);
        message.success('答卷已创建');
        await refresh();
        setSelectedSheetId(sheet.id);
        await loadSheet(sheet.id);
      },
    });
  };

  const onSheetChange = async (value: number) => {
    setSelectedSheetId(value);
    await loadSheet(value);
  };

  const onSaveAnswers = async () => {
    if (!selectedSheetId || !sheetDetail) return;

    const payload = sheetDetail.questions.map((q) => ({
      questionId: q.id,
      answerContent: answerDrafts[q.id] || '',
    })).filter((item) => item.answerContent.trim().length > 0);

    if (payload.length === 0) {
      message.warning('请至少填写一个答案');
      return;
    }

    try {
      await saveExamAnswers(selectedSheetId, payload);
      message.success('答题已保存');
      await loadSheet(selectedSheetId);
      await refresh();
    } catch (error) {
      message.error((error as Error).message || '保存失败');
    }
  };

  const onSubmitAndGrade = async () => {
    if (!selectedSheetId) return;
    try {
      await submitExam(selectedSheetId, {});
      message.success('判卷完成');
      await loadSheet(selectedSheetId);
      await refresh();
    } catch (error) {
      message.error((error as Error).message || '判卷失败');
    }
  };

  const onManualReview = () => {
    if (!selectedSheetId || !sheetDetail?.scoreResult) return;

    let reviewComment = sheetDetail.scoreResult.reviewComment || '';
    let forcePassSuggestion: boolean | undefined;

    Modal.confirm({
      title: '人工复核评分结果',
      width: 600,
      content: (
        <Space direction="vertical" style={{ width: '100%' }}>
          <Select
            placeholder="是否强制通过建议（可选）"
            allowClear
            options={[
              { label: '强制通过', value: 'PASS' },
              { label: '强制不通过', value: 'FAIL' },
            ]}
            onChange={(v) => {
              if (v === 'PASS') forcePassSuggestion = true;
              if (v === 'FAIL') forcePassSuggestion = false;
            }}
          />
          <Input.TextArea rows={4} defaultValue={reviewComment} placeholder="复核说明" onChange={(e) => { reviewComment = e.target.value; }} />
        </Space>
      ),
      onOk: async () => {
        await reviewExamScore(selectedSheetId, { reviewComment, forcePassSuggestion });
        message.success('复核完成');
        await loadSheet(selectedSheetId);
        await refresh();
      },
    });
  };

  return (
    <Space direction="vertical" style={{ width: '100%' }} size={16}>
      <Card title={`AI智能笔试 - 试卷 #${paperId}`} loading={loading} extra={<Space><Button onClick={refresh}>刷新</Button><Button type="primary" onClick={openAddQuestion}>新增试题</Button></Space>}>
        <Space>
          <Text strong>{paperDetail?.paper.paperName || '-'}</Text>
          <Tag>总分 {paperDetail?.paper.totalScore ?? '-'}</Tag>
          <Tag color="gold">及格 {paperDetail?.paper.passScore ?? '-'}</Tag>
          <Tag color="blue">客观 {paperDetail?.paper.objectiveTotalScore ?? '-'}</Tag>
          <Tag color="purple">主观 {paperDetail?.paper.subjectiveTotalScore ?? '-'}</Tag>
        </Space>
      </Card>

      <Card title="试题管理">
        <Table
          rowKey="id"
          pagination={false}
          dataSource={paperDetail?.questions || []}
          columns={[
            { title: '#', dataIndex: 'questionNo', width: 60 },
            { title: '题型', dataIndex: 'questionType', width: 180 },
            { title: '题目', dataIndex: 'questionStem' },
            { title: '分值', dataIndex: 'questionScore', width: 100 },
            { title: '来源', dataIndex: 'sourceType', width: 100 },
            {
              title: '操作',
              width: 180,
              render: (_, row) => (
                <Space>
                  <Button type="link" onClick={() => openEditQuestion(row)}>编辑</Button>
                  <Button type="link" danger onClick={() => onDeleteQuestion(row.id)}>删除</Button>
                </Space>
              ),
            },
          ]}
        />
      </Card>

      <Card
        title="答卷作答"
        extra={
          <Space>
            <Select
              style={{ width: 260 }}
              placeholder="选择答卷"
              value={selectedSheetId}
              options={(paperDetail?.answerSheets || []).map((item) => ({
                label: `${item.candidateName} (#${item.id}) [${item.sheetStatus}]`,
                value: item.id,
              }))}
              onChange={onSheetChange}
            />
            <Button onClick={onCreateSheet}>创建答卷</Button>
            <Button onClick={onSaveAnswers}>保存作答</Button>
            <Button type="primary" onClick={onSubmitAndGrade}>提交并判卷</Button>
          </Space>
        }
      >
        {sheetDetail ? (
          <Table
            rowKey="id"
            pagination={false}
            dataSource={sheetDetail.questions}
            columns={[
              { title: '#', dataIndex: 'questionNo', width: 60 },
              { title: '题型', dataIndex: 'questionType', width: 180 },
              { title: '题目', dataIndex: 'questionStem', width: 420 },
              {
                title: '作答',
                render: (_, row) => (
                  <Input.TextArea
                    rows={3}
                    value={answerDrafts[row.id] || ''}
                    onChange={(e) => setAnswerDrafts((prev) => ({ ...prev, [row.id]: e.target.value }))}
                    placeholder={row.questionType === 'MULTIPLE_CHOICE' ? '多选请用逗号分隔，如 A,C,D' : '请输入答案'}
                  />
                ),
              },
            ]}
          />
        ) : (
          <Text type="secondary">请先创建或选择答卷</Text>
        )}
      </Card>

      <Card title="评分结果" extra={<Button onClick={onManualReview} disabled={!sheetDetail?.scoreResult}>人工复核</Button>}>
        {sheetDetail?.scoreResult ? (
          <Space direction="vertical" style={{ width: '100%' }}>
            <Space>
              <Tag color="blue">客观分 {sheetDetail.scoreResult.objectiveTotalScore}</Tag>
              <Tag color="purple">主观分 {sheetDetail.scoreResult.subjectiveAiTotalScore}</Tag>
              <Tag color="gold">总分 {sheetDetail.scoreResult.finalTotalScore}</Tag>
              <Tag color={sheetDetail.scoreResult.passSuggestion ? 'success' : 'error'}>
                {sheetDetail.scoreResult.passSuggestion ? '建议通过' : '建议不通过'}
              </Tag>
            </Space>
            <Text>AI评语：{sheetDetail.scoreResult.aiComment || '-'}</Text>
            <Text>AI建议：{sheetDetail.scoreResult.aiRecommendation || '-'}</Text>
            <Text>薄弱项：{sheetDetail.scoreResult.weakKnowledgePoints?.join('、') || '-'}</Text>
            <Text>复核意见：{sheetDetail.scoreResult.reviewComment || '-'}</Text>

            <Table
              rowKey="questionId"
              pagination={false}
              dataSource={sheetDetail.scoreResult.questionScores || []}
              columns={[
                { title: '题目ID', dataIndex: 'questionId', width: 100 },
                { title: '题型', dataIndex: 'questionType', width: 180 },
                { title: '满分', dataIndex: 'questionScore', width: 100 },
                { title: '得分', dataIndex: 'obtainedScore', width: 100 },
                { title: '评语', dataIndex: 'comment' },
              ]}
            />
          </Space>
        ) : (
          <Text type="secondary">尚未生成评分结果</Text>
        )}
      </Card>
    </Space>
  );
}

export default ExamPaperDetailPage;
