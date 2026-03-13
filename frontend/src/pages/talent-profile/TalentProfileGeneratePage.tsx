import { Button, Card, Form, Input, InputNumber, Select, Space, message } from 'antd';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { queryJobPage } from '../../api/job';
import { generateTalentProfile } from '../../api/talentProfile';

interface GenerateFormValues {
  jobId: number;
  hrInstruction?: string;
  model?: string;
  temperature?: number;
  maxTokens?: number;
}

function TalentProfileGeneratePage() {
  const [form] = Form.useForm<GenerateFormValues>();
  const [loading, setLoading] = useState(false);
  const [jobOptions, setJobOptions] = useState<Array<{ label: string; value: number }>>([]);
  const navigate = useNavigate();

  useEffect(() => {
    const loadJobs = async () => {
      try {
        const page = await queryJobPage({ pageNo: 1, pageSize: 100, status: 'ONLINE' });
        setJobOptions(page.records.map((job) => ({ label: `${job.jobName} (${job.jobCode})`, value: job.id })));
      } catch (error) {
        message.error((error as Error).message || '加载岗位失败');
      }
    };
    loadJobs();
  }, []);

  const onSubmit = async () => {
    const values = await form.validateFields();
    setLoading(true);
    try {
      const result = await generateTalentProfile(values);
      message.success('AI人才画像生成成功');
      navigate(`/talent-profiles/result/${result.versionId}?jobId=${values.jobId}`);
    } catch (error) {
      message.error((error as Error).message || '生成失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card title="AI人才画像生成">
      <Form form={form} layout="vertical" initialValues={{ model: 'gpt-4.1-mini', temperature: 0.2, maxTokens: 1800 }}>
        <Form.Item name="jobId" label="选择岗位" rules={[{ required: true, message: '请选择岗位' }]}>
          <Select showSearch options={jobOptions} optionFilterProp="label" />
        </Form.Item>
        <Form.Item name="hrInstruction" label="HR补充指令">
          <Input.TextArea rows={4} placeholder="请输入候选人偏好、团队风格、必须条件等" />
        </Form.Item>

        <Space size={16} style={{ width: '100%' }}>
          <Form.Item name="model" label="模型" style={{ minWidth: 260 }}>
            <Input />
          </Form.Item>
          <Form.Item name="temperature" label="temperature">
            <InputNumber min={0} max={1} step={0.1} />
          </Form.Item>
          <Form.Item name="maxTokens" label="max_tokens">
            <InputNumber min={256} max={4096} step={64} />
          </Form.Item>
        </Space>

        <Form.Item>
          <Button type="primary" loading={loading} onClick={onSubmit}>
            生成画像
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
}

export default TalentProfileGeneratePage;
