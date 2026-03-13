import { Button, Col, Drawer, Form, Input, InputNumber, Row, Select, Space, message } from 'antd';
import { useEffect } from 'react';
import { createJob, updateJob, updateJobRequirements } from '../api/job';
import { EmploymentType, JobDetail, JobRequirementUpdateRequest } from '../types/job';

interface JobFormDrawerProps {
  open: boolean;
  mode: 'create' | 'edit';
  initialData?: JobDetail;
  onClose: () => void;
  onSuccess: () => void;
}

interface JobFormValues {
  jobCode?: string;
  jobName: string;
  department: string;
  employmentType: EmploymentType;
  workLocation: string;
  headcount: number;
  ownerUserId: string;
  ownerUserName: string;
  educationRequirement: JobRequirementUpdateRequest['educationRequirement'];
  majorRequirement?: string;
  experienceMinYears: number;
  experienceMaxYears: number;
  skillRequirements: string[];
  certificateRequirements: string[];
  softSkillRequirements: string[];
  salaryMin: number;
  salaryMax: number;
  salaryCurrency: string;
  remark?: string;
}

const employmentTypeOptions = [
  { label: '全职', value: 'FULL_TIME' },
  { label: '兼职', value: 'PART_TIME' },
  { label: '实习', value: 'INTERN' },
  { label: '合同工', value: 'CONTRACT' },
  { label: '外包', value: 'OUTSOURCING' },
];

const educationOptions = [
  { label: '不限', value: 'UNLIMITED' },
  { label: '高中', value: 'HIGH_SCHOOL' },
  { label: '大专', value: 'JUNIOR_COLLEGE' },
  { label: '本科', value: 'BACHELOR' },
  { label: '硕士', value: 'MASTER' },
  { label: '博士', value: 'PHD' },
];

