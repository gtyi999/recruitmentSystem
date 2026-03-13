import { Button, Card, Form, Input, InputNumber, Select, Space, Table, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { generateExamPaper, listExamPapers } from '../../api/exam';
import { queryJobPage } from '../../api/job';
import { ExamPaper } from '../../types/exam';

interface GenerateForm {
  jobId: number;
  paperName?: string;
  passScore?: number;
  singleChoiceCount?: number;
  multipleChoiceCount?: number;
  trueFalseCount?: number;
  shortAnswerCount?: number;
  scenarioAnalysisCount?: number;
  customInstruction?: string;
}

function ExamPaperPage() {
  const [form] = Form.useForm<GenerateForm>();
  const navigate = useNavigate();

  const [jobOptions, setJobOptions] = useState<Array<{ label: string; value: number }>>([]);
  const [papers, setPapers] = useState<ExamPaper[]>([]);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const loadData = async () => {
    setLoading(true);
    try {
      const [jobs, paperList] = await Promise.all([
        queryJobPage({ pageNo: 1, pageSize: 100 }),
        listExamPapers(),
      ]);
      setJobOptions(jobs.records.map((item) => ({ label: `${item.jobName} (${item.jobCode})`, value: item.id })));
      setPapers(paperList);
    } catch (error) {
      message.error((error as Error).message || '加载失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const onGenerate = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      await generateExamPaper(values);
      message.success('试卷生成成功');
      form.resetFields();
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '生成失败');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Space direction="vertical" style={{ width: '100%' }} size={16}>
      <Card title="AI智能笔试 - 生成试卷">
        <Form
          form={form}
          layout="vertical"
          initialValues={{
            singleChoiceCount: 4,
            multipleChoiceCount: 3,
            trueFalseCount: 3,
            shortAnswerCount: 2,
            scenarioAnalysisCount: 1,
          }}
        >
          <Space size={16} wrap align="start">
            <Form.Item label="岗位" name="jobId" rules={[{ required: true, message: '请选择岗位' }]} style={{ minWidth: 260 }}>
              <Select options={jobOptions} showSearch optionFilterProp="label" />
            </Form.Item>
            <Form.Item label="试卷名称" name="paperName" style={{ minWidth: 260 }}>
              <Input placeholder="不填默认自动生成" />
            </Form.Item>
            <Form.Item label="及格分" name="passScore" style={{ minWidth: 160 }}>
              <InputNumber min={1} max={1000} style={{ width: '100%' }} />
            </Form.Item>
          </Space>

          <Space size={16} wrap align="start">
            <Form.Item label="单选题" name="singleChoiceCount"><InputNumber min={0} max={100} /></Form.Item>
            <Form.Item label="多选题" name="multipleChoiceCount"><InputNumber min={0} max={100} /></Form.Item>
            <Form.Item label="判断题" name="trueFalseCount"><InputNumber min={0} max={100} /></Form.Item>
            <Form.Item label="简答题" name="shortAnswerCount"><InputNumber min={0} max={100} /></Form.Item>
            <Form.Item label="场景题" name="scenarioAnalysisCount"><InputNumber min={0} max={100} /></Form.Item>
          </Space>

          <Form.Item label="补充指令" name="customInstruction">
            <Input.TextArea rows={3} placeholder="例如：偏重并发、分布式、故障排查等" />
          </Form.Item>

          <Form.Item style={{ marginBottom: 0 }}>
            <Button type="primary" loading={submitting} onClick={onGenerate}>生成试卷</Button>
          </Form.Item>
        </Form>
      </Card>

      <Card title="试卷列表" extra={<Button onClick={loadData}>刷新</Button>}>
        <Table
          rowKey="id"
          loading={loading}
          dataSource={papers}
          pagination={false}
          columns={[
            { title: '试卷ID', dataIndex: 'id', width: 90 },
            { title: '试卷名称', dataIndex: 'paperName', width: 240 },
            { title: '题量', dataIndex: 'questionCount', width: 80 },
            { title: '客观分', dataIndex: 'objectiveTotalScore', width: 100 },
            { title: '主观分', dataIndex: 'subjectiveTotalScore', width: 100 },
            { title: '总分', dataIndex: 'totalScore', width: 100 },
            { title: '及格分', dataIndex: 'passScore', width: 100 },
            { title: '状态', dataIndex: 'paperStatus', width: 100, render: (v: string) => <Tag>{v}</Tag> },
            {
              title: '操作',
              width: 120,
              render: (_, row) => <Button type="link" onClick={() => navigate(`/exams/papers/${row.id}`)}>进入试卷</Button>,
            },
          ]}
        />
      </Card>
    </Space>
  );
}

export default ExamPaperPage;
