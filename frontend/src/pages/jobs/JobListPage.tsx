import { Button, Form, Input, message, Modal, Select, Space, Table, Tag } from 'antd';
import type { ColumnsType, TablePaginationConfig } from 'antd/es/table';
import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import JobFormDrawer from '../../components/JobFormDrawer';
import { closeJob, getJobDetail, offlineJob, onlineJob, queryJobPage } from '../../api/job';
import { EmploymentType, JobDetail, JobListItem, JobQueryParams, JobStatus } from '../../types/job';

const employmentTypeOptions = [
  { label: '全职', value: 'FULL_TIME' },
  { label: '兼职', value: 'PART_TIME' },
  { label: '实习', value: 'INTERN' },
  { label: '合同工', value: 'CONTRACT' },
  { label: '外包', value: 'OUTSOURCING' },
];

const statusOptions = [
  { label: '草稿', value: 'DRAFT' },
  { label: '上线', value: 'ONLINE' },
  { label: '下线', value: 'OFFLINE' },
  { label: '关闭', value: 'CLOSED' },
];

const statusColorMap: Record<JobStatus, string> = {
  DRAFT: 'default',
  ONLINE: 'success',
  OFFLINE: 'warning',
  CLOSED: 'error',
};

const statusTextMap: Record<JobStatus, string> = {
  DRAFT: '草稿',
  ONLINE: '上线',
  OFFLINE: '下线',
  CLOSED: '关闭',
};

