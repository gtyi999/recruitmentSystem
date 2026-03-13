import { Button, Card, Col, Form, Input, InputNumber, Row, Select, Space, Table, Tag, message } from 'antd';
import { useEffect, useMemo, useState } from 'react';
import {
  addPerformanceAttendanceLink,
  addPerformanceKpiRecord,
  addPerformanceSupervisorReview,
  analyzePerformanceAssessment,
  createPerformanceAssessment,
  createPerformanceTemplate,
  listPerformanceAssessments,
  listPerformanceAttendanceLinks,
  listPerformanceKpiRecords,
  listPerformanceSupervisorReviews,
  listPerformanceTemplates,
  manualReviewPerformanceAssessment,
} from '../../api/performance';
import {
  PerformanceAssessment,
  PerformanceAttendanceLink,
  PerformanceKpiRecord,
  PerformanceSupervisorReview,
  PerformanceTemplate,
} from '../../types/performance';

function parseTextList(value?: string): string[] {
  if (!value || !value.trim()) {
    return [];
  }
  return value
    .split('\n')
    .map((item) => item.trim())
    .filter((item) => item.length > 0);
}

function PerformanceAssessmentPage() {
  const [templateForm] = Form.useForm();
  const [assessmentForm] = Form.useForm();
  const [kpiForm] = Form.useForm();
  const [attendanceForm] = Form.useForm();
  const [supervisorForm] = Form.useForm();
  const [manualForm] = Form.useForm();

  const [templates, setTemplates] = useState<PerformanceTemplate[]>([]);
  const [assessments, setAssessments] = useState<PerformanceAssessment[]>([]);
  const [selectedAssessmentId, setSelectedAssessmentId] = useState<number>();
  const [kpiRecords, setKpiRecords] = useState<PerformanceKpiRecord[]>([]);
  const [attendanceLinks, setAttendanceLinks] = useState<PerformanceAttendanceLink[]>([]);
  const [supervisorReviews, setSupervisorReviews] = useState<PerformanceSupervisorReview[]>([]);
  const [loading, setLoading] = useState(false);

  const selectedAssessment = useMemo(
    () => assessments.find((item) => item.id === selectedAssessmentId),
    [assessments, selectedAssessmentId],
  );

  const refreshBase = async () => {
    const [templateData, assessmentData] = await Promise.all([
      listPerformanceTemplates(),
      listPerformanceAssessments(),
    ]);
    setTemplates(templateData);
    setAssessments(assessmentData);
    if (!selectedAssessmentId && assessmentData.length > 0) {
      setSelectedAssessmentId(assessmentData[0].id);
    }
  };

  const refreshDetails = async (assessmentId: number) => {
    const [kpiData, attendanceData, supervisorData] = await Promise.all([
      listPerformanceKpiRecords(assessmentId),
      listPerformanceAttendanceLinks(assessmentId),
      listPerformanceSupervisorReviews(assessmentId),
    ]);
    setKpiRecords(kpiData);
    setAttendanceLinks(attendanceData);
    setSupervisorReviews(supervisorData);
  };

  useEffect(() => {
    refreshBase().catch((error: Error) => message.error(error.message || '加载绩效模块数据失败'));
  }, []);

  useEffect(() => {
    if (!selectedAssessmentId) {
      setKpiRecords([]);
      setAttendanceLinks([]);
      setSupervisorReviews([]);
      return;
    }
    refreshDetails(selectedAssessmentId).catch((error: Error) => message.error(error.message || '加载考核详情失败'));
  }, [selectedAssessmentId]);

  const onCreateTemplate = async () => {
    try {
      const values = await templateForm.validateFields();
      const scoringConfig = {
        metricWeight: values.metricWeight,
        kpiWeight: values.kpiWeight,
        attendanceWeight: values.attendanceWeight,
        supervisorWeight: values.supervisorWeight,
      };
      await createPerformanceTemplate({
        templateName: values.templateName,
        templateVersion: values.templateVersion,
        description: values.description,
        scoringConfig,
        active: true,
      });
      message.success('模板创建成功');
      templateForm.resetFields();
      await refreshBase();
    } catch (error) {
      message.error((error as Error).message || '模板创建失败');
    }
  };

  const onCreateAssessment = async () => {
    try {
      const values = await assessmentForm.validateFields();
      const performanceData = parseTextList(values.metricsText).map((line) => {
        const parts = line.split(',').map((item) => item.trim());
        return {
          metricName: parts[0] || '指标项',
          completionRate: Number(parts[1] || 0),
          weight: Number(parts[2] || 0),
          comment: parts[3] || '',
        };
      });

      const created = await createPerformanceAssessment({
        employeeNo: values.employeeNo,
        employeeName: values.employeeName,
        departmentName: values.departmentName,
        teamName: values.teamName,
        assessmentPeriod: values.assessmentPeriod,
        templateId: values.templateId,
        performanceData,
      });
      message.success('考核单创建成功');
      setSelectedAssessmentId(created.id);
      assessmentForm.resetFields();
      await refreshBase();
      await refreshDetails(created.id);
    } catch (error) {
      message.error((error as Error).message || '考核单创建失败');
    }
  };

  const ensureAssessment = (): number | undefined => {
    if (!selectedAssessmentId) {
      message.warning('请先选择考核单');
      return undefined;
    }
    return selectedAssessmentId;
  };

  const onAddKpi = async () => {
    const assessmentId = ensureAssessment();
    if (!assessmentId) {
      return;
    }
    try {
      const values = await kpiForm.validateFields();
      await addPerformanceKpiRecord(assessmentId, values);
      message.success('KPI/OKR记录已保存');
      kpiForm.resetFields();
      await refreshDetails(assessmentId);
    } catch (error) {
      message.error((error as Error).message || 'KPI/OKR保存失败');
    }
  };

  const onAddAttendance = async () => {
    const assessmentId = ensureAssessment();
    if (!assessmentId) {
      return;
    }
    try {
      const values = await attendanceForm.validateFields();
      await addPerformanceAttendanceLink(assessmentId, values);
      message.success('考勤关联已保存');
      attendanceForm.resetFields();
      await refreshDetails(assessmentId);
    } catch (error) {
      message.error((error as Error).message || '考勤关联保存失败');
    }
  };

  const onAddSupervisor = async () => {
    const assessmentId = ensureAssessment();
    if (!assessmentId) {
      return;
    }
    try {
      const values = await supervisorForm.validateFields();
      await addPerformanceSupervisorReview(assessmentId, values);
      message.success('主管评价已保存');
      supervisorForm.resetFields();
      await refreshDetails(assessmentId);
    } catch (error) {
      message.error((error as Error).message || '主管评价保存失败');
    }
  };

  const onAnalyze = async () => {
    const assessmentId = ensureAssessment();
    if (!assessmentId) {
      return;
    }
    setLoading(true);
    try {
      const data = await analyzePerformanceAssessment(assessmentId, {});
      message.success('规则评分与AI总结完成');
      setAssessments((prev) => prev.map((item) => (item.id === data.id ? data : item)));
    } catch (error) {
      message.error((error as Error).message || '分析失败');
    } finally {
      setLoading(false);
    }
  };

  const onManualReview = async () => {
    const assessmentId = ensureAssessment();
    if (!assessmentId) {
      return;
    }
    try {
      const values = await manualForm.validateFields();
      const data = await manualReviewPerformanceAssessment(assessmentId, {
        manualGrade: values.manualGrade,
        manualComment: values.manualComment,
        strengths: parseTextList(values.strengths),
        improvements: parseTextList(values.improvements),
        riskTips: parseTextList(values.riskTips),
      });
      message.success('人工复核已保存');
      setAssessments((prev) => prev.map((item) => (item.id === data.id ? data : item)));
    } catch (error) {
      message.error((error as Error).message || '人工复核保存失败');
    }
  };

  return (
    <Space direction="vertical" style={{ width: '100%' }} size={16}>
      <Card title="AI智能考核管理 - 模板与考核单">
        <Row gutter={16}>
          <Col span={12}>
            <Form form={templateForm} layout="vertical">
              <Form.Item name="templateName" label="模板名称" rules={[{ required: true }]}>
                <Input />
              </Form.Item>
              <Form.Item name="templateVersion" label="版本" initialValue="1.0.0" rules={[{ required: true }]}>
                <Input />
              </Form.Item>
              <Form.Item name="description" label="说明">
                <Input.TextArea rows={2} />
              </Form.Item>
              <Space>
                <Form.Item name="metricWeight" label="绩效指标权重" initialValue={0.35}><InputNumber min={0} max={1} step={0.01} /></Form.Item>
                <Form.Item name="kpiWeight" label="KPI/OKR权重" initialValue={0.3}><InputNumber min={0} max={1} step={0.01} /></Form.Item>
                <Form.Item name="attendanceWeight" label="考勤权重" initialValue={0.15}><InputNumber min={0} max={1} step={0.01} /></Form.Item>
                <Form.Item name="supervisorWeight" label="主管评价权重" initialValue={0.2}><InputNumber min={0} max={1} step={0.01} /></Form.Item>
              </Space>
              <Button type="primary" onClick={onCreateTemplate}>创建模板</Button>
            </Form>
          </Col>
          <Col span={12}>
            <Form form={assessmentForm} layout="vertical">
              <Form.Item name="employeeNo" label="员工编号" rules={[{ required: true }]}><Input /></Form.Item>
              <Form.Item name="employeeName" label="员工姓名" rules={[{ required: true }]}><Input /></Form.Item>
              <Form.Item name="departmentName" label="部门" rules={[{ required: true }]}><Input /></Form.Item>
              <Form.Item name="teamName" label="团队"><Input /></Form.Item>
              <Form.Item name="assessmentPeriod" label="考核周期" initialValue="2026-Q1" rules={[{ required: true }]}><Input /></Form.Item>
              <Form.Item name="templateId" label="模板" rules={[{ required: true }]}>
                <Select options={templates.map((item) => ({ label: `${item.templateName}(${item.templateVersion})`, value: item.id }))} />
              </Form.Item>
              <Form.Item
                name="metricsText"
                label="绩效指标（每行：指标名,完成率0-1,权重0-1,备注）"
                rules={[{ required: true }]}
                initialValue={'交付质量,0.88,0.4,稳定\n项目推进,0.83,0.35,达标\n团队协作,0.9,0.25,良好'}
              >
                <Input.TextArea rows={4} />
              </Form.Item>
              <Button type="primary" onClick={onCreateAssessment}>创建考核单</Button>
            </Form>
          </Col>
        </Row>
      </Card>

      <Card title="考核单列表">
        <Table
          rowKey="id"
          pagination={false}
          dataSource={assessments}
          onRow={(record) => ({ onClick: () => setSelectedAssessmentId(record.id) })}
          columns={[
            { title: 'ID', dataIndex: 'id', width: 80 },
            { title: '员工', dataIndex: 'employeeName', width: 120 },
            { title: '部门', dataIndex: 'departmentName', width: 140 },
            { title: '周期', dataIndex: 'assessmentPeriod', width: 110 },
            { title: '评分', dataIndex: 'finalScore', width: 90 },
            { title: '等级', dataIndex: 'gradeSuggestion', width: 90 },
            { title: '状态', dataIndex: 'status', render: (v: string) => <Tag color={v === 'REVIEWED' ? 'success' : 'processing'}>{v}</Tag> },
          ]}
        />
      </Card>

      <Card title={`考核数据录入（当前考核单：${selectedAssessmentId ?? '-'}）`}>
        <Row gutter={16}>
          <Col span={8}>
            <Form form={kpiForm} layout="vertical">
              <Form.Item name="objectiveType" label="类型" rules={[{ required: true }]} initialValue="KPI">
                <Select options={[{ label: 'KPI', value: 'KPI' }, { label: 'OKR', value: 'OKR' }]} />
              </Form.Item>
              <Form.Item name="objectiveName" label="目标名称" rules={[{ required: true }]}><Input /></Form.Item>
              <Space>
                <Form.Item name="targetValue" label="目标值" rules={[{ required: true }]}><InputNumber min={0} /></Form.Item>
                <Form.Item name="actualValue" label="实际值" rules={[{ required: true }]}><InputNumber min={0} /></Form.Item>
                <Form.Item name="weight" label="权重" rules={[{ required: true }]}><InputNumber min={0} max={1} step={0.01} /></Form.Item>
              </Space>
              <Button onClick={onAddKpi}>保存KPI/OKR</Button>
            </Form>
          </Col>
          <Col span={8}>
            <Form form={attendanceForm} layout="vertical">
              <Form.Item name="dateFrom" label="开始日期" rules={[{ required: true }]}><Input placeholder="2026-01-01" /></Form.Item>
              <Form.Item name="dateTo" label="结束日期" rules={[{ required: true }]}><Input placeholder="2026-03-31" /></Form.Item>
              <Space>
                <Form.Item name="lateCount" label="迟到次数" initialValue={0} rules={[{ required: true }]}><InputNumber min={0} /></Form.Item>
                <Form.Item name="absentCount" label="缺勤次数" initialValue={0} rules={[{ required: true }]}><InputNumber min={0} /></Form.Item>
              </Space>
              <Space>
                <Form.Item name="leaveDays" label="请假天数" initialValue={0} rules={[{ required: true }]}><InputNumber min={0} step={0.5} /></Form.Item>
                <Form.Item name="overtimeHours" label="加班小时" initialValue={0} rules={[{ required: true }]}><InputNumber min={0} step={0.5} /></Form.Item>
              </Space>
              <Button onClick={onAddAttendance}>保存考勤关联</Button>
            </Form>
          </Col>
          <Col span={8}>
            <Form form={supervisorForm} layout="vertical">
              <Form.Item name="reviewerUserId" label="评价人账号" rules={[{ required: true }]}><Input /></Form.Item>
              <Form.Item name="reviewerName" label="评价人姓名" rules={[{ required: true }]}><Input /></Form.Item>
              <Space>
                <Form.Item name="leadershipScore" label="领导力" initialValue={80} rules={[{ required: true }]}><InputNumber min={0} max={100} /></Form.Item>
                <Form.Item name="collaborationScore" label="协作" initialValue={80} rules={[{ required: true }]}><InputNumber min={0} max={100} /></Form.Item>
              </Space>
              <Space>
                <Form.Item name="executionScore" label="执行" initialValue={80} rules={[{ required: true }]}><InputNumber min={0} max={100} /></Form.Item>
                <Form.Item name="innovationScore" label="创新" initialValue={80} rules={[{ required: true }]}><InputNumber min={0} max={100} /></Form.Item>
              </Space>
              <Button onClick={onAddSupervisor}>保存主管评价</Button>
            </Form>
          </Col>
        </Row>
      </Card>

      <Card title="分析与人工复核" extra={<Button loading={loading} type="primary" onClick={onAnalyze}>执行规则评分 + AI总结</Button>}>
        <Space direction="vertical" style={{ width: '100%' }}>
          <Row gutter={16}>
            <Col span={6}><Tag color="blue">指标分: {selectedAssessment?.metricScore ?? '-'}</Tag></Col>
            <Col span={6}><Tag color="geekblue">KPI分: {selectedAssessment?.kpiScore ?? '-'}</Tag></Col>
            <Col span={6}><Tag color="orange">考勤分: {selectedAssessment?.attendanceScore ?? '-'}</Tag></Col>
            <Col span={6}><Tag color="green">主管分: {selectedAssessment?.supervisorScore ?? '-'}</Tag></Col>
          </Row>
          <Row gutter={16}>
            <Col span={8}><Tag color="purple">总分: {selectedAssessment?.finalScore ?? '-'}</Tag></Col>
            <Col span={8}><Tag color="magenta">建议等级: {selectedAssessment?.gradeSuggestion ?? '-'}</Tag></Col>
            <Col span={8}><Tag color="gold">状态: {selectedAssessment?.status ?? '-'}</Tag></Col>
          </Row>
          <div>考核总评：{selectedAssessment?.overallComment || '-'}</div>
          <div>指标完成情况总结：{selectedAssessment?.indicatorSummary || '-'}</div>
          <div>优势项：{(selectedAssessment?.strengths || []).join('；') || '-'}</div>
          <div>待改进项：{(selectedAssessment?.improvements || []).join('；') || '-'}</div>
          <div>晋升/培养建议：{selectedAssessment?.promotionSuggestion || '-'}</div>
          <div>风险提示：{(selectedAssessment?.riskTips || []).join('；') || '-'}</div>

          <Form form={manualForm} layout="vertical">
            <Form.Item name="manualGrade" label="人工调整等级">
              <Select allowClear options={[
                { label: 'A', value: 'A' },
                { label: 'B', value: 'B' },
                { label: 'C', value: 'C' },
                { label: 'D', value: 'D' },
                { label: 'E', value: 'E' },
              ]} />
            </Form.Item>
            <Form.Item name="manualComment" label="人工复核意见"><Input.TextArea rows={2} /></Form.Item>
            <Form.Item name="strengths" label="人工优势项（每行一条）"><Input.TextArea rows={2} /></Form.Item>
            <Form.Item name="improvements" label="人工待改进项（每行一条）"><Input.TextArea rows={2} /></Form.Item>
            <Form.Item name="riskTips" label="人工风险提示（每行一条）"><Input.TextArea rows={2} /></Form.Item>
            <Button onClick={onManualReview}>保存人工复核</Button>
          </Form>
        </Space>
      </Card>

      <Card title="录入明细预览">
        <Row gutter={16}>
          <Col span={8}>
            <Table
              rowKey="id"
              size="small"
              pagination={false}
              dataSource={kpiRecords}
              columns={[
                { title: '类型', dataIndex: 'objectiveType', width: 80 },
                { title: '名称', dataIndex: 'objectiveName' },
                { title: '完成率', dataIndex: 'completionRate', width: 90 },
              ]}
            />
          </Col>
          <Col span={8}>
            <Table
              rowKey="id"
              size="small"
              pagination={false}
              dataSource={attendanceLinks}
              columns={[
                { title: '区间', render: (_, row) => `${row.dateFrom}~${row.dateTo}` },
                { title: '迟到', dataIndex: 'lateCount', width: 70 },
                { title: '缺勤', dataIndex: 'absentCount', width: 70 },
                { title: '分数', dataIndex: 'attendanceScore', width: 80 },
              ]}
            />
          </Col>
          <Col span={8}>
            <Table
              rowKey="id"
              size="small"
              pagination={false}
              dataSource={supervisorReviews}
              columns={[
                { title: '评价人', dataIndex: 'reviewerName' },
                { title: '总分', dataIndex: 'overallScore', width: 80 },
              ]}
            />
          </Col>
        </Row>
      </Card>
    </Space>
  );
}

export default PerformanceAssessmentPage;
