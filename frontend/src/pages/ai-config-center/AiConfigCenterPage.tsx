import { Button, Card, Form, Input, InputNumber, Select, Space, Switch, Table, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import {
  createAiCapability,
  listAiCapabilities,
  listAiCapabilityVersions,
  queryAiCallLogs,
  rollbackAiCapability,
  updateAiCapability,
} from '../../api/aiConfig';
import { AiCallLog, AiCapabilityCode, AiCapabilityConfig, AiCapabilityConfigVersion } from '../../types/aiConfig';

const capabilityOptions: Array<{ label: string; value: AiCapabilityCode }> = [
  { label: '人才画像', value: 'TALENT_PROFILE' },
  { label: '简历筛选', value: 'RESUME_SCREENING' },
  { label: '薪酬带宽', value: 'SALARY_BAND' },
  { label: '面试题生成', value: 'INTERVIEW_QUESTION' },
  { label: '面试评估', value: 'INTERVIEW_EVALUATION' },
  { label: '笔试出卷', value: 'EXAM_PAPER' },
  { label: '主观题评估', value: 'EXAM_SUBJECTIVE_EVALUATION' },
  { label: '考勤分析', value: 'ATTENDANCE_ANALYSIS' },
  { label: '考核分析', value: 'PERFORMANCE_ANALYSIS' },
];

function AiConfigCenterPage() {
  const [form] = Form.useForm();
  const [configs, setConfigs] = useState<AiCapabilityConfig[]>([]);
  const [versions, setVersions] = useState<AiCapabilityConfigVersion[]>([]);
  const [logs, setLogs] = useState<AiCallLog[]>([]);
  const [selectedConfig, setSelectedConfig] = useState<AiCapabilityConfig>();
  const [loading, setLoading] = useState(false);

  const loadConfigs = async () => {
    const data = await listAiCapabilities();
    setConfigs(data);
    if (data.length > 0 && !selectedConfig) {
      onSelectConfig(data[0]);
    }
  };

  const loadLogs = async () => {
    const data = await queryAiCallLogs({ limit: 100 });
    setLogs(data);
  };

  useEffect(() => {
    Promise.all([loadConfigs(), loadLogs()]).catch((error: Error) => message.error(error.message || '加载失败'));
  }, []);

  const onSelectConfig = async (config: AiCapabilityConfig) => {
    setSelectedConfig(config);
    form.setFieldsValue({
      ...config,
      outputSchemaText: JSON.stringify(config.outputSchema || {}, null, 2),
    });
    const history = await listAiCapabilityVersions(config.id);
    setVersions(history);
  };

  const onSave = async () => {
    try {
      const values = await form.validateFields();
      const payload = {
        capabilityCode: values.capabilityCode,
        capabilityName: values.capabilityName,
        modelName: values.modelName,
        temperature: values.temperature,
        maxTokens: values.maxTokens,
        maxRetries: values.maxRetries,
        systemPrompt: values.systemPrompt,
        userPromptTemplate: values.userPromptTemplate,
        outputSchema: values.outputSchemaText ? JSON.parse(values.outputSchemaText) : {},
        enabled: values.enabled,
        remark: values.remark,
      };

      if (selectedConfig) {
        await updateAiCapability(selectedConfig.id, payload);
        message.success('配置更新成功');
      } else {
        await createAiCapability(payload);
        message.success('配置创建成功');
      }
      await loadConfigs();
      if (selectedConfig) {
        const refreshed = (await listAiCapabilities()).find((item) => item.id === selectedConfig.id);
        if (refreshed) {
          await onSelectConfig(refreshed);
        }
      }
    } catch (error) {
      message.error((error as Error).message || '保存失败');
    }
  };

  const onRollback = async (versionNo: number) => {
    if (!selectedConfig) {
      return;
    }
    try {
      await rollbackAiCapability(selectedConfig.id, versionNo);
      message.success('版本回滚成功');
      await loadConfigs();
      const refreshed = (await listAiCapabilities()).find((item) => item.id === selectedConfig.id);
      if (refreshed) {
        await onSelectConfig(refreshed);
      }
    } catch (error) {
      message.error((error as Error).message || '回滚失败');
    }
  };

  return (
    <Space direction="vertical" style={{ width: '100%' }} size={16}>
      <Card title="AI配置中心">
        <Table
          rowKey="id"
          pagination={false}
          dataSource={configs}
          onRow={(record) => ({ onClick: () => onSelectConfig(record) })}
          columns={[
            { title: '能力编码', dataIndex: 'capabilityCode', width: 200 },
            { title: '能力名称', dataIndex: 'capabilityName', width: 140 },
            { title: '模型', dataIndex: 'modelName', width: 140 },
            { title: '版本', dataIndex: 'versionNo', width: 80 },
            {
              title: '启用',
              dataIndex: 'enabled',
              width: 90,
              render: (v: boolean) => <Tag color={v ? 'success' : 'default'}>{v ? 'ON' : 'OFF'}</Tag>,
            },
            { title: '更新时间', dataIndex: 'updatedAt' },
          ]}
        />
      </Card>

      <Card title={selectedConfig ? `编辑配置 #${selectedConfig.id}` : '新建配置'} extra={<Button type="primary" onClick={onSave}>保存配置</Button>}>
        <Form form={form} layout="vertical">
          <Space wrap>
            <Form.Item name="capabilityCode" label="能力编码" rules={[{ required: true }]}>
              <Select style={{ width: 260 }} options={capabilityOptions} />
            </Form.Item>
            <Form.Item name="capabilityName" label="能力名称" rules={[{ required: true }]}>
              <Input style={{ width: 220 }} />
            </Form.Item>
            <Form.Item name="modelName" label="模型名称" rules={[{ required: true }]}>
              <Input style={{ width: 180 }} />
            </Form.Item>
            <Form.Item name="temperature" label="temperature" rules={[{ required: true }]}>
              <InputNumber min={0} max={2} step={0.1} />
            </Form.Item>
            <Form.Item name="maxTokens" label="max_tokens" rules={[{ required: true }]}>
              <InputNumber min={1} />
            </Form.Item>
            <Form.Item name="maxRetries" label="重试次数" rules={[{ required: true }]}>
              <InputNumber min={0} max={10} />
            </Form.Item>
            <Form.Item name="enabled" label="是否启用" valuePropName="checked" initialValue>
              <Switch />
            </Form.Item>
          </Space>

          <Form.Item name="systemPrompt" label="system_prompt" rules={[{ required: true }]}>
            <Input.TextArea rows={4} />
          </Form.Item>
          <Form.Item name="userPromptTemplate" label="user_prompt_template" rules={[{ required: true }]}>
            <Input.TextArea rows={6} />
          </Form.Item>
          <Form.Item name="outputSchemaText" label="output_schema(JSON)">
            <Input.TextArea rows={6} />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={2} />
          </Form.Item>
        </Form>
      </Card>

      <Card title="Prompt版本历史">
        <Table
          rowKey="id"
          pagination={false}
          dataSource={versions}
          columns={[
            { title: '版本号', dataIndex: 'versionNo', width: 90 },
            { title: '变更类型', dataIndex: 'changeType', width: 120 },
            { title: '模型', dataIndex: 'modelName', width: 140 },
            { title: '启用', dataIndex: 'enabled', width: 80, render: (v: boolean) => (v ? '是' : '否') },
            { title: '创建时间', dataIndex: 'createdAt' },
            {
              title: '操作',
              width: 100,
              render: (_, row) => <Button size="small" onClick={() => onRollback(row.versionNo)}>回滚</Button>,
            },
          ]}
        />
      </Card>

      <Card title="AI调用日志查询">
        <Table
          rowKey={(row) => `${row.source}_${row.bizId}_${row.createdAt || ''}`}
          pagination={{ pageSize: 20 }}
          dataSource={logs}
          columns={[
            { title: '来源', dataIndex: 'source', width: 150 },
            { title: '能力', dataIndex: 'capabilityCode', width: 220 },
            { title: '状态', dataIndex: 'status', width: 120 },
            { title: '模型', dataIndex: 'model', width: 140 },
            { title: '重试', dataIndex: 'retryCount', width: 90 },
            { title: '错误码', dataIndex: 'errorCode', width: 120 },
            { title: '错误信息', dataIndex: 'errorMessage' },
            { title: '时间', dataIndex: 'createdAt', width: 180 },
          ]}
        />
      </Card>
    </Space>
  );
}

export default AiConfigCenterPage;

