import { Button, Card, DatePicker, Form, Input, InputNumber, Modal, Select, Space, Table, Tabs, Tag, message } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import { useEffect, useMemo, useState } from 'react';
import {
  computeAttendanceRecords,
  createClock,
  createEmployee,
  createLeave,
  createOvertime,
  createSchedule,
  deleteClock,
  deleteEmployee,
  deleteLeave,
  deleteOvertime,
  deleteSchedule,
  getClock,
  listAttendanceRecords,
  listClocks,
  listEmployees,
  listLeaves,
  listOvertimes,
  listSchedules,
  updateClock,
} from '../../api/attendance';
import {
  AttendanceClockRecord,
  AttendanceLeaveRecord,
  AttendanceOvertimeRecord,
  AttendanceRecord,
  AttendanceSchedule,
  EmployeeInfo,
} from '../../types/attendance';

function AttendanceDataPage() {
  const [range, setRange] = useState<[Dayjs, Dayjs]>([dayjs().subtract(6, 'day'), dayjs()]);
  const [employees, setEmployees] = useState<EmployeeInfo[]>([]);
  const [schedules, setSchedules] = useState<AttendanceSchedule[]>([]);
  const [clocks, setClocks] = useState<AttendanceClockRecord[]>([]);
  const [leaves, setLeaves] = useState<AttendanceLeaveRecord[]>([]);
  const [overtimes, setOvertimes] = useState<AttendanceOvertimeRecord[]>([]);
  const [records, setRecords] = useState<AttendanceRecord[]>([]);
  const [loading, setLoading] = useState(false);
  const [clockModalOpen, setClockModalOpen] = useState(false);
  const [clockSaving, setClockSaving] = useState(false);
  const [editingClock, setEditingClock] = useState<AttendanceClockRecord | null>(null);

  const [employeeForm] = Form.useForm();
  const [scheduleForm] = Form.useForm();
  const [clockForm] = Form.useForm();
  const [clockEditForm] = Form.useForm();
  const [leaveForm] = Form.useForm();
  const [overtimeForm] = Form.useForm();

  const employeeOptions = useMemo(() => employees.map((item) => ({
    label: `${item.employeeName} (${item.employeeNo})`,
    value: item.id,
  })), [employees]);

  const dateParams = useMemo(() => ({
    dateFrom: range[0].format('YYYY-MM-DD'),
    dateTo: range[1].format('YYYY-MM-DD'),
  }), [range]);

  const loadData = async () => {
    setLoading(true);
    try {
      const [employeeList, scheduleList, clockList, leaveList, overtimeList, recordList] = await Promise.all([
        listEmployees(),
        listSchedules(dateParams),
        listClocks(dateParams),
        listLeaves(dateParams),
        listOvertimes(dateParams),
        listAttendanceRecords(dateParams),
      ]);
      setEmployees(employeeList);
      setSchedules(scheduleList);
      setClocks(clockList);
      setLeaves(leaveList);
      setOvertimes(overtimeList);
      setRecords(recordList);
    } catch (error) {
      message.error((error as Error).message || '加载失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [dateParams.dateFrom, dateParams.dateTo]);

  const onCreateEmployee = async () => {
    try {
      const values = await employeeForm.validateFields();
      await createEmployee(values);
      message.success('员工已新增');
      employeeForm.resetFields();
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '新增失败');
    }
  };

  const onCreateSchedule = async () => {
    try {
      const values = await scheduleForm.validateFields();
      await createSchedule({
        employeeId: values.employeeId,
        workDate: values.workDate.format('YYYY-MM-DD'),
        shiftName: values.shiftName,
        shiftStartTime: values.shiftStartTime.toISOString(),
        shiftEndTime: values.shiftEndTime.toISOString(),
        restMinutes: values.restMinutes,
        graceLateMinutes: values.graceLateMinutes,
        graceEarlyLeaveMinutes: values.graceEarlyLeaveMinutes,
      });
      message.success('排班已新增');
      scheduleForm.resetFields();
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '新增失败');
    }
  };

  const onCreateClock = async () => {
    try {
      const values = await clockForm.validateFields();
      await createClock({
        employeeId: values.employeeId,
        clockTime: values.clockTime.toISOString(),
        clockType: values.clockType,
        clockSource: values.clockSource,
        deviceId: values.deviceId,
      });
      message.success('打卡记录已新增');
      clockForm.resetFields();
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '新增失败');
    }
  };

  const openEditClockModal = async (row: AttendanceClockRecord) => {
    try {
      const detail = await getClock(row.id);
      setEditingClock(detail);
      clockEditForm.setFieldsValue({
        employeeId: detail.employeeId,
        clockTime: dayjs(detail.clockTime),
        clockType: detail.clockType,
        clockSource: detail.clockSource,
        deviceId: detail.deviceId,
      });
      setClockModalOpen(true);
    } catch (error) {
      message.error((error as Error).message || '加载打卡记录失败');
    }
  };

  const closeClockModal = () => {
    setClockModalOpen(false);
    setEditingClock(null);
    clockEditForm.resetFields();
  };

  const onUpdateClock = async () => {
    if (!editingClock) return;
    try {
      const values = await clockEditForm.validateFields();
      setClockSaving(true);
      await updateClock(editingClock.id, {
        employeeId: values.employeeId,
        clockTime: values.clockTime.toISOString(),
        clockType: values.clockType,
        clockSource: values.clockSource,
        deviceId: values.deviceId,
      });
      message.success('打卡记录已更新');
      closeClockModal();
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '更新失败');
    } finally {
      setClockSaving(false);
    }
  };

  const onCreateLeave = async () => {
    try {
      const values = await leaveForm.validateFields();
      await createLeave({
        employeeId: values.employeeId,
        leaveType: values.leaveType,
        startTime: values.startTime.toISOString(),
        endTime: values.endTime.toISOString(),
        durationHours: values.durationHours,
        approvalStatus: values.approvalStatus,
        reason: values.reason,
      });
      message.success('请假记录已新增');
      leaveForm.resetFields();
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '新增失败');
    }
  };

  const onCreateOvertime = async () => {
    try {
      const values = await overtimeForm.validateFields();
      await createOvertime({
        employeeId: values.employeeId,
        startTime: values.startTime.toISOString(),
        endTime: values.endTime.toISOString(),
        durationHours: values.durationHours,
        approvalStatus: values.approvalStatus,
        reason: values.reason,
      });
      message.success('加班记录已新增');
      overtimeForm.resetFields();
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '新增失败');
    }
  };

  const onCompute = async () => {
    try {
      await computeAttendanceRecords(dateParams);
      message.success('规则计算完成');
      await loadData();
    } catch (error) {
      message.error((error as Error).message || '重算失败');
    }
  };

  return (
    <>
    <Space direction="vertical" style={{ width: '100%' }} size={16}>
      <Card title="AI智能考勤 - 数据管理" loading={loading} extra={<Space>
        <DatePicker.RangePicker
          value={range}
          onChange={(v) => {
            if (v && v[0] && v[1]) {
              setRange([v[0], v[1]]);
            }
          }}
        />
        <Button onClick={loadData}>刷新</Button>
        <Button type="primary" onClick={onCompute}>规则重算</Button>
      </Space>}>
        <Tabs
          items={[
            {
              key: 'employees',
              label: '员工',
              children: (
                <Space direction="vertical" style={{ width: '100%' }}>
                  <Form form={employeeForm} layout="inline" initialValues={{ employmentStatus: 'ACTIVE' }}>
                    <Form.Item name="employeeNo" rules={[{ required: true, message: '工号必填' }]}>
                      <Input placeholder="工号" />
                    </Form.Item>
                    <Form.Item name="employeeName" rules={[{ required: true, message: '姓名必填' }]}>
                      <Input placeholder="姓名" />
                    </Form.Item>
                    <Form.Item name="departmentName" rules={[{ required: true, message: '部门必填' }]}>
                      <Input placeholder="部门" />
                    </Form.Item>
                    <Form.Item name="teamName"><Input placeholder="团队" /></Form.Item>
                    <Form.Item name="employmentStatus" rules={[{ required: true, message: '状态必填' }]}>
                      <Select style={{ width: 120 }} options={[{ label: '在职', value: 'ACTIVE' }, { label: '离职', value: 'INACTIVE' }]} />
                    </Form.Item>
                    <Form.Item><Button type="primary" onClick={onCreateEmployee}>新增员工</Button></Form.Item>
                  </Form>

                  <Table
                    rowKey="id"
                    pagination={false}
                    dataSource={employees}
                    columns={[
                      { title: '工号', dataIndex: 'employeeNo', width: 120 },
                      { title: '姓名', dataIndex: 'employeeName', width: 120 },
                      { title: '部门', dataIndex: 'departmentName', width: 160 },
                      { title: '团队', dataIndex: 'teamName', width: 160 },
                      { title: '状态', dataIndex: 'employmentStatus', width: 100, render: (v: string) => <Tag>{v}</Tag> },
                      {
                        title: '操作',
                        width: 100,
                        render: (_, row) => <Button danger type="link" onClick={async () => { await deleteEmployee(row.id); await loadData(); }}>删除</Button>,
                      },
                    ]}
                  />
                </Space>
              ),
            },
            {
              key: 'schedules',
              label: '排班',
              children: (
                <Space direction="vertical" style={{ width: '100%' }}>
                  <Form
                    form={scheduleForm}
                    layout="inline"
                    initialValues={{ restMinutes: 60, graceLateMinutes: 10, graceEarlyLeaveMinutes: 10 }}
                  >
                    <Form.Item name="employeeId" rules={[{ required: true, message: '员工必选' }]}>
                      <Select style={{ width: 220 }} showSearch options={employeeOptions} optionFilterProp="label" placeholder="员工" />
                    </Form.Item>
                    <Form.Item name="workDate" rules={[{ required: true, message: '日期必填' }]}>
                      <DatePicker placeholder="工作日期" />
                    </Form.Item>
                    <Form.Item name="shiftStartTime" rules={[{ required: true, message: '上班时间必填' }]}>
                      <DatePicker showTime placeholder="上班时间" />
                    </Form.Item>
                    <Form.Item name="shiftEndTime" rules={[{ required: true, message: '下班时间必填' }]}>
                      <DatePicker showTime placeholder="下班时间" />
                    </Form.Item>
                    <Form.Item name="restMinutes"><InputNumber min={0} placeholder="休息分钟" /></Form.Item>
                    <Form.Item><Button type="primary" onClick={onCreateSchedule}>新增排班</Button></Form.Item>
                  </Form>

                  <Table
                    rowKey="id"
                    pagination={false}
                    dataSource={schedules}
                    columns={[
                      { title: '员工', dataIndex: 'employeeName', width: 120 },
                      { title: '日期', dataIndex: 'workDate', width: 120 },
                      { title: '上班', dataIndex: 'shiftStartTime', width: 180 },
                      { title: '下班', dataIndex: 'shiftEndTime', width: 180 },
                      { title: '休息(分)', dataIndex: 'restMinutes', width: 90 },
                      {
                        title: '操作',
                        width: 100,
                        render: (_, row) => <Button danger type="link" onClick={async () => { await deleteSchedule(row.id); await loadData(); }}>删除</Button>,
                      },
                    ]}
                  />
                </Space>
              ),
            },
            {
              key: 'clocks',
              label: '打卡',
              children: (
                <Space direction="vertical" style={{ width: '100%' }}>
                  <Form form={clockForm} layout="inline" initialValues={{ clockSource: 'APP', clockType: 'IN' }}>
                    <Form.Item name="employeeId" rules={[{ required: true, message: '员工必选' }]}>
                      <Select style={{ width: 220 }} showSearch options={employeeOptions} optionFilterProp="label" placeholder="员工" />
                    </Form.Item>
                    <Form.Item name="clockTime" rules={[{ required: true, message: '打卡时间必填' }]}>
                      <DatePicker showTime placeholder="打卡时间" />
                    </Form.Item>
                    <Form.Item name="clockType" rules={[{ required: true, message: '打卡类型必填' }]}>
                      <Select style={{ width: 100 }} options={[{ label: '上班', value: 'IN' }, { label: '下班', value: 'OUT' }]} />
                    </Form.Item>
                    <Form.Item name="clockSource" rules={[{ required: true, message: '来源必填' }]}>
                      <Select style={{ width: 110 }} options={[{ label: 'APP', value: 'APP' }, { label: 'DEVICE', value: 'DEVICE' }, { label: 'WEB', value: 'WEB' }]} />
                    </Form.Item>
                    <Form.Item name="deviceId"><Input placeholder="设备ID" /></Form.Item>
                    <Form.Item><Button type="primary" onClick={onCreateClock}>新增打卡</Button></Form.Item>
                  </Form>

                  <Table
                    rowKey="id"
                    pagination={false}
                    dataSource={clocks}
                    columns={[
                      { title: '员工', dataIndex: 'employeeName', width: 120 },
                      { title: '打卡时间', dataIndex: 'clockTime', width: 200 },
                      { title: '类型', dataIndex: 'clockType', width: 100 },
                      { title: '来源', dataIndex: 'clockSource', width: 100 },
                      { title: '设备ID', dataIndex: 'deviceId', width: 140, render: (v: string) => v || '-' },
                      {
                        title: '操作',
                        width: 140,
                        render: (_, row) => (
                          <Space>
                            <Button type="link" onClick={() => openEditClockModal(row)}>编辑</Button>
                            <Button danger type="link" onClick={async () => { await deleteClock(row.id); await loadData(); }}>删除</Button>
                          </Space>
                        ),
                      },
                    ]}
                  />
                </Space>
              ),
            },
            {
              key: 'leaves',
              label: '请假',
              children: (
                <Space direction="vertical" style={{ width: '100%' }}>
                  <Form form={leaveForm} layout="inline" initialValues={{ leaveType: 'ANNUAL', approvalStatus: 'APPROVED' }}>
                    <Form.Item name="employeeId" rules={[{ required: true, message: '员工必选' }]}>
                      <Select style={{ width: 220 }} showSearch options={employeeOptions} optionFilterProp="label" placeholder="员工" />
                    </Form.Item>
                    <Form.Item name="leaveType" rules={[{ required: true, message: '请假类型必填' }]}>
                      <Select style={{ width: 110 }} options={[
                        { label: '病假', value: 'SICK' },
                        { label: '年假', value: 'ANNUAL' },
                        { label: '事假', value: 'PERSONAL' },
                        { label: '其他', value: 'OTHER' },
                      ]} />
                    </Form.Item>
                    <Form.Item name="startTime" rules={[{ required: true, message: '开始时间必填' }]}>
                      <DatePicker showTime placeholder="开始时间" />
                    </Form.Item>
                    <Form.Item name="endTime" rules={[{ required: true, message: '结束时间必填' }]}>
                      <DatePicker showTime placeholder="结束时间" />
                    </Form.Item>
                    <Form.Item name="approvalStatus" rules={[{ required: true, message: '审批状态必填' }]}>
                      <Select style={{ width: 120 }} options={[
                        { label: '待审批', value: 'PENDING' },
                        { label: '已通过', value: 'APPROVED' },
                        { label: '已拒绝', value: 'REJECTED' },
                      ]} />
                    </Form.Item>
                    <Form.Item><Button type="primary" onClick={onCreateLeave}>新增请假</Button></Form.Item>
                  </Form>
                  <Table
                    rowKey="id"
                    pagination={false}
                    dataSource={leaves}
                    columns={[
                      { title: '员工', dataIndex: 'employeeName', width: 120 },
                      { title: '类型', dataIndex: 'leaveType', width: 110 },
                      { title: '开始', dataIndex: 'startTime', width: 180 },
                      { title: '结束', dataIndex: 'endTime', width: 180 },
                      { title: '时长(小时)', dataIndex: 'durationHours', width: 120 },
                      { title: '审批', dataIndex: 'approvalStatus', width: 120 },
                      {
                        title: '操作',
                        width: 100,
                        render: (_, row) => <Button danger type="link" onClick={async () => { await deleteLeave(row.id); await loadData(); }}>删除</Button>,
                      },
                    ]}
                  />
                </Space>
              ),
            },
            {
              key: 'overtimes',
              label: '加班',
              children: (
                <Space direction="vertical" style={{ width: '100%' }}>
                  <Form form={overtimeForm} layout="inline" initialValues={{ approvalStatus: 'APPROVED' }}>
                    <Form.Item name="employeeId" rules={[{ required: true, message: '员工必选' }]}>
                      <Select style={{ width: 220 }} showSearch options={employeeOptions} optionFilterProp="label" placeholder="员工" />
                    </Form.Item>
                    <Form.Item name="startTime" rules={[{ required: true, message: '开始时间必填' }]}>
                      <DatePicker showTime placeholder="开始时间" />
                    </Form.Item>
                    <Form.Item name="endTime" rules={[{ required: true, message: '结束时间必填' }]}>
                      <DatePicker showTime placeholder="结束时间" />
                    </Form.Item>
                    <Form.Item name="approvalStatus" rules={[{ required: true, message: '审批状态必填' }]}>
                      <Select style={{ width: 120 }} options={[
                        { label: '待审批', value: 'PENDING' },
                        { label: '已通过', value: 'APPROVED' },
                        { label: '已拒绝', value: 'REJECTED' },
                      ]} />
                    </Form.Item>
                    <Form.Item><Button type="primary" onClick={onCreateOvertime}>新增加班</Button></Form.Item>
                  </Form>
                  <Table
                    rowKey="id"
                    pagination={false}
                    dataSource={overtimes}
                    columns={[
                      { title: '员工', dataIndex: 'employeeName', width: 120 },
                      { title: '开始', dataIndex: 'startTime', width: 180 },
                      { title: '结束', dataIndex: 'endTime', width: 180 },
                      { title: '时长(小时)', dataIndex: 'durationHours', width: 120 },
                      { title: '审批', dataIndex: 'approvalStatus', width: 120 },
                      {
                        title: '操作',
                        width: 100,
                        render: (_, row) => <Button danger type="link" onClick={async () => { await deleteOvertime(row.id); await loadData(); }}>删除</Button>,
                      },
                    ]}
                  />
                </Space>
              ),
            },
            {
              key: 'records',
              label: '考勤记录',
              children: (
                <Table
                  rowKey="id"
                  pagination={false}
                  dataSource={records}
                  columns={[
                    { title: '员工', dataIndex: 'employeeName', width: 120 },
                    { title: '日期', dataIndex: 'workDate', width: 120 },
                    { title: '状态', dataIndex: 'attendanceStatus', width: 120, render: (v: string) => <Tag>{v}</Tag> },
                    { title: '迟到(分)', dataIndex: 'lateMinutes', width: 100 },
                    { title: '早退(分)', dataIndex: 'earlyLeaveMinutes', width: 100 },
                    { title: '工作时长', dataIndex: 'workHours', width: 100 },
                    { title: '请假时长', dataIndex: 'leaveHours', width: 100 },
                    { title: '加班时长', dataIndex: 'overtimeHours', width: 100 },
                    { title: '异常标签', dataIndex: 'anomalyTags', render: (v: string[]) => (v || []).join(' / ') || '-' },
                  ]}
                />
              ),
            },
          ]}
        />
      </Card>
    </Space>
    <Modal
      title="编辑打卡记录"
      open={clockModalOpen}
      onCancel={closeClockModal}
      onOk={onUpdateClock}
      confirmLoading={clockSaving}
      forceRender
    >
      <Form form={clockEditForm} layout="vertical">
        <Form.Item name="employeeId" label="员工" rules={[{ required: true, message: '员工必选' }]}>
          <Select showSearch options={employeeOptions} optionFilterProp="label" placeholder="员工" />
        </Form.Item>
        <Form.Item name="clockTime" label="打卡时间" rules={[{ required: true, message: '打卡时间必填' }]}>
          <DatePicker showTime style={{ width: '100%' }} />
        </Form.Item>
        <Form.Item name="clockType" label="打卡类型" rules={[{ required: true, message: '打卡类型必填' }]}>
          <Select options={[{ label: '上班', value: 'IN' }, { label: '下班', value: 'OUT' }]} />
        </Form.Item>
        <Form.Item name="clockSource" label="来源" rules={[{ required: true, message: '来源必填' }]}>
          <Select options={[{ label: 'APP', value: 'APP' }, { label: 'DEVICE', value: 'DEVICE' }, { label: 'WEB', value: 'WEB' }]} />
        </Form.Item>
        <Form.Item name="deviceId" label="设备ID">
          <Input />
        </Form.Item>
      </Form>
    </Modal>
    </>
  );
}

export default AttendanceDataPage;
