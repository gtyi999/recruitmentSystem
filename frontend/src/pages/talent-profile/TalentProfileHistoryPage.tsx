import { Button, Card, Form, Select, Space, Table, Tag, message } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { queryJobPage } from '../../api/job';
import { listTalentProfileVersions } from '../../api/talentProfile';
import { TalentProfileVersion } from '../../types/talentProfile';

function TalentProfileHistoryPage() {
  const [searchParams] = useSearchParams();
  const [form] = Form.useForm<{ jobId: number }>();
  const [jobs, setJobs] = useState<Array<{ label: string; value: number }>>([]);
  const [records, setRecords] = useState<TalentProfileVersion[]>([]);
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const init = async () => {
      try {
        const page = await queryJobPage({ pageNo: 1, pageSize: 100 });
        const options = page.records.map((job) => ({ label: `${job.jobName} (${job.jobCode})`, value: job.id }));
        setJobs(options);

        const jobId = Number(searchParams.get('jobId'));
        if (jobId) {
          form.setFieldsValue({ jobId });
          await onSearch(jobId);
        }
      } catch (error) {
        message.error((error as Error).message || '加载岗位失败');
      }
    };
    init();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const onSearch = async (jobIdArg?: number) => {
    const jobId = jobIdArg ?? form.getFieldValue('jobId');
    if (!jobId) {
      message.warning('请先选择岗位');
      return;
    }
    setLoading(true);
    try {
      setRecords(await listTalentProfileVersions(jobId));
    } catch (error) {
      message.error((error as Error).message || '加载历史版本失败');
    } finally {
      setLoading(false);
    }
  };

  const columns: ColumnsType<TalentProfileVersion> = [
    { title: '版本号', dataIndex: 'versionNo', width: 100, render: (value) => `V${value}` },
    {
      title: '状态',
      dataIndex: 'versionStatus',
      width: 120,
      render: (status: string) => (status === 'CONFIRMED' ? <Tag color="success">已确认</Tag> : <Tag color="warning">草稿</Tag>),
    },
    { title: '创建时间', dataIndex: 'createdAt', width: 200 },
    { title: '确认时间', dataIndex: 'confirmedAt', width: 200 },
    { title: '确认人', dataIndex: 'confirmedBy', width: 120 },
    {
      title: '操作',
      key: 'action',
      render: (_, row) => (
        <Space>
          <Button type="link" onClick={() => navigate(`/talent-profiles/result/${row.id}`)}>查看</Button>
          {row.versionStatus === 'DRAFT' && (
            <Button type="link" onClick={() => navigate(`/talent-profiles/edit/${row.id}`)}>编辑确认</Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <Card title="人才画像历史版本">
      <Form layout="inline" form={form} style={{ marginBottom: 16 }}>
        <Form.Item label="岗位" name="jobId" rules={[{ required: true, message: '请选择岗位' }]}>
          <Select style={{ width: 300 }} options={jobs} showSearch optionFilterProp="label" />
        </Form.Item>
        <Form.Item>
          <Button type="primary" onClick={() => onSearch()}>
            查询版本
          </Button>
        </Form.Item>
      </Form>

      <Table rowKey="id" loading={loading} columns={columns} dataSource={records} pagination={false} />
    </Card>
  );
}

export default TalentProfileHistoryPage;
