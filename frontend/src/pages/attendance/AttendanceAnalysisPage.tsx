import { Button, Card, DatePicker, Input, Select, Space, Table, Tag, Typography, message } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import { useEffect, useMemo, useState } from 'react';
import {
  analyzeAttendance,
  getAttendanceAnomalies,
  getAttendanceStats,
  listAttendanceAnalysis,
} from '../../api/attendance';
import { AttendanceAnalysis, AttendanceAnomaly, AttendanceScopeType, AttendanceStats } from '../../types/attendance';

const { Text } = Typography;

function AttendanceAnalysisPage() {
  const [scopeType, setScopeType] = useState<AttendanceScopeType>('DEPARTMENT');
  const [scopeValue, setScopeValue] = useState<string>('研发部');
  const [range, setRange] = useState<[Dayjs, Dayjs]>([dayjs().startOf('month'), dayjs().endOf('month')]);
  const [stats, setStats] = useState<AttendanceStats>();
  const [anomalies, setAnomalies] = useState<AttendanceAnomaly[]>([]);
  const [analysisList, setAnalysisList] = useState<AttendanceAnalysis[]>([]);
  const [selectedAnalysis, setSelectedAnalysis] = useState<AttendanceAnalysis>();
  const [loading, setLoading] = useState(false);

  const dateParams = useMemo(() => ({
    dateFrom: range[0].format('YYYY-MM-DD'),
    dateTo: range[1].format('YYYY-MM-DD'),
    scopeType,
    scopeValue,
  }), [range, scopeType, scopeValue]);

  const loadStatsAndAnomalies = async () => {
    if (!scopeValue.trim()) {
      message.warning('请输入团队或部门名称');
      return;
    }
    setLoading(true);
    try {
      const [statsData, anomalyData] = await Promise.all([
        getAttendanceStats(dateParams),
        getAttendanceAnomalies(dateParams),
      ]);
      setStats(statsData);
      setAnomalies(anomalyData);
    } catch (error) {
      message.error((error as Error).message || '加载统计失败');
    } finally {
      setLoading(false);
    }
  };

  const loadAnalysisList = async () => {
    try {
      const list = await listAttendanceAnalysis({ scopeType, scopeValue });
      setAnalysisList(list);
      if (list.length > 0) {
        setSelectedAnalysis((prev) => prev ? list.find((item) => item.id === prev.id) ?? list[0] : list[0]);
      } else {
        setSelectedAnalysis(undefined);
      }
    } catch (error) {
      message.error((error as Error).message || '加载分析列表失败');
    }
  };

  useEffect(() => {
    loadStatsAndAnomalies();
    loadAnalysisList();
  }, [dateParams.dateFrom, dateParams.dateTo, scopeType, scopeValue]);

  const onAnalyze = async () => {
    if (!scopeValue.trim()) {
      message.warning('请输入团队或部门名称');
      return;
    }
    try {
      const analysis = await analyzeAttendance({
        dateFrom: dateParams.dateFrom,
        dateTo: dateParams.dateTo,
        scopeType,
        scopeValue,
      });
      message.success('AI分析完成');
      await loadAnalysisList();
      setSelectedAnalysis(analysis);
    } catch (error) {
      message.error((error as Error).message || 'AI分析失败');
    }
  };

  return (
    <Space direction="vertical" style={{ width: '100%' }} size={16}>
      <Card
        title="AI智能考勤 - 分析中心"
        loading={loading}
        extra={(
          <Space>
            <Select
              value={scopeType}
              style={{ width: 140 }}
              options={[
                { label: '部门维度', value: 'DEPARTMENT' },
                { label: '团队维度', value: 'TEAM' },
              ]}
              onChange={(v) => setScopeType(v)}
            />
            <Input value={scopeValue} onChange={(e) => setScopeValue(e.target.value)} style={{ width: 200 }} placeholder="部门/团队名称" />
            <DatePicker.RangePicker
              value={range}
              onChange={(v) => {
                if (v && v[0] && v[1]) {
                  setRange([v[0], v[1]]);
                }
              }}
            />
            <Button onClick={loadStatsAndAnomalies}>刷新统计</Button>
            <Button type="primary" onClick={onAnalyze}>执行AI分析</Button>
          </Space>
        )}
      >
        <Space size={12} wrap>
          <Tag color="blue">员工数 {stats?.employeeCount ?? 0}</Tag>
          <Tag color="gold">出勤记录 {stats?.workDayCount ?? 0}</Tag>
          <Tag color="processing">迟到 {stats?.lateCount ?? 0}</Tag>
          <Tag color="error">缺勤 {stats?.absentCount ?? 0}</Tag>
          <Tag color="purple">请假 {stats?.leaveCount ?? 0}</Tag>
          <Tag color="geekblue">加班总时长 {stats?.totalOvertimeHours ?? 0}</Tag>
          <Tag color="orange">迟到率 {((stats?.lateRate ?? 0) * 100).toFixed(2)}%</Tag>
          <Tag color="red">缺勤率 {((stats?.absenceRate ?? 0) * 100).toFixed(2)}%</Tag>
        </Space>
      </Card>

      <Card title="异常记录">
        <Table
          rowKey="recordId"
          pagination={false}
          dataSource={anomalies}
          columns={[
            { title: '员工', dataIndex: 'employeeName', width: 120 },
            { title: '部门', dataIndex: 'departmentName', width: 140 },
            { title: '团队', dataIndex: 'teamName', width: 140 },
            { title: '日期', dataIndex: 'workDate', width: 120 },
            { title: '状态', dataIndex: 'attendanceStatus', width: 120, render: (v: string) => <Tag>{v}</Tag> },
            { title: '迟到(分)', dataIndex: 'lateMinutes', width: 90 },
            { title: '早退(分)', dataIndex: 'earlyLeaveMinutes', width: 90 },
            { title: '请假(小时)', dataIndex: 'leaveHours', width: 100 },
            { title: '加班(小时)', dataIndex: 'overtimeHours', width: 100 },
            { title: '异常标签', dataIndex: 'anomalyTags', render: (v: string[]) => (v || []).join(' / ') || '-' },
          ]}
        />
      </Card>

      <Card title="AI分析结果">
        <Space direction="vertical" style={{ width: '100%' }}>
          <Table
            rowKey="id"
            pagination={false}
            dataSource={analysisList}
            onRow={(record) => ({
              onClick: () => setSelectedAnalysis(record),
            })}
            columns={[
              { title: 'ID', dataIndex: 'id', width: 90 },
              { title: '维度', dataIndex: 'analysisScope', width: 120 },
              { title: '对象', dataIndex: 'scopeValue', width: 180 },
              { title: '区间', render: (_, row) => `${row.dateFrom} ~ ${row.dateTo}`, width: 220 },
              { title: '状态', dataIndex: 'analysisStatus', width: 120, render: (v: string) => <Tag color={v === 'SUCCESS' ? 'success' : 'error'}>{v}</Tag> },
              { title: '分析时间', dataIndex: 'analyzedAt' },
            ]}
          />

          <Card title={`分析详情 #${selectedAnalysis?.id ?? '-'}`}>
            {selectedAnalysis ? (
              <Space direction="vertical" style={{ width: '100%' }}>
                <Text>迟到频次分析：{selectedAnalysis.lateFrequencyAnalysis || '-'}</Text>
                <Text>缺勤异常分析：{selectedAnalysis.absenceAnomalyAnalysis || '-'}</Text>
                <Text>请假规律分析：{selectedAnalysis.leavePatternAnalysis || '-'}</Text>
                <Text>加班异常分析：{selectedAnalysis.overtimeAnomalyAnalysis || '-'}</Text>
                <Text>团队趋势分析：{selectedAnalysis.teamTrendAnalysis || '-'}</Text>
                <Text>管理建议：{selectedAnalysis.managementSuggestion || '-'}</Text>
                {selectedAnalysis.analysisStatus === 'FAILED' ? (
                  <Text type="danger">错误：{selectedAnalysis.errorCode} - {selectedAnalysis.errorMessage}</Text>
                ) : null}
              </Space>
            ) : (
              <Text type="secondary">暂无分析结果</Text>
            )}
          </Card>
        </Space>
      </Card>
    </Space>
  );
}

export default AttendanceAnalysisPage;
