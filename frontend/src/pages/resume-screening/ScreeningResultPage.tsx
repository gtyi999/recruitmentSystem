import { Button, Card, Form, Input, Modal, Select, Space, Table, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { getScreeningExportUrl, getScreeningTask, markScreeningResult, queryScreeningResults, retryScreeningTask } from '../../api/resumeScreening';
import { ResumeScreeningResult, ResumeScreeningTask } from '../../types/resumeScreening';

function ScreeningResultPage() {
  const { taskId } = useParams();
  const [form] = Form.useForm<{ resultStatus?: string; matchLevel?: string; hrMarkStatus?: string }>();
  const [task, setTask] = useState<ResumeScreeningTask>();
  const [records, setRecords] = useState<ResumeScreeningResult[]>([]);
  const [loading, setLoading] = useState(false);
  const [pageNo, setPageNo] = useState(1);
  const [pageSize, setPageSize] = useState(20);
  const [total, setTotal] = useState(0);

  const loadTask = async () => {
    if (!taskId) return;
    setTask(await getScreeningTask(Number(taskId)));
  };

  const loadResults = async (nextPageNo = pageNo, nextPageSize = pageSize) => {
    if (!taskId) return;
    setLoading(true);
    try {
      const filters = form.getFieldsValue();
      const page = await queryScreeningResults(Number(taskId), {
        pageNo: nextPageNo,
        pageSize: nextPageSize,
        ...filters,
      });
      setRecords(page.records);
      setTotal(page.total);
      setPageNo(page.pageNo);
      setPageSize(page.pageSize);
    } catch (error) {
      message.error((error as Error).message || '加载筛选结果失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!taskId) return;
    const init = async () => {
      try {
        await loadTask();
        await loadResults(1, 20);
      } catch (error) {
        message.error((error as Error).message || '初始化失败');
      }
    };
    init();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [taskId]);

  const onMark = (record: ResumeScreeningResult) => {
    let markStatus = record.hrMarkStatus || 'UNMARKED';
    let remark = record.hrRemark || '';
    Modal.confirm({
      title: `人工标记 - ${record.candidateName}`,
      content: (
        <Space direction="vertical" style={{ width: '100%' }}>
          <Select
            defaultValue={markStatus}
            options={[
              { label: '未标记', value: 'UNMARKED' },
              { label: '通过', value: 'PASS' },
              { label: '待定', value: 'HOLD' },
              { label: '淘汰', value: 'REJECT' },
            ]}
            onChange={(v) => {
              markStatus = v;
            }}
          />
          <Input.TextArea defaultValue={remark} rows={3} onChange={(e) => { remark = e.target.value; }} />
        </Space>
      ),
      onOk: async () => {
        try {
          await markScreeningResult(record.id, { hrMarkStatus: markStatus, hrRemark: remark });
          message.success('人工标记已保存');
          await loadResults();
        } catch (error) {
          message.error((error as Error).message || '标记失败');
        }
      },
    });
  };

  const onRetryTask = async () => {
    if (!taskId) return;
    try {
      await retryScreeningTask(Number(taskId));
      message.success('已触发失败结果重试');
      await loadTask();
      await loadResults();
    } catch (error) {
      message.error((error as Error).message || '重试失败');
    }
  };

  const onExport = () => {
    if (!taskId) return;
    window.open(getScreeningExportUrl(Number(taskId)), '_blank');
  };

  return (
    <Card
      title={`筛选结果 - 任务#${taskId}`}
      extra={
        <Space>
          <Tag color={task?.taskStatus === 'SUCCESS' ? 'success' : task?.taskStatus === 'FAILED' ? 'error' : 'processing'}>
            {task?.taskStatus || '-'}
          </Tag>
          <span>{task ? `进度 ${task.progressPercent}% (${task.successCount}/${task.totalCount})` : ''}</span>
          <Button onClick={() => { loadTask(); loadResults(); }}>刷新</Button>
          <Button onClick={onRetryTask}>重试失败项</Button>
          <Button type="primary" onClick={onExport}>导出CSV</Button>
        </Space>
      }
    >
      <Form layout="inline" form={form} style={{ marginBottom: 16 }}>
        <Form.Item name="resultStatus" label="结果状态">
          <Select allowClear style={{ width: 140 }} options={[
            { label: '待处理', value: 'PENDING' },
            { label: '成功', value: 'SUCCESS' },
            { label: '失败', value: 'FAILED' },
          ]} />
        </Form.Item>
        <Form.Item name="matchLevel" label="匹配等级">
          <Select allowClear style={{ width: 120 }} options={[
            { label: '高', value: 'HIGH' },
            { label: '中', value: 'MEDIUM' },
            { label: '低', value: 'LOW' },
          ]} />
        </Form.Item>
        <Form.Item name="hrMarkStatus" label="人工标记">
          <Select allowClear style={{ width: 140 }} options={[
            { label: '未标记', value: 'UNMARKED' },
            { label: '通过', value: 'PASS' },
            { label: '待定', value: 'HOLD' },
            { label: '淘汰', value: 'REJECT' },
          ]} />
        </Form.Item>
        <Form.Item>
          <Space>
            <Button type="primary" onClick={() => loadResults(1, pageSize)}>查询</Button>
            <Button onClick={() => { form.resetFields(); loadResults(1, pageSize); }}>重置</Button>
          </Space>
        </Form.Item>
      </Form>

      <Table
        rowKey="id"
        loading={loading}
        dataSource={records}
        pagination={{
          current: pageNo,
          pageSize,
          total,
          showSizeChanger: true,
          onChange: (p, ps) => loadResults(p, ps),
        }}
        scroll={{ x: 1800 }}
        columns={[
          { title: '候选人', dataIndex: 'candidateName', width: 120 },
          { title: '匹配分', dataIndex: 'matchScore', width: 100 },
          { title: '匹配等级', dataIndex: 'matchLevel', width: 100 },
          { title: '匹配项', render: (_, row) => row.matchedItems?.join('、') || '-', width: 260 },
          { title: '不匹配项', render: (_, row) => row.unmatchedItems?.join('、') || '-', width: 260 },
          { title: '风险提示', render: (_, row) => row.riskTips?.join('；') || '-', width: 260 },
          { title: '推荐理由', dataIndex: 'recommendationReason', width: 280 },
          {
            title: '建议下一轮',
            dataIndex: 'suggestNextRound',
            width: 120,
            render: (v: boolean | undefined) => (v == null ? '-' : v ? '是' : '否'),
          },
          { title: '人工标记', dataIndex: 'hrMarkStatus', width: 120 },
          { title: '人工备注', dataIndex: 'hrRemark', width: 220 },
          { title: '结果状态', dataIndex: 'resultStatus', width: 120 },
          {
            title: '操作',
            width: 120,
            fixed: 'right',
            render: (_, row) => <Button type="link" onClick={() => onMark(row)}>人工标记</Button>,
          },
        ]}
      />
    </Card>
  );
}

export default ScreeningResultPage;