function JobListPage() {
  const navigate = useNavigate();
  const [form] = Form.useForm<JobQueryParams>();
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<JobListItem[]>([]);
  const [total, setTotal] = useState(0);
  const [pagination, setPagination] = useState<TablePaginationConfig>({ current: 1, pageSize: 10 });
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [drawerMode, setDrawerMode] = useState<'create' | 'edit'>('create');
  const [currentDetail, setCurrentDetail] = useState<JobDetail>();

  const loadData = async (extraParams?: Partial<JobQueryParams>) => {
    setLoading(true);
    try {
      const values = form.getFieldsValue();
      const params: JobQueryParams = {
        ...values,
        ...extraParams,
        pageNo: extraParams?.pageNo ?? pagination.current ?? 1,
        pageSize: extraParams?.pageSize ?? pagination.pageSize ?? 10,
      };
      const page = await queryJobPage(params);
      setData(page.records);
      setTotal(page.total);
      setPagination((prev) => ({ ...prev, current: page.pageNo, pageSize: page.pageSize }));
    } catch (error) {
      message.error((error as Error).message || '加载岗位列表失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const columns: ColumnsType<JobListItem> = useMemo(
    () => [
      { title: '岗位编码', dataIndex: 'jobCode', width: 160 },
      { title: '岗位名称', dataIndex: 'jobName', width: 180 },
      { title: '部门', dataIndex: 'department', width: 140 },
      {
        title: '用工类型',
        dataIndex: 'employmentType',
        width: 120,
        render: (value: EmploymentType) => employmentTypeOptions.find((item) => item.value === value)?.label || value,
      },
      { title: '工作地点', dataIndex: 'workLocation', width: 160 },
      { title: '编制', dataIndex: 'headcount', width: 90 },
      { title: '负责人', dataIndex: 'ownerUserName', width: 120 },
      {
        title: '状态',
        dataIndex: 'status',
        width: 100,
        render: (value: JobStatus) => <Tag color={statusColorMap[value]}>{statusTextMap[value]}</Tag>,
      },
      {
        title: '操作',
        key: 'actions',
        width: 300,
        fixed: 'right',
        render: (_, record) => (
          <Space size="small">
            <Button type="link" onClick={() => navigate(`/jobs/${record.id}`)}>
              详情
            </Button>
            <Button type="link" onClick={() => onEdit(record.id)}>
              编辑
            </Button>
            {record.status !== 'ONLINE' && record.status !== 'CLOSED' && (
              <Button type="link" onClick={() => onOnline(record.id)}>
                上线
              </Button>
            )}
            {record.status === 'ONLINE' && (
              <Button type="link" onClick={() => onOffline(record.id)}>
                下线
              </Button>
            )}
            {record.status !== 'CLOSED' && (
              <Button danger type="link" onClick={() => onCloseJob(record.id)}>
                关闭
              </Button>
            )}
          </Space>
        ),
      },
    ],
    [navigate],
  );

  const onSearch = async () => {
    await loadData({ pageNo: 1 });
  };

  const onReset = async () => {
    form.resetFields();
    await loadData({ pageNo: 1, pageSize: pagination.pageSize || 10, keyword: undefined, department: undefined, employmentType: undefined, status: undefined, workLocation: undefined, ownerUserId: undefined });
  };

  const onTableChange = async (nextPagination: TablePaginationConfig) => {
    setPagination(nextPagination);
    await loadData({ pageNo: nextPagination.current || 1, pageSize: nextPagination.pageSize || 10 });
  };

  const onCreate = () => {
    setDrawerMode('create');
    setCurrentDetail(undefined);
    setDrawerOpen(true);
  };

  const onEdit = async (jobId: number) => {
    try {
      const detail = await getJobDetail(jobId);
      setCurrentDetail(detail);
      setDrawerMode('edit');
      setDrawerOpen(true);
    } catch (error) {
      message.error((error as Error).message || '加载岗位详情失败');
    }
  };

  const onOnline = async (jobId: number) => {
    try {
      await onlineJob(jobId);
      message.success('岗位已上线');
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '岗位上线失败');
    }
  };

  const onOffline = async (jobId: number) => {
    try {
      await offlineJob(jobId);
      message.success('岗位已下线');
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '岗位下线失败');
    }
  };

  const onCloseJob = (jobId: number) => {
    Modal.confirm({
      title: '关闭岗位',
      content: '关闭后岗位不可重新上线，是否继续？',
      onOk: async () => {
        const reason = window.prompt('请输入关闭原因');
        if (!reason) {
          message.warning('关闭原因不能为空');
          return;
        }
        try {
          await closeJob(jobId, reason);
          message.success('岗位已关闭');
          await loadData();
        } catch (error) {
          message.error((error as Error).message || '岗位关闭失败');
        }
      },
    });
  };

  return (
    <>
      <Form form={form} layout="inline" style={{ marginBottom: 16 }}>
        <Form.Item name="keyword" label="关键词">
          <Input placeholder="岗位名称/编码" allowClear style={{ width: 180 }} />
        </Form.Item>
        <Form.Item name="department" label="部门">
          <Input allowClear style={{ width: 140 }} />
        </Form.Item>
        <Form.Item name="employmentType" label="用工类型">
          <Select allowClear style={{ width: 140 }} options={employmentTypeOptions} />
        </Form.Item>
        <Form.Item name="status" label="状态">
          <Select allowClear style={{ width: 120 }} options={statusOptions} />
        </Form.Item>
        <Form.Item name="workLocation" label="工作地点">
          <Input allowClear style={{ width: 160 }} />
        </Form.Item>
        <Form.Item name="ownerUserId" label="负责人ID">
          <Input allowClear style={{ width: 150 }} />
        </Form.Item>
        <Form.Item>
          <Space>
            <Button type="primary" onClick={onSearch}>
              查询
            </Button>
            <Button onClick={onReset}>重置</Button>
            <Button type="dashed" onClick={onCreate}>
              新增岗位
            </Button>
          </Space>
        </Form.Item>
      </Form>

      <Table
        rowKey="id"
        loading={loading}
        columns={columns}
        dataSource={data}
        pagination={{
          current: pagination.current,
          pageSize: pagination.pageSize,
          total,
          showSizeChanger: true,
          showTotal: (count) => `共 ${count} 条`,
        }}
        onChange={onTableChange}
        scroll={{ x: 1600 }}
      />

      <JobFormDrawer
        open={drawerOpen}
        mode={drawerMode}
        initialData={currentDetail}
        onClose={() => setDrawerOpen(false)}
        onSuccess={() => loadData()}
      />
    </>
  );
}

export default JobListPage;
