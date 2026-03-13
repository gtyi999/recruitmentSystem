import { Button, Card, DatePicker, Form, Input, Select, Space, Table, Tag, message } from 'antd';
import dayjs from 'dayjs';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { queryJobPage } from '../../api/job';
import { createInterviewPlan, listInterviewPlans } from '../../api/interview';
import { queryResumeList } from '../../api/resumeScreening';
import { InterviewPlan, InterviewPlanStatus } from '../../types/interview';

interface PlanFormValues {
  planName?: string;
  jobId: number;
  candidateId: number;
  interviewer?: string;
  interviewMode?: string;
  scheduledStartAt?: dayjs.Dayjs;
  scheduledEndAt?: dayjs.Dayjs;
  remark?: string;
}

const statusColor: Record<InterviewPlanStatus, string> = {
  PENDING_INTERVIEW: 'default',
  INTERVIEWING: 'processing',
  COMPLETED: 'gold',
  PENDING_EVALUATION: 'purple',
  EVALUATED: 'success',
};

function InterviewPlanPage() {
  const [form] = Form.useForm<PlanFormValues>();
  const navigate = useNavigate();

  const [jobOptions, setJobOptions] = useState<Array<{ label: string; value: number }>>([]);
  const [candidateOptions, setCandidateOptions] = useState<Array<{ label: string; value: number }>>([]);
  const [plans, setPlans] = useState<InterviewPlan[]>([]);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const loadData = async () => {
    setLoading(true);
    try {
      const [jobPage, resumePage, planList] = await Promise.all([
        queryJobPage({ pageNo: 1, pageSize: 100 }),
        queryResumeList({ pageNo: 1, pageSize: 500, parseStatus: 'SUCCESS' }),
        listInterviewPlans(),
      ]);

      setJobOptions(jobPage.records.map((job) => ({ label: `${job.jobName} (${job.jobCode})`, value: job.id })));

      const dedup = new Map<number, string>();
      resumePage.records.forEach((item) => {
        if (!dedup.has(item.candidateId)) {
          dedup.set(item.candidateId, `${item.candidateName} (#${item.candidateId})`);
        }
      });
      setCandidateOptions(Array.from(dedup.entries()).map(([value, label]) => ({ value, label })));
      setPlans(planList);
    } catch (error) {
      message.error((error as Error).message || '加载失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const onSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      await createInterviewPlan({
        planName: values.planName,
        jobId: values.jobId,
        candidateId: values.candidateId,
        interviewer: values.interviewer,
        interviewMode: values.interviewMode,
        scheduledStartAt: values.scheduledStartAt?.toISOString(),
        scheduledEndAt: values.scheduledEndAt?.toISOString(),
        remark: values.remark,
      });
      message.success('面试计划创建成功');
      form.resetFields();
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '创建失败');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Space direction="vertical" style={{ width: '100%' }} size={16}>
      <Card title="创建AI面试计划">
        <Form form={form} layout="vertical">
          <Space align="start" size={16} wrap>
            <Form.Item label="计划名称" name="planName" style={{ minWidth: 260 }}>
              <Input placeholder="不填则自动生成" />
            </Form.Item>
            <Form.Item label="岗位" name="jobId" rules={[{ required: true, message: '请选择岗位' }]} style={{ minWidth: 260 }}>
              <Select showSearch options={jobOptions} optionFilterProp="label" />
            </Form.Item>
            <Form.Item label="候选人" name="candidateId" rules={[{ required: true, message: '请选择候选人' }]} style={{ minWidth: 260 }}>
              <Select showSearch options={candidateOptions} optionFilterProp="label" />
            </Form.Item>
            <Form.Item label="面试官" name="interviewer" style={{ minWidth: 220 }}>
              <Input />
            </Form.Item>
            <Form.Item label="面试方式" name="interviewMode" style={{ minWidth: 180 }}>
              <Select allowClear options={[
                { label: '现场', value: 'ONSITE' },
                { label: '线上', value: 'ONLINE' },
                { label: '电话', value: 'PHONE' },
              ]} />
            </Form.Item>
          </Space>

          <Space align="start" size={16} wrap>
            <Form.Item label="计划开始时间" name="scheduledStartAt">
              <DatePicker showTime />
            </Form.Item>
            <Form.Item label="计划结束时间" name="scheduledEndAt">
              <DatePicker showTime />
            </Form.Item>
            <Form.Item label="备注" name="remark" style={{ minWidth: 420 }}>
              <Input />
            </Form.Item>
          </Space>

          <Form.Item style={{ marginBottom: 0 }}>
            <Button type="primary" loading={submitting} onClick={onSubmit}>创建计划</Button>
          </Form.Item>
        </Form>
      </Card>

      <Card title="面试计划列表" extra={<Button onClick={loadData}>刷新</Button>}>
        <Table
          rowKey="id"
          loading={loading}
          dataSource={plans}
          pagination={false}
          columns={[
            { title: '计划ID', dataIndex: 'id', width: 100 },
            { title: '计划名称', dataIndex: 'planName', width: 220 },
            { title: '候选人', dataIndex: 'candidateName', width: 140 },
            {
              title: '状态',
              dataIndex: 'planStatus',
              width: 160,
              render: (status: InterviewPlanStatus) => <Tag color={statusColor[status]}>{status}</Tag>,
            },
            { title: '最终分数', dataIndex: 'finalScore', width: 120, render: (v?: number) => (v == null ? '-' : v) },
            { title: '推荐结论', dataIndex: 'finalRecommendation', width: 140, render: (v?: string) => v || '-' },
            { title: '创建时间', dataIndex: 'createdAt', width: 200, render: (v?: string) => v ? dayjs(v).format('YYYY-MM-DD HH:mm:ss') : '-' },
            {
              title: '操作',
              width: 140,
              render: (_, row) => <Button type="link" onClick={() => navigate(`/interviews/plans/${row.id}`)}>进入面试</Button>,
            },
          ]}
        />
      </Card>
    </Space>
  );
}

export default InterviewPlanPage;
