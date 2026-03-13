import { Button, Card, Form, Input, Modal, Select, Space, Table, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import { getParseResult, parseResume, queryResumeList } from '../../api/resumeScreening';
import { ResumeListItem, ResumeParseResult } from '../../types/resumeScreening';

function ResumeListPage() {
  const [form] = Form.useForm<{ keyword?: string; parseStatus?: string }>();
  const [loading, setLoading] = useState(false);
  const [records, setRecords] = useState<ResumeListItem[]>([]);
  const [total, setTotal] = useState(0);
  const [pageNo, setPageNo] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [parseResult, setParseResult] = useState<ResumeParseResult>();
  const [parseModalOpen, setParseModalOpen] = useState(false);

  const loadData = async (nextPageNo = pageNo, nextPageSize = pageSize) => {
    setLoading(true);
    try {
      const values = form.getFieldsValue();
      const page = await queryResumeList({
        pageNo: nextPageNo,
        pageSize: nextPageSize,
        keyword: values.keyword,
        parseStatus: values.parseStatus,
      });
      setRecords(page.records);
      setTotal(page.total);
      setPageNo(page.pageNo);
      setPageSize(page.pageSize);
    } catch (error) {
      message.error((error as Error).message || '加载简历列表失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData(1, 10);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const onParse = async (attachmentId: number) => {
    try {
      await parseResume(attachmentId);
      message.success('解析成功');
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '解析失败');
    }
  };

  const onViewParse = async (attachmentId: number) => {
    try {
      const result = await getParseResult(attachmentId);
      setParseResult(result);
      setParseModalOpen(true);
    } catch (error) {
      message.error((error as Error).message || '查询解析结果失败');
    }
  };

  return (
    <Card title="简历列表与解析">
      <Form layout="inline" form={form} style={{ marginBottom: 16 }}>
        <Form.Item name="keyword" label="关键词"><Input placeholder="候选人/文件名" /></Form.Item>
        <Form.Item name="parseStatus" label="解析状态">
          <Select allowClear style={{ width: 150 }} options={[
            { label: '待解析', value: 'PENDING' },
            { label: '成功', value: 'SUCCESS' },
            { label: '失败', value: 'FAILED' },
          ]} />
        </Form.Item>
        <Form.Item>
          <Space>
            <Button type="primary" onClick={() => loadData(1, pageSize)}>查询</Button>
            <Button onClick={() => { form.resetFields(); loadData(1, pageSize); }}>重置</Button>
          </Space>
        </Form.Item>
      </Form>

      <Table
        rowKey="resumeAttachmentId"
        loading={loading}
        dataSource={records}
        pagination={{
          current: pageNo,
          pageSize,
          total,
          showSizeChanger: true,
          onChange: (p, ps) => loadData(p, ps),
        }}
        columns={[
          { title: '候选人', dataIndex: 'candidateName', width: 120 },
          { title: '联系方式', render: (_, row) => row.phone || row.email || '-' },
          { title: '来源', dataIndex: 'sourceChannel', width: 120 },
          { title: '文件名', dataIndex: 'fileName', width: 220 },
          { title: '文件类型', dataIndex: 'fileType', width: 100 },
          {
            title: '解析状态',
            dataIndex: 'parseStatus',
            width: 120,
            render: (status: string) => (
              <Tag color={status === 'SUCCESS' ? 'success' : status === 'FAILED' ? 'error' : 'default'}>{status}</Tag>
            ),
          },
          {
            title: '操作',
            width: 220,
            render: (_, row) => (
              <Space>
                <Button type="link" onClick={() => onParse(row.resumeAttachmentId)}>解析</Button>
                <Button type="link" onClick={() => onViewParse(row.resumeAttachmentId)}>查看解析</Button>
              </Space>
            ),
          },
        ]}
      />

      <Modal
        title="解析结果"
        open={parseModalOpen}
        onCancel={() => setParseModalOpen(false)}
        footer={<Button onClick={() => setParseModalOpen(false)}>关闭</Button>}
        width={900}
      >
        <pre style={{ whiteSpace: 'pre-wrap', wordBreak: 'break-word', maxHeight: 500, overflow: 'auto' }}>
          {parseResult?.structuredJson || parseResult?.errorMessage || '暂无'}
        </pre>
      </Modal>
    </Card>
  );
}

export default ResumeListPage;