function JobFormDrawer({ open, mode, initialData, onClose, onSuccess }: JobFormDrawerProps) {
  const [form] = Form.useForm<JobFormValues>();

  useEffect(() => {
    if (!open) {
      return;
    }
    if (mode === 'edit' && initialData) {
      form.setFieldsValue({
        jobCode: initialData.jobCode,
        jobName: initialData.jobName,
        department: initialData.department,
        employmentType: initialData.employmentType,
        workLocation: initialData.workLocation,
        headcount: initialData.headcount,
        ownerUserId: initialData.ownerUserId,
        ownerUserName: initialData.ownerUserName,
        educationRequirement: initialData.requirement?.educationRequirement ?? 'UNLIMITED',
        majorRequirement: initialData.requirement?.majorRequirement,
        experienceMinYears: initialData.requirement?.experienceMinYears ?? 0,
        experienceMaxYears: initialData.requirement?.experienceMaxYears ?? 0,
        skillRequirements: initialData.requirement?.skillRequirements ?? [],
        certificateRequirements: initialData.requirement?.certificateRequirements ?? [],
        softSkillRequirements: initialData.requirement?.softSkillRequirements ?? [],
        salaryMin: initialData.requirement?.salaryMin ?? 0,
        salaryMax: initialData.requirement?.salaryMax ?? 0,
        salaryCurrency: initialData.requirement?.salaryCurrency ?? 'CNY',
        remark: initialData.requirement?.remark,
      });
    } else {
      form.resetFields();
      form.setFieldsValue({
        employmentType: 'FULL_TIME',
        educationRequirement: 'UNLIMITED',
        experienceMinYears: 0,
        experienceMaxYears: 0,
        salaryMin: 0,
        salaryMax: 0,
        salaryCurrency: 'CNY',
      });
    }
  }, [form, initialData, mode, open]);

  const onSubmit = async () => {
    const values = await form.validateFields();
    if (values.experienceMinYears > values.experienceMaxYears) {
      message.error('工作经验范围不合法');
      return;
    }
    if (values.salaryMin > values.salaryMax) {
      message.error('薪资范围不合法');
      return;
    }

    const requirementPayload: JobRequirementUpdateRequest = {
      educationRequirement: values.educationRequirement,
      majorRequirement: values.majorRequirement,
      experienceMinYears: values.experienceMinYears,
      experienceMaxYears: values.experienceMaxYears,
      skillRequirements: values.skillRequirements ?? [],
      certificateRequirements: values.certificateRequirements ?? [],
      softSkillRequirements: values.softSkillRequirements ?? [],
      salaryMin: values.salaryMin,
      salaryMax: values.salaryMax,
      salaryCurrency: values.salaryCurrency,
      remark: values.remark,
    };

    try {
      if (mode === 'create') {
        const jobId = await createJob({
          jobCode: values.jobCode,
          jobName: values.jobName,
          department: values.department,
          employmentType: values.employmentType,
          workLocation: values.workLocation,
          headcount: values.headcount,
          ownerUserId: values.ownerUserId,
          ownerUserName: values.ownerUserName,
        });
        await updateJobRequirements(jobId, requirementPayload);
      } else if (initialData) {
        await updateJob(initialData.id, {
          jobName: values.jobName,
          department: values.department,
          employmentType: values.employmentType,
          workLocation: values.workLocation,
          headcount: values.headcount,
          ownerUserId: values.ownerUserId,
          ownerUserName: values.ownerUserName,
        });
        await updateJobRequirements(initialData.id, requirementPayload);
      }
      message.success(mode === 'create' ? '岗位创建成功' : '岗位更新成功');
      onSuccess();
      onClose();
    } catch (error) {
      message.error((error as Error).message || '提交失败');
    }
  };

  return (
    <Drawer
      width={840}
      title={mode === 'create' ? '新增岗位' : '编辑岗位'}
      open={open}
      onClose={onClose}
      extra={
        <Space>
          <Button onClick={onClose}>取消</Button>
          <Button type="primary" onClick={onSubmit}>
            保存
          </Button>
        </Space>
      }
    >
      <Form form={form} layout="vertical">
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="jobCode" label="岗位编码">
              <Input maxLength={64} placeholder="可选，不填自动生成" disabled={mode === 'edit'} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="jobName" label="岗位名称" rules={[{ required: true, message: '请输入岗位名称' }]}>
              <Input maxLength={100} />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="department" label="部门" rules={[{ required: true, message: '请输入部门' }]}>
              <Input maxLength={100} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="employmentType" label="用工类型" rules={[{ required: true, message: '请选择用工类型' }]}>
              <Select options={employmentTypeOptions} />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="workLocation" label="工作地点" rules={[{ required: true, message: '请输入工作地点' }]}>
              <Input maxLength={128} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="headcount" label="编制人数" rules={[{ required: true, message: '请输入编制人数' }]}>
              <InputNumber min={1} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="ownerUserId" label="招聘负责人ID" rules={[{ required: true, message: '请输入负责人ID' }]}>
              <Input maxLength={64} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="ownerUserName" label="招聘负责人" rules={[{ required: true, message: '请输入负责人姓名' }]}>
              <Input maxLength={64} />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="educationRequirement" label="学历要求" rules={[{ required: true, message: '请选择学历要求' }]}>
              <Select options={educationOptions} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="majorRequirement" label="专业要求">
              <Input maxLength={255} />
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="experienceMinYears" label="工作经验最小值(年)" rules={[{ required: true, message: '请输入最小经验' }]}>
              <InputNumber min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="experienceMaxYears" label="工作经验最大值(年)" rules={[{ required: true, message: '请输入最大经验' }]}>
              <InputNumber min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
        </Row>

        <Form.Item name="skillRequirements" label="技能要求">
          <Select mode="tags" tokenSeparators={[',']} />
        </Form.Item>

        <Form.Item name="certificateRequirements" label="证书要求">
          <Select mode="tags" tokenSeparators={[',']} />
        </Form.Item>

        <Form.Item name="softSkillRequirements" label="软素质要求">
          <Select mode="tags" tokenSeparators={[',']} />
        </Form.Item>

        <Row gutter={16}>
          <Col span={8}>
            <Form.Item name="salaryMin" label="薪资下限" rules={[{ required: true, message: '请输入薪资下限' }]}>
              <InputNumber min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="salaryMax" label="薪资上限" rules={[{ required: true, message: '请输入薪资上限' }]}>
              <InputNumber min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="salaryCurrency" label="币种" rules={[{ required: true, message: '请输入币种' }]}>
              <Input maxLength={16} />
            </Form.Item>
          </Col>
        </Row>

        <Form.Item name="remark" label="备注">
          <Input.TextArea rows={3} maxLength={500} />
        </Form.Item>
      </Form>
    </Drawer>
  );
}

export default JobFormDrawer;
