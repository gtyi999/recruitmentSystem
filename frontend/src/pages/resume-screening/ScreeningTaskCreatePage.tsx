import { Button, Card, Form, Input, InputNumber, Select, Space, Table, message } from 'antd';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { queryJobPage } from '../../api/job';
import { queryResumeList, createScreeningTask, listScreeningTasks } from '../../api/resumeScreening';
import { getConfirmedTalentProfile } from '../../api/talentProfile';
import { ResumeScreeningTask } from '../../types/resumeScreening';

interface TaskForm {
  jobId: number;
  taskName?: string;
  model?: string;
  temperature?: number;
  maxTokens?: number;
}

function ScreeningTaskCreatePage() {
  const [form] = Form.useForm<TaskForm>();
  const navigate = useNavigate();
  const [jobOptions, setJobOptions] = useState<Array<{ label: string; value: number }>>([]);
  const [tasks, setTasks] = useState<ResumeScreeningTask[]>([]);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    const init = async () => {
      try {
        const [jobs, taskList] = await Promise.all([
          queryJobPage({ pageNo: 1, pageSize: 100, status: 'ONLINE' }),
          listScreeningTasks(),
        ]);
        setJobOptions(jobs.records.map((job) => ({ label: `${job.jobName} (${job.jobCode})`, value: job.id })));
        setTasks(taskList);
      } catch (error) {
        message.error((error as Error).message || '初始化失败');
      }
    };
    init();
  }, []);

  const refreshTasks = async () => {
    setLoading(true);
    try {
      setTasks(await listScreeningTasks());
    } catch (error) {
      message.error((error as Error).message || '加载任务失败');
    } finally {
      setLoading(false);
    }
  };

  const onSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      const confirmedProfile = await getConfirmedTalentProfile(values.jobId);
      if (!confirmedProfile) {
        message.warning('该岗位暂无已确认人才画像，请先确认画像版本');
        return;
      }

      const resumePage = await queryResumeList({ pageNo: 1, pageSize: 500, parseStatus: 'SUCCESS' });
      const candidateIds = resumePage.records.map((item) => item.candidateId);
      if (candidateIds.length === 0) {
        message.warning('当前没有可筛选的已解析简历');
        return;
      }

      const task = await createScreeningTask({
        jobId: values.jobId,
        talentProfileVersionId: confirmedProfile.id,
        taskName: values.taskName,
        candidateIds,
        model: values.model,
        temperature: values.temperature,
        maxTokens: values.maxTokens,
      });
      message.success('筛选任务已创建并开始异步执行');
      await refreshTasks();
      navigate(`/resume-screening/results/${task.id}`);
    } catch (error) {
      message.error((error as Error).message || '创建任务失败');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Card title="发起AI简历筛选任务">
      <Form form={form} layout="vertical" initialValues={{ model: 'gpt-4.1-mini', temperature: 0.2, maxTokens: 1500 }}>
        <Form.Item name="jobId" label="岗位" rules={[{ required: true, message: '请选择岗位' }]}>
          <Select options={jobOptions} showSearch optionFilterProp="label" />
        </Form.Item>
        <Form.Item name="taskName" label="任务名称"><Input /></Form.Item>
        <Space size={16} style={{ marginBottom: 12 }}>
          <Form.Item name="model" label="model"><Input style={{ width: 220 }} /></Form.Item>
          <Form.Item name="temperature" label="temperature"><InputNumber min={0} max={1} step={0.1} /></Form.Item>
          <Form.Item name="maxTokens" label="max_tokens"><InputNumber min={256} max={4096} step={64} /></Form.Item>
        </Space>
        <Form.Item>
          <Button type="primary" loading={submitting} onClick={onSubmit}>创建筛选任务</Button>
        </Form.Item>
      </Form>

      <Card type="inner" title="最近任务" extra={<Button onClick={refreshTasks}>刷新</Button>}>
        <Table
          rowKey="id"
          loading={loading}
          dataSource={tasks}
          pagination={false}
          columns={[
            { title: '任务ID', dataIndex: 'id', width: 100 },
            { title: '任务名称', dataIndex: 'taskName' },
            { title: '状态', dataIndex: 'taskStatus', width: 130 },
            { title: '进度', render: (_, row) => `${row.progressPercent}% (${row.successCount}/${row.totalCount})` },
            {
              title: '操作',
              width: 120,
              render: (_, row) => <Button type="link" onClick={() => navigate(`/resume-screening/results/${row.id}`)}>查看结果</Button>,
            },
          ]}
        />
      </Card>
    </Card>
  );
}

export default ScreeningTaskCreatePage;
